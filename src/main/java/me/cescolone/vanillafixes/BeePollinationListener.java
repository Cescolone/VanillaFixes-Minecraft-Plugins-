package me.cescolone.vanillafixes;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.data.Ageable;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.type.Sapling;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Bee;
import org.bukkit.event.Listener;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class BeePollinationListener implements Listener {

    private static final List<Material> SUPPORTED_CROPS = List.of(
            Material.WHEAT,
            Material.CARROTS,
            Material.POTATOES,
            Material.BEETROOTS,
            Material.NETHER_WART,
            Material.SWEET_BERRY_BUSH,
            Material.COCOA
    );

    private final VanillaFixesPlugin plugin;
    private final Map<UUID, Boolean> previousNectar = new HashMap<>();
    private final Map<UUID, Long> pendingUntil = new HashMap<>();
    private BukkitTask task;

    private boolean enabled;
    private double growthRadiusSquared;
    private long scanPeriodTicks;
    private long pendingTicks;
    private long growthCooldownTicks;
    private int maxTargetsPerTrip;

    public BeePollinationListener(VanillaFixesPlugin plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        shutdown();

        ConfigurationSection section = plugin.getConfig().getConfigurationSection("bee-pollination");
        if (section == null) {
            enabled = false;
            plugin.getLogger().warning("Missing 'bee-pollination' section in config.yml.");
            return;
        }

        enabled = section.getBoolean("enabled", true);
        double radius = Math.max(1.0, section.getDouble("growth-radius", 4.0));
        growthRadiusSquared = radius * radius;
        scanPeriodTicks = Math.max(1L, section.getLong("scan-period-ticks", 10L));
        pendingTicks = Math.max(scanPeriodTicks, section.getLong("pending-ticks", 120L));
        growthCooldownTicks = Math.max(0L, section.getLong("growth-cooldown-ticks", 80L));
        maxTargetsPerTrip = Math.max(1, section.getInt("max-targets-per-trip", 2));

        if (enabled) {
            task = Bukkit.getScheduler().runTaskTimer(plugin, this::scanBees, scanPeriodTicks, scanPeriodTicks);
        }
    }

    public void shutdown() {
        if (task != null) {
            task.cancel();
            task = null;
        }
        previousNectar.clear();
        pendingUntil.clear();
    }

    private void scanBees() {
        if (!enabled) {
            return;
        }

        long now = Bukkit.getCurrentTick();
        for (World world : Bukkit.getWorlds()) {
            for (Bee bee : world.getEntitiesByClass(Bee.class)) {
                if (bee.isDead()) {
                    continue;
                }

                UUID id = bee.getUniqueId();
                boolean hasNectar = bee.hasNectar();
                boolean hadNectar = previousNectar.getOrDefault(id, false);

                if (hasNectar && !hadNectar) {
                    pendingUntil.put(id, now + pendingTicks);
                } else if (!hasNectar) {
                    pendingUntil.remove(id);
                }

                Long deadline = pendingUntil.get(id);
                if (hasNectar && deadline != null) {
                    if (now > deadline) {
                        pendingUntil.remove(id);
                    } else {
                        Long nextGrowth = bee.getPersistentDataContainer().get(
                                new org.bukkit.NamespacedKey(plugin, "bee_next_growth"),
                                org.bukkit.persistence.PersistentDataType.LONG
                        );
                        if (nextGrowth == null || now >= nextGrowth) {
                            int applied = accelerateNearbyGrowth(bee);
                            if (applied > 0) {
                                bee.getPersistentDataContainer().set(
                                        new org.bukkit.NamespacedKey(plugin, "bee_next_growth"),
                                        org.bukkit.persistence.PersistentDataType.LONG,
                                        now + growthCooldownTicks
                                );
                                pendingUntil.remove(id);
                            }
                        }
                    }
                }

                previousNectar.put(id, hasNectar);
            }
        }
    }

    private int accelerateNearbyGrowth(Bee bee) {
        Location center = bee.getLocation();
        List<Block> candidates = findGrowthTargets(center);
        candidates.sort(Comparator.comparingDouble(block ->
                block.getLocation().add(0.5, 0.5, 0.5).distanceSquared(center)));

        int applied = 0;
        for (Block block : candidates) {
            if (applied >= maxTargetsPerTrip) {
                break;
            }
            if (applyGrowth(block)) {
                Location location = block.getLocation().add(0.5, 0.7, 0.5);
                bee.getWorld().spawnParticle(Particle.HAPPY_VILLAGER, location, 3, 0.2, 0.2, 0.2, 0.0);
                bee.getWorld().playSound(location, Sound.BLOCK_GRASS_PLACE, SoundCategory.BLOCKS, 0.35f, 1.2f);
                applied++;
            }
        }
        return applied;
    }

    private List<Block> findGrowthTargets(Location center) {
        List<Block> targets = new ArrayList<>();
        World world = center.getWorld();
        if (world == null) {
            return targets;
        }

        int radius = (int) Math.ceil(Math.sqrt(growthRadiusSquared));
        int baseX = center.getBlockX();
        int baseY = center.getBlockY();
        int baseZ = center.getBlockZ();

        for (int x = baseX - radius; x <= baseX + radius; x++) {
            for (int y = baseY - radius; y <= baseY + radius; y++) {
                for (int z = baseZ - radius; z <= baseZ + radius; z++) {
                    if (!world.isChunkLoaded(x >> 4, z >> 4)) {
                        continue;
                    }
                    Block block = world.getBlockAt(x, y, z);
                    if (block.getLocation().add(0.5, 0.5, 0.5).distanceSquared(center) > growthRadiusSquared) {
                        continue;
                    }
                    if (isGrowthTarget(block)) {
                        targets.add(block);
                    }
                }
            }
        }
        return targets;
    }

    private boolean isGrowthTarget(Block block) {
        Material material = block.getType();
        if (material == Material.OAK_SAPLING
                || material == Material.SPRUCE_SAPLING
                || material == Material.BIRCH_SAPLING
                || material == Material.JUNGLE_SAPLING
                || material == Material.ACACIA_SAPLING
                || material == Material.DARK_OAK_SAPLING
                || material == Material.CHERRY_SAPLING
                || material == Material.PALE_OAK_SAPLING
                || material == Material.MANGROVE_PROPAGULE) {
            return block.getBlockData() instanceof Sapling sapling && sapling.getStage() < 1;
        }

        return SUPPORTED_CROPS.contains(material)
                && block.getBlockData() instanceof Ageable ageable
                && ageable.getAge() < ageable.getMaximumAge();
    }

    private boolean applyGrowth(Block block) {
        BlockData data = block.getBlockData();
        if (data instanceof Ageable ageable && ageable.getAge() < ageable.getMaximumAge()) {
            ageable.setAge(ageable.getAge() + 1);
            block.setBlockData(ageable, true);
            return true;
        }

        if (data instanceof Sapling sapling && sapling.getStage() < 1) {
            sapling.setStage(sapling.getStage() + 1);
            block.setBlockData(sapling, true);
            return true;
        }

        return false;
    }
}
