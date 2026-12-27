package me.cescolone.vanillafixes;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.generator.structure.StructureType;
import org.bukkit.util.StructureSearchResult;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Bat;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class BatEcholocationListener {

    private final VanillaFixesPlugin plugin;
    private final Map<UUID, Long> nextSignalAt = new HashMap<>();
    private BukkitTask task;

    private boolean enabled;
    private double activationRadiusSquared;
    private long scanPeriodTicks;
    private long signalCooldownTicks;
    private int structureSearchRadiusChunks;
    private double caveSearchRadiusSquared;
    private boolean detectCaves;
    private boolean detectExits;
    private boolean detectStructures;

    public BatEcholocationListener(VanillaFixesPlugin plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        shutdown();

        ConfigurationSection section = plugin.getConfig().getConfigurationSection("bat-echolocation");
        if (section == null) {
            enabled = false;
            plugin.getLogger().warning("Missing 'bat-echolocation' section in config.yml.");
            return;
        }

        enabled = section.getBoolean("enabled", true);
        double activationRadius = Math.max(4.0, section.getDouble("activation-radius", 24.0));
        activationRadiusSquared = activationRadius * activationRadius;
        scanPeriodTicks = Math.max(1L, section.getLong("scan-period-ticks", 20L));
        signalCooldownTicks = Math.max(scanPeriodTicks, section.getLong("signal-cooldown-ticks", 100L));
        structureSearchRadiusChunks = Math.max(1, section.getInt("structure-search-radius-chunks", 8));
        double caveSearchRadius = Math.max(4.0, section.getDouble("cave-search-radius", 12.0));
        caveSearchRadiusSquared = caveSearchRadius * caveSearchRadius;
        detectCaves = section.getBoolean("detect-caves", true);
        detectExits = section.getBoolean("detect-exits", true);
        detectStructures = section.getBoolean("detect-structures", true);

        if (enabled) {
            task = Bukkit.getScheduler().runTaskTimer(plugin, this::scanBats, scanPeriodTicks, scanPeriodTicks);
        }
    }

    public void shutdown() {
        if (task != null) {
            task.cancel();
            task = null;
        }
        nextSignalAt.clear();
    }

    private void scanBats() {
        if (!enabled) {
            return;
        }

        long now = Bukkit.getCurrentTick();
        for (World world : Bukkit.getWorlds()) {
            for (Bat bat : world.getEntitiesByClass(Bat.class)) {
                if (bat.isDead()
                        || !hasNearbyPlayer(bat)
                        || now < nextSignalAt.getOrDefault(bat.getUniqueId(), 0L)) {
                    continue;
                }

                Signal signal = findNearestSignal(bat);
                if (signal == null) {
                    continue;
                }

                emitSignal(bat, signal);
                nextSignalAt.put(bat.getUniqueId(), now + signalCooldownTicks);
            }
        }
    }

    private boolean hasNearbyPlayer(Bat bat) {
        for (Player player : bat.getWorld().getPlayers()) {
            if (!player.isDead()
                    && player.getGameMode() != org.bukkit.GameMode.SPECTATOR
                    && player.getLocation().distanceSquared(bat.getLocation()) <= activationRadiusSquared) {
                return true;
            }
        }
        return false;
    }

    private Signal findNearestSignal(Bat bat) {
        Signal nearest = null;
        if (detectExits) {
            Location exit = findExit(bat.getLocation());
            if (exit != null) {
                nearest = closer(nearest, new Signal(SignalType.EXIT, exit), bat.getLocation());
            }
        }
        if (detectCaves) {
            Location cave = findCave(bat.getLocation());
            if (cave != null) {
                nearest = closer(nearest, new Signal(SignalType.CAVE, cave), bat.getLocation());
            }
        }
        if (detectStructures) {
            Location structure = findStructure(bat.getLocation());
            if (structure != null) {
                nearest = closer(nearest, new Signal(SignalType.STRUCTURE, structure), bat.getLocation());
            }
        }
        return nearest;
    }

    private Location findExit(Location origin) {
        World world = origin.getWorld();
        if (world == null) {
            return null;
        }

        int x = origin.getBlockX();
        int z = origin.getBlockZ();
        int highest = world.getHighestBlockYAt(x, z);
        if (highest <= origin.getBlockY() + 2) {
            return new Location(world, x + 0.5, highest + 1.0, z + 0.5);
        }
        return null;
    }

    private Location findCave(Location origin) {
        World world = origin.getWorld();
        if (world == null) {
            return null;
        }

        int radius = (int) Math.ceil(Math.sqrt(caveSearchRadiusSquared));
        Location nearest = null;
        double nearestDistance = Double.MAX_VALUE;
        for (int x = origin.getBlockX() - radius; x <= origin.getBlockX() + radius; x++) {
            for (int y = Math.max(world.getMinHeight(), origin.getBlockY() - radius);
                 y <= Math.min(world.getMaxHeight() - 1, origin.getBlockY() + radius); y++) {
                for (int z = origin.getBlockZ() - radius; z <= origin.getBlockZ() + radius; z++) {
                    if (!world.isChunkLoaded(x >> 4, z >> 4)) {
                        continue;
                    }
                    Location candidate = new Location(world, x + 0.5, y + 0.5, z + 0.5);
                    if (candidate.distanceSquared(origin) > caveSearchRadiusSquared
                            || !world.getBlockAt(x, y, z).isEmpty()) {
                        continue;
                    }

                    int openNeighbours = countOpenNeighbours(world, x, y, z);
                    if (openNeighbours < 3) {
                        continue;
                    }

                    double distance = candidate.distanceSquared(origin);
                    if (distance < nearestDistance) {
                        nearestDistance = distance;
                        nearest = candidate;
                    }
                }
            }
        }
        return nearest;
    }

    private int countOpenNeighbours(World world, int x, int y, int z) {
        int open = 0;
        if (world.getBlockAt(x + 1, y, z).isEmpty()) open++;
        if (world.getBlockAt(x - 1, y, z).isEmpty()) open++;
        if (world.getBlockAt(x, y + 1, z).isEmpty()) open++;
        if (world.getBlockAt(x, y - 1, z).isEmpty()) open++;
        if (world.getBlockAt(x, y, z + 1).isEmpty()) open++;
        if (world.getBlockAt(x, y, z - 1).isEmpty()) open++;
        return open;
    }

    private Location findStructure(Location origin) {
        World world = origin.getWorld();
        if (world == null) {
            return null;
        }

        StructureSearchResult mineshaftResult = world.locateNearestStructure(
                origin,
                StructureType.MINESHAFT,
                structureSearchRadiusChunks,
                false
        );
        StructureSearchResult strongholdResult = world.locateNearestStructure(
                origin,
                StructureType.STRONGHOLD,
                structureSearchRadiusChunks,
                false
        );
        Location mineshaft = mineshaftResult == null ? null : mineshaftResult.getLocation();
        Location stronghold = strongholdResult == null ? null : strongholdResult.getLocation();

        if (mineshaft == null) return stronghold;
        if (stronghold == null) return mineshaft;
        return mineshaft.distanceSquared(origin) <= stronghold.distanceSquared(origin)
                ? mineshaft
                : stronghold;
    }

    private Signal closer(Signal current, Signal candidate, Location origin) {
        if (current == null
                || candidate.location().distanceSquared(origin)
                < current.location().distanceSquared(origin)) {
            return candidate;
        }
        return current;
    }

    private void emitSignal(Bat bat, Signal signal) {
        Color color = signal.type().color();
        Particle.DustOptions dust = new Particle.DustOptions(color, 1.2f);
        Location location = bat.getLocation().clone().add(0.0, 0.4, 0.0);
        bat.getWorld().spawnParticle(Particle.DUST, location, 12, 0.35, 0.35, 0.35, 0.0, dust);
        bat.getWorld().spawnParticle(Particle.DUST, signal.location(), 8, 0.25, 0.25, 0.25, 0.0, dust);
        bat.getWorld().playSound(location, Sound.ENTITY_BAT_AMBIENT, SoundCategory.NEUTRAL, 0.8f,
                signal.type().pitch());

        for (Player player : bat.getWorld().getPlayers()) {
            if (!player.isDead()
                    && player.getGameMode() != org.bukkit.GameMode.SPECTATOR
                    && player.getLocation().distanceSquared(bat.getLocation()) <= activationRadiusSquared) {
                player.sendActionBar(signal.type().message());
            }
        }
    }

    private enum SignalType {
        CAVE(Color.fromRGB(45, 120, 255), 0.8f, ChatColor.BLUE + "Pipistrello: grotta o grande cavità"),
        EXIT(Color.fromRGB(45, 220, 90), 1.1f, ChatColor.GREEN + "Pipistrello: uscita o superficie"),
        STRUCTURE(Color.fromRGB(180, 60, 220), 1.4f, ChatColor.LIGHT_PURPLE + "Pipistrello: struttura sotterranea");

        private final Color color;
        private final float pitch;
        private final String message;

        SignalType(Color color, float pitch, String message) {
            this.color = color;
            this.pitch = pitch;
            this.message = message;
        }

        private Color color() {
            return color;
        }

        private float pitch() {
            return pitch;
        }

        private String message() {
            return message;
        }
    }

    private record Signal(SignalType type, Location location) {
    }
}
