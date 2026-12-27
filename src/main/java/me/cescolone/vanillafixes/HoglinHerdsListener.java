package me.cescolone.vanillafixes;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Hoglin;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityTargetLivingEntityEvent;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.Bukkit;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

public final class HoglinHerdsListener implements Listener {

    private final VanillaFixesPlugin plugin;
    private final NamespacedKey leaderKey;
    private BukkitTask task;

    private boolean enabled;
    private double herdRadius;
    private double formationDistance;
    private double hazardRadius;
    private double movementSpeed;
    private long scanPeriodTicks;

    public HoglinHerdsListener(VanillaFixesPlugin plugin) {
        this.plugin = plugin;
        this.leaderKey = new NamespacedKey(plugin, "hoglin_herd_leader");
    }

    public void reload() {
        shutdown();

        ConfigurationSection section = plugin.getConfig().getConfigurationSection("hoglin-herds");
        if (section == null) {
            enabled = false;
            plugin.getLogger().warning("Missing 'hoglin-herds' section in config.yml.");
            return;
        }

        enabled = section.getBoolean("enabled", true);
        herdRadius = Math.max(4.0, section.getDouble("herd-radius", 18.0));
        formationDistance = Math.max(2.0, section.getDouble("formation-distance", 6.0));
        hazardRadius = Math.max(2.0, section.getDouble("hazard-radius", 8.0));
        movementSpeed = Math.max(0.05, section.getDouble("movement-speed", 0.24));
        scanPeriodTicks = Math.max(1L, section.getLong("scan-period-ticks", 20L));

        if (enabled) {
            task = Bukkit.getScheduler().runTaskTimer(plugin, this::scanHerds, scanPeriodTicks, scanPeriodTicks);
        }
    }

    public void shutdown() {
        if (task != null) {
            task.cancel();
            task = null;
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onHoglinTarget(EntityTargetLivingEntityEvent event) {
        if (!enabled
                || !(event.getEntity() instanceof Hoglin hoglin)
                || !(event.getTarget() instanceof LivingEntity target)
                || !isCrimsonForest(hoglin.getLocation())) {
            return;
        }

        shareTarget(hoglin, target);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onHoglinDamaged(EntityDamageByEntityEvent event) {
        if (!enabled
                || !(event.getEntity() instanceof Hoglin hoglin)
                || !(event.getDamager() instanceof LivingEntity attacker)
                || !isCrimsonForest(hoglin.getLocation())) {
            return;
        }

        shareTarget(hoglin, attacker);
    }

    private void scanHerds() {
        if (!enabled) {
            return;
        }

        for (World world : Bukkit.getWorlds()) {
            for (Hoglin hoglin : world.getEntitiesByClass(Hoglin.class)) {
                if (hoglin.isDead() || !isCrimsonForest(hoglin.getLocation())) {
                    continue;
                }

                List<Hoglin> herd = findHerd(hoglin);
                Hoglin leader = chooseLeader(herd);
                if (!hoglin.equals(leader)) {
                    continue;
                }

                Location hazard = nearestHazard(herd);
                if (hazard != null) {
                    fleeAsHerd(herd, hazard);
                    continue;
                }

                if (leader.getTarget() != null) {
                    shareTarget(leader, leader.getTarget());
                }

                keepFormation(herd, leader);
            }
        }
    }

    private List<Hoglin> findHerd(Hoglin source) {
        List<Hoglin> herd = new ArrayList<>();
        herd.add(source);
        for (Entity entity : source.getNearbyEntities(herdRadius, herdRadius, herdRadius)) {
            if (entity instanceof Hoglin hoglin
                    && !hoglin.isDead()
                    && isCrimsonForest(hoglin.getLocation())) {
                herd.add(hoglin);
            }
        }
        return herd;
    }

    private Hoglin chooseLeader(List<Hoglin> herd) {
        Hoglin existing = herd.stream()
                .filter(this::isLeader)
                .min(Comparator.comparing(hoglin -> hoglin.getUniqueId().toString()))
                .orElse(null);
        Hoglin leader = existing != null
                ? existing
                : herd.stream()
                .filter(Hoglin::isAdult)
                .min(Comparator.comparing(hoglin -> hoglin.getUniqueId().toString()))
                .orElseGet(() -> herd.stream()
                        .min(Comparator.comparing(hoglin -> hoglin.getUniqueId().toString()))
                        .orElse(null));

        if (leader == null) {
            return null;
        }

        for (Hoglin hoglin : herd) {
            PersistentDataContainer data = hoglin.getPersistentDataContainer();
            if (hoglin.equals(leader)) {
                data.set(leaderKey, PersistentDataType.BYTE, (byte) 1);
            } else {
                data.remove(leaderKey);
            }
        }
        return leader;
    }

    private void shareTarget(Hoglin source, LivingEntity target) {
        for (Entity entity : source.getNearbyEntities(herdRadius, herdRadius, herdRadius)) {
            if (!(entity instanceof Hoglin hoglin)
                    || hoglin.equals(source)
                    || hoglin.isDead()
                    || !isCrimsonForest(hoglin.getLocation())) {
                continue;
            }

            hoglin.setTarget(target);
        }
    }

    private void keepFormation(List<Hoglin> herd, Hoglin leader) {
        for (Hoglin hoglin : herd) {
            if (hoglin.equals(leader) || hoglin.getTarget() != null || hoglin.isInsideVehicle()) {
                continue;
            }

            double distance = hoglin.getLocation().distanceSquared(leader.getLocation());
            if (distance <= formationDistance * formationDistance) {
                continue;
            }

            org.bukkit.util.Vector direction = leader.getLocation().toVector()
                    .subtract(hoglin.getLocation().toVector());
            if (direction.lengthSquared() == 0.0) {
                continue;
            }

            direction.normalize().multiply(movementSpeed);
            hoglin.setVelocity(new org.bukkit.util.Vector(
                    direction.getX(),
                    hoglin.getVelocity().getY(),
                    direction.getZ()
            ));
        }
    }

    private void fleeAsHerd(List<Hoglin> herd, Location hazard) {
        for (Hoglin hoglin : herd) {
            org.bukkit.util.Vector direction = hoglin.getLocation().toVector()
                    .subtract(hazard.toVector());
            if (direction.lengthSquared() == 0.0) {
                continue;
            }

            direction.normalize().multiply(movementSpeed);
            hoglin.setVelocity(new org.bukkit.util.Vector(
                    direction.getX(),
                    hoglin.getVelocity().getY(),
                    direction.getZ()
            ));
            hoglin.setTarget(null);
        }
    }

    private Location nearestHazard(List<Hoglin> herd) {
        Location nearest = null;
        double nearestDistance = Double.MAX_VALUE;
        int radius = (int) Math.ceil(hazardRadius);

        for (Hoglin hoglin : herd) {
            Location origin = hoglin.getLocation();
            for (int x = origin.getBlockX() - radius; x <= origin.getBlockX() + radius; x++) {
                for (int y = origin.getBlockY() - radius; y <= origin.getBlockY() + radius; y++) {
                    for (int z = origin.getBlockZ() - radius; z <= origin.getBlockZ() + radius; z++) {
                        Material material = origin.getWorld().getBlockAt(x, y, z).getType();
                        if (!isHazard(material)) {
                            continue;
                        }

                        Location candidate = new Location(origin.getWorld(), x + 0.5, y + 0.5, z + 0.5);
                        double distance = candidate.distanceSquared(origin);
                        if (distance <= hazardRadius * hazardRadius && distance < nearestDistance) {
                            nearest = candidate;
                            nearestDistance = distance;
                        }
                    }
                }
            }
        }
        return nearest;
    }

    private boolean isHazard(Material material) {
        return material == Material.WARPED_FUNGUS
                || material == Material.NETHER_PORTAL
                || material == Material.RESPAWN_ANCHOR;
    }

    private boolean isCrimsonForest(Location location) {
        if (location.getWorld() == null || location.getWorld().getBiome(location).getKey() == null) {
            return false;
        }
        return "crimson_forest".equalsIgnoreCase(
                location.getWorld().getBiome(location).getKey().getKey()
        );
    }

    private boolean isLeader(Hoglin hoglin) {
        return hoglin.getPersistentDataContainer().has(leaderKey, PersistentDataType.BYTE);
    }
}
