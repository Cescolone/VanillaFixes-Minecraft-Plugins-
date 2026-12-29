package me.cescolone.vanillafixes;

import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.Container;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.ChestBoat;
import org.bukkit.entity.CopperGolem;
import org.bukkit.entity.Entity;
import org.bukkit.entity.minecart.StorageMinecart;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.world.ChunkLoadEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Extends the vanilla Copper Golem sorter only for extra container types.
 * Vanilla chest sorting is left untouched; this listener handles barrels,
 * placed shulker boxes, parked chest boats and parked chest minecarts.
 */
public final class CopperGolemLogisticsPlusListener implements Listener {

    private final VanillaFixesPlugin plugin;
    private final Set<BlockKey> indexedContainers = new HashSet<>();
    private BukkitTask task;

    private boolean enabled;
    private int horizontalRadius;
    private int verticalRadius;
    private int maxTargetsPerScan;
    private long scanPeriodTicks;
    private double movementSpeed;
    private double arrivalDistance;
    private boolean barrels;
    private boolean shulkerBoxes;
    private boolean chestBoats;
    private boolean chestMinecarts;

    public CopperGolemLogisticsPlusListener(VanillaFixesPlugin plugin) {
        this.plugin = plugin;
    }

    public void reload() {
        shutdown();
        indexedContainers.clear();
        ConfigurationSection section = plugin.getConfig().getConfigurationSection("copper-golem-logistics-plus");
        if (section == null) {
            enabled = false;
            plugin.getLogger().warning("Missing 'copper-golem-logistics-plus' section in config.yml.");
            return;
        }

        enabled = section.getBoolean("enabled", true);
        horizontalRadius = Math.max(16, Math.min(96, section.getInt("horizontal-radius", 64)));
        verticalRadius = Math.max(4, Math.min(24, section.getInt("vertical-radius", 16)));
        maxTargetsPerScan = Math.max(1, Math.min(32, section.getInt("max-targets-per-scan", 20)));
        scanPeriodTicks = Math.max(1L, section.getLong("scan-period-ticks", 10L));
        movementSpeed = Math.max(0.1, Math.min(1.5, section.getDouble("movement-speed", 0.75)));
        arrivalDistance = Math.max(1.0, section.getDouble("arrival-distance", 2.0));
        barrels = section.getBoolean("containers.barrels", true);
        shulkerBoxes = section.getBoolean("containers.shulker-boxes", true);
        chestBoats = section.getBoolean("containers.chest-boats", true);
        chestMinecarts = section.getBoolean("containers.chest-minecarts", true);
        indexLoadedChunks();

        if (enabled) {
            task = Bukkit.getScheduler().runTaskTimer(
                    plugin,
                    this::scan,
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
    }

    @EventHandler
    public void onChunkLoad(ChunkLoadEvent event) {
        indexChunk(event.getChunk());
    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        if (isExtraBlock(event.getBlock())) {
            indexedContainers.add(BlockKey.of(event.getBlock()));
        }
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        indexedContainers.remove(BlockKey.of(event.getBlock()));
    }

    private void scan() {
        if (!enabled) {
            return;
        }
        for (World world : Bukkit.getWorlds()) {
            for (CopperGolem golem : world.getEntitiesByClass(CopperGolem.class)) {
                processGolem(golem);
            }
        }
    }

    private void processGolem(CopperGolem golem) {
        if (golem.isDead() || !golem.isValid() || !golem.getPassengers().isEmpty()) {
            return;
        }

        ItemStack held = golem.getEquipment().getItemInMainHand();
        if (held == null || held.getType().isAir()) {
            return;
        }

        Target target = findTarget(golem, held);
        if (target == null) {
            golem.getPathfinder().stopPathfinding();
            return;
        }

        if (golem.getLocation().distanceSquared(target.location()) <= arrivalDistance * arrivalDistance) {
            deposit(golem, target, held);
            return;
        }

        golem.getPathfinder().moveTo(target.location(), movementSpeed);
    }

    private Target findTarget(CopperGolem golem, ItemStack held) {
        Location origin = golem.getLocation();
        Target best = null;
        double bestDistance = Double.MAX_VALUE;
        int checked = 0;

        List<BlockKey> stale = new ArrayList<>();
        for (BlockKey key : indexedContainers) {
            if (!key.worldId().equals(origin.getWorld().getUID())) {
                continue;
            }
            double dx = key.x() + 0.5 - origin.getX();
            double dy = key.y() + 0.5 - origin.getY();
            double dz = key.z() + 0.5 - origin.getZ();
            if (Math.abs(dx) > horizontalRadius || Math.abs(dy) > verticalRadius || Math.abs(dz) > horizontalRadius) {
                continue;
            }
            Block block = origin.getWorld().getBlockAt(key.x(), key.y(), key.z());
            Target target = targetFromBlock(block, held);
            if (target == null) {
                if (!isExtraBlock(block)) {
                    stale.add(key);
                }
                continue;
            }
            checked++;
            double distance = target.location().distanceSquared(origin);
            if (distance < bestDistance) {
                best = target;
                bestDistance = distance;
            }
            if (checked >= maxTargetsPerScan) {
                break;
            }
        }
        indexedContainers.removeAll(stale);

        for (Entity entity : origin.getWorld().getNearbyEntities(
                origin,
                horizontalRadius,
                verticalRadius,
                horizontalRadius
        )) {
            if (checked >= maxTargetsPerScan) {
                break;
            }
            Target target = targetFromEntity(entity, held);
            if (target == null) {
                continue;
            }
            checked++;
            double distance = target.location().distanceSquared(origin);
            if (distance < bestDistance) {
                best = target;
                bestDistance = distance;
            }
        }

        return best;
    }

    private Target targetFromBlock(Block block, ItemStack held) {
        if (!block.getChunk().isLoaded() || !isExtraBlock(block)) {
            return null;
        }
        if (!(block.getState() instanceof Container container)) {
            return null;
        }
        Inventory inventory = container.getInventory();
        if (!accepts(inventory, held)) {
            return null;
        }
        return new Target(block.getLocation().add(0.5, 0.5, 0.5), inventory, null);
    }

    private Target targetFromEntity(Entity entity, ItemStack held) {
        if (!entity.getChunk().isLoaded() || !isParked(entity)) {
            return null;
        }
        if (entity instanceof ChestBoat && !chestBoats) {
            return null;
        }
        if (entity instanceof StorageMinecart && !chestMinecarts) {
            return null;
        }
        if (!(entity instanceof ChestBoat) && !(entity instanceof StorageMinecart)) {
            return null;
        }
        if (!(entity instanceof InventoryHolder holder)) {
            return null;
        }
        Inventory inventory = holder.getInventory();
        if (!accepts(inventory, held)) {
            return null;
        }
        return new Target(entity.getLocation(), inventory, entity);
    }

    private boolean isExtraBlock(Block block) {
        String name = block.getType().name();
        if (name.equals("BARREL")) {
            return barrels;
        }
        if (name.endsWith("SHULKER_BOX")) {
            return shulkerBoxes;
        }
        return false;
    }

    private void indexLoadedChunks() {
        for (World world : Bukkit.getWorlds()) {
            for (Chunk chunk : world.getLoadedChunks()) {
                indexChunk(chunk);
            }
        }
    }

    private void indexChunk(Chunk chunk) {
        if (!chunk.isLoaded()) {
            return;
        }
        for (org.bukkit.block.BlockState state : chunk.getTileEntities()) {
            if (state instanceof Container container && isExtraBlock(state.getBlock())) {
                indexedContainers.add(BlockKey.of(container.getBlock()));
            }
        }
    }

    private boolean isParked(Entity entity) {
        if (!entity.getPassengers().isEmpty() || entity.getVehicle() != null) {
            return false;
        }
        return entity.getVelocity().lengthSquared() <= 0.01;
    }

    private boolean accepts(Inventory inventory, ItemStack held) {
        if (inventory.isEmpty()) {
            return true;
        }
        for (ItemStack item : inventory.getContents()) {
            if (item == null || item.getType().isAir()) {
                return true;
            }
            if (item.getType() == held.getType()) {
                return item.getAmount() < item.getMaxStackSize();
            }
        }
        return false;
    }

    private void deposit(CopperGolem golem, Target target, ItemStack held) {
        Map<Integer, ItemStack> leftovers = target.inventory().addItem(held.clone());
        ItemStack remaining = null;
        for (ItemStack item : leftovers.values()) {
            if (item != null && !item.getType().isAir()) {
                remaining = item;
                break;
            }
        }
        golem.getEquipment().setItemInMainHand(remaining == null ? new ItemStack(org.bukkit.Material.AIR) : remaining);
        golem.getPathfinder().stopPathfinding();
    }

    private record Target(Location location, Inventory inventory, Entity entity) {
    }

    private record BlockKey(UUID worldId, int x, int y, int z) {
        private static BlockKey of(Block block) {
            return new BlockKey(block.getWorld().getUID(), block.getX(), block.getY(), block.getZ());
        }
    }
}
