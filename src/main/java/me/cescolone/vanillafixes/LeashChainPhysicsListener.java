package me.cescolone.vanillafixes;

import io.papermc.paper.entity.Leashable;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class LeashChainPhysicsListener implements Listener {

    private final JavaPlugin plugin;
    private BukkitTask physicsTask;
    private boolean enabled;
    private double desiredDistance;
    private double pullStrength;
    private double maxPullSpeed;
    private long tickPeriod;

    public LeashChainPhysicsListener(JavaPlugin plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        stopPhysicsTask();

        enabled = plugin.getConfig().getBoolean(
                "leash-chain-physics.enabled",
                true
        );
        desiredDistance = Math.max(
                0.75,
                plugin.getConfig().getDouble(
                        "leash-chain-physics.desired-distance",
                        2.5
                )
        );
        pullStrength = Math.max(
                0.01,
                plugin.getConfig().getDouble(
                        "leash-chain-physics.pull-strength",
                        0.08
                )
        );
        maxPullSpeed = Math.max(
                0.1,
                plugin.getConfig().getDouble(
                        "leash-chain-physics.max-pull-speed",
                        0.75
                )
        );
        tickPeriod = Math.max(
                1L,
                plugin.getConfig().getLong(
                        "leash-chain-physics.tick-period",
                        1L
                )
        );

        if (enabled) {
            physicsTask = Bukkit.getScheduler().runTaskTimer(
                    plugin,
                    this::applyChainPhysics,
                    tickPeriod,
                    tickPeriod
            );
        }
    }

    public void shutdown() {
        stopPhysicsTask();
    }

    private void applyChainPhysics() {
        if (!enabled) {
            return;
        }

        Map<UUID, HolderGroup> groups = collectLeashGroups();
        for (HolderGroup group : groups.values()) {
            group.targets().sort(
                    Comparator.comparingDouble(target ->
                            target.entity().getLocation()
                                    .distanceSquared(group.holder().getLocation())
                    )
            );

            Entity anchor = group.holder();
            for (LeashedEntity target : group.targets()) {
                applyPull(target.entity(), anchor);
                anchor = target.entity();
            }
        }
    }

    private Map<UUID, HolderGroup> collectLeashGroups() {
        Map<UUID, HolderGroup> groups = new HashMap<>();

        for (World world : Bukkit.getWorlds()) {
            for (Entity entity : world.getEntities()) {
                if (!(entity instanceof Leashable leashable)
                        || !leashable.isLeashed()) {
                    continue;
                }

                Entity holder;
                try {
                    holder = leashable.getLeashHolder();
                } catch (IllegalStateException ignored) {
                    continue;
                }

                if (holder == null
                        || !holder.isValid()
                        || holder.getWorld() != entity.getWorld()) {
                    continue;
                }

                groups.computeIfAbsent(
                        holder.getUniqueId(),
                        ignored -> new HolderGroup(holder, new ArrayList<>())
                ).targets().add(new LeashedEntity(entity));
            }
        }

        return groups;
    }

    private void applyPull(Entity follower, Entity anchor) {
        if (!follower.isValid()
                || !anchor.isValid()
                || follower.getWorld() != anchor.getWorld()) {
            return;
        }

        Vector delta = anchor.getLocation().toVector()
                .subtract(follower.getLocation().toVector());
        double distance = delta.length();
        if (distance <= desiredDistance) {
            return;
        }

        Vector pull = delta.normalize().multiply(
                Math.min(
                        maxPullSpeed,
                        (distance - desiredDistance) * pullStrength
                )
        );
        Vector nextVelocity = follower.getVelocity().clone()
                .multiply(0.85)
                .add(anchor.getVelocity().clone().multiply(0.35))
                .add(pull);

        if (nextVelocity.length() > maxPullSpeed) {
            nextVelocity.normalize().multiply(maxPullSpeed);
        }
        follower.setVelocity(nextVelocity);
    }

    private void stopPhysicsTask() {
        if (physicsTask != null) {
            physicsTask.cancel();
            physicsTask = null;
        }
    }

    private record HolderGroup(Entity holder, List<LeashedEntity> targets) {
    }

    private record LeashedEntity(Entity entity) {
    }
}
