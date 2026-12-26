package me.cescolone.vanillafixes;

import io.papermc.paper.entity.Leashable;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LeashHitch;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityUnleashEvent;
import org.bukkit.event.entity.PlayerLeashEntityEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerUnleashEntityEvent;
import org.bukkit.event.world.ChunkLoadEvent;
import org.bukkit.event.world.ChunkUnloadEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class LeashPersistenceListener implements Listener {

    private final JavaPlugin plugin;
    private final File dataFile;
    private final Map<UUID, LinkRecord> links = new HashMap<>();
    private boolean enabled;

    public LeashPersistenceListener(JavaPlugin plugin) {
        this.plugin = plugin;
        dataFile = new File(plugin.getDataFolder(), "leashes.yml");
        loadData();
        reload();
    }

    public void reload() {
        enabled = plugin.getConfig().getBoolean("leash-persistence.enabled", true);
        if (enabled) {
            captureLoadedLeashes();
            saveData();
        }
    }

    public void shutdown() {
        if (enabled) {
            captureLoadedLeashes();
        }
        saveData();
    }

    public void captureCurrentLeash(Entity entity) {
        if (!enabled) {
            return;
        }

        captureLeashable(entity);
        saveData();
    }

    public boolean shouldPreserveAutomaticUnleash(EntityUnleashEvent event) {
        if (!enabled || event instanceof PlayerUnleashEntityEvent) {
            return false;
        }

        LinkRecord record = links.get(event.getEntity().getUniqueId());
        if (record == null || record.holderType() != HolderType.PLAYER) {
            return false;
        }

        return event.getReason() == EntityUnleashEvent.UnleashReason.HOLDER_GONE
                || event.getReason() == EntityUnleashEvent.UnleashReason.UNKNOWN;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerLeash(PlayerLeashEntityEvent event) {
        if (!enabled) {
            return;
        }

        captureLink(event.getEntity(), event.getLeashHolder());
        saveData();
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPlayerUnleash(PlayerUnleashEntityEvent event) {
        if (!enabled) {
            return;
        }

        if (links.remove(event.getEntity().getUniqueId()) != null) {
            saveData();
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onAutomaticUnleash(EntityUnleashEvent event) {
        if (!enabled || event instanceof PlayerUnleashEntityEvent) {
            return;
        }

        if (shouldPreserveAutomaticUnleash(event)) {
            event.setDropLeash(false);
            return;
        }

        if (links.remove(event.getEntity().getUniqueId()) != null) {
            saveData();
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerQuit(PlayerQuitEvent event) {
        if (!enabled) {
            return;
        }

        captureForPlayer(event.getPlayer().getUniqueId());
        saveData();
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerJoin(PlayerJoinEvent event) {
        if (!enabled) {
            return;
        }

        Bukkit.getScheduler().runTask(plugin, () -> restoreForPlayer(event.getPlayer()));
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerChangedWorld(PlayerChangedWorldEvent event) {
        if (!enabled) {
            return;
        }

        Bukkit.getScheduler().runTask(plugin, () -> restoreForPlayer(event.getPlayer()));
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onChunkUnload(ChunkUnloadEvent event) {
        if (!enabled) {
            return;
        }

        for (Entity entity : event.getChunk().getEntities()) {
            captureLeashable(entity);
        }
        saveData();
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onChunkLoad(ChunkLoadEvent event) {
        if (!enabled) {
            return;
        }

        restoreForLoadedChunk(event.getChunk());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onEntityDeath(EntityDeathEvent event) {
        boolean changed = links.remove(event.getEntity().getUniqueId()) != null;
        changed |= links.entrySet().removeIf(entry ->
                event.getEntity().getUniqueId().equals(entry.getValue().holderUuid())
        );

        if (changed) {
            saveData();
        }
    }

    private void captureLoadedLeashes() {
        for (World world : Bukkit.getWorlds()) {
            for (Entity entity : world.getEntities()) {
                captureLeashable(entity);
            }
        }
    }

    private void captureForPlayer(UUID playerUuid) {
        for (World world : Bukkit.getWorlds()) {
            for (Entity entity : world.getEntities()) {
                if (!(entity instanceof Leashable leashable) || !leashable.isLeashed()) {
                    continue;
                }

                Entity holder = leashable.getLeashHolder();
                if (holder != null && holder.getUniqueId().equals(playerUuid)) {
                    captureLink(entity, holder);
                }
            }
        }
    }

    private void captureLeashable(Entity entity) {
        if (!(entity instanceof Leashable leashable) || !leashable.isLeashed()) {
            return;
        }

        try {
            captureLink(entity, leashable.getLeashHolder());
        } catch (IllegalStateException ignored) {
            // The leash changed during the scan; the next event or chunk load will retry it.
        }
    }

    private void captureLink(Entity target, Entity holder) {
        if (target == null || holder == null || target.getUniqueId().equals(holder.getUniqueId())) {
            return;
        }

        if (holder instanceof Player) {
            links.put(
                    target.getUniqueId(),
                    LinkRecord.player(holder.getUniqueId())
            );
        } else if (holder instanceof LeashHitch) {
            Location location = holder.getLocation();
            links.put(
                    target.getUniqueId(),
                    LinkRecord.hitch(
                            holder.getWorld().getName(),
                            location.getX(),
                            location.getY(),
                            location.getZ()
                    )
            );
        } else if (holder.isValid()) {
            links.put(
                    target.getUniqueId(),
                    LinkRecord.entity(
                            holder.getUniqueId(),
                            holder.getWorld().getName()
                    )
            );
        }
    }

    private void restoreForPlayer(Player player) {
        for (Map.Entry<UUID, LinkRecord> entry : new ArrayList<>(links.entrySet())) {
            LinkRecord record = entry.getValue();
            if (record.holderType() != HolderType.PLAYER
                    || !record.holderUuid().equals(player.getUniqueId())) {
                continue;
            }

            Entity target = findLoadedEntity(entry.getKey());
            if (target != null) {
                restoreForEntity(target);
            }
        }
    }

    private void restoreForLoadedChunk(Chunk chunk) {
        for (Entity entity : chunk.getEntities()) {
            restoreForEntity(entity);
        }

        for (Map.Entry<UUID, LinkRecord> entry : new ArrayList<>(links.entrySet())) {
            LinkRecord record = entry.getValue();
            if (record.holderType() == HolderType.ENTITY) {
                Entity holder = findLoadedEntity(record.holderUuid());
                if (holder == null
                        || holder.getWorld() != chunk.getWorld()
                        || holder.getChunk().getX() != chunk.getX()
                        || holder.getChunk().getZ() != chunk.getZ()) {
                    continue;
                }
            } else if (record.holderType() == HolderType.HITCH) {
                if (!chunk.getWorld().getName().equals(record.worldName())) {
                    continue;
                }

                Location hitchLocation = new Location(
                        chunk.getWorld(),
                        record.x(),
                        record.y(),
                        record.z()
                );
                if (hitchLocation.getChunk().getX() != chunk.getX()
                        || hitchLocation.getChunk().getZ() != chunk.getZ()) {
                    continue;
                }
            } else {
                continue;
            }

            Entity target = findLoadedEntity(entry.getKey());
            if (target != null) {
                restoreForEntity(target);
            }
        }
    }

    private void restoreForEntity(Entity target) {
        LinkRecord record = links.get(target.getUniqueId());
        if (record == null || !(target instanceof Leashable leashable)) {
            return;
        }

        Entity holder = resolveHolder(record, target.getWorld());
        if (holder == null || !holder.isValid()) {
            return;
        }

        if (leashable.isLeashed()) {
            Entity currentHolder = leashable.getLeashHolder();
            if (currentHolder.getUniqueId().equals(holder.getUniqueId())) {
                return;
            }

            links.remove(target.getUniqueId());
            captureLeashable(target);
            saveData();
            return;
        }

        if (!leashable.setLeashHolder(holder)) {
            plugin.getLogger().warning(
                    "Could not restore leash for entity " + target.getUniqueId()
            );
        } else {
            saveData();
        }
    }

    private Entity resolveHolder(LinkRecord record, World targetWorld) {
        if (record.holderType() == HolderType.PLAYER) {
            Player player = Bukkit.getPlayer(record.holderUuid());
            if (player == null || !player.isOnline() || player.getWorld() != targetWorld) {
                return null;
            }
            return player;
        }

        if (record.holderType() == HolderType.ENTITY) {
            Entity holder = findLoadedEntity(record.holderUuid());
            if (holder == null || holder.getWorld() != targetWorld) {
                return null;
            }
            return holder;
        }

        if (record.worldName() == null || !record.worldName().equals(targetWorld.getName())) {
            return null;
        }

        Location location = new Location(
                targetWorld,
                record.x(),
                record.y(),
                record.z()
        );
        for (Entity entity : targetWorld.getNearbyEntities(location, 1.0, 1.0, 1.0)) {
            if (entity instanceof LeashHitch) {
                return entity;
            }
        }

        return null;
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
        ConfigurationSection section = configuration.getConfigurationSection("leashes");
        if (section == null) {
            return;
        }

        for (String targetKey : section.getKeys(false)) {
            try {
                UUID targetUuid = UUID.fromString(targetKey);
                String path = "leashes." + targetKey;
                HolderType holderType = HolderType.valueOf(
                        configuration.getString(path + ".holder-type", "")
                );

                if (holderType == HolderType.PLAYER) {
                    UUID holderUuid = UUID.fromString(
                            configuration.getString(path + ".holder-uuid", "")
                    );
                    links.put(targetUuid, LinkRecord.player(holderUuid));
                } else if (holderType == HolderType.ENTITY) {
                    UUID holderUuid = UUID.fromString(
                            configuration.getString(path + ".holder-uuid", "")
                    );
                    links.put(
                            targetUuid,
                            LinkRecord.entity(
                                    holderUuid,
                                    configuration.getString(path + ".world")
                            )
                    );
                } else {
                    links.put(
                            targetUuid,
                            LinkRecord.hitch(
                                    configuration.getString(path + ".world"),
                                    configuration.getDouble(path + ".x"),
                                    configuration.getDouble(path + ".y"),
                                    configuration.getDouble(path + ".z")
                            )
                    );
                }
            } catch (IllegalArgumentException ignored) {
                plugin.getLogger().warning("Ignoring invalid leash persistence entry: " + targetKey);
            }
        }
    }

    private void saveData() {
        YamlConfiguration configuration = new YamlConfiguration();
        ConfigurationSection section = configuration.createSection("leashes");

        for (Map.Entry<UUID, LinkRecord> entry : links.entrySet()) {
            String path = entry.getKey().toString();
            LinkRecord record = entry.getValue();
            section.set(path + ".holder-type", record.holderType().name());

            if (record.holderType() == HolderType.PLAYER
                    || record.holderType() == HolderType.ENTITY) {
                section.set(path + ".holder-uuid", record.holderUuid().toString());
                if (record.holderType() == HolderType.ENTITY) {
                    section.set(path + ".world", record.worldName());
                }
            } else {
                section.set(path + ".world", record.worldName());
                section.set(path + ".x", record.x());
                section.set(path + ".y", record.y());
                section.set(path + ".z", record.z());
            }
        }

        if (!dataFile.getParentFile().exists() && !dataFile.getParentFile().mkdirs()) {
            plugin.getLogger().warning("Could not create plugin data folder for leash persistence.");
            return;
        }

        try {
            configuration.save(dataFile);
        } catch (IOException exception) {
            plugin.getLogger().log(
                    java.util.logging.Level.SEVERE,
                    "Could not save leash persistence data.",
                    exception
            );
        }
    }

    private enum HolderType {
        PLAYER,
        ENTITY,
        HITCH
    }

    private record LinkRecord(
            HolderType holderType,
            UUID holderUuid,
            String worldName,
            double x,
            double y,
            double z
    ) {
        private static LinkRecord player(UUID holderUuid) {
            return new LinkRecord(HolderType.PLAYER, holderUuid, null, 0, 0, 0);
        }

        private static LinkRecord entity(UUID holderUuid, String worldName) {
            return new LinkRecord(HolderType.ENTITY, holderUuid, worldName, 0, 0, 0);
        }

        private static LinkRecord hitch(String worldName, double x, double y, double z) {
            return new LinkRecord(HolderType.HITCH, null, worldName, x, y, z);
        }
    }
}
