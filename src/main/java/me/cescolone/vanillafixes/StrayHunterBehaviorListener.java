package me.cescolone.vanillafixes;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Stray;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityTargetLivingEntityEvent;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashSet;
import java.util.Set;

public final class StrayHunterBehaviorListener implements Listener {

    private final VanillaFixesPlugin plugin;
    private final NamespacedKey originalSpeedKey;
    private final Set<String> coldBiomes = new HashSet<>();
    private BukkitTask task;

    private boolean enabled;
    private double packRadius;
    private double targetRadius;
    private double coldSpeedMultiplier;
    private long scanPeriodTicks;
    private boolean requireColdGround;

    public StrayHunterBehaviorListener(VanillaFixesPlugin plugin) {
        this.plugin = plugin;
        this.originalSpeedKey = new NamespacedKey(plugin, "stray_original_speed");
    }

    public void reload() {
        restoreAllEnhancedStrays();
        shutdown();

        ConfigurationSection section = plugin.getConfig().getConfigurationSection("stray-hunter");
        if (section == null) {
            enabled = false;
            plugin.getLogger().warning("Missing 'stray-hunter' section in config.yml.");
            return;
        }

        enabled = section.getBoolean("enabled", true);
        packRadius = Math.max(4.0, section.getDouble("pack-radius", 16.0));
        targetRadius = Math.max(packRadius, section.getDouble("target-radius", 32.0));
        coldSpeedMultiplier = Math.max(1.0, section.getDouble("cold-speed-multiplier", 1.15));
        scanPeriodTicks = Math.max(1L, section.getLong("scan-period-ticks", 20L));
        requireColdGround = section.getBoolean("require-cold-ground", false);

        coldBiomes.clear();
        for (String biome : section.getStringList("cold-biomes")) {
            if (biome != null && !biome.isBlank()) {
                coldBiomes.add(biome.toLowerCase());
            }
        }
        if (coldBiomes.isEmpty()) {
            coldBiomes.add("snowy_plains");
            coldBiomes.add("snowy_taiga");
            coldBiomes.add("snowy_beach");
            coldBiomes.add("ice_spikes");
            coldBiomes.add("frozen_ocean");
            coldBiomes.add("deep_frozen_ocean");
            coldBiomes.add("frozen_river");
            coldBiomes.add("grove");
            coldBiomes.add("snowy_slopes");
            coldBiomes.add("jagged_peaks");
            coldBiomes.add("frozen_peaks");
        }

        if (enabled) {
            task = Bukkit.getScheduler().runTaskTimer(plugin, this::scanStrays, scanPeriodTicks, scanPeriodTicks);
        }
    }

    public void shutdown() {
        if (task != null) {
            task.cancel();
            task = null;
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onStrayTarget(EntityTargetLivingEntityEvent event) {
        if (!enabled
                || !(event.getEntity() instanceof Stray stray)
                || !(event.getTarget() instanceof LivingEntity target)
                || !isColdHuntingArea(stray.getLocation())) {
            return;
        }

        shareTarget(stray, target);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onStrayDamaged(EntityDamageByEntityEvent event) {
        if (!enabled
                || !(event.getEntity() instanceof Stray stray)
                || !(event.getDamager() instanceof LivingEntity attacker)
                || !isColdHuntingArea(stray.getLocation())) {
            return;
        }

        shareTarget(stray, attacker);
    }

    private void scanStrays() {
        if (!enabled) {
            return;
        }

        for (World world : Bukkit.getWorlds()) {
            for (Stray stray : world.getEntitiesByClass(Stray.class)) {
                if (stray.isDead()) {
                    continue;
                }

                if (!isColdHuntingArea(stray.getLocation())) {
                    restoreSpeed(stray);
                    continue;
                }

                applyColdSpeed(stray);
                if (stray.getTarget() == null) {
                    Player target = nearestPlayer(stray);
                    if (target != null) {
                        stray.setTarget(target);
                        shareTarget(stray, target);
                    }
                } else {
                    shareTarget(stray, stray.getTarget());
                }
            }
        }
    }

    private void shareTarget(Stray source, LivingEntity target) {
        for (Entity entity : source.getNearbyEntities(packRadius, packRadius, packRadius)) {
            if (!(entity instanceof Stray packMember)
                    || packMember.equals(source)
                    || packMember.isDead()
                    || !isColdHuntingArea(packMember.getLocation())) {
                continue;
            }

            packMember.setTarget(target);
        }
    }

    private Player nearestPlayer(Stray stray) {
        Player nearest = null;
        double nearestDistance = Double.MAX_VALUE;
        for (Player player : stray.getWorld().getPlayers()) {
            if (player.isDead() || player.getGameMode() == org.bukkit.GameMode.SPECTATOR) {
                continue;
            }

            double distance = player.getLocation().distanceSquared(stray.getLocation());
            if (distance > targetRadius * targetRadius || distance >= nearestDistance) {
                continue;
            }

            nearest = player;
            nearestDistance = distance;
        }
        return nearest;
    }

    private boolean isColdHuntingArea(Location location) {
        if (location.getWorld() == null || location.getWorld().getBiome(location).getKey() == null) {
            return false;
        }

        String biome = location.getWorld().getBiome(location).getKey().getKey().toLowerCase();
        if (!coldBiomes.contains(biome)) {
            return false;
        }

        return !requireColdGround || isColdGround(location);
    }

    private boolean isColdGround(Location location) {
        Material ground = location.clone().subtract(0.0, 1.0, 0.0).getBlock().getType();
        return ground == Material.SNOW
                || ground == Material.SNOW_BLOCK
                || ground == Material.POWDER_SNOW
                || ground == Material.ICE
                || ground == Material.PACKED_ICE
                || ground == Material.BLUE_ICE;
    }

    private void applyColdSpeed(Stray stray) {
        AttributeInstance speed = stray.getAttribute(Attribute.MOVEMENT_SPEED);
        if (speed == null) {
            return;
        }

        PersistentDataContainer data = stray.getPersistentDataContainer();
        double original = data.getOrDefault(
                originalSpeedKey,
                PersistentDataType.DOUBLE,
                speed.getBaseValue()
        );
        if (!data.has(originalSpeedKey, PersistentDataType.DOUBLE)) {
            data.set(originalSpeedKey, PersistentDataType.DOUBLE, original);
        }

        double enhanced = original * coldSpeedMultiplier;
        if (Math.abs(speed.getBaseValue() - enhanced) > 0.0001) {
            speed.setBaseValue(enhanced);
        }
    }

    private void restoreSpeed(Stray stray) {
        AttributeInstance speed = stray.getAttribute(Attribute.MOVEMENT_SPEED);
        if (speed == null) {
            return;
        }

        PersistentDataContainer data = stray.getPersistentDataContainer();
        Double original = data.get(originalSpeedKey, PersistentDataType.DOUBLE);
        if (original == null) {
            return;
        }

        speed.setBaseValue(original);
        data.remove(originalSpeedKey);
    }

    private void restoreAllEnhancedStrays() {
        for (World world : Bukkit.getWorlds()) {
            for (Stray stray : world.getEntitiesByClass(Stray.class)) {
                restoreSpeed(stray);
            }
        }
    }
}
