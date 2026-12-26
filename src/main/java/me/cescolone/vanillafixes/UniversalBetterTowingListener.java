package me.cescolone.vanillafixes;

import io.papermc.paper.entity.Leashable;
import org.bukkit.Bukkit;
import org.bukkit.entity.Boat;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerLeashEntityEvent;

public final class UniversalBetterTowingListener implements Listener {

    private final VanillaFixesPlugin plugin;
    private boolean enabled;

    public UniversalBetterTowingListener(VanillaFixesPlugin plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        enabled = plugin.getConfig().getBoolean(
                "universal-better-towing.enabled",
                true
        );
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerLeash(PlayerLeashEntityEvent event) {
        if (!enabled
                || !(event.getEntity() instanceof Boat boat)
                || event.getLeashHolder() != event.getPlayer()) {
            return;
        }

        Mob mount = findControlledMount(event.getPlayer());
        if (mount == null) {
            return;
        }

        Bukkit.getScheduler().runTask(plugin, () -> transferBoatToMount(
                boat,
                event.getPlayer(),
                mount
        ));
    }

    private Mob findControlledMount(Player player) {
        Entity vehicle = player.getVehicle();
        if (!(vehicle instanceof Mob mount)
                || mount.getPassengers().isEmpty()
                || mount.getPassengers().get(0) != player) {
            return null;
        }

        return mount;
    }

    private void transferBoatToMount(Boat boat, Player player, Mob mount) {
        if (!enabled
                || !boat.isValid()
                || !mount.isValid()
                || player.getVehicle() != mount
                || boat.getWorld() != mount.getWorld()
                || !(boat instanceof Leashable leashable)
                || !leashable.isLeashed()) {
            return;
        }

        Entity currentHolder;
        try {
            currentHolder = leashable.getLeashHolder();
        } catch (IllegalStateException ignored) {
            return;
        }

        if (currentHolder != player) {
            return;
        }

        if (!leashable.setLeashHolder(mount)) {
            plugin.getLogger().warning(
                    "Could not transfer boat leash to controlled mount: "
                            + boat.getUniqueId()
            );
        } else if (plugin.getLeashPersistenceListener() != null) {
            plugin.getLeashPersistenceListener().captureCurrentLeash(boat);
        }
    }
}
