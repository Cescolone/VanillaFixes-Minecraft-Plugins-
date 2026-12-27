package me.cescolone.vanillafixes;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Container;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Allay;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.event.block.Action;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitTask;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class AllayLogisticsListener implements Listener {

    private static final String FILE_NAME = "allay-logistics.yml";
    private static final String STATE_WAIT_SOURCE = "WAIT_SOURCE";
    private static final String STATE_TO_DESTINATION = "TO_DESTINATION";
    private static final String STATE_TO_SOURCE = "TO_SOURCE";

    private final VanillaFixesPlugin plugin;
    private final NamespacedKey managedKey;
    private final NamespacedKey sourceKey;
    private final NamespacedKey destinationKey;
    private final NamespacedKey ownerKey;
    private final NamespacedKey stateKey;

    private final Map<String, Station> stations = new LinkedHashMap<>();
    private final Map<String, Route> routes = new LinkedHashMap<>();
    private final Map<String, Location> portalCache = new HashMap<>();
    private final Map<UUID, String> pendingStations = new HashMap<>();

    private BukkitTask task;
    private boolean enabled;
    private double maxRouteDistance;
    private double absoluteRouteDistanceLimit;
    private double movementSpeed;
    private long scanPeriodTicks;
    private double arrivalDistance;
    private double assignmentRadius;
    private double idleRadius;
    private double portalSearchRadius;
    private int maxStackPerTrip;

    public AllayLogisticsListener(VanillaFixesPlugin plugin) {
        this.plugin = plugin;
        this.managedKey = new NamespacedKey(plugin, "allay_logistics_managed");
        this.sourceKey = new NamespacedKey(plugin, "allay_logistics_source");
        this.destinationKey = new NamespacedKey(plugin, "allay_logistics_destination");
        this.ownerKey = new NamespacedKey(plugin, "allay_logistics_owner");
        this.stateKey = new NamespacedKey(plugin, "allay_logistics_state");
    }

    public void reload() {
        stopTask();
        loadState();

        ConfigurationSection section = plugin.getConfig().getConfigurationSection("allay-logistics");
        if (section == null) {
            enabled = false;
            plugin.getLogger().warning("Missing 'allay-logistics' section in config.yml.");
            return;
        }

        enabled = section.getBoolean("enabled", true);
        absoluteRouteDistanceLimit = Math.max(
                16.0,
                section.getDouble("absolute-route-distance-limit", 512.0)
        );
        maxRouteDistance = Math.max(
                16.0,
                Math.min(
                        absoluteRouteDistanceLimit,
                        section.getDouble("max-route-distance", 256.0)
                )
        );
        movementSpeed = Math.max(0.1, Math.min(2.0, section.getDouble("movement-speed", 1.0)));
        scanPeriodTicks = Math.max(1L, section.getLong("scan-period-ticks", 10L));
        arrivalDistance = Math.max(1.0, section.getDouble("arrival-distance", 2.5));
        assignmentRadius = Math.max(2.0, section.getDouble("assignment-radius", 8.0));
        idleRadius = Math.max(2.0, section.getDouble("idle-radius", 5.0));
        portalSearchRadius = Math.max(4.0, section.getDouble("portal-search-radius", 12.0));
        maxStackPerTrip = Math.max(1, Math.min(64, section.getInt("max-stack-per-trip", 64)));

        if (enabled) {
            task = Bukkit.getScheduler().runTaskTimer(
                    plugin,
                    this::scanManagedAllays,
                    scanPeriodTicks,
                    scanPeriodTicks
            );
            plugin.getLogger().info(
                    "Allay Logistics enabled: direct routes up to "
                            + maxRouteDistance
                            + " blocks (hard limit "
                            + absoluteRouteDistanceLimit
                            + ")."
            );
        }
    }

    public void shutdown() {
        stopTask();
        saveState();
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onStationInteract(PlayerInteractEvent event) {
        if (!enabled
                || event.getHand() != EquipmentSlot.HAND
                || event.getAction() != Action.RIGHT_CLICK_BLOCK
                || !event.getPlayer().isSneaking()
                || !isEmptyHand(event.getPlayer())
                || event.getClickedBlock() == null
                || event.getClickedBlock().getType() != Material.NOTE_BLOCK) {
            return;
        }

        Block block = event.getClickedBlock();
        Station station = stationAt(block.getLocation());
        if (station == null) {
            if (!hasSupportedContainerBelow(block)) {
                return;
            }

            station = new Station(
                    block.getWorld().getName(),
                    block.getX(),
                    block.getY(),
                    block.getZ()
            );
            stations.put(station.key(), station);
            saveState();
            event.getPlayer().sendMessage(
                    ChatColor.GREEN + "Stazione Allay registrata. "
                            + "Clicca una seconda stazione per collegarla."
            );
        }

        String pending = pendingStations.get(event.getPlayer().getUniqueId());
        if (pending == null) {
            pendingStations.put(event.getPlayer().getUniqueId(), station.key());
            event.setCancelled(true);
            event.getPlayer().sendMessage(
                    ChatColor.AQUA + "Stazione sorgente selezionata: "
                            + station.key()
                            + ". Ora fai Shift + click sulla destinazione."
            );
            return;
        }

        if (pending.equals(station.key())) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(
                    ChatColor.YELLOW + "Questa è già la stazione sorgente selezionata."
            );
            return;
        }

        Station source = stations.get(pending);
        if (source == null || !isValidStation(source) || !isValidStation(station)) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(
                    ChatColor.RED + "La sorgente o la destinazione non è più valida."
            );
            pendingStations.remove(event.getPlayer().getUniqueId());
            return;
        }

        boolean sameWorld = source.location().getWorld() == station.location().getWorld();
        if (!canLink(source, station)) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(
                    ChatColor.RED + "Collegamento rifiutato. "
                            + "Nello stesso mondo servono massimo "
                            + maxRouteDistance
                            + " blocchi; tra Overworld e Nether servono due portali vanilla "
                            + "entro il raggio configurato."
            );
            return;
        }

        routes.put(source.key(), new Route(source.key(), station.key()));
        pendingStations.put(event.getPlayer().getUniqueId(), source.key());
        saveState();
        event.setCancelled(true);
        event.getPlayer().sendMessage(
                ChatColor.GREEN + "Stazioni collegate: "
                        + source.key()
                        + " -> "
                        + station.key()
                        + (sameWorld
                        ? " (" + Math.round(source.location().distance(station.location())) + " blocchi)."
                        : " tramite portali vanilla.")
        );
        event.getPlayer().sendMessage(
                ChatColor.AQUA + "Fai Shift + click a mano vuota su uno o più Allay "
                        + "vicino alla sorgente."
        );
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onAllayAssign(PlayerInteractEntityEvent event) {
        if (!enabled
                || event.getHand() != EquipmentSlot.HAND
                || !event.getPlayer().isSneaking()
                || !isEmptyHand(event.getPlayer())
                || !(event.getRightClicked() instanceof Allay allay)) {
            return;
        }

        String sourceId = pendingStations.get(event.getPlayer().getUniqueId());
        if (sourceId == null) {
            return;
        }

        event.setCancelled(true);
        Route route = routes.get(sourceId);
        Station source = stations.get(sourceId);

        if (route == null || source == null || !isValidRoute(route)) {
            event.getPlayer().sendMessage(
                    ChatColor.RED + "Prima collega una stazione sorgente a una destinazione valida."
            );
            return;
        }

        if (isManaged(allay)) {
            event.getPlayer().sendMessage(
                    ChatColor.YELLOW + "Questo Allay è già assegnato a una rete logistica."
            );
            return;
        }

        if (source.location().getWorld() != allay.getWorld()
                || source.location().distanceSquared(allay.getLocation())
                > assignmentRadius * assignmentRadius) {
            event.getPlayer().sendMessage(
                    ChatColor.RED + "L'Allay deve trovarsi entro "
                            + assignmentRadius
                            + " blocchi dalla stazione sorgente."
            );
            return;
        }

        if (!allayInventoryEmpty(allay)) {
            event.getPlayer().sendMessage(
                    ChatColor.RED + "L'Allay deve avere l'inventario vuoto."
            );
            return;
        }

        Inventory inventory = allay.getInventory();
        inventory.clear();
        allay.setPersistent(true);
        allay.setCanDuplicate(false);
        allay.setDuplicationCooldown(-1L);

        PersistentDataContainer data = allay.getPersistentDataContainer();
        data.set(managedKey, PersistentDataType.BYTE, (byte) 1);
        data.set(sourceKey, PersistentDataType.STRING, route.source());
        data.set(destinationKey, PersistentDataType.STRING, route.destination());
        data.set(ownerKey, PersistentDataType.STRING, event.getPlayer().getUniqueId().toString());
        data.set(stateKey, PersistentDataType.STRING, STATE_WAIT_SOURCE);

        event.getPlayer().sendMessage(
                ChatColor.GREEN + "Allay assegnato alla rete logistica. "
                        + "Trasferirà tutto il contenuto della sorgente verso la destinazione."
        );
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onManagedAllayPickup(EntityPickupItemEvent event) {
        if (event.getEntity() instanceof Allay allay && isManaged(allay)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onStationBreak(BlockBreakEvent event) {
        Block block = event.getBlock();
        Station station = stationAt(block.getLocation());
        if (station == null && hasSupportedContainer(block)) {
            Station above = stationAt(block.getRelative(BlockFace.UP).getLocation());
            station = above;
        }

        if (station == null) {
            return;
        }

        removeStation(station.key());
        event.getPlayer().sendMessage(
                ChatColor.YELLOW + "Stazione Allay rimossa insieme al collegamento."
        );
    }

    public int stationCount() {
        return stations.size();
    }

    public int routeCount() {
        return routes.size();
    }

    private void scanManagedAllays() {
        if (!enabled) {
            return;
        }

        for (World world : Bukkit.getWorlds()) {
            for (Allay allay : world.getEntitiesByClass(Allay.class)) {
                if (isManaged(allay)) {
                    processAllay(allay);
                }
            }
        }
    }

    private void processAllay(Allay allay) {
        PersistentDataContainer data = allay.getPersistentDataContainer();
        String sourceId = data.get(sourceKey, PersistentDataType.STRING);
        String destinationId = data.get(destinationKey, PersistentDataType.STRING);
        String state = data.get(stateKey, PersistentDataType.STRING);

        if (sourceId == null || destinationId == null) {
            return;
        }

        Station source = stations.get(sourceId);
        Station destination = stations.get(destinationId);
        Route route = new Route(sourceId, destinationId);

        if (source == null
                || destination == null
                || !isValidRoute(route)
                || !isStationChunkLoaded(source)
                || !isStationChunkLoaded(destination)) {
            return;
        }

        if (state == null) {
            state = allayInventoryEmpty(allay)
                    ? STATE_WAIT_SOURCE
                    : STATE_TO_DESTINATION;
            data.set(stateKey, PersistentDataType.STRING, state);
        } else if (STATE_WAIT_SOURCE.equals(state) && !allayInventoryEmpty(allay)) {
            data.set(stateKey, PersistentDataType.STRING, STATE_TO_DESTINATION);
            state = STATE_TO_DESTINATION;
        }

        if (isCrossWorldRoute(route)) {
            processCrossWorldAllay(allay, data, state, source, destination);
            return;
        }

        if (allay.getWorld() != source.location().getWorld()) {
            return;
        }

        if (STATE_TO_DESTINATION.equals(state)) {
            if (arrivedAt(allay, destination.location())) {
                if (deliverCargo(allay, destination)) {
                    data.set(stateKey, PersistentDataType.STRING, STATE_TO_SOURCE);
                }
                return;
            }
            moveTo(allay, destination.location());
            return;
        }

        if (STATE_TO_SOURCE.equals(state)) {
            if (arrivedAt(allay, source.location())) {
                data.set(stateKey, PersistentDataType.STRING, STATE_WAIT_SOURCE);
                if (loadCargo(allay, source)) {
                    data.set(stateKey, PersistentDataType.STRING, STATE_TO_DESTINATION);
                }
                return;
            }
            moveTo(allay, source.location());
            return;
        }

        if (arrivedAt(allay, source.location())) {
            if (loadCargo(allay, source)) {
                data.set(stateKey, PersistentDataType.STRING, STATE_TO_DESTINATION);
            }
            return;
        }

        if (hasSourceCargo(source)
                || allay.getLocation().distanceSquared(source.location()) > idleRadius * idleRadius) {
            moveTo(allay, source.location());
        }
    }

    private void processCrossWorldAllay(
            Allay allay,
            PersistentDataContainer data,
            String state,
            Station source,
            Station destination
    ) {
        Location sourcePortal = nearbyNetherPortal(source);
        Location destinationPortal = nearbyNetherPortal(destination);
        if (sourcePortal == null || destinationPortal == null) {
            return;
        }

        if (STATE_TO_DESTINATION.equals(state)) {
            if (allay.getWorld() != destination.location().getWorld()) {
                if (arrivedAt(allay, sourcePortal)) {
                    teleportThroughPortal(allay, destinationPortal);
                } else {
                    moveTo(allay, sourcePortal);
                }
                return;
            }

            if (arrivedAt(allay, destination.location())) {
                if (deliverCargo(allay, destination)) {
                    data.set(stateKey, PersistentDataType.STRING, STATE_TO_SOURCE);
                }
                return;
            }

            moveTo(allay, destination.location());
            return;
        }

        if (STATE_TO_SOURCE.equals(state)) {
            if (allay.getWorld() != source.location().getWorld()) {
                if (arrivedAt(allay, destinationPortal)) {
                    teleportThroughPortal(allay, sourcePortal);
                } else {
                    moveTo(allay, destinationPortal);
                }
                return;
            }

            if (arrivedAt(allay, source.location())) {
                data.set(stateKey, PersistentDataType.STRING, STATE_WAIT_SOURCE);
                if (loadCargo(allay, source)) {
                    data.set(stateKey, PersistentDataType.STRING, STATE_TO_DESTINATION);
                }
                return;
            }

            moveTo(allay, source.location());
            return;
        }

        if (allay.getWorld() != source.location().getWorld()) {
            if (arrivedAt(allay, destinationPortal)) {
                teleportThroughPortal(allay, sourcePortal);
            } else {
                moveTo(allay, destinationPortal);
            }
            return;
        }

        if (arrivedAt(allay, source.location())) {
            if (loadCargo(allay, source)) {
                data.set(stateKey, PersistentDataType.STRING, STATE_TO_DESTINATION);
            }
            return;
        }

        if (hasSourceCargo(source)
                || allay.getLocation().distanceSquared(source.location()) > idleRadius * idleRadius) {
            moveTo(allay, source.location());
        }
    }

    private void moveTo(Allay allay, Location target) {
        if (target != null) {
            allay.getPathfinder().moveTo(target, movementSpeed);
        }
    }

    private boolean hasSourceCargo(Station source) {
        Inventory inventory = stationInventory(source);
        if (inventory == null) {
            return false;
        }

        for (ItemStack item : inventory.getContents()) {
            if (item != null && !item.getType().isAir()) {
                return true;
            }
        }
        return false;
    }

    private boolean loadCargo(Allay allay, Station source) {
        Inventory courier = allay.getInventory();
        ItemStack carried = courier.getItem(0);
        if (carried != null && !carried.getType().isAir()) {
            return true;
        }

        Inventory sourceInventory = stationInventory(source);
        if (sourceInventory == null) {
            return false;
        }

        for (int slot = 0; slot < sourceInventory.getSize(); slot++) {
            ItemStack item = sourceInventory.getItem(slot);
            if (item == null || item.getType().isAir()) {
                continue;
            }

            int amount = Math.min(maxStackPerTrip, item.getAmount());
            ItemStack moved = item.clone();
            moved.setAmount(amount);

            int remaining = item.getAmount() - amount;
            sourceInventory.setItem(
                    slot,
                    remaining <= 0 ? null : quantity(item, remaining)
            );
            courier.setItem(0, moved);
            return true;
        }

        return false;
    }

    private boolean deliverCargo(Allay allay, Station destination) {
        Inventory courier = allay.getInventory();
        ItemStack cargo = courier.getItem(0);
        if (cargo == null || cargo.getType().isAir()) {
            return true;
        }

        Inventory destinationInventory = stationInventory(destination);
        if (destinationInventory == null) {
            return false;
        }

        Map<Integer, ItemStack> leftovers = destinationInventory.addItem(cargo.clone());
        if (leftovers.isEmpty()) {
            courier.setItem(0, null);
            return true;
        }

        ItemStack remaining = null;
        for (ItemStack leftover : leftovers.values()) {
            if (leftover == null || leftover.getType().isAir()) {
                continue;
            }
            if (remaining == null) {
                remaining = leftover.clone();
            } else {
                remaining.setAmount(remaining.getAmount() + leftover.getAmount());
            }
        }
        courier.setItem(0, remaining);
        return false;
    }

    private boolean arrivedAt(Allay allay, Location target) {
        return target != null
                && allay.getWorld() == target.getWorld()
                && allay.getLocation().distanceSquared(target) <= arrivalDistance * arrivalDistance;
    }

    private boolean canLink(Station source, Station destination) {
        Location sourceLocation = source.location();
        Location destinationLocation = destination.location();
        if (sourceLocation == null || destinationLocation == null) {
            return false;
        }

        if (sourceLocation.getWorld() == destinationLocation.getWorld()) {
            double distance = sourceLocation.distance(destinationLocation);
            return distance <= maxRouteDistance && distance <= absoluteRouteDistanceLimit;
        }

        if (!isNetherPair(sourceLocation.getWorld(), destinationLocation.getWorld())) {
            return false;
        }

        return nearbyNetherPortal(source) != null
                && nearbyNetherPortal(destination) != null;
    }

    private boolean isCrossWorldRoute(Route route) {
        Station source = stations.get(route.source());
        Station destination = stations.get(route.destination());
        return source != null
                && destination != null
                && source.location() != null
                && destination.location() != null
                && source.location().getWorld() != destination.location().getWorld();
    }

    private boolean isNetherPair(World first, World second) {
        return (first.getEnvironment() == World.Environment.NETHER
                && second.getEnvironment() == World.Environment.NORMAL)
                || (first.getEnvironment() == World.Environment.NORMAL
                && second.getEnvironment() == World.Environment.NETHER);
    }

    private Location nearbyNetherPortal(Station station) {
        if (station == null || station.location() == null) {
            return null;
        }

        Location cached = portalCache.get(station.key());
        if (isNetherPortal(cached)) {
            return cached;
        }

        Location base = station.location();
        World world = base.getWorld();
        int radius = (int) Math.ceil(portalSearchRadius);
        int centerX = base.getBlockX();
        int centerY = base.getBlockY();
        int centerZ = base.getBlockZ();

        for (int x = centerX - radius; x <= centerX + radius; x++) {
            for (int y = Math.max(world.getMinHeight(), centerY - radius);
                 y <= Math.min(world.getMaxHeight() - 1, centerY + radius);
                 y++) {
                for (int z = centerZ - radius; z <= centerZ + radius; z++) {
                    if (!world.isChunkLoaded(x >> 4, z >> 4)) {
                        continue;
                    }

                    Block block = world.getBlockAt(x, y, z);
                    if (block.getType() != Material.NETHER_PORTAL) {
                        continue;
                    }

                    Location portal = new Location(world, x + 0.5, y + 0.5, z + 0.5);
                    portalCache.put(station.key(), portal);
                    return portal;
                }
            }
        }

        return null;
    }

    private boolean isNetherPortal(Location location) {
        return location != null
                && location.getWorld() != null
                && location.getBlock().getType() == Material.NETHER_PORTAL;
    }

    private boolean teleportThroughPortal(Allay allay, Location targetPortal) {
        if (!isNetherPortal(targetPortal)) {
            return false;
        }

        Location exit = targetPortal.clone().add(0.0, 0.5, 0.0);
        return allay.teleport(exit);
    }

    private boolean isValidRoute(Route route) {
        Station source = stations.get(route.source());
        Station destination = stations.get(route.destination());
        return source != null
                && destination != null
                && canLink(source, destination)
                && isValidStation(source)
                && isValidStation(destination);
    }

    private boolean isValidStation(Station station) {
        return station != null
                && station.block() != null
                && station.block().getType() == Material.NOTE_BLOCK
                && stationInventory(station) != null;
    }

    private boolean isStationChunkLoaded(Station station) {
        Location location = station.location();
        return location != null
                && location.getWorld().isChunkLoaded(
                location.getBlockX() >> 4,
                location.getBlockZ() >> 4
        );
    }

    private boolean hasSupportedContainerBelow(Block noteBlock) {
        return hasSupportedContainer(noteBlock.getRelative(BlockFace.DOWN));
    }

    private boolean hasSupportedContainer(Block block) {
        if (block == null) {
            return false;
        }

        Material type = block.getType();
        if (type != Material.BARREL
                && type != Material.CHEST
                && type != Material.TRAPPED_CHEST
                && !isCopperChest(type)) {
            return false;
        }

        return block.getState() instanceof Container;
    }

    private boolean isCopperChest(Material type) {
        String name = type.name();
        return name.equals("COPPER_CHEST") || name.endsWith("_COPPER_CHEST");
    }

    private Inventory stationInventory(Station station) {
        if (station == null || station.block() == null) {
            return null;
        }
        Block below = station.block().getRelative(BlockFace.DOWN);
        if (!hasSupportedContainer(below)) {
            return null;
        }
        return ((Container) below.getState()).getInventory();
    }

    private Station stationAt(Location location) {
        if (location == null || location.getWorld() == null) {
            return null;
        }
        for (Station station : stations.values()) {
            if (station.world().equals(location.getWorld().getName())
                    && station.x() == location.getBlockX()
                    && station.y() == location.getBlockY()
                    && station.z() == location.getBlockZ()) {
                return station;
            }
        }
        return null;
    }

    private void removeStation(String key) {
        stations.remove(key);
        routes.remove(key);
        portalCache.remove(key);

        Iterator<Map.Entry<String, Route>> iterator = routes.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, Route> entry = iterator.next();
            if (entry.getValue().destination().equals(key)) {
                iterator.remove();
            }
        }

        pendingStations.entrySet().removeIf(entry -> entry.getValue().equals(key));
        saveState();
    }

    private boolean isManaged(Entity entity) {
        return entity instanceof Allay
                && entity.getPersistentDataContainer().has(managedKey, PersistentDataType.BYTE);
    }

    private boolean allayInventoryEmpty(Allay allay) {
        for (ItemStack item : allay.getInventory().getContents()) {
            if (item != null && !item.getType().isAir()) {
                return false;
            }
        }
        return true;
    }

    private boolean isEmptyHand(Player player) {
        ItemStack item = player.getInventory().getItemInMainHand();
        return item == null || item.getType().isAir();
    }

    private void stopTask() {
        if (task != null) {
            task.cancel();
            task = null;
        }
    }

    private void loadState() {
        stations.clear();
        routes.clear();
        portalCache.clear();

        File file = new File(plugin.getDataFolder(), FILE_NAME);
        if (!file.isFile()) {
            return;
        }

        YamlConfiguration config = YamlConfiguration.loadConfiguration(file);
        for (Map<?, ?> raw : config.getMapList("stations")) {
            String world = String.valueOf(raw.get("world"));
            Integer x = integer(raw.get("x"));
            Integer y = integer(raw.get("y"));
            Integer z = integer(raw.get("z"));
            if (world.isBlank() || x == null || y == null || z == null) {
                continue;
            }
            Station station = new Station(world, x, y, z);
            stations.put(station.key(), station);
        }

        for (Map<?, ?> raw : config.getMapList("routes")) {
            String source = raw.get("source") == null ? "" : String.valueOf(raw.get("source"));
            String destination = raw.get("destination") == null
                    ? ""
                    : String.valueOf(raw.get("destination"));
            if (stations.containsKey(source) && stations.containsKey(destination)) {
                routes.put(source, new Route(source, destination));
            }
        }
    }

    private void saveState() {
        File folder = plugin.getDataFolder();
        if (!folder.exists() && !folder.mkdirs()) {
            plugin.getLogger().warning("Could not create plugin data folder for Allay Logistics.");
            return;
        }

        YamlConfiguration config = new YamlConfiguration();
        List<Map<String, Object>> stationList = new ArrayList<>();
        for (Station station : stations.values()) {
            Map<String, Object> entry = new LinkedHashMap<>();
            entry.put("world", station.world());
            entry.put("x", station.x());
            entry.put("y", station.y());
            entry.put("z", station.z());
            stationList.add(entry);
        }

        List<Map<String, Object>> routeList = new ArrayList<>();
        for (Route route : routes.values()) {
            Map<String, Object> entry = new LinkedHashMap<>();
            entry.put("source", route.source());
            entry.put("destination", route.destination());
            routeList.add(entry);
        }

        config.set("stations", stationList);
        config.set("routes", routeList);

        try {
            config.save(new File(folder, FILE_NAME));
        } catch (IOException exception) {
            plugin.getLogger().warning(
                    "Could not save "
                            + FILE_NAME
                            + ": "
                            + exception.getMessage()
            );
        }
    }

    private ItemStack quantity(ItemStack original, int amount) {
        ItemStack copy = original.clone();
        copy.setAmount(amount);
        return copy;
    }

    private Integer integer(Object value) {
        if (value instanceof Number number) {
            return number.intValue();
        }
        try {
            return value == null ? null : Integer.valueOf(String.valueOf(value));
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    private record Station(String world, int x, int y, int z) {
        private String key() {
            return world + ":" + x + ":" + y + ":" + z;
        }

        private Location location() {
            World worldObject = Bukkit.getWorld(world);
            return worldObject == null
                    ? null
                    : new Location(worldObject, x + 0.5, y + 0.5, z + 0.5);
        }

        private Block block() {
            World worldObject = Bukkit.getWorld(world);
            return worldObject == null ? null : worldObject.getBlockAt(x, y, z);
        }
    }

    private record Route(String source, String destination) {
    }
}
