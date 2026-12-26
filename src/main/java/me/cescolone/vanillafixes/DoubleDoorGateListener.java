package me.cescolone.vanillafixes;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.Bisected;
import org.bukkit.block.data.Openable;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;

import java.util.ArrayList;
import java.util.List;

public final class DoubleDoorGateListener implements Listener {

    private final VanillaFixesPlugin plugin;
    private boolean enabled;
    private long delayTicks;

    public DoubleDoorGateListener(VanillaFixesPlugin plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        ConfigurationSection section = plugin.getConfig().getConfigurationSection("double-doors-gates");
        if (section == null) {
            enabled = false;
            plugin.getLogger().warning("Missing 'double-doors-gates' section in config.yml.");
            return;
        }

        enabled = section.getBoolean("enabled", true);
        delayTicks = Math.max(1L, section.getLong("delay-ticks", 1L));
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (!enabled || event.getClickedBlock() == null) {
            return;
        }

        switch (event.getAction()) {
            case RIGHT_CLICK_AIR -> {
                return;
            }
            case RIGHT_CLICK_BLOCK -> {
                Block base = normalizeDoor(event.getClickedBlock());
                if (!isSupported(base)) {
                    return;
                }

                Bukkit.getScheduler().runTaskLater(
                        plugin,
                        () -> synchronizeAdjacent(base),
                        delayTicks
                );
            }
            default -> {
                // Left clicks and physical interactions do not toggle doors or gates.
            }
        }
    }

    private void synchronizeAdjacent(Block source) {
        if (!isSupported(source)) {
            return;
        }

        Openable sourceData = (Openable) source.getBlockData();
        boolean open = sourceData.isOpen();

        for (Block neighbor : adjacentMatchingBlocks(source)) {
            Openable neighborData = (Openable) neighbor.getBlockData();
            if (neighborData.isOpen() != open) {
                setOpen(neighbor, open);
            }
        }
    }

    private List<Block> adjacentMatchingBlocks(Block source) {
        List<Block> neighbors = new ArrayList<>();
        BlockFace[] faces = {BlockFace.NORTH, BlockFace.SOUTH, BlockFace.EAST, BlockFace.WEST};

        for (BlockFace face : faces) {
            Block candidate = normalizeDoor(source.getRelative(face));
            if (candidate.getType() == source.getType()
                    && isSupported(candidate)
                    && !containsBlock(neighbors, candidate)) {
                neighbors.add(candidate);
            }
        }

        return neighbors;
    }

    private void setOpen(Block block, boolean open) {
        Openable data = (Openable) block.getBlockData();
        data.setOpen(open);
        block.setBlockData(data, true);

        if (Tag.DOORS.isTagged(block.getType())) {
            Block upper = block.getRelative(BlockFace.UP);
            if (upper.getType() == block.getType()
                    && upper.getBlockData() instanceof Openable upperData
                    && upper.getBlockData() instanceof Bisected bisected
                    && bisected.getHalf() == Bisected.Half.TOP) {
                upperData.setOpen(open);
                upper.setBlockData(upperData, true);
            }
        }
    }

    private Block normalizeDoor(Block block) {
        if (Tag.DOORS.isTagged(block.getType())
                && block.getBlockData() instanceof Bisected bisected
                && bisected.getHalf() == Bisected.Half.TOP) {
            return block.getRelative(BlockFace.DOWN);
        }

        return block;
    }

    private boolean isSupported(Block block) {
        return (Tag.DOORS.isTagged(block.getType()) || Tag.FENCE_GATES.isTagged(block.getType()))
                && block.getBlockData() instanceof Openable;
    }

    private boolean containsBlock(List<Block> blocks, Block candidate) {
        return blocks.stream().anyMatch(block ->
                block.getX() == candidate.getX()
                        && block.getY() == candidate.getY()
                        && block.getZ() == candidate.getZ()
                        && block.getWorld().equals(candidate.getWorld())
        );
    }
}
