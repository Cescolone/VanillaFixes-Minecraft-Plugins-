package me.cescolone.vanillafixes;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Phantom;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitTask;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class PhantomRoostListener implements Listener {

    private final VanillaFixesPlugin plugin;
    private final NamespacedKey roostKey;
    private final Map<String, Roost> roosts = new HashMap<>();
    private BukkitTask task;

    private boolean enabled;
    private double roostRadius;
    private double attractionRadius;
    private long suppressionTicks;
    private long scanPeriodTicks;

    public PhantomRoostListener(VanillaFixesPlugin plugin) {
        this.plugin = plugin;
        this.roostKey = new NamespacedKey(plugin, "phantom_roost");
    }

    public void reload() {
        shutdown();
        loadRoosts();

        ConfigurationSection section = plugin.getConfig().getConfigurationSection("phantom-roosts");
        if (section == null) {
            enabled = false;
            plugin.getLogger().warning("Missing 'phantom-roosts' section in config.yml.");
            return;
        }

        enabled = section.getBoolean("enabled", true);
        roostRadius = Math.max(4.0, section.getDouble("roost-radius", 24.0));
        attractionRadius = Math.max(roostRadius, section.getDouble("attraction-radius", 36.0));
        suppressionTicks = Math.max(20L, section.getLong("suppression-ticks", 24000L));
        scanPeriodTicks = Math.max(1L, section.getLong("scan-period-ticks", 20L));

        if (enabled) {
            task = Bukkit.getScheduler().runTaskTimer(plugin, this::scanPhantoms, scanPeriodTicks, scanPeriodTicks);
        }
    }

    public void shutdown() {
        if (task != null) {
            task.cancel();
            task = null;
        }
        saveRoosts();
    }

    public boolean setRoost(Player player, String name) {
        if (name == null || name.isBlank() || name.length() > 32) {
            return false;
        }

        Block target = player.getTargetBlockExact(8);
        Block marker = target == null
                ? player.getLocation().getBlock()
                : target.getRelative(BlockFace.UP);

        if (!marker.isEmpty()) {
            return false;
        }

        marker.setType(Material.SOUL_CAMPFIRE, false);
        Roost roost = new Roost(
                name.toLowerCase(),
                marker.getWorld().getName(),
                marker.getX(),
                marker.getY(),
                marker.getZ(),
                0L
        );
        roosts.put(roost.name(), roost);
        saveRoosts();
        return true;
    }

    public boolean removeRoost(String name) {
        Roost roost = roosts.remove(normalize(name));
        if (roost == null) {
            return false;
        }

        Block marker = roost.block();
        if (marker != null && marker.getType() == Material.SOUL_CAMPFIRE) {
            marker.setType(Material.AIR, false);
        }
        roosts.put(roost.name(), roost.withSuppressedUntil(Bukkit.getCurrentTick() + suppressionTicks));
        saveRoosts();
        return true;
    }

    public List<String> listRoosts() {
        return new ArrayList<>(roosts.keySet());
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onRoostMarkerBroken(BlockBreakEvent event) {
        if (!enabled || event.getBlock().getType() != Material.SOUL_CAMPFIRE) {
            return;
        }

        Roost roost = findRoostAt(event.getBlock().getLocation());
        if (roost == null || roost.suppressedUntil() > Bukkit.getCurrentTick()) {
            return;
        }

        event.getPlayer().sendMessage(ChatColor.GREEN + "Roost dei phantom neutralizzato.");
        event.setDropItems(false);
        roosts.remove(roost.name());
        roosts.put(roost.name(), roost.withSuppressedUntil(Bukkit.getCurrentTick() + suppressionTicks));
        saveRoosts();
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPhantomSpawn(CreatureSpawnEvent event) {
        if (!enabled
                || !(event.getEntity() instanceof Phantom phantom)
                || event.getSpawnReason() != CreatureSpawnEvent.SpawnReason.NATURAL) {
            return;
        }

        if (isSuppressedArea(phantom.getLocation())) {
            event.setCancelled(true);
            return;
        }

        Roost roost = findActiveRoost(phantom.getLocation());
        if (roost != null) {
            markPhantom(phantom, roost);
        }
    }

    private void scanPhantoms() {
        if (!enabled) {
            return;
        }

        long now = Bukkit.getCurrentTick();
        for (World world : Bukkit.getWorlds()) {
            for (Phantom phantom : world.getEntitiesByClass(Phantom.class)) {
                if (phantom.isDead()) {
                    continue;
                }

                Roost roost = findActiveRoost(phantom.getLocation());
                if (roost == null) {
                    removePhantomMark(phantom);
                    continue;
                }

                markPhantom(phantom, roost);
                if (phantom.getTarget() == null) {
                    Player target = nearestPlayer(phantom, roost.location());
                    if (target != null) {
                        phantom.setTarget(target);
                    }
                }

                if (phantom.getTarget() == null
                        && phantom.getLocation().distanceSquared(roost.location()) > roostRadius * roostRadius) {
                    pullTowardRoost(phantom, roost.location());
                }
            }
        }

        if (now % Math.max(20L, suppressionTicks / 4L) == 0L) {
            saveRoosts();
        }
    }

    private Player nearestPlayer(Phantom phantom, Location origin) {
        Player nearest = null;
        double nearestDistance = Double.MAX_VALUE;
        for (Player player : phantom.getWorld().getPlayers()) {
            if (player.isDead() || player.getGameMode() == org.bukkit.GameMode.SPECTATOR) {
                continue;
            }

            double distance = player.getLocation().distanceSquared(origin);
            if (distance > attractionRadius * attractionRadius || distance >= nearestDistance) {
                continue;
            }

            nearest = player;
            nearestDistance = distance;
        }
        return nearest;
    }

    private void pullTowardRoost(Phantom phantom, Location roostLocation) {
        Location current = phantom.getLocation();
        org.bukkit.util.Vector direction = roostLocation.toVector().subtract(current.toVector());
        if (direction.lengthSquared() == 0.0) {
            return;
        }

        direction.normalize().multiply(0.18);
        phantom.setVelocity(direction);
    }

    private void markPhantom(Phantom phantom, Roost roost) {
        PersistentDataContainer data = phantom.getPersistentDataContainer();
        data.set(roostKey, PersistentDataType.STRING, roost.name());
    }

    private void removePhantomMark(Phantom phantom) {
        phantom.getPersistentDataContainer().remove(roostKey);
    }

    private Roost findActiveRoost(Location location) {
        Roost roost = findNearestRoost(location);
        if (roost == null
                || roost.suppressedUntil() > Bukkit.getCurrentTick()
                || roost.block() == null
                || roost.block().getType() != Material.SOUL_CAMPFIRE) {
            return null;
        }
        return roost;
    }

    private boolean isSuppressedArea(Location location) {
        Roost roost = findNearestRoost(location);
        return roost != null
                && roost.suppressedUntil() > Bukkit.getCurrentTick();
    }

    private Roost findNearestRoost(Location location) {
        Roost nearest = null;
        double nearestDistance = Double.MAX_VALUE;
        for (Roost roost : roosts.values()) {
            if (roost.block() == null || !roost.world().equals(location.getWorld().getName())) {
                continue;
            }

            double distance = roost.location().distanceSquared(location);
            if (distance <= roostRadius * roostRadius && distance < nearestDistance) {
                nearest = roost;
                nearestDistance = distance;
            }
        }
        return nearest;
    }

    private Roost findRoostAt(Location location) {
        for (Roost roost : roosts.values()) {
            if (roost.world().equals(location.getWorld().getName())
                    && roost.x() == location.getBlockX()
                    && roost.y() == location.getBlockY()
                    && roost.z() == location.getBlockZ()) {
                return roost;
            }
        }
        return null;
    }

    private void loadRoosts() {
        roosts.clear();
        File file = new File(plugin.getDataFolder(), "phantom-roosts.yml");
        if (!file.isFile()) {
            return;
        }

        YamlConfiguration config = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection section = config.getConfigurationSection("roosts");
        if (section == null) {
            return;
        }

        for (String name : section.getKeys(false)) {
            ConfigurationSection entry = section.getConfigurationSection(name);
            if (entry == null) {
                continue;
            }

            String world = entry.getString("world");
            if (world == null || Bukkit.getWorld(world) == null) {
                continue;
            }

            roosts.put(name, new Roost(
                    name,
                    world,
                    entry.getInt("x"),
                    entry.getInt("y"),
                    entry.getInt("z"),
                    entry.getLong("suppressed-until", 0L)
            ));
        }
    }

    private void saveRoosts() {
        File folder = plugin.getDataFolder();
        if (!folder.exists() && !folder.mkdirs()) {
            plugin.getLogger().warning("Could not create plugin data folder for phantom roosts.");
            return;
        }

        File file = new File(folder, "phantom-roosts.yml");
        YamlConfiguration config = new YamlConfiguration();
        for (Roost roost : roosts.values()) {
            String path = "roosts." + roost.name();
            config.set(path + ".world", roost.world());
            config.set(path + ".x", roost.x());
            config.set(path + ".y", roost.y());
            config.set(path + ".z", roost.z());
            config.set(path + ".suppressed-until", roost.suppressedUntil());
        }

        try {
            config.save(file);
        } catch (IOException exception) {
            plugin.getLogger().warning("Could not save phantom-roosts.yml: " + exception.getMessage());
        }
    }

    private String normalize(String name) {
        return name == null ? "" : name.toLowerCase().replaceAll("[^a-z0-9._-]", "_");
    }

    private record Roost(String name, String world, int x, int y, int z, long suppressedUntil) {
        private Location location() {
            World worldObject = Bukkit.getWorld(world);
            return worldObject == null ? null : new Location(worldObject, x + 0.5, y + 0.5, z + 0.5);
        }

        private Block block() {
            World worldObject = Bukkit.getWorld(world);
            return worldObject == null ? null : worldObject.getBlockAt(x, y, z);
        }

        private Roost withSuppressedUntil(long value) {
            return new Roost(name, world, x, y, z, value);
        }
    }
}
