package me.cescolone.vanillafixes;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.data.Lightable;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

public final class CampfireRestTask extends BukkitRunnable {

    private final double radius;
    private final int effectDurationTicks;
    private final int regenerationAmplifier;
    private final boolean includeSoulCampfire;

    public CampfireRestTask(
            double radius,
            int effectDurationTicks,
            int regenerationAmplifier,
            boolean includeSoulCampfire
    ) {
        this.radius = radius;
        this.effectDurationTicks = effectDurationTicks;
        this.regenerationAmplifier = regenerationAmplifier;
        this.includeSoulCampfire = includeSoulCampfire;
    }

    @Override
    public void run() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (isNearLitCampfire(player)) {
                applyComfort(player);
            }
        }
    }

    private boolean isNearLitCampfire(Player player) {
        Location playerLocation = player.getLocation();
        World world = playerLocation.getWorld();
        if (world == null) {
            return false;
        }

        int radiusInBlocks = (int) Math.ceil(radius);
        int playerX = playerLocation.getBlockX();
        int playerY = playerLocation.getBlockY();
        int playerZ = playerLocation.getBlockZ();
        double radiusSquared = radius * radius;

        for (int x = playerX - radiusInBlocks; x <= playerX + radiusInBlocks; x++) {
            for (int y = playerY - 2; y <= playerY + 1; y++) {
                for (int z = playerZ - radiusInBlocks; z <= playerZ + radiusInBlocks; z++) {
                    if (!world.isChunkLoaded(x >> 4, z >> 4)) {
                        continue;
                    }

                    Block block = world.getBlockAt(x, y, z);
                    if (!isLitCampfire(block)) {
                        continue;
                    }

                    double centerX = x + 0.5;
                    double centerY = y + 0.5;
                    double centerZ = z + 0.5;
                    double dx = playerLocation.getX() - centerX;
                    double dy = playerLocation.getY() - centerY;
                    double dz = playerLocation.getZ() - centerZ;

                    if (dx * dx + dy * dy + dz * dz <= radiusSquared) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    private boolean isLitCampfire(Block block) {
        Material type = block.getType();
        if (type != Material.CAMPFIRE
                && (!includeSoulCampfire || type != Material.SOUL_CAMPFIRE)) {
            return false;
        }

        return block.getBlockData() instanceof Lightable lightable && lightable.isLit();
    }

    private void applyComfort(Player player) {
        PotionEffect current = player.getPotionEffect(PotionEffectType.REGENERATION);
        if (current != null
                && (current.getAmplifier() > regenerationAmplifier
                || current.getDuration() >= effectDurationTicks)) {
            return;
        }

        player.addPotionEffect(new PotionEffect(
                PotionEffectType.REGENERATION,
                effectDurationTicks,
                regenerationAmplifier,
                true,
                false,
                false
        ));
    }
}
