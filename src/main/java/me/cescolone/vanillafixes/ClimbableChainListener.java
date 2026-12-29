package me.cescolone.vanillafixes;

import org.bukkit.Bukkit;
import org.bukkit.Input;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInputEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class ClimbableChainListener implements Listener {

    private final VanillaFixesPlugin plugin;
    private final Map<UUID, MovementInput> movementInputs = new HashMap<>();
    private BukkitTask task;
    private boolean enabled;
    private boolean requireTopAnchor;
    private int minimumContinuousBlocks;
    private double climbSpeed;
    private double descentSpeed;
    private Set<Material> ropeMaterials = Set.of();

    public ClimbableChainListener(VanillaFixesPlugin plugin) {
        this.plugin = plugin;
    }

    public void reload() {
        shutdown();

        enabled = plugin.getConfig().getBoolean("climbable-chains.enabled", true);
        requireTopAnchor = plugin.getConfig().getBoolean(
                "climbable-chains.require-top-anchor",
                true
        );
        minimumContinuousBlocks = Math.max(
                2,
                plugin.getConfig().getInt("climbable-chains.minimum-continuous-blocks", 2)
        );
        climbSpeed = clamp(
                plugin.getConfig().getDouble("climbable-chains.climb-speed", 0.20),
                0.05,
                0.6
        );
        descentSpeed = clamp(
                plugin.getConfig().getDouble("climbable-chains.descent-speed", 0.18),
                0.05,
                0.6
        );
        ropeMaterials = new HashSet<>();
        for (String materialName : plugin.getConfig().getStringList(
                "climbable-chains.rope-materials"
        )) {
            Material material = Material.matchMaterial(materialName);
            if (material != null && material.isBlock() && material != Material.IRON_CHAIN) {
                ropeMaterials.add(material);
            }
        }

        if (enabled) {
            task = plugin.getServer().getScheduler().runTaskTimer(
                    plugin,
                    this::tickClimbing,
                    1L,
                    1L
            );
        }
    }

    public void shutdown() {
        if (task != null) {
            task.cancel();
            task = null;
        }
        movementInputs.clear();
    }

    @EventHandler
    public void onPlayerInput(PlayerInputEvent event) {
        Input input = event.getInput();
        movementInputs.put(
                event.getPlayer().getUniqueId(),
                new MovementInput(
                        input.isForward(),
                        input.isJump(),
                        input.isSneak()
                )
        );
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        movementInputs.remove(event.getPlayer().getUniqueId());
    }

    private void tickClimbing() {
        if (!enabled) {
            return;
        }

        for (Player player : Bukkit.getOnlinePlayers()) {
            Block climbable = findClimbableTouchingPlayer(player);
            if (climbable == null || !isValidColumn(climbable)) {
                continue;
            }

            MovementInput input = movementInputs.get(player.getUniqueId());
            boolean forward = input != null ? input.forward() : player.isSprinting();
            boolean jump = input != null && input.jump();
            boolean sneak = input != null ? input.sneak() : player.isSneaking();

            Vector velocity = player.getVelocity();
            if (sneak) {
                velocity.setY(-descentSpeed);
            } else if (forward || jump) {
                velocity.setY(climbSpeed);
            } else {
                velocity.setY(0.0);
            }
            player.setVelocity(velocity);
        }
    }

    private Block findClimbableTouchingPlayer(Player player) {
        int x = player.getLocation().getBlockX();
        int y = player.getLocation().getBlockY();
        int z = player.getLocation().getBlockZ();

        for (int offsetX = -1; offsetX <= 1; offsetX++) {
            for (int offsetZ = -1; offsetZ <= 1; offsetZ++) {
                for (int offsetY = 0; offsetY <= 1; offsetY++) {
                    Block block = player.getWorld().getBlockAt(
                            x + offsetX,
                            y + offsetY,
                            z + offsetZ
                    );
                    if (isClimbableMaterial(block.getType())) {
                        return block;
                    }
                }
            }
        }

        return null;
    }

    private boolean isValidColumn(Block chain) {
        if (!isClimbableMaterial(chain.getType())) {
            return false;
        }

        int topY = chain.getY();
        int length = 1;

        while (isClimbableMaterial(chain.getWorld()
                .getBlockAt(chain.getX(), topY + 1, chain.getZ()).getType())) {
            topY++;
            length++;
            if (length > 256) {
                break;
            }
        }

        if (length < minimumContinuousBlocks) {
            return false;
        }

        if (!requireTopAnchor) {
            return true;
        }

        Block topAnchor = chain.getWorld().getBlockAt(
                chain.getX(),
                topY + 1,
                chain.getZ()
        );
        return !topAnchor.isPassable() && topAnchor.getType() != Material.IRON_CHAIN;
    }

    private boolean isClimbableMaterial(Material material) {
        return material == Material.IRON_CHAIN || ropeMaterials.contains(material);
    }

    private double clamp(double value, double minimum, double maximum) {
        return Math.max(minimum, Math.min(maximum, value));
    }

    private record MovementInput(boolean forward, boolean jump, boolean sneak) {
    }
}
