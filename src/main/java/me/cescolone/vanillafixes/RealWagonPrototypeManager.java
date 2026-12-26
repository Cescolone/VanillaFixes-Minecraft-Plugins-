package me.cescolone.vanillafixes;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Minecart;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataType;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

public final class RealWagonPrototypeManager {

    public static final String REGISTRY_FILE_NAME = "real-wagon-entities.txt";

    private final VanillaFixesPlugin plugin;
    private final NamespacedKey prototypeKey;
    private final Set<UUID> registeredEntities = new LinkedHashSet<>();
    private Path registryFile;
    private boolean enabled;
    private int maxPassengers;
    private boolean requireEmptyHand;

    public RealWagonPrototypeManager(VanillaFixesPlugin plugin) {
        this.plugin = plugin;
        this.prototypeKey = new NamespacedKey(plugin, "real_wagon_prototype");
        this.registryFile = plugin.getDataFolder().toPath().resolve(REGISTRY_FILE_NAME);
        reload();
    }

    public void reload() {
        ConfigurationSection section = plugin.getConfig().getConfigurationSection("real-wagon-prototype");
        enabled = section != null && section.getBoolean("enabled", false);
        maxPassengers = section == null
                ? 2
                : Math.max(1, Math.min(6, section.getInt("max-passengers", 2)));
        requireEmptyHand = section == null || section.getBoolean("require-empty-hand", true);

        loadRegistry();
        discoverLoadedPrototypes();
        saveRegistry();

        if (enabled) {
            plugin.getLogger().info("Real Wagon prototype enabled. Use /vanillafixes wagon-prototype spawn.");
        }
    }

    public boolean isEnabled() {
        return enabled;
    }

    public int maxPassengers() {
        return maxPassengers;
    }

    public boolean requiresEmptyHand() {
        return requireEmptyHand;
    }

    public Minecart spawnPrototype(Player player) {
        if (!enabled) {
            return null;
        }

        Minecart minecart = (Minecart) player.getWorld().spawnEntity(
                player.getLocation(),
                EntityType.COMMAND_BLOCK_MINECART
        );
        minecart.setCustomName(ChatColor.GOLD + "Real Wagon Prototype");
        minecart.setCustomNameVisible(true);
        minecart.setPersistent(true);
        minecart.setInvulnerable(true);
        minecart.getPersistentDataContainer().set(
                prototypeKey,
                PersistentDataType.BYTE,
                (byte) 1
        );

        registeredEntities.add(minecart.getUniqueId());
        saveRegistry();
        return minecart;
    }

    public boolean isPrototype(Entity entity) {
        return entity instanceof Minecart
                && entity.getPersistentDataContainer().has(prototypeKey, PersistentDataType.BYTE);
    }

    public void handleDestroyed(Entity entity) {
        if (entity == null) {
            return;
        }

        if (registeredEntities.remove(entity.getUniqueId())) {
            saveRegistry();
        }
    }

    public int removeAllPrototypes() {
        int removed = 0;
        for (World world : Bukkit.getWorlds()) {
            for (Entity entity : world.getEntities()) {
                if (!isPrototype(entity)) {
                    continue;
                }

                entity.remove();
                registeredEntities.remove(entity.getUniqueId());
                removed++;
            }
        }

        registeredEntities.clear();
        saveRegistry();
        return removed;
    }

    public void shutdown() {
        saveRegistry();
    }

    private void loadRegistry() {
        registeredEntities.clear();
        if (!Files.exists(registryFile)) {
            return;
        }

        try {
            for (String line : Files.readAllLines(registryFile)) {
                try {
                    registeredEntities.add(UUID.fromString(line.trim()));
                } catch (IllegalArgumentException ignored) {
                    plugin.getLogger().warning("Invalid Real Wagon prototype UUID in registry: " + line);
                }
            }
        } catch (IOException exception) {
            plugin.getLogger().warning("Could not read " + registryFile + ": " + exception.getMessage());
        }
    }

    private void discoverLoadedPrototypes() {
        for (World world : Bukkit.getWorlds()) {
            for (Entity entity : world.getEntities()) {
                if (isPrototype(entity)) {
                    registeredEntities.add(entity.getUniqueId());
                }
            }
        }
    }

    private void saveRegistry() {
        try {
            Files.createDirectories(registryFile.getParent());
            Files.write(
                    registryFile,
                    registeredEntities.stream()
                            .map(UUID::toString)
                            .sorted()
                            .toList()
            );
        } catch (IOException exception) {
            plugin.getLogger().warning("Could not save " + registryFile + ": " + exception.getMessage());
        }
    }
}
