package me.cescolone.vanillafixes;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.block.Block;
import org.bukkit.block.data.Levelled;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.PolarBear;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.loot.LootContext;
import org.bukkit.loot.LootTable;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Gives a tamed adult polar bear or grizzly a physical fishing expedition.
 * The loot comes from the vanilla fishing sub-tables; no custom loot is added.
 */
public final class BearFishingExpeditionListener implements Listener {

    private static final Set<Material> BAIT = Set.of(Material.COD, Material.SALMON);
    private static final String FISHING_TABLE_PREFIX = "gameplay/fishing/";

    private final VanillaFixesPlugin plugin;
    private final NamespacedKey tamedKey;
    private final NamespacedKey ownerKey;
    private final Map<UUID, Expedition> activeExpeditions = new HashMap<>();
    private final Map<UUID, Long> cooldownUntil = new HashMap<>();
    private BukkitTask task;

    private boolean enabled;
    private int waterRadius;
    private long expeditionDurationMillis;
    private long cooldownMillis;
    private long tickPeriodTicks;
    private double returnDistance;

    public BearFishingExpeditionListener(VanillaFixesPlugin plugin) {
        this.plugin = plugin;
        this.tamedKey = new NamespacedKey(plugin, "polar_bear_tamed");
        this.ownerKey = new NamespacedKey(plugin, "polar_bear_owner");
    }

    public void reload() {
        shutdown();

        ConfigurationSection section = plugin.getConfig().getConfigurationSection("bear-fishing-expedition");
        if (section == null) {
            enabled = false;
            plugin.getLogger().warning("Missing 'bear-fishing-expedition' section in config.yml.");
            return;
        }

        enabled = section.getBoolean("enabled", true);
        waterRadius = Math.max(4, section.getInt("water-radius", 16));
        expeditionDurationMillis = Math.max(5_000L,
                section.getLong("expedition-duration-seconds", 25L) * 1_000L);
        cooldownMillis = Math.max(0L,
                section.getLong("cooldown-seconds", 120L) * 1_000L);
        tickPeriodTicks = Math.max(1L, section.getLong("tick-period-ticks", 10L));
        returnDistance = Math.max(1.5, section.getDouble("return-distance", 3.0));

        if (enabled) {
            task = Bukkit.getScheduler().runTaskTimer(
                    plugin,
                    this::tick,
                    tickPeriodTicks,
                    tickPeriodTicks
            );
        }
    }

    public void shutdown() {
        if (task != null) {
            task.cancel();
            task = null;
        }

        for (Expedition expedition : activeExpeditions.values()) {
            PolarBear bear = findBear(expedition.bearId());
            if (bear != null) {
                bear.getPathfinder().stopPathfinding();
            }
        }
        activeExpeditions.clear();
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBearUse(PlayerInteractEntityEvent event) {
        if (!enabled
                || event.getHand() != org.bukkit.inventory.EquipmentSlot.HAND
                || !(event.getRightClicked() instanceof PolarBear bear)
                || !bear.isAdult()
                || !event.getPlayer().isSneaking()) {
            return;
        }

        Player player = event.getPlayer();
        ItemStack bait = player.getInventory().getItem(event.getHand());
        if (bait == null || !BAIT.contains(bait.getType()) || !isTamed(bear) || !isOwner(bear, player)) {
            return;
        }

        event.setCancelled(true);

        if (!bear.getPassengers().isEmpty() || bear.isInsideVehicle()) {
            player.sendActionBar(ChatColor.YELLOW + "L'orso deve essere libero per andare a pescare.");
            return;
        }
        if (activeExpeditions.containsKey(bear.getUniqueId())) {
            player.sendActionBar(ChatColor.YELLOW + "Questo orso è già in spedizione.");
            return;
        }

        long now = System.currentTimeMillis();
        long availableAt = cooldownUntil.getOrDefault(bear.getUniqueId(), 0L);
        if (availableAt > now) {
            long seconds = Math.max(1L, (availableAt - now + 999L) / 1_000L);
            player.sendActionBar(ChatColor.YELLOW + "L'orso potrà ripartire tra " + seconds + " secondi.");
            return;
        }

        Location water = findWaterTarget(bear.getLocation());
        if (water == null) {
            player.sendActionBar(ChatColor.YELLOW + "Serve acqua raggiungibile nelle vicinanze.");
            return;
        }

        consumeOne(player, bait);
        bear.setTarget(null);
        bear.getPathfinder().moveTo(water, 1.0);
        activeExpeditions.put(
                bear.getUniqueId(),
                new Expedition(bear.getUniqueId(), player.getUniqueId(), water, 0L, new ArrayList<>())
        );
        player.sendActionBar(ChatColor.AQUA + "L'orso è partito per una spedizione di pesca.");
        bear.getWorld().spawnParticle(Particle.SPLASH, bear.getLocation().add(0.0, 0.8, 0.0), 6, 0.25, 0.2, 0.25);
        bear.getWorld().playSound(bear.getLocation(), Sound.ENTITY_POLAR_BEAR_WARNING, SoundCategory.NEUTRAL, 0.7f, 1.2f);
    }

    private void tick() {
        long now = System.currentTimeMillis();
        for (Expedition expedition : new ArrayList<>(activeExpeditions.values())) {
            PolarBear bear = findBear(expedition.bearId());
            Player owner = Bukkit.getPlayer(expedition.ownerId());
            if (bear == null || bear.isDead() || owner == null || !owner.isOnline()) {
                activeExpeditions.remove(expedition.bearId());
                continue;
            }

            if (expedition.fishingEndsAt() == 0L) {
                bear.getPathfinder().moveTo(expedition.waterTarget(), 1.0);
                if (bear.isInWater() || bear.getLocation().distanceSquared(expedition.waterTarget()) <= 3.0) {
                    List<ItemStack> loot = collectFishingLoot(expedition.waterTarget(), bear);
                    Expedition fishing = expedition.withFishingEndsAt(now + expeditionDurationMillis, loot);
                    activeExpeditions.put(expedition.bearId(), fishing);
                    owner.sendActionBar(ChatColor.AQUA + "L'orso sta pescando...");
                    bear.getWorld().spawnParticle(Particle.FISHING, bear.getLocation().add(0.0, 0.8, 0.0), 8, 0.3, 0.25, 0.3);
                }
                continue;
            }

            if (now < expedition.fishingEndsAt()) {
                continue;
            }

            if (!expedition.returning()) {
                Expedition returning = expedition.asReturning();
                activeExpeditions.put(expedition.bearId(), returning);
                bear.getPathfinder().moveTo(owner.getLocation(), 1.0);
                owner.sendActionBar(ChatColor.AQUA + "L'orso ha finito di pescare e sta tornando.");
                continue;
            }

            bear.getPathfinder().moveTo(owner.getLocation(), 1.0);
            if (bear.getWorld().equals(owner.getWorld())
                    && bear.getLocation().distanceSquared(owner.getLocation()) <= returnDistance * returnDistance) {
                deliverLoot(owner, expedition.loot());
                cooldownUntil.put(bear.getUniqueId(), now + cooldownMillis);
                activeExpeditions.remove(expedition.bearId());
                bear.getPathfinder().stopPathfinding();
                owner.sendActionBar(ChatColor.GREEN + "L'orso è tornato con tre ritrovamenti.");
                bear.getWorld().playSound(owner.getLocation(), Sound.ENTITY_ITEM_PICKUP, SoundCategory.NEUTRAL, 0.8f, 1.0f);
            }
        }
    }

    private List<ItemStack> collectFishingLoot(Location water, PolarBear bear) {
        boolean openWater = isOpenWater(water.getBlock());
        List<ItemStack> loot = new ArrayList<>();
        for (int roll = 0; roll < 3; roll++) {
            String tableName = chooseFishingTable(openWater);
            LootTable table = Bukkit.getLootTable(NamespacedKey.minecraft(FISHING_TABLE_PREFIX + tableName));
            if (table == null) {
                plugin.getLogger().warning("Missing vanilla fishing loot table: " + tableName);
                continue;
            }

            LootContext context = new LootContext.Builder(water)
                    .lootedEntity(bear)
                    .luck(0.0f)
                    .build();
            Collection<ItemStack> result = table.populateLoot(new Random(), context);
            for (ItemStack item : result) {
                if (item != null && !item.getType().isAir() && item.getAmount() > 0) {
                    loot.add(item.clone());
                }
            }
        }
        return loot;
    }

    private String chooseFishingTable(boolean openWater) {
        if (openWater) {
            int roll = ThreadLocalRandom.current().nextInt(100);
            if (roll < 85) {
                return "fish";
            }
            if (roll < 95) {
                return "junk";
            }
            return "treasure";
        }
        return ThreadLocalRandom.current().nextInt(95) < 85 ? "fish" : "junk";
    }

    private void deliverLoot(Player owner, List<ItemStack> loot) {
        Location dropLocation = owner.getLocation().clone().add(0.0, 0.35, 0.0);
        for (int index = 0; index < loot.size(); index++) {
            double angle = (Math.PI * 2.0 * index) / Math.max(1, loot.size());
            Location location = dropLocation.clone().add(Math.cos(angle) * 0.55, 0.0, Math.sin(angle) * 0.55);
            owner.getWorld().dropItemNaturally(location, loot.get(index));
        }
    }

    private Location findWaterTarget(Location origin) {
        Location best = null;
        double bestDistance = Double.MAX_VALUE;
        for (int x = -waterRadius; x <= waterRadius; x++) {
            for (int z = -waterRadius; z <= waterRadius; z++) {
                for (int y = -6; y <= 6; y++) {
                    Block block = origin.getWorld().getBlockAt(
                            origin.getBlockX() + x,
                            origin.getBlockY() + y,
                            origin.getBlockZ() + z
                    );
                    if (block.getType() != Material.WATER || !isWaterSource(block)) {
                        continue;
                    }
                    Location candidate = block.getLocation().add(0.5, 0.0, 0.5);
                    double distance = candidate.distanceSquared(origin);
                    if (distance < bestDistance) {
                        best = candidate;
                        bestDistance = distance;
                    }
                }
            }
        }
        return best;
    }

    private boolean isOpenWater(Block surface) {
        int y = surface.getY();
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                for (int offsetY = -2; offsetY <= 2; offsetY++) {
                    Block block = surface.getWorld().getBlockAt(surface.getX() + x, y + offsetY, surface.getZ() + z);
                    if (offsetY >= 1) {
                        if (!block.getType().isAir() && block.getType() != Material.LILY_PAD) {
                            return false;
                        }
                    } else if (block.getType() != Material.WATER || !isWaterSource(block)) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    private boolean isWaterSource(Block block) {
        return !(block.getBlockData() instanceof Levelled levelled) || levelled.getLevel() == 0;
    }

    private PolarBear findBear(UUID uuid) {
        for (org.bukkit.World world : Bukkit.getWorlds()) {
            Entity entity = world.getEntity(uuid);
            if (entity instanceof PolarBear bear) {
                return bear;
            }
        }
        return null;
    }

    private boolean isTamed(PolarBear bear) {
        return bear.getPersistentDataContainer().has(tamedKey, PersistentDataType.BYTE);
    }

    private boolean isOwner(PolarBear bear, Player player) {
        String owner = bear.getPersistentDataContainer().get(ownerKey, PersistentDataType.STRING);
        return owner != null && owner.equals(player.getUniqueId().toString());
    }

    private void consumeOne(Player player, ItemStack item) {
        if (player.getGameMode() != org.bukkit.GameMode.CREATIVE) {
            item.setAmount(item.getAmount() - 1);
        }
    }

    private record Expedition(
            UUID bearId,
            UUID ownerId,
            Location waterTarget,
            long fishingEndsAt,
            List<ItemStack> loot,
            boolean returning
    ) {
        private Expedition(UUID bearId, UUID ownerId, Location waterTarget, long fishingEndsAt, List<ItemStack> loot) {
            this(bearId, ownerId, waterTarget, fishingEndsAt, loot, false);
        }

        private Expedition withFishingEndsAt(long end, List<ItemStack> loot) {
            return new Expedition(bearId, ownerId, waterTarget, end, loot, false);
        }

        private Expedition asReturning() {
            return new Expedition(bearId, ownerId, waterTarget, fishingEndsAt, loot, true);
        }
    }
}
