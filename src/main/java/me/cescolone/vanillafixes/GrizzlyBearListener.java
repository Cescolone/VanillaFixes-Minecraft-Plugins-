package me.cescolone.vanillafixes;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.PolarBear;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.world.ChunkLoadEvent;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitTask;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Experimental grizzly layer. The server entity remains a vanilla PolarBear;
 * the optional Geyser extension replaces only tagged bears for Bedrock clients.
 */
public final class GrizzlyBearListener implements Listener {

    private static final String REGISTRY_FILE_NAME = "grizzly-entities.txt";

    private final VanillaFixesPlugin plugin;
    private final org.bukkit.NamespacedKey grizzlyKey;
    private final Set<UUID> registeredEntities = new HashSet<>();
    private final Set<org.bukkit.block.Biome> spawnBiomes = new HashSet<>();
    private BukkitTask spawnTask;

    private boolean enabled;
    private boolean naturalSpawnEnabled;
    private long scanPeriodTicks;
    private double spawnChance;
    private int spawnRadius;
    private boolean spawnCubs;
    private boolean showName;
    private String adultName;
    private String cubName;

    public GrizzlyBearListener(VanillaFixesPlugin plugin) {
        this.plugin = plugin;
        this.grizzlyKey = new org.bukkit.NamespacedKey(plugin, "grizzly_bear");
    }

    public void reload() {
        shutdown();
        loadRegistry();

        ConfigurationSection section = plugin.getConfig().getConfigurationSection("grizzly-bears");
        if (section == null) {
            enabled = false;
            plugin.getLogger().warning("Missing 'grizzly-bears' section in config.yml.");
            return;
        }

        enabled = section.getBoolean("enabled", false);
        naturalSpawnEnabled = section.getBoolean("natural-spawn", false);
        scanPeriodTicks = Math.max(100L, section.getLong("scan-period-ticks", 1200L));
        spawnChance = clamp(section.getDouble("spawn-chance-per-scan", 0.15), 0.0, 1.0);
        spawnRadius = Math.max(12, section.getInt("spawn-radius", 32));
        spawnCubs = section.getBoolean("spawn-cubs", true);
        showName = section.getBoolean("show-name", true);
        adultName = nonBlank(section.getString("adult-name"), "Grizzly");
        cubName = nonBlank(section.getString("cub-name"), "Cucciolo di grizzly");

        spawnBiomes.clear();
        for (String value : section.getStringList("spawn-biomes")) {
            try {
                spawnBiomes.add(org.bukkit.block.Biome.valueOf(value.toUpperCase(Locale.ROOT)));
            } catch (IllegalArgumentException exception) {
                plugin.getLogger().warning("Unknown grizzly spawn biome: " + value);
            }
        }
        if (spawnBiomes.isEmpty()) {
            spawnBiomes.add(org.bukkit.block.Biome.TAIGA);
            spawnBiomes.add(org.bukkit.block.Biome.OLD_GROWTH_PINE_TAIGA);
            spawnBiomes.add(org.bukkit.block.Biome.OLD_GROWTH_SPRUCE_TAIGA);
            spawnBiomes.add(org.bukkit.block.Biome.SNOWY_TAIGA);
        }

        if (enabled && naturalSpawnEnabled) {
            spawnTask = Bukkit.getScheduler().runTaskTimer(
                    plugin,
                    this::scanForNaturalSpawn,
                    scanPeriodTicks,
                    scanPeriodTicks
            );
        }
    }

    public void shutdown() {
        if (spawnTask != null) {
            spawnTask.cancel();
            spawnTask = null;
        }
    }

    public boolean isGrizzly(PolarBear bear) {
        PersistentDataContainer data = bear.getPersistentDataContainer();
        return data.has(grizzlyKey, PersistentDataType.BYTE)
                && data.getOrDefault(grizzlyKey, PersistentDataType.BYTE, (byte) 0) == 1;
    }

    public boolean isEnabled() {
        return enabled;
    }

    /**
     * Test-only spawn helper. It is called only by the permission-protected
     * admin command and does not participate in normal gameplay generation.
     *
     * @return the number of bears created, or 0 when no safe test position exists
     */
    public int spawnForTesting(Player player, boolean adult, boolean cub) {
        if (!enabled || player == null || player.getWorld() == null) {
            return 0;
        }

        Location location = findTestingSpawnLocation(player.getLocation(), player.getWorld());
        if (location == null) {
            return 0;
        }

        int spawned = 0;
        if (adult) {
            spawnBear(location, true);
            spawned++;
        }

        if (cub) {
            Location cubLocation = location.clone().add(2.0, 0.0, 0.0);
            if (isSafeTestingSpawn(cubLocation)) {
                spawnBear(cubLocation, false);
                spawned++;
            }
        }
        return spawned;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onChunkLoad(ChunkLoadEvent event) {
        if (!enabled) {
            return;
        }

        for (Entity entity : event.getChunk().getEntities()) {
            if (entity instanceof PolarBear bear && isGrizzly(bear)) {
                registerEntity(bear.getUniqueId());
            }
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onEntityDeath(EntityDeathEvent event) {
        if (event.getEntity() instanceof PolarBear bear && isGrizzly(bear)) {
            registeredEntities.remove(bear.getUniqueId());
            saveRegistry();
        }
    }

    private void scanForNaturalSpawn() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (!player.isOnline()
                    || player.getGameMode() == org.bukkit.GameMode.SPECTATOR
                    || !spawnBiomes.contains(player.getLocation().getBlock().getBiome())
                    || ThreadLocalRandom.current().nextDouble() > spawnChance) {
                continue;
            }

            Location location = findSpawnLocation(player.getLocation(), player.getWorld());
            if (location == null) {
                continue;
            }

            spawnBear(location, true);
            if (spawnCubs && ThreadLocalRandom.current().nextBoolean()) {
                Location cubLocation = location.clone().add(2.0, 0.0, 0.0);
                if (isSafeSpawn(cubLocation)) {
                    spawnBear(cubLocation, false);
                }
            }
            break;
        }
    }

    private PolarBear spawnBear(Location location, boolean adult) {
        PolarBear bear = location.getWorld().spawn(location, PolarBear.class);
        if (adult) {
            bear.setAdult();
        } else {
            bear.setBaby();
        }
        markGrizzly(bear, adult);
        bear.setPersistent(true);
        return bear;
    }

    private void markGrizzly(PolarBear bear, boolean adult) {
        bear.getPersistentDataContainer().set(grizzlyKey, PersistentDataType.BYTE, (byte) 1);
        bear.setCustomName(showName ? (adult ? adultName : cubName) : null);
        bear.setCustomNameVisible(showName);
        registerEntity(bear.getUniqueId());
    }

    private Location findSpawnLocation(Location center, World world) {
        for (int attempt = 0; attempt < 12; attempt++) {
            int offsetX = ThreadLocalRandom.current().nextInt(-spawnRadius, spawnRadius + 1);
            int offsetZ = ThreadLocalRandom.current().nextInt(-spawnRadius, spawnRadius + 1);
            if (Math.abs(offsetX) < 12 && Math.abs(offsetZ) < 12) {
                continue;
            }

            int x = center.getBlockX() + offsetX;
            int z = center.getBlockZ() + offsetZ;
            Block ground = world.getHighestBlockAt(x, z);
            Location location = ground.getLocation().add(0.5, 1.0, 0.5);
            if (spawnBiomes.contains(ground.getBiome()) && isSafeSpawn(location)) {
                return location;
            }
        }
        return null;
    }

    private Location findTestingSpawnLocation(Location center, World world) {
        for (int attempt = 0; attempt < 16; attempt++) {
            int offsetX = ThreadLocalRandom.current().nextInt(-6, 7);
            int offsetZ = ThreadLocalRandom.current().nextInt(-6, 7);
            if (Math.abs(offsetX) < 2 && Math.abs(offsetZ) < 2) {
                continue;
            }

            int x = center.getBlockX() + offsetX;
            int z = center.getBlockZ() + offsetZ;
            Block ground = world.getHighestBlockAt(x, z);
            Location location = ground.getLocation().add(0.5, 1.0, 0.5);
            if (isSafeTestingSpawn(location)) {
                return location;
            }
        }
        return null;
    }

    private boolean isSafeSpawn(Location location) {
        Block feet = location.getBlock();
        Block head = feet.getRelative(0, 1, 0);
        Block ground = feet.getRelative(0, -1, 0);
        return ground.getType().isSolid()
                && feet.getType().isAir()
                && head.getType().isAir()
                && spawnBiomes.contains(ground.getBiome());
    }

    private boolean isSafeTestingSpawn(Location location) {
        Block feet = location.getBlock();
        Block head = feet.getRelative(0, 1, 0);
        Block ground = feet.getRelative(0, -1, 0);
        return ground.getType().isSolid()
                && feet.getType().isAir()
                && head.getType().isAir();
    }

    private void loadRegistry() {
        registeredEntities.clear();
        Path file = registryFile();
        if (!Files.exists(file)) {
            return;
        }

        try {
            for (String line : Files.readAllLines(file)) {
                try {
                    registeredEntities.add(UUID.fromString(line.trim()));
                } catch (IllegalArgumentException ignored) {
                    plugin.getLogger().warning("Invalid grizzly UUID in registry: " + line);
                }
            }
        } catch (IOException exception) {
            plugin.getLogger().warning("Could not read grizzly registry: " + exception.getMessage());
        }
    }

    private void registerEntity(UUID uuid) {
        if (registeredEntities.add(uuid)) {
            saveRegistry();
        }
    }

    private void saveRegistry() {
        Path file = registryFile();
        try {
            Files.createDirectories(file.getParent());
            String content = registeredEntities.stream()
                    .map(UUID::toString)
                    .sorted()
                    .reduce("", (left, right) -> left.isEmpty() ? right : left + System.lineSeparator() + right);
            Files.writeString(
                    file,
                    content,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING,
                    StandardOpenOption.WRITE
            );
        } catch (IOException exception) {
            plugin.getLogger().warning("Could not save grizzly registry: " + exception.getMessage());
        }
    }

    private Path registryFile() {
        return plugin.getDataFolder().toPath().resolve(REGISTRY_FILE_NAME);
    }

    private double clamp(double value, double minimum, double maximum) {
        return Math.max(minimum, Math.min(maximum, value));
    }

    private String nonBlank(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }
}
