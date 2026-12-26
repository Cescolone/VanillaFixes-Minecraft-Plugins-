package me.cescolone.vanillafixes;

import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.plugin.java.JavaPlugin;

public final class DualMountListener implements Listener {

    private final JavaPlugin plugin;
    private boolean enabled;
    private boolean requireSneak;
    private int maxPassengers;
    private double maxDistance;

    public DualMountListener(JavaPlugin plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        enabled = plugin.getConfig().getBoolean("dual-mount.enabled", true);
        requireSneak = plugin.getConfig().getBoolean("dual-mount.require-sneak", false);
        maxPassengers = Math.max(
                2,
                plugin.getConfig().getInt("dual-mount.max-passengers", 2)
        );
        maxDistance = Math.max(
                1.0,
                plugin.getConfig().getDouble("dual-mount.max-distance", 4.0)
        );
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onMountInteract(PlayerInteractEntityEvent event) {
        if (!enabled
                || event.getHand() != EquipmentSlot.HAND
                || !(event.getRightClicked() instanceof Mob mount)) {
            return;
        }

        Player player = event.getPlayer();
        if ((requireSneak && !player.isSneaking())
                || player.getVehicle() != null
                || !player.getInventory().getItemInMainHand().getType().isAir()
                || player.getWorld() != mount.getWorld()
                || player.getLocation().distanceSquared(mount.getLocation())
                > maxDistance * maxDistance) {
            return;
        }

        if (mount.getPassengers().isEmpty()
                || !(mount.getPassengers().get(0) instanceof Player firstPassenger)
                || firstPassenger == player
                || mount.getPassengers().contains(player)) {
            return;
        }

        if (mount.getPassengers().size() >= maxPassengers) {
            player.sendMessage("§cQuesta cavalcatura ha già raggiunto il numero massimo di passeggeri.");
            return;
        }

        event.setCancelled(true);
        Bukkit.getScheduler().runTask(plugin, () -> addSecondPassenger(
                mount,
                player,
                firstPassenger
        ));
    }

    private void addSecondPassenger(Mob mount, Player player, Player firstPassenger) {
        if (!enabled
                || !mount.isValid()
                || !player.isOnline()
                || player.getVehicle() != null
                || firstPassenger.getVehicle() != mount
                || player.getWorld() != mount.getWorld()
                || player.getLocation().distanceSquared(mount.getLocation())
                > maxDistance * maxDistance
                || mount.getPassengers().size() >= maxPassengers) {
            return;
        }

        if (!mount.addPassenger(player)) {
            player.sendMessage("§cNon è stato possibile aggiungerti alla cavalcatura.");
            return;
        }

        player.sendMessage("§aSei salito come secondo passeggero.");
        firstPassenger.sendMessage("§eUn secondo giocatore è salito sulla tua cavalcatura.");
    }
}
