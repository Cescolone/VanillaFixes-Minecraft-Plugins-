package me.cescolone.vanillafixes;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mob;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityTargetLivingEntityEvent;
import org.bukkit.event.world.ChunkLoadEvent;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public final class MobNestsTerritoriesListener implements Listener {
    private final VanillaFixesPlugin plugin;
    private final NamespacedKey markerKey;
    private final NamespacedKey memberKey;
    private final Map<UUID, Nest> nests = new HashMap<>();
    private final Set<EntityType> configuredMobTypes = EnumSet.noneOf(EntityType.class);

    private boolean enabled;
    private double naturalNestChance;
    private double territoryRadius;
    private double defendRadius;
    private int reinforcementMinimum;
    private int reinforcementMaximum;
    private int maxMembers;

    public MobNestsTerritoriesListener(VanillaFixesPlugin plugin) {
        this.plugin = plugin;
        markerKey = new NamespacedKey(plugin, "mob_nest_marker");
        memberKey = new NamespacedKey(plugin, "mob_nest_member");
    }

    public void reload() {
        ConfigurationSection section =
                plugin.getConfig().getConfigurationSection("mob-nests-territories");

        enabled = section == null || section.getBoolean("enabled", true);
        naturalNestChance = section == null
                ? 0.02
                : clamp(section.getDouble("natural-nest-chance", 0.02), 0.0, 1.0);
        territoryRadius = section == null
                ? 12.0
                : Math.max(2.0, section.getDouble("territory-radius", 12.0));
        defendRadius = section == null
                ? 16.0
                : Math.max(territoryRadius, section.getDouble("defend-radius", 16.0));
        reinforcementMinimum = section == null
                ? 2
                : Math.max(0, section.getInt("reinforcement-minimum", 2));
        reinforcementMaximum = section == null
                ? 4
                : Math.max(reinforcementMinimum,
                section.getInt("reinforcement-maximum", 4));
        maxMembers = section == null
                ? 8
                : Math.max(1, section.getInt("max-members", 8));

        configuredMobTypes.clear();
        if (section != null) {
            for (String value : section.getStringList("mob-types")) {
                try {
                    EntityType type = EntityType.valueOf(value.trim().toUpperCase());
                    if (type.isAlive() && type.isSpawnable()) {
                        configuredMobTypes.add(type);
                    } else {
                        plugin.getLogger().warning(
                                "Mob Nests type is not a spawnable living entity: " + value
                        );
                    }
                } catch (IllegalArgumentException exception) {
                    plugin.getLogger().warning(
                            "Unknown Mob Nests entity type: " + value
                    );
                }
            }
        }

        if (configuredMobTypes.isEmpty()) {
            configuredMobTypes.add(EntityType.ZOMBIE);
            configuredMobTypes.add(EntityType.SKELETON);
            configuredMobTypes.add(EntityType.SPIDER);
        }

        if (enabled) {
            discoverLoadedMarkers();
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onNaturalMobSpawn(CreatureSpawnEvent event) {
        if (!enabled
                || event.getSpawnReason() != CreatureSpawnEvent.SpawnReason.NATURAL
                || !(event.getEntity() instanceof Mob mob)
                || !configuredMobTypes.contains(mob.getType())) {
            return;
        }

        Nest existing = nearestNest(event.getLocation(), territoryRadius);
        if (existing != null && existing.members.size() < maxMembers) {
            addMember(mob, existing);
            return;
        }

        if (Math.random() > naturalNestChance) {
            return;
        }

        Nest nest = createNest(event.getLocation());
        addMember(mob, nest);

        int reinforcementCount = ThreadLocalRandom.current().nextInt(
                reinforcementMinimum,
                reinforcementMaximum + 1
        );
        for (int index = 0;
             index < reinforcementCount && nest.members.size() < maxMembers;
             index++) {
            Entity reinforcement = spawnReinforcement(event.getLocation(), mob.getType());
            if (reinforcement instanceof Mob reinforcementMob) {
                addMember(reinforcementMob, nest);
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onTerritoryTarget(EntityTargetLivingEntityEvent event) {
        if (!enabled
                || !(event.getEntity() instanceof Mob mob)
                || !(event.getTarget() instanceof LivingEntity target)) {
            return;
        }

        Nest nest = findNest(mob);
        if (nest == null || !inside(nest.center, mob.getLocation(), defendRadius)) {
            return;
        }

        for (Entity entity : mob.getNearbyEntities(defendRadius, defendRadius, defendRadius)) {
            if (!(entity instanceof Mob packMember)
                    || packMember.equals(mob)
                    || !isMemberOf(packMember, nest)
                    || packMember.isDead()) {
                continue;
            }

            packMember.setTarget(target);
        }
    }

    @EventHandler
    public void onChunkLoad(ChunkLoadEvent event) {
        if (!enabled) {
            return;
        }

        for (Entity entity : event.getChunk().getEntities()) {
            if (entity instanceof ArmorStand marker && isMarker(marker)) {
                registerMarker(marker);
            } else if (entity instanceof Mob mob) {
                findNest(mob);
            }
        }
    }

    @EventHandler
    public void onMemberDeath(EntityDeathEvent event) {
        if (!(event.getEntity() instanceof Mob mob)) {
            return;
        }

        String nestId = mob.getPersistentDataContainer()
                .get(memberKey, PersistentDataType.STRING);
        if (nestId == null) {
            return;
        }

        try {
            Nest nest = nests.get(UUID.fromString(nestId));
            if (nest != null) {
                nest.members.remove(mob.getUniqueId());
            }
        } catch (IllegalArgumentException ignored) {
            // Invalid stale data is ignored and will not affect the server.
        }
    }

    private Nest createNest(Location center) {
        ArmorStand marker = center.getWorld().spawn(center, ArmorStand.class);
        marker.setInvisible(true);
        marker.setMarker(true);
        marker.setGravity(false);
        marker.setInvulnerable(true);
        marker.setPersistent(true);
        marker.setCustomNameVisible(false);
        marker.getPersistentDataContainer().set(
                markerKey,
                PersistentDataType.BYTE,
                (byte) 1
        );

        Nest nest = new Nest(marker.getUniqueId(), center.clone());
        nests.put(marker.getUniqueId(), nest);
        return nest;
    }

    private Entity spawnReinforcement(Location center, EntityType type) {
        double angle = ThreadLocalRandom.current().nextDouble(0.0, Math.PI * 2.0);
        double distance = ThreadLocalRandom.current().nextDouble(2.0, territoryRadius);
        Location spawnLocation = center.clone().add(
                Math.cos(angle) * distance,
                0.0,
                Math.sin(angle) * distance
        );
        return center.getWorld().spawnEntity(spawnLocation, type);
    }

    private void addMember(Mob mob, Nest nest) {
        mob.getPersistentDataContainer().set(
                memberKey,
                PersistentDataType.STRING,
                nest.markerId.toString()
        );
        mob.setPersistent(true);
        nest.members.add(mob.getUniqueId());
    }

    private Nest findNest(Mob mob) {
        String nestId = mob.getPersistentDataContainer()
                .get(memberKey, PersistentDataType.STRING);
        if (nestId == null) {
            return null;
        }

        UUID markerId;
        try {
            markerId = UUID.fromString(nestId);
        } catch (IllegalArgumentException exception) {
            return null;
        }

        Nest known = nests.get(markerId);
        if (known != null) {
            known.members.add(mob.getUniqueId());
            return known;
        }

        Entity marker = mob.getWorld().getEntity(markerId);
        if (marker instanceof ArmorStand armorStand && isMarker(armorStand)) {
            Nest discovered = registerMarker(armorStand);
            discovered.members.add(mob.getUniqueId());
            return discovered;
        }

        return null;
    }

    private Nest registerMarker(ArmorStand marker) {
        Nest existing = nests.get(marker.getUniqueId());
        if (existing != null) {
            return existing;
        }

        Nest created = new Nest(marker.getUniqueId(), marker.getLocation().clone());
        nests.put(marker.getUniqueId(), created);
        return created;
    }

    private Nest nearestNest(Location location, double radius) {
        Nest nearest = null;
        double nearestDistance = radius * radius;

        for (Nest nest : nests.values()) {
            if (!nest.center.getWorld().equals(location.getWorld())) {
                continue;
            }

            double distance = nest.center.distanceSquared(location);
            if (distance <= nearestDistance) {
                nearest = nest;
                nearestDistance = distance;
            }
        }

        return nearest;
    }

    private boolean isMemberOf(Mob mob, Nest nest) {
        String nestId = mob.getPersistentDataContainer()
                .get(memberKey, PersistentDataType.STRING);
        return nestId != null && nest.markerId.toString().equals(nestId);
    }

    private boolean isMarker(ArmorStand marker) {
        return marker.getPersistentDataContainer()
                .has(markerKey, PersistentDataType.BYTE);
    }

    private boolean inside(Location center, Location location, double radius) {
        return center.getWorld().equals(location.getWorld())
                && center.distanceSquared(location) <= radius * radius;
    }

    private void discoverLoadedMarkers() {
        nests.clear();
        for (World world : Bukkit.getWorlds()) {
            for (ArmorStand marker : world.getEntitiesByClass(ArmorStand.class)) {
                if (isMarker(marker)) {
                    registerMarker(marker);
                }
            }
        }
    }

    private double clamp(double value, double minimum, double maximum) {
        return Math.max(minimum, Math.min(maximum, value));
    }

    private static final class Nest {
        private final UUID markerId;
        private final Location center;
        private final Set<UUID> members = new HashSet<>();

        private Nest(UUID markerId, Location center) {
            this.markerId = markerId;
            this.center = center;
        }
    }
}
