package me.cescolone.vanillafixes;

import io.papermc.paper.entity.Leashable;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPortalEvent;
import org.bukkit.event.player.PlayerPortalEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class PortalConvoyListener implements Listener {

    private final JavaPlugin plugin;
    private final Set<UUID> pendingRoots = new LinkedHashSet<>();
    private boolean enabled;
    private int maxCompanions;

    public PortalConvoyListener(JavaPlugin plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        enabled = plugin.getConfig().getBoolean("portal-convoy.enabled", true);
        maxCompanions = Math.max(
                1,
                plugin.getConfig().getInt("portal-convoy.max-companions", 64)
        );
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerPortal(PlayerPortalEvent event) {
        if (enabled && event.getTo() != null) {
            scheduleConvoy(event.getPlayer());
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onEntityPortal(EntityPortalEvent event) {
        if (enabled && event.getTo() != null) {
            scheduleConvoy(event.getEntity());
        }
    }

    private void scheduleConvoy(Entity trigger) {
        Entity root = findRoot(trigger);
        if (!root.isValid() || !pendingRoots.add(root.getUniqueId())) {
            return;
        }

        World sourceWorld = root.getWorld();
        Location sourceLocation = root.getLocation().clone();
        Map<UUID, Vector> companions = captureCompanions(root);

        if (companions.isEmpty()) {
            pendingRoots.remove(root.getUniqueId());
            return;
        }

        Bukkit.getScheduler().runTaskLater(
                plugin,
                () -> finishConvoy(
                        root.getUniqueId(),
                        sourceWorld,
                        sourceLocation,
                        companions,
                        0
                ),
                1L
        );
    }

    private void finishConvoy(
            UUID rootUuid,
            World sourceWorld,
            Location sourceLocation,
            Map<UUID, Vector> companions,
            int attempt
    ) {
        Entity root = findLoadedEntity(rootUuid);
        if (root == null || !root.isValid()) {
            pendingRoots.remove(rootUuid);
            return;
        }

        boolean rootMoved = root.getWorld() != sourceWorld
                || root.getLocation().distanceSquared(sourceLocation) > 4.0;
        if (!rootMoved) {
            if (attempt < 3) {
                Bukkit.getScheduler().runTaskLater(
                        plugin,
                        () -> finishConvoy(
                                rootUuid,
                                sourceWorld,
                                sourceLocation,
                                companions,
                                attempt + 1
                        ),
                        1L
                );
            } else {
                pendingRoots.remove(rootUuid);
            }
            return;
        }

        Location rootLocation = root.getLocation();
        for (Map.Entry<UUID, Vector> entry : companions.entrySet()) {
            Entity companion = findLoadedEntity(entry.getKey());
            if (companion == null
                    || !companion.isValid()
                    || companion == root
                    || companion.getWorld() == root.getWorld()
                    || companion.getVehicle() != null) {
                continue;
            }

            Location destination = rootLocation.clone().add(entry.getValue());
            companion.teleport(destination);
        }

        pendingRoots.remove(rootUuid);
    }

    private Map<UUID, Vector> captureCompanions(Entity root) {
        Set<UUID> members = new LinkedHashSet<>();
        collectPassengerTree(root, members);

        boolean changed;
        do {
            changed = false;
            for (World world : Bukkit.getWorlds()) {
                for (Entity entity : world.getEntities()) {
                    if (!(entity instanceof Leashable leashable)
                            || !leashable.isLeashed()
                            || members.contains(entity.getUniqueId())) {
                        continue;
                    }

                    Entity holder;
                    try {
                        holder = leashable.getLeashHolder();
                    } catch (IllegalStateException ignored) {
                        continue;
                    }

                    if (holder != null
                            && members.contains(holder.getUniqueId())
                            && members.size() < maxCompanions + 1) {
                        changed |= members.add(entity.getUniqueId());
                    }
                }
            }
        } while (changed && members.size() < maxCompanions + 1);

        Map<UUID, Vector> companions = new HashMap<>();
        Location rootLocation = root.getLocation();
        for (UUID memberUuid : members) {
            if (memberUuid.equals(root.getUniqueId())) {
                continue;
            }

            Entity member = findLoadedEntity(memberUuid);
            if (member != null && member.getWorld() == root.getWorld()) {
                companions.put(
                        memberUuid,
                        member.getLocation().toVector()
                                .subtract(rootLocation.toVector())
                );
            }
        }
        return companions;
    }

    private void collectPassengerTree(Entity entity, Set<UUID> members) {
        if (!members.add(entity.getUniqueId())) {
            return;
        }

        for (Entity passenger : entity.getPassengers()) {
            collectPassengerTree(passenger, members);
        }
    }

    private Entity findRoot(Entity entity) {
        Entity root = entity;
        while (root.getVehicle() != null) {
            root = root.getVehicle();
        }
        return root;
    }

    private Entity findLoadedEntity(UUID uuid) {
        for (World world : Bukkit.getWorlds()) {
            for (Entity entity : world.getEntities()) {
                if (entity.getUniqueId().equals(uuid)) {
                    return entity;
                }
            }
        }
        return null;
    }
}
