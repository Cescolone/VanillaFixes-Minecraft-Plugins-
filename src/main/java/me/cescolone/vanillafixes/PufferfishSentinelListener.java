package me.cescolone.vanillafixes;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Monster;
import org.bukkit.entity.Player;
import org.bukkit.entity.PufferFish;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class PufferfishSentinelListener implements Listener {

    private final VanillaFixesPlugin plugin;
    private final NamespacedKey sentinelKey;
    private final Map<UUID, Long> nextAlarmAt = new HashMap<>();

    private BukkitTask scanTask;
    private boolean enabled;
    private double activationRadiusSquared;
    private double alarmRadiusSquared;
    private long scanPeriodTicks;
    private long cooldownMillis;
    private boolean detectPlayers;
    private boolean detectHostileMobs;
    private boolean requireWater;

    public PufferfishSentinelListener(VanillaFixesPlugin plugin) {
        this.plugin = plugin;
        this.sentinelKey = new NamespacedKey(plugin, "pufferfish_sentinel");
        reload();
    }

    public void reload() {
        if (scanTask != null) {
            scanTask.cancel();
            scanTask = null;
        }
        nextAlarmAt.clear();

        ConfigurationSection section = plugin.getConfig().getConfigurationSection("pufferfish-sentinels");
        if (section == null) {
            enabled = false;
            plugin.getLogger().warning("Missing 'pufferfish-sentinels' section in config.yml.");
            return;
        }

        enabled = section.getBoolean("enabled", true);
        activationRadiusSquared = squareAtLeastOne(section.getDouble("activation-radius", 8.0));
        alarmRadiusSquared = squareAtLeastOne(section.getDouble("alarm-radius", 16.0));
        scanPeriodTicks = Math.max(1L, section.getLong("scan-period-ticks", 10L));
        cooldownMillis = Math.max(0L, section.getLong("cooldown-ticks", 100L) * 50L);
        detectPlayers = section.getBoolean("detect-players", true);
        detectHostileMobs = section.getBoolean("detect-hostile-mobs", true);
        requireWater = section.getBoolean("require-water", true);

        if (enabled) {
            scanTask = Bukkit.getScheduler().runTaskTimer(
                    plugin,
                    this::scanSentinels,
                    scanPeriodTicks,
                    scanPeriodTicks
            );
        }
    }

    public void shutdown() {
        if (scanTask != null) {
            scanTask.cancel();
            scanTask = null;
        }
        nextAlarmAt.clear();
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPufferfishInteract(PlayerInteractEntityEvent event) {
        if (!enabled
                || event.getHand() != EquipmentSlot.HAND
                || !(event.getRightClicked() instanceof PufferFish pufferfish)
                || event.getPlayer().getInventory().getItemInMainHand().getType() != Material.AIR) {
            return;
        }

        event.setCancelled(true);
        PersistentDataContainer data = pufferfish.getPersistentDataContainer();
        if (isSentinel(pufferfish)) {
            data.remove(sentinelKey);
            event.getPlayer().sendMessage(ChatColor.YELLOW + "Pufferfish sentinella disattivata.");
        } else {
            data.set(sentinelKey, PersistentDataType.BYTE, (byte) 1);
            event.getPlayer().sendMessage(ChatColor.GREEN + "Pufferfish sentinella attivata.");
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPufferfishDeath(EntityDeathEvent event) {
        if (event.getEntity() instanceof PufferFish pufferfish) {
            nextAlarmAt.remove(pufferfish.getUniqueId());
        }
    }

    private void scanSentinels() {
        if (!enabled) {
            return;
        }

        long now = System.currentTimeMillis();
        for (World world : Bukkit.getWorlds()) {
            for (PufferFish pufferfish : world.getEntitiesByClass(PufferFish.class)) {
                if (!isSentinel(pufferfish)
                        || pufferfish.isDead()
                        || (requireWater && !isInWater(pufferfish))) {
                    continue;
                }

                long next = nextAlarmAt.getOrDefault(pufferfish.getUniqueId(), 0L);
                if (now < next) {
                    continue;
                }

                Entity threat = findThreat(pufferfish);
                if (threat != null) {
                    triggerAlarm(pufferfish, threat, now);
                }
            }
        }
    }

    private Entity findThreat(PufferFish pufferfish) {
        double radius = Math.sqrt(activationRadiusSquared);
        for (Entity entity : pufferfish.getNearbyEntities(radius, radius, radius)) {
            if (entity.isDead()
                    || entity.equals(pufferfish)
                    || pufferfish.getLocation().distanceSquared(entity.getLocation()) > activationRadiusSquared) {
                continue;
            }

            if (detectPlayers
                    && entity instanceof Player player
                    && !player.isDead()
                    && player.getGameMode() != org.bukkit.GameMode.SPECTATOR) {
                return player;
            }

            if (detectHostileMobs && entity instanceof Monster monster && !monster.isDead()) {
                return monster;
            }
        }

        return null;
    }

    private void triggerAlarm(PufferFish pufferfish, Entity threat, long now) {
        nextAlarmAt.put(pufferfish.getUniqueId(), now + cooldownMillis);
        pufferfish.setPuffState(2);

        World world = pufferfish.getWorld();
        var location = pufferfish.getLocation().clone().add(0.0, 0.5, 0.0);
        world.spawnParticle(Particle.NOTE, location, 8, 0.35, 0.25, 0.35, 1.0);
        world.playSound(location, Sound.BLOCK_NOTE_BLOCK_BELL, SoundCategory.BLOCKS, 1.2f, 1.0f);

        for (Player player : world.getPlayers()) {
            if (!player.isDead()
                    && player.getLocation().distanceSquared(pufferfish.getLocation()) <= alarmRadiusSquared) {
                player.sendMessage(ChatColor.GOLD + "Pufferfish sentinella: minaccia rilevata.");
            }
        }

        plugin.getLogger().fine(
                "Pufferfish sentinel " + pufferfish.getUniqueId()
                        + " detected " + threat.getType()
        );
    }

    private boolean isSentinel(PufferFish pufferfish) {
        return pufferfish.getPersistentDataContainer().has(sentinelKey, PersistentDataType.BYTE);
    }

    private boolean isInWater(PufferFish pufferfish) {
        Material blockType = pufferfish.getLocation().getBlock().getType();
        return blockType == Material.WATER || blockType == Material.BUBBLE_COLUMN;
    }

    private double squareAtLeastOne(double value) {
        double radius = Math.max(1.0, value);
        return radius * radius;
    }
}
