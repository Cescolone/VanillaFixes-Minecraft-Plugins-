package me.cescolone.vanillafixes;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Dolphin;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitTask;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class DolphinNavigatorListener implements Listener {

    private final VanillaFixesPlugin plugin;
    private final Map<UUID, GuidanceSession> sessions = new HashMap<>();

    private File destinationsFile;
    private FileConfiguration destinationsConfig;
    private BukkitTask task;
    private boolean enabled;
    private double groupRadius;
    private double circleRadius;
    private double navigationSpeed;
    private double arrivalDistanceSquared;
    private long circleDurationTicks;
    private long maxGuidanceTicks;
    private long signalPeriodTicks;
    private boolean requireRawFish;
    private boolean consumeFish;

    public DolphinNavigatorListener(VanillaFixesPlugin plugin) {
        this.plugin = plugin;
        loadDestinations();
        reload();
    }

    public void reload() {
        if (task != null) {
            task.cancel();
            task = null;
        }
        sessions.clear();

        ConfigurationSection section = plugin.getConfig().getConfigurationSection("dolphin-navigator");
        if (section == null) {
            enabled = false;
            plugin.getLogger().warning("Missing 'dolphin-navigator' section in config.yml.");
            return;
        }

        enabled = section.getBoolean("enabled", true);
        groupRadius = Math.max(4.0, section.getDouble("group-radius", 24.0));
        circleRadius = Math.max(1.0, section.getDouble("circle-radius", 3.0));
        navigationSpeed = Math.max(0.1, section.getDouble("navigation-speed", 1.0));
        double arrivalDistance = Math.max(1.0, section.getDouble("arrival-distance", 6.0));
        arrivalDistanceSquared = arrivalDistance * arrivalDistance;
        circleDurationTicks = Math.max(20L, section.getLong("circle-duration-ticks", 60L));
        maxGuidanceTicks = Math.max(circleDurationTicks + 20L,
                section.getLong("max-guidance-ticks", 3600L));
        signalPeriodTicks = Math.max(1L, section.getLong("signal-period-ticks", 20L));
        requireRawFish = section.getBoolean("require-raw-fish", true);
        consumeFish = section.getBoolean("consume-fish", true);

        if (enabled) {
            task = Bukkit.getScheduler().runTaskTimer(plugin, this::tick, 1L, 1L);
        }
    }

    public void shutdown() {
        if (task != null) {
            task.cancel();
            task = null;
        }
        sessions.clear();
    }

    public List<String> listDestinations() {
        ConfigurationSection section = destinationsConfig.getConfigurationSection("destinations");
        if (section == null) {
            return List.of();
        }
        return new ArrayList<>(section.getKeys(false));
    }

    public boolean setDestination(Player player, String rawName) {
        String name = normalizeName(rawName);
        if (name == null) {
            return false;
        }

        String path = "destinations." + name;
        Location location = player.getLocation();
        destinationsConfig.set(path + ".world", location.getWorld().getName());
        destinationsConfig.set(path + ".x", location.getX());
        destinationsConfig.set(path + ".y", location.getY());
        destinationsConfig.set(path + ".z", location.getZ());
        saveDestinations();
        return true;
    }

    public boolean removeDestination(String rawName) {
        String name = normalizeName(rawName);
        if (name == null || !destinationsConfig.contains("destinations." + name)) {
            return false;
        }
        destinationsConfig.set("destinations." + name, null);
        saveDestinations();
        return true;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onDolphinInteract(PlayerInteractEntityEvent event) {
        if (!enabled
                || event.getHand() != EquipmentSlot.HAND
                || !(event.getRightClicked() instanceof Dolphin dolphin)) {
            return;
        }

        Player source = event.getPlayer();
        ItemStack item = source.getInventory().getItemInMainHand();
        boolean hasFish = item.getType() == Material.COD || item.getType() == Material.SALMON;
        if (requireRawFish && !hasFish) {
            return;
        }

        List<Player> group = collectGroup(source);
        Location groupCenter = centerOf(group);
        DolphinDestination destination = nearestDestination(groupCenter);
        if (destination == null) {
            source.sendMessage(ChatColor.YELLOW
                    + "Questo delfino non trova una zona-obiettivo configurata nel suo mondo.");
            return;
        }

        event.setCancelled(true);
        if (consumeFish && hasFish && source.getGameMode() != org.bukkit.GameMode.CREATIVE) {
            item.setAmount(item.getAmount() - 1);
        }

        Player leader = group.stream()
                .min(Comparator.comparingDouble(player ->
                        player.getLocation().distanceSquared(dolphin.getLocation())))
                .orElse(source);

        sessions.put(dolphin.getUniqueId(), new GuidanceSession(
                dolphin.getUniqueId(),
                leader.getUniqueId(),
                group.stream().map(Player::getUniqueId).collect(java.util.stream.Collectors.toSet()),
                destination,
                0L
        ));

        for (Player player : group) {
            player.sendMessage(ChatColor.AQUA + "Il delfino ha scelto "
                    + leader.getName() + " come guida del gruppo.");
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDolphinDeath(EntityDeathEvent event) {
        if (event.getEntity() instanceof Dolphin dolphin) {
            sessions.remove(dolphin.getUniqueId());
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        sessions.values().removeIf(session -> session.leaderId().equals(event.getPlayer().getUniqueId()));
    }

    private void tick() {
        if (!enabled) {
            return;
        }

        var iterator = sessions.entrySet().iterator();
        while (iterator.hasNext()) {
            GuidanceSession session = iterator.next().getValue();
            Entity entity = Bukkit.getEntity(session.dolphinId());
            if (!(entity instanceof Dolphin dolphin) || dolphin.isDead()) {
                iterator.remove();
                continue;
            }

            Player leader = Bukkit.getPlayer(session.leaderId());
            if (leader == null || leader.isDead() || !leader.isOnline()) {
                iterator.remove();
                continue;
            }

            long elapsed = session.elapsedTicks() + 1L;
            if (elapsed > maxGuidanceTicks) {
                notifyGroup(session, ChatColor.YELLOW + "Il delfino ha perso la destinazione.");
                iterator.remove();
                continue;
            }

            if (elapsed <= circleDurationTicks) {
                circleLeader(dolphin, leader, elapsed);
            } else {
                dolphin.getPathfinder().moveTo(session.destination().location(), navigationSpeed);
                signalGroup(session, leader, elapsed);

                if (leader.getLocation().distanceSquared(session.destination().location())
                        <= arrivalDistanceSquared) {
                    notifyGroup(session, ChatColor.GREEN + "Il gruppo ha raggiunto la zona-obiettivo.");
                    iterator.remove();
                    continue;
                }
            }

            sessions.put(dolphin.getUniqueId(), session.withElapsedTicks(elapsed));
        }
    }

    private void circleLeader(Dolphin dolphin, Player leader, long elapsed) {
        double angle = (elapsed / (double) circleDurationTicks) * Math.PI * 2.0;
        Location target = leader.getLocation().clone().add(
                Math.cos(angle) * circleRadius,
                0.5,
                Math.sin(angle) * circleRadius
        );
        dolphin.getPathfinder().moveTo(target, navigationSpeed);
        dolphin.getWorld().spawnParticle(
                Particle.SPLASH,
                dolphin.getLocation().clone().add(0.0, 0.5, 0.0),
                2,
                0.2,
                0.1,
                0.2,
                0.0
        );
    }

    private void signalGroup(GuidanceSession session, Player leader, long elapsed) {
        if (elapsed % signalPeriodTicks != 0L) {
            return;
        }

        double distance = Math.sqrt(leader.getLocation().distanceSquared(session.destination().location()));
        String direction = directionLabel(leader.getLocation(), session.destination().location());
        for (UUID memberId : session.memberIds()) {
            Player member = Bukkit.getPlayer(memberId);
            if (member != null && member.isOnline()) {
                member.sendActionBar(ChatColor.AQUA + "Delfino → "
                        + direction + " | " + Math.round(distance) + " blocchi");
            }
        }
        Location dolphinLocation = Bukkit.getEntity(session.dolphinId()).getLocation();
        dolphinLocation.getWorld().playSound(
                dolphinLocation,
                Sound.ENTITY_DOLPHIN_AMBIENT,
                SoundCategory.NEUTRAL,
                0.8f,
                1.1f
        );
    }

    private void notifyGroup(GuidanceSession session, String message) {
        for (UUID memberId : session.memberIds()) {
            Player member = Bukkit.getPlayer(memberId);
            if (member != null && member.isOnline()) {
                member.sendMessage(message);
            }
        }
    }

    private List<Player> collectGroup(Player source) {
        List<Player> group = new ArrayList<>();
        double radiusSquared = groupRadius * groupRadius;
        for (Player player : source.getWorld().getPlayers()) {
            if (!player.isOnline()
                    || player.isDead()
                    || player.getGameMode() == org.bukkit.GameMode.SPECTATOR
                    || player.getLocation().distanceSquared(source.getLocation()) > radiusSquared) {
                continue;
            }
            group.add(player);
        }
        if (group.isEmpty()) {
            group.add(source);
        }
        return group;
    }

    private Location centerOf(List<Player> players) {
        Player first = players.get(0);
        double x = 0.0;
        double y = 0.0;
        double z = 0.0;
        for (Player player : players) {
            x += player.getLocation().getX();
            y += player.getLocation().getY();
            z += player.getLocation().getZ();
        }
        return new Location(
                first.getWorld(),
                x / players.size(),
                y / players.size(),
                z / players.size()
        );
    }

    private DolphinDestination nearestDestination(Location center) {
        ConfigurationSection section = destinationsConfig.getConfigurationSection("destinations");
        if (section == null || center.getWorld() == null) {
            return null;
        }

        DolphinDestination nearest = null;
        double nearestDistance = Double.MAX_VALUE;
        for (String name : section.getKeys(false)) {
            String worldName = section.getString(name + ".world");
            World world = Bukkit.getWorld(worldName == null ? "" : worldName);
            if (world == null || !world.equals(center.getWorld())) {
                continue;
            }

            Location location = new Location(
                    world,
                    section.getDouble(name + ".x"),
                    section.getDouble(name + ".y"),
                    section.getDouble(name + ".z")
            );
            double distance = center.distanceSquared(location);
            if (distance < nearestDistance) {
                nearestDistance = distance;
                nearest = new DolphinDestination(name, location);
            }
        }
        return nearest;
    }

    private void loadDestinations() {
        if (!plugin.getDataFolder().exists() && !plugin.getDataFolder().mkdirs()) {
            plugin.getLogger().warning("Could not create plugin data folder.");
        }
        destinationsFile = new File(plugin.getDataFolder(), "dolphin-destinations.yml");
        destinationsConfig = YamlConfiguration.loadConfiguration(destinationsFile);
    }

    private void saveDestinations() {
        try {
            destinationsConfig.save(destinationsFile);
        } catch (IOException exception) {
            plugin.getLogger().warning("Could not save dolphin-destinations.yml: " + exception.getMessage());
        }
    }

    private String normalizeName(String rawName) {
        if (rawName == null) {
            return null;
        }
        String name = rawName.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_-]", "_");
        return name.isBlank() ? null : name;
    }

    private String directionLabel(Location from, Location to) {
        double angle = Math.toDegrees(Math.atan2(to.getZ() - from.getZ(), to.getX() - from.getX()));
        String[] directions = {"E", "SE", "S", "SW", "W", "NW", "N", "NE"};
        int index = (int) Math.round(angle / 45.0);
        index = (index % 8 + 8) % 8;
        return directions[index];
    }

    private record DolphinDestination(String name, Location location) {
    }

    private record GuidanceSession(
            UUID dolphinId,
            UUID leaderId,
            Set<UUID> memberIds,
            DolphinDestination destination,
            long elapsedTicks
    ) {
        private GuidanceSession withElapsedTicks(long ticks) {
            return new GuidanceSession(dolphinId, leaderId, memberIds, destination, ticks);
        }
    }
}
