package me.cescolone.vanillafixes;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.type.Campfire;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;

import java.util.List;

public final class ElytraThermalsListener implements Listener {

    private final VanillaFixesPlugin plugin;
    private BukkitTask task;
    private boolean enabled;
    private int scanPeriodTicks;
    private int particlePeriodTicks;
    private int soundPeriodTicks;
    private int searchBelow;
    private double maxUpwardSpeed;
    private double campfireRadius;
    private double campfireStrength;
    private double soulCampfireRadius;
    private double soulCampfireStrength;
    private double lavaRadius;
    private double lavaStrength;
    private double magmaRadius;
    private double magmaStrength;
    private double maxSearchRadius;
    private long tickCounter;

    public ElytraThermalsListener(VanillaFixesPlugin plugin) {
        this.plugin = plugin;
    }

    public void reload() {
        shutdown();

        ConfigurationSection section = plugin.getConfig().getConfigurationSection("elytra-thermals");
        if (section == null) {
            enabled = false;
            plugin.getLogger().warning("Missing 'elytra-thermals' section in config.yml.");
            return;
        }

        enabled = section.getBoolean("enabled", true);
        scanPeriodTicks = Math.max(1, section.getInt("scan-period-ticks", 2));
        particlePeriodTicks = Math.max(1, section.getInt("particle-period-ticks", 10));
        soundPeriodTicks = Math.max(1, section.getInt("sound-period-ticks", 40));
        searchBelow = Math.max(1, section.getInt("search-below-blocks", 8));
        maxUpwardSpeed = clamp(section.getDouble("max-upward-speed", 0.65), 0.05, 1.5);

        campfireRadius = positive(section.getDouble("campfire-radius", 4.0));
        campfireStrength = positive(section.getDouble("campfire-strength", 0.035));
        soulCampfireRadius = positive(section.getDouble("soul-campfire-radius", 4.5));
        soulCampfireStrength = positive(section.getDouble("soul-campfire-strength", 0.045));
        lavaRadius = positive(section.getDouble("lava-radius", 5.0));
        lavaStrength = positive(section.getDouble("lava-strength", 0.055));
        magmaRadius = positive(section.getDouble("magma-radius", 3.5));
        magmaStrength = positive(section.getDouble("magma-strength", 0.025));
        maxSearchRadius = Math.max(
                Math.max(campfireRadius, soulCampfireRadius),
                Math.max(lavaRadius, magmaRadius)
        );
        tickCounter = 0L;

        if (enabled) {
            task = plugin.getServer().getScheduler().runTaskTimer(
                    plugin,
                    this::tickThermals,
                    scanPeriodTicks,
                    scanPeriodTicks
            );
        }
    }

    public void shutdown() {
        if (task != null) {
            task.cancel();
            task = null;
        }
    }

    private void tickThermals() {
        tickCounter += scanPeriodTicks;

        for (Player player : Bukkit.getOnlinePlayers()) {
            if (!player.isGliding() || player.isDead()) {
                continue;
            }

            ThermalSource source = findSource(player);
            if (source == null) {
                continue;
            }

            applyLift(player, source);

            if (tickCounter % particlePeriodTicks == 0L) {
                spawnParticles(source, player);
            }
            if (tickCounter % soundPeriodTicks == 0L) {
                player.playSound(
                        player.getLocation(),
                        source.sound(),
                        0.20f,
                        source.soundPitch()
                );
            }
        }
    }

    private ThermalSource findSource(Player player) {
        Location playerLocation = player.getLocation();
        World world = player.getWorld();
        int centerX = playerLocation.getBlockX();
        int centerY = playerLocation.getBlockY();
        int centerZ = playerLocation.getBlockZ();
        int horizontalRange = Math.max(1, (int) Math.ceil(maxSearchRadius));

        ThermalSource nearest = null;
        double nearestDistance = Double.MAX_VALUE;

        for (int x = centerX - horizontalRange; x <= centerX + horizontalRange; x++) {
            for (int z = centerZ - horizontalRange; z <= centerZ + horizontalRange; z++) {
                for (int y = centerY - searchBelow; y <= centerY + 1; y++) {
                    Block block = world.getBlockAt(x, y, z);
                    ThermalSource source = sourceFor(block);
                    if (source == null) {
                        continue;
                    }

                    Location sourceLocation = block.getLocation().add(0.5, 0.8, 0.5);
                    double distance = sourceLocation.distance(playerLocation);
                    if (distance > source.radius() || distance >= nearestDistance) {
                        continue;
                    }

                    if (block.getY() > centerY + 1) {
                        continue;
                    }

                    nearest = new ThermalSource(
                            sourceLocation,
                            source.radius(),
                            source.strength(),
                            source.particle(),
                            source.sound(),
                            source.soundPitch()
                    );
                    nearestDistance = distance;
                }
            }
        }

        return nearest;
    }

    private ThermalSource sourceFor(Block block) {
        Material material = block.getType();

        if (material == Material.CAMPFIRE || material == Material.SOUL_CAMPFIRE) {
            BlockData data = block.getBlockData();
            if (data instanceof Campfire campfire && !campfire.isLit()) {
                return null;
            }

            if (material == Material.SOUL_CAMPFIRE) {
                return new ThermalSource(
                        block.getLocation(),
                        soulCampfireRadius,
                        soulCampfireStrength,
                        Particle.SOUL_FIRE_FLAME,
                        Sound.BLOCK_CAMPFIRE_CRACKLE,
                        0.75f
                );
            }

            return new ThermalSource(
                    block.getLocation(),
                    campfireRadius,
                    campfireStrength,
                    Particle.CAMPFIRE_COSY_SMOKE,
                    Sound.BLOCK_CAMPFIRE_CRACKLE,
                    1.0f
            );
        }

        if (material == Material.LAVA) {
            return new ThermalSource(
                    block.getLocation(),
                    lavaRadius,
                    lavaStrength,
                    Particle.FLAME,
                    Sound.BLOCK_LAVA_AMBIENT,
                    0.85f
            );
        }

        if (material == Material.MAGMA_BLOCK) {
            return new ThermalSource(
                    block.getLocation(),
                    magmaRadius,
                    magmaStrength,
                    Particle.FLAME,
                    Sound.BLOCK_LAVA_AMBIENT,
                    0.65f
            );
        }

        return null;
    }

    private void applyLift(Player player, ThermalSource source) {
        double distance = source.location().distance(player.getLocation());
        double factor = Math.max(0.0, 1.0 - distance / source.radius());
        double lift = source.strength() * (0.35 + factor * 0.65);

        Vector velocity = player.getVelocity();
        double newVerticalSpeed = Math.min(
                maxUpwardSpeed,
                Math.max(velocity.getY(), lift)
        );

        if (newVerticalSpeed <= velocity.getY()) {
            return;
        }

        velocity.setY(newVerticalSpeed);
        player.setVelocity(velocity);
    }

    private void spawnParticles(ThermalSource source, Player player) {
        World world = player.getWorld();
        Location sourceLocation = source.location();

        world.spawnParticle(
                source.particle(),
                sourceLocation,
                4,
                0.25,
                0.35,
                0.25,
                0.02
        );
        player.spawnParticle(
                Particle.CLOUD,
                player.getLocation().add(0.0, -0.55, 0.0),
                2,
                0.18,
                0.08,
                0.18,
                0.01
        );
    }

    private double positive(double value) {
        return Math.max(0.01, value);
    }

    private double clamp(double value, double minimum, double maximum) {
        return Math.max(minimum, Math.min(maximum, value));
    }

    private record ThermalSource(
            Location location,
            double radius,
            double strength,
            Particle particle,
            Sound sound,
            float soundPitch
    ) {
    }
}
