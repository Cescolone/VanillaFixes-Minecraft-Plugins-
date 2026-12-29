package me.cescolone.vanillafixes;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import io.papermc.paper.entity.Leashable;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Boat;
import org.bukkit.entity.Entity;
import org.bukkit.entity.HappyGhast;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.vehicle.VehicleEnterEvent;
import org.bukkit.event.vehicle.VehicleExitEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Adds the approved Happy Ghast extensions without replacing vanilla riding
 * or towing. The first four seats remain vanilla; extra passengers use
 * invisible server-side seat carriers. Aerial boat passengers are reattached
 * only while the boat remains leashed to the same Happy Ghast.
 */
public final class HappyGhastEnhancementListener implements Listener {

    private static final String SEAT_TAG = "vanillafixes_happy_ghast_extra_seat";

    private final VanillaFixesPlugin plugin;
    private final ExtraSeatMap extraSeats = new ExtraSeatMap();
    private final Map<UUID, Set<UUID>> towedBoatPassengers = new HashMap<>();
    private final Map<UUID, Set<UUID>> pendingBoatPassengers = new HashMap<>();
    private BukkitTask task;

    private boolean extraSeatsEnabled;
    private boolean aerialBoatPassengerEnabled;
    private int maxPassengers;
    private long scanPeriodTicks;

    public HappyGhastEnhancementListener(VanillaFixesPlugin plugin) {
        this.plugin = plugin;
    }

    public void reload() {
        shutdown();

        ConfigurationSection seats = plugin.getConfig().getConfigurationSection("happy-ghast-extra-seats");
        ConfigurationSection boats = plugin.getConfig().getConfigurationSection("happy-ghast-aerial-boat-passenger");
        extraSeatsEnabled = seats != null && seats.getBoolean("enabled", true);
        aerialBoatPassengerEnabled = boats != null && boats.getBoolean("enabled", true);
        maxPassengers = Math.max(4, seats == null ? 8 : seats.getInt("max-passengers", 8));
        scanPeriodTicks = Math.max(1L, Math.min(
                seats == null ? 1L : seats.getLong("scan-period-ticks", 1L),
                boats == null ? 1L : boats.getLong("scan-period-ticks", 1L)
        ));

        if (extraSeatsEnabled || aerialBoatPassengerEnabled) {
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

        for (ExtraSeat seat : new ArrayList<>(extraSeats.values())) {
            removeExtraSeat(seat);
        }
        extraSeats.clear();
        towedBoatPassengers.clear();
        pendingBoatPassengers.clear();
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onHappyGhastUse(PlayerInteractEntityEvent event) {
        if (event.getHand() != EquipmentSlot.HAND
                || !(event.getRightClicked() instanceof HappyGhast ghast)
                || !extraSeatsEnabled) {
            return;
        }

        Player player = event.getPlayer();
        if (player.isInsideVehicle() || countPlayerPassengers(ghast) < 4) {
            return;
        }

        if (totalPassengers(ghast) >= maxPassengers) {
            event.setCancelled(true);
            player.sendActionBar(ChatColor.YELLOW + "Questo Happy Ghast ha raggiunto il numero massimo di passeggeri.");
            return;
        }

        event.setCancelled(true);
        Bukkit.getScheduler().runTask(plugin, () -> addExtraSeat(ghast, player));
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBoatEnter(VehicleEnterEvent event) {
        if (!aerialBoatPassengerEnabled
                || !(event.getVehicle() instanceof Boat boat)
                || !(event.getEntered() instanceof Player player)
                || !isTowedByHappyGhast(boat)) {
            return;
        }

        towedBoatPassengers.computeIfAbsent(boat.getUniqueId(), ignored -> new HashSet<>())
                .add(player.getUniqueId());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBoatExit(VehicleExitEvent event) {
        if (!(event.getVehicle() instanceof Boat boat)
                || !(event.getExited() instanceof Player player)) {
            return;
        }

        Set<UUID> passengers = towedBoatPassengers.get(boat.getUniqueId());
        if (passengers == null) {
            return;
        }

        if (player.isSneaking()) {
            passengers.remove(player.getUniqueId());
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onLeashAttempt(PlayerInteractEntityEvent event) {
        if (!aerialBoatPassengerEnabled
                || event.getHand() != EquipmentSlot.HAND
                || !(event.getRightClicked() instanceof HappyGhast ghast)
                || event.getPlayer().getInventory().getItem(event.getHand()).getType() != Material.LEAD) {
            return;
        }

        for (Boat boat : ghast.getWorld().getEntitiesByClass(Boat.class)) {
            if (boat.getLocation().distanceSquared(ghast.getLocation()) > 32.0 * 32.0) {
                continue;
            }
            Set<UUID> passengers = new HashSet<>();
            for (Entity passenger : boat.getPassengers()) {
                if (passenger instanceof Player player) {
                    passengers.add(player.getUniqueId());
                }
            }
            if (!passengers.isEmpty()) {
                pendingBoatPassengers.put(boat.getUniqueId(), passengers);
            }
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        UUID playerId = event.getPlayer().getUniqueId();
        for (Set<UUID> passengers : towedBoatPassengers.values()) {
            passengers.remove(playerId);
        }
        for (Set<UUID> passengers : pendingBoatPassengers.values()) {
            passengers.remove(playerId);
        }
    }

    private void tick() {
        if (extraSeatsEnabled) {
            tickExtraSeats();
        }
        if (aerialBoatPassengerEnabled) {
            tickTowedBoats();
        }
    }

    private void tickExtraSeats() {
        Iterator<Map.Entry<UUID, ExtraSeat>> iterator = extraSeats.entrySet().iterator();
        while (iterator.hasNext()) {
            ExtraSeat seat = iterator.next().getValue();
            HappyGhast ghast = findHappyGhast(seat.ghastId());
            Player player = Bukkit.getPlayer(seat.playerId());
            ArmorStand carrier = findArmorStand(seat.seatId());
            if (ghast == null || ghast.isDead() || player == null || !player.isOnline()
                    || carrier == null || carrier.isDead()
                    || !carrier.getPassengers().contains(player)) {
                if (carrier != null) {
                    carrier.remove();
                }
                iterator.remove();
                continue;
            }

            carrier.teleport(relativeLocation(ghast, seat.offset()));
        }
    }

    private void tickTowedBoats() {
        for (World world : Bukkit.getWorlds()) {
            for (Boat boat : world.getEntitiesByClass(Boat.class)) {
                if (!isTowedByHappyGhast(boat)) {
                    towedBoatPassengers.remove(boat.getUniqueId());
                    continue;
                }

                Set<UUID> passengers = towedBoatPassengers.computeIfAbsent(
                        boat.getUniqueId(),
                        ignored -> new HashSet<>(pendingBoatPassengers.getOrDefault(boat.getUniqueId(), Set.of()))
                );
                pendingBoatPassengers.remove(boat.getUniqueId());

                for (Entity passenger : boat.getPassengers()) {
                    if (passenger instanceof Player player) {
                        passengers.add(player.getUniqueId());
                    }
                }

                for (UUID playerId : new ArrayList<>(passengers)) {
                    Player player = Bukkit.getPlayer(playerId);
                    if (player == null || !player.isOnline()) {
                        passengers.remove(playerId);
                        continue;
                    }
                    if (player.isSneaking() && player.getVehicle() != boat) {
                        passengers.remove(playerId);
                        continue;
                    }
                    if (player.getVehicle() != boat && player.getVehicle() == null) {
                        boat.addPassenger(player);
                    }
                }

                if (passengers.isEmpty()) {
                    towedBoatPassengers.remove(boat.getUniqueId());
                }
            }
        }
    }

    private void addExtraSeat(HappyGhast ghast, Player player) {
        if (!ghast.isValid() || ghast.isDead() || player.isInsideVehicle()
                || totalPassengers(ghast) >= maxPassengers) {
            return;
        }

        List<Vector> offsets = List.of(
                new Vector(-2.2, 0.2, 1.5),
                new Vector(2.2, 0.2, 1.5),
                new Vector(-2.2, -0.1, -1.5),
                new Vector(2.2, -0.1, -1.5)
        );
        int used = extraSeats.sizeForGhast(ghast.getUniqueId());
        Vector offset = offsets.get(Math.min(used, offsets.size() - 1));
        ArmorStand carrier = ghast.getWorld().spawn(
                relativeLocation(ghast, offset),
                ArmorStand.class,
                stand -> {
                    stand.setInvisible(true);
                    stand.setMarker(true);
                    stand.setGravity(false);
                    stand.setInvulnerable(true);
                    stand.setPersistent(false);
                    stand.addScoreboardTag(SEAT_TAG);
                }
        );

        // The marker is deliberately not inserted into the ghast passenger tree:
        // Happy Ghast keeps its vanilla four-seat limit. The marker follows the
        // ghast every tick and carries only the additional player.
        if (!carrier.addPassenger(player)) {
            carrier.remove();
            player.sendActionBar(ChatColor.YELLOW + "Non è stato possibile aggiungere il posto extra.");
            return;
        }

        extraSeats.put(
                carrier.getUniqueId(),
                new ExtraSeat(carrier.getUniqueId(), ghast.getUniqueId(), player.getUniqueId(), offset)
        );
        player.sendActionBar(ChatColor.GREEN + "Sei salito sul posto extra dell'Happy Ghast.");
    }

    private void removeExtraSeat(ExtraSeat seat) {
        ArmorStand carrier = findArmorStand(seat.seatId());
        if (carrier != null) {
            carrier.eject();
            carrier.remove();
        }
    }

    private int countPlayerPassengers(Entity entity) {
        int count = 0;
        for (Entity passenger : entity.getPassengers()) {
            if (passenger instanceof Player) {
                count++;
            }
            count += countPlayerPassengers(passenger);
        }
        return count;
    }

    private int totalPassengers(HappyGhast ghast) {
        return countPlayerPassengers(ghast) + extraSeats.sizeForGhast(ghast.getUniqueId());
    }

    private boolean isTowedByHappyGhast(Boat boat) {
        if (!(boat instanceof Leashable leashable)) {
            return false;
        }
        return leashable.getLeashHolder() instanceof HappyGhast;
    }

    private Location relativeLocation(HappyGhast ghast, Vector offset) {
        double radians = Math.toRadians(-ghast.getLocation().getYaw());
        double x = offset.getX() * Math.cos(radians) - offset.getZ() * Math.sin(radians);
        double z = offset.getX() * Math.sin(radians) + offset.getZ() * Math.cos(radians);
        return ghast.getLocation().clone().add(x, offset.getY(), z);
    }

    private HappyGhast findHappyGhast(UUID uuid) {
        for (World world : Bukkit.getWorlds()) {
            Entity entity = world.getEntity(uuid);
            if (entity instanceof HappyGhast ghast) {
                return ghast;
            }
        }
        return null;
    }

    private ArmorStand findArmorStand(UUID uuid) {
        for (World world : Bukkit.getWorlds()) {
            Entity entity = world.getEntity(uuid);
            if (entity instanceof ArmorStand stand) {
                return stand;
            }
        }
        return null;
    }

    private record ExtraSeat(UUID seatId, UUID ghastId, UUID playerId, Vector offset) {
    }

    private static final class ExtraSeatMap extends HashMap<UUID, ExtraSeat> {
        private int sizeForGhast(UUID ghastId) {
            int count = 0;
            for (ExtraSeat seat : values()) {
                if (seat.ghastId().equals(ghastId)) {
                    count++;
                }
            }
            return count;
        }
    }
}
