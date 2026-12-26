package me.cescolone.vanillafixes;

import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.EntityEffect;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityDismountEvent;
import org.bukkit.event.entity.EntityMountEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.world.ChunkLoadEvent;
import org.bukkit.event.world.ChunkUnloadEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class MountSyncListener implements Listener {

    private final JavaPlugin plugin;
    private final File dataFile;
    private final Map<UUID, MountRecord> mounts = new HashMap<>();
    private boolean enabled;

    public MountSyncListener(JavaPlugin plugin) {
        this.plugin = plugin;
        dataFile = new File(plugin.getDataFolder(), "mounts.yml");
        loadData();
        reload();
    }

    public void reload() {
        enabled = plugin.getConfig().getBoolean("mount-sync.enabled", true);
        if (enabled) {
            captureLoadedMounts();
            saveData();
        }
    }

    public void shutdown() {
        if (enabled) {
            captureLoadedMounts();
        }
        saveData();
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onMount(EntityMountEvent event) {
        if (!enabled) {
            return;
        }

        Bukkit.getScheduler().runTask(plugin, () -> {
            if (!enabled) {
                return;
            }

            Entity passenger = event.getEntity();
            Entity mount = event.getMount();
            if (passenger.getVehicle() == mount) {
                captureRelationship(passenger, mount);
                saveData();
            }
        });
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDismount(EntityDismountEvent event) {
        if (!enabled) {
            return;
        }

        if (mounts.remove(event.getEntity().getUniqueId()) != null) {
            saveData();
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerJoin(PlayerJoinEvent event) {
        if (!enabled) {
            return;
        }

        Bukkit.getScheduler().runTask(plugin, () -> restoreForLoadedEntity(event.getPlayer()));
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerChangedWorld(PlayerChangedWorldEvent event) {
        if (!enabled) {
            return;
        }

        Bukkit.getScheduler().runTask(
                plugin,
                () -> restoreRelationshipsInWorld(event.getPlayer().getWorld())
        );
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerQuit(PlayerQuitEvent event) {
        if (!enabled) {
            return;
        }

        captureLoadedMounts();
        saveData();
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onChunkUnload(ChunkUnloadEvent event) {
        if (!enabled) {
            return;
        }

        for (Entity entity : event.getChunk().getEntities()) {
            captureCurrentVehicle(entity);
        }
        saveData();
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onChunkLoad(ChunkLoadEvent event) {
        if (!enabled) {
            return;
        }

        if (restoreRelationshipsInChunk(event.getChunk())) {
            saveData();
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onEntityDeath(EntityDeathEvent event) {
        if (!enabled) {
            return;
        }

        UUID entityUuid = event.getEntity().getUniqueId();
        boolean changed = mounts.remove(entityUuid) != null;
        changed |= mounts.entrySet().removeIf(entry ->
                entityUuid.equals(entry.getValue().mountUuid())
        );

        if (changed) {
            saveData();
        }
    }

    private void captureLoadedMounts() {
        for (World world : Bukkit.getWorlds()) {
            for (Entity entity : world.getEntities()) {
                captureCurrentVehicle(entity);
            }
        }
    }

    private void captureCurrentVehicle(Entity passenger) {
        Entity mount = passenger.getVehicle();
        if (mount != null) {
            captureRelationship(passenger, mount);
        }
    }

    private void captureRelationship(Entity passenger, Entity mount) {
        if (passenger == null
                || mount == null
                || passenger.getUniqueId().equals(mount.getUniqueId())) {
            return;
        }

        mounts.put(
                passenger.getUniqueId(),
                new MountRecord(
                        mount.getUniqueId(),
                        mount.getWorld().getName()
                )
        );
    }

    private void restoreForLoadedEntity(Entity entity) {
        restorePassenger(entity);

        for (Map.Entry<UUID, MountRecord> entry : new ArrayList<>(mounts.entrySet())) {
            if (!entry.getValue().mountUuid().equals(entity.getUniqueId())) {
                continue;
            }

            Entity passenger = findLoadedEntity(entry.getKey());
            if (passenger != null) {
                restorePassenger(passenger);
            }
        }
    }

    private boolean restoreRelationshipsInWorld(World world) {
        boolean changed = false;
        for (Entity entity : world.getEntities()) {
            changed |= restorePassenger(entity);
        }
        return changed;
    }

    private boolean restoreRelationshipsInChunk(Chunk chunk) {
        boolean changed = false;

        for (int pass = 0; pass < 3; pass++) {
            boolean passChanged = false;
            for (Map.Entry<UUID, MountRecord> entry : new ArrayList<>(mounts.entrySet())) {
                Entity passenger = findLoadedEntity(entry.getKey());
                if (passenger == null) {
                    continue;
                }

                MountRecord record = entry.getValue();
                Entity mount = findLoadedEntity(record.mountUuid());
                if (mount == null
                        || mount.getWorld() != chunk.getWorld()
                        || !isInChunk(mount, chunk)) {
                    continue;
                }

                passChanged |= restorePassenger(passenger);
            }

            changed |= passChanged;
            if (!passChanged) {
                break;
            }
        }

        return changed;
    }

    private boolean restorePassenger(Entity passenger) {
        MountRecord record = mounts.get(passenger.getUniqueId());
        if (record == null) {
            return false;
        }

        Entity mount = findLoadedEntity(record.mountUuid());
        if (mount == null
                || !mount.isValid()
                || !mount.getWorld().getName().equals(record.worldName())) {
            return false;
        }

        Entity currentVehicle = passenger.getVehicle();
        if (currentVehicle == mount) {
            return false;
        }

        if (currentVehicle != null) {
            mounts.remove(passenger.getUniqueId());
            captureCurrentVehicle(passenger);
            return true;
        }

        if (!mount.addPassenger(passenger)) {
            plugin.getLogger().warning(
                    "Could not restore mount relationship for entity "
                            + passenger.getUniqueId()
            );
            return false;
        }

        return true;
    }

    private boolean isInChunk(Entity entity, Chunk chunk) {
        return entity.getLocation().getChunk().getX() == chunk.getX()
                && entity.getLocation().getChunk().getZ() == chunk.getZ();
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

    private void loadData() {
        if (!dataFile.exists()) {
            return;
        }

        YamlConfiguration configuration = YamlConfiguration.loadConfiguration(dataFile);
        ConfigurationSection section = configuration.getConfigurationSection("mounts");
        if (section == null) {
            return;
        }

        for (String passengerKey : section.getKeys(false)) {
            try {
                UUID passengerUuid = UUID.fromString(passengerKey);
                String path = "mounts." + passengerKey;
                UUID mountUuid = UUID.fromString(
                        configuration.getString(path + ".mount-uuid", "")
                );
                String worldName = configuration.getString(path + ".world", "");
                if (worldName.isBlank()) {
                    throw new IllegalArgumentException("missing mount world");
                }

                mounts.put(passengerUuid, new MountRecord(mountUuid, worldName));
            } catch (RuntimeException exception) {
                plugin.getLogger().warning(
                        "Ignoring invalid mount sync entry: " + passengerKey
                );
            }
        }
    }

    private void saveData() {
        YamlConfiguration configuration = new YamlConfiguration();
        ConfigurationSection section = configuration.createSection("mounts");

        for (Map.Entry<UUID, MountRecord> entry : mounts.entrySet()) {
            String path = entry.getKey().toString();
            MountRecord record = entry.getValue();
            section.set(path + ".mount-uuid", record.mountUuid().toString());
            section.set(path + ".world", record.worldName());
        }

        if (!dataFile.getParentFile().exists() && !dataFile.getParentFile().mkdirs()) {
            plugin.getLogger().warning("Could not create plugin data folder for mount sync.");
            return;
        }

        try {
            configuration.save(dataFile);
        } catch (IOException exception) {
            plugin.getLogger().log(
                    java.util.logging.Level.SEVERE,
                    "Could not save mount sync data.",
                    exception
            );
        }
    }

    private record MountRecord(UUID mountUuid, String worldName) {
    }
}
