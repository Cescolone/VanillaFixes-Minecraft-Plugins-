package me.cescolone.vanillafixes;

import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Biome;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Creates a subtle server-side aurora with vanilla particles in cold biomes.
 * No resource pack, HUD message or custom model is required.
 */
public final class AuroraListener {

    private final VanillaFixesPlugin plugin;
    private final Set<Biome> coldBiomes = new HashSet<>();
    private final List<Color> colors = new ArrayList<>();
    private final Map<java.util.UUID, Long> exposureTicks = new HashMap<>();
    private final Map<java.util.UUID, Long> healedAtExposure = new HashMap<>();
    private final Set<java.util.UUID> luckRolled = new HashSet<>();
    private BukkitTask task;

    private boolean enabled;
    private long scanPeriodTicks;
    private long durationTicks;
    private double startChancePerScan;
    private int bandCount;
    private int particlesPerBand;
    private double skyHeight;
    private double horizontalRadius;
    private double verticalWave;
    private boolean blessingEnabled;
    private boolean blessingNightVision;
    private long blessingSpeedAfterTicks;
    private long blessingSpeedDurationTicks;
    private long blessingHealPeriodTicks;
    private double blessingHealAmount;
    private long blessingLuckAfterTicks;
    private long blessingLuckDurationTicks;
    private double blessingLuckChance;
    private long activeUntil;

    public AuroraListener(VanillaFixesPlugin plugin) {
        this.plugin = plugin;
    }

    public void reload() {
        shutdown();
        coldBiomes.clear();
        colors.clear();

        ConfigurationSection section = plugin.getConfig().getConfigurationSection("cold-biome-aurora");
        if (section == null) {
            enabled = false;
            plugin.getLogger().warning("Missing 'cold-biome-aurora' section in config.yml.");
            return;
        }

        enabled = section.getBoolean("enabled", true);
        scanPeriodTicks = Math.max(20L, section.getLong("scan-period-ticks", 100L));
        durationTicks = Math.max(200L, section.getLong("duration-ticks", 2400L));
        startChancePerScan = Math.max(0.0, Math.min(1.0, section.getDouble("start-chance-per-scan", 0.002)));
        bandCount = Math.max(1, Math.min(6, section.getInt("band-count", 3)));
        particlesPerBand = Math.max(8, Math.min(80, section.getInt("particles-per-band", 32)));
        skyHeight = Math.max(8.0, Math.min(40.0, section.getDouble("sky-height", 22.0)));
        horizontalRadius = Math.max(8.0, Math.min(48.0, section.getDouble("horizontal-radius", 28.0)));
        verticalWave = Math.max(1.0, Math.min(10.0, section.getDouble("vertical-wave", 4.0)));

        ConfigurationSection blessing = section.getConfigurationSection("aurora-blessing");
        blessingEnabled = blessing == null || blessing.getBoolean("enabled", true);
        blessingNightVision = blessing == null || blessing.getBoolean("night-vision", true);
        blessingSpeedAfterTicks = Math.max(0L, blessing == null
                ? 300L : blessing.getLong("speed-after-ticks", 300L));
        blessingSpeedDurationTicks = Math.max(20L, blessing == null
                ? 140L : blessing.getLong("speed-duration-ticks", 140L));
        blessingHealPeriodTicks = Math.max(20L, blessing == null
                ? 200L : blessing.getLong("heal-period-ticks", 200L));
        blessingHealAmount = Math.max(0.0, Math.min(2.0, blessing == null
                ? 1.0 : blessing.getDouble("heal-amount", 1.0)));
        blessingLuckAfterTicks = Math.max(0L, blessing == null
                ? 600L : blessing.getLong("luck-after-ticks", 600L));
        blessingLuckDurationTicks = Math.max(20L, blessing == null
                ? 200L : blessing.getLong("luck-duration-ticks", 200L));
        blessingLuckChance = Math.max(0.0, Math.min(1.0, blessing == null
                ? 0.15 : blessing.getDouble("luck-chance", 0.15)));

        loadBiomes(section.getStringList("biomes"));
        loadColors(section.getStringList("colors"));
        if (coldBiomes.isEmpty()) {
            coldBiomes.add(Biome.SNOWY_PLAINS);
            coldBiomes.add(Biome.ICE_SPIKES);
            coldBiomes.add(Biome.SNOWY_TAIGA);
            coldBiomes.add(Biome.GROVE);
            coldBiomes.add(Biome.SNOWY_SLOPES);
            coldBiomes.add(Biome.FROZEN_PEAKS);
            coldBiomes.add(Biome.JAGGED_PEAKS);
        }
        if (colors.isEmpty()) {
            colors.add(Color.fromRGB(55, 255, 170));
            colors.add(Color.fromRGB(55, 175, 255));
            colors.add(Color.fromRGB(175, 90, 255));
        }

        if (enabled) {
            task = Bukkit.getScheduler().runTaskTimer(
                    plugin,
                    this::tick,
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
        activeUntil = 0L;
        exposureTicks.clear();
        healedAtExposure.clear();
        luckRolled.clear();
    }

    private void tick() {
        long time = Bukkit.getWorlds().stream()
                .filter(world -> world.getEnvironment() == World.Environment.NORMAL)
                .mapToLong(World::getFullTime)
                .findFirst()
                .orElse(0L);
        boolean night = isNight(time);

        List<Player> eligible = new ArrayList<>();
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (isEligible(player, night)) {
                eligible.add(player);
            }
        }

        if (eligible.isEmpty()) {
            return;
        }

        if (activeUntil < System.currentTimeMillis() && ThreadLocalRandom.current().nextDouble() < startChancePerScan) {
            activeUntil = System.currentTimeMillis() + (durationTicks * 50L);
        }
        if (activeUntil < System.currentTimeMillis()) {
            exposureTicks.clear();
            healedAtExposure.clear();
            luckRolled.clear();
            return;
        }

        double phase = (System.currentTimeMillis() % 30_000L) / 30_000.0 * Math.PI * 2.0;
        for (Player player : eligible) {
            applyAuroraBlessing(player);
            spawnAurora(player, phase);
        }
    }

    private void spawnAurora(Player player, double phase) {
        Location origin = player.getLocation();
        for (int band = 0; band < bandCount; band++) {
            Color color = colors.get(band % colors.size());
            Particle.DustOptions dust = new Particle.DustOptions(color, 1.15f);
            double bandPhase = phase + band * 1.7;
            for (int index = 0; index < particlesPerBand; index++) {
                double progress = (index / (double) particlesPerBand) * 2.0 - 1.0;
                double x = progress * horizontalRadius;
                double z = Math.sin(progress * Math.PI * 2.0 + bandPhase) * 8.0;
                double y = origin.getY() + skyHeight + Math.sin(progress * Math.PI * 3.0 + bandPhase) * verticalWave + band * 1.5;
                Location particleLocation = origin.clone().add(x, y - origin.getY(), z);
                player.getWorld().spawnParticle(Particle.DUST, particleLocation, 1, 0.12, 0.12, 0.12, 0.0, dust);
                if (index % 5 == 0) {
                    player.getWorld().spawnParticle(Particle.END_ROD, particleLocation, 1, 0.08, 0.08, 0.08, 0.0);
                }
            }
        }

        if (ThreadLocalRandom.current().nextInt(12) == 0) {
            player.getWorld().playSound(player.getLocation(), Sound.BLOCK_AMETHYST_BLOCK_CHIME, 0.18f, 0.65f);
        }
    }

    private boolean isEligible(Player player, boolean night) {
        return night
                && player.getWorld().getEnvironment() == World.Environment.NORMAL
                && coldBiomes.contains(player.getLocation().getBlock().getBiome())
                && player.getWorld().getHighestBlockYAt(player.getLocation()) <= player.getLocation().getBlockY();
    }

    private void applyAuroraBlessing(Player player) {
        if (!blessingEnabled) {
            return;
        }

        java.util.UUID playerId = player.getUniqueId();
        long exposure = exposureTicks.merge(playerId, scanPeriodTicks, Long::sum);

        if (blessingNightVision) {
            refreshPotion(player, PotionEffectType.NIGHT_VISION, 0, 140L);
        }

        if (exposure >= blessingHealPeriodTicks && blessingHealAmount > 0.0) {
            long healCycle = exposure / blessingHealPeriodTicks;
            long lastCycle = healedAtExposure.getOrDefault(playerId, 0L);
            if (healCycle > lastCycle && player.getHealth() < player.getMaxHealth()) {
                player.setHealth(Math.min(player.getMaxHealth(), player.getHealth() + blessingHealAmount));
                healedAtExposure.put(playerId, healCycle);
            }
        }

        if (exposure >= blessingSpeedAfterTicks) {
            refreshPotion(player, PotionEffectType.SPEED, 0, blessingSpeedDurationTicks);
        }

        if (exposure >= blessingLuckAfterTicks && luckRolled.add(playerId)
                && ThreadLocalRandom.current().nextDouble() < blessingLuckChance) {
            refreshPotion(player, PotionEffectType.LUCK, 0, blessingLuckDurationTicks);
        }
    }

    private void refreshPotion(Player player, PotionEffectType type, int amplifier, long durationTicks) {
        PotionEffect current = player.getPotionEffect(type);
        if (current != null && (current.getAmplifier() > amplifier || current.getDuration() > durationTicks / 2)) {
            return;
        }
        player.addPotionEffect(new PotionEffect(
                type,
                (int) Math.min(Integer.MAX_VALUE, durationTicks),
                amplifier,
                true,
                false,
                false
        ), false);
    }

    private boolean isNight(long time) {
        long dayTime = Math.floorMod(time, 24_000L);
        return dayTime >= 13_000L && dayTime <= 23_000L;
    }

    private void loadBiomes(List<String> configured) {
        for (String value : configured) {
            try {
                coldBiomes.add(Biome.valueOf(value.toUpperCase()));
            } catch (IllegalArgumentException ignored) {
                plugin.getLogger().warning("Unknown aurora biome: " + value);
            }
        }
    }

    private void loadColors(List<String> configured) {
        for (String value : configured) {
            String[] parts = value.split(",");
            if (parts.length != 3) {
                continue;
            }
            try {
                colors.add(Color.fromRGB(
                        clamp(Integer.parseInt(parts[0].trim())),
                        clamp(Integer.parseInt(parts[1].trim())),
                        clamp(Integer.parseInt(parts[2].trim()))
                ));
            } catch (NumberFormatException ignored) {
                plugin.getLogger().warning("Invalid aurora color: " + value);
            }
        }
    }

    private int clamp(int value) {
        return Math.max(0, Math.min(255, value));
    }
}
