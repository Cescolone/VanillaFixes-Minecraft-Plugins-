package me.cescolone.vanillafixes;

import org.bukkit.ChatColor;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Minecart;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.vehicle.VehicleDestroyEvent;
import org.bukkit.inventory.EquipmentSlot;

public final class RealWagonPrototypeListener implements Listener {

    private final VanillaFixesPlugin plugin;
    private final RealWagonPrototypeManager manager;

    public RealWagonPrototypeListener(
            VanillaFixesPlugin plugin,
            RealWagonPrototypeManager manager
    ) {
        this.plugin = plugin;
        this.manager = manager;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPrototypeInteract(PlayerInteractEntityEvent event) {
        if (event.getHand() != EquipmentSlot.HAND
                || !manager.isEnabled()
                || !(event.getRightClicked() instanceof Minecart minecart)
                || !manager.isPrototype(minecart)) {
            return;
        }

        Player player = event.getPlayer();
        if (manager.requiresEmptyHand()
                && !player.getInventory().getItemInMainHand().getType().isAir()) {
            return;
        }

        event.setCancelled(true);

        if (minecart.getPassengers().contains(player)) {
            return;
        }

        if (minecart.getPassengers().size() >= manager.maxPassengers()) {
            player.sendMessage(ChatColor.RED + "Il prototipo ha già tutti i posti occupati.");
            return;
        }

        if (minecart.addPassenger(player)) {
            player.sendMessage(ChatColor.GREEN + "Sei salito sul prototipo Real Wagon.");
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPrototypeDestroyed(VehicleDestroyEvent event) {
        Entity vehicle = event.getVehicle();
        if (manager.isPrototype(vehicle)) {
            manager.handleDestroyed(vehicle);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPrototypeDamaged(EntityDamageEvent event) {
        if (manager.isPrototype(event.getEntity())) {
            event.setCancelled(true);
        }
    }
}
