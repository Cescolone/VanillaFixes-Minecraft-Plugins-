package me.cescolone.vanillafixes;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityUnleashEvent;
import org.bukkit.event.player.PlayerUnleashEntityEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Map;

public final class LeashRecoveryListener implements Listener {

    private final VanillaFixesPlugin plugin;
    private boolean enabled;
    private boolean recoverAutomaticBreaks;

    public LeashRecoveryListener(VanillaFixesPlugin plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        enabled = plugin.getConfig().getBoolean("leash-recovery.enabled", true);
        recoverAutomaticBreaks = plugin.getConfig().getBoolean(
                "leash-recovery.recover-automatic-breaks",
                true
        );
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPlayerUnleash(PlayerUnleashEntityEvent event) {
        if (!enabled) {
            return;
        }

        Player player = event.getPlayer();

        // We recover exactly one lead ourselves to avoid a vanilla drop plus an inventory copy.
        event.setDropLeash(false);
        Bukkit.getScheduler().runTask(plugin, () -> {
            if (event.isCancelled()) {
                return;
            }

            giveLeadBack(player);
        });
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onAutomaticUnleash(EntityUnleashEvent event) {
        if (!enabled || !recoverAutomaticBreaks || event instanceof PlayerUnleashEntityEvent) {
            return;
        }

        if (plugin.getLeashPersistenceListener() != null
                && plugin.getLeashPersistenceListener().shouldPreserveAutomaticUnleash(event)) {
            return;
        }

        // If Paper/vanilla would not drop the lead for this automatic break, force a safe drop.
        event.setDropLeash(true);
    }

    private void giveLeadBack(Player player) {
        ItemStack lead = new ItemStack(Material.LEAD);
        if (!player.isOnline()) {
            dropLead(player, lead);
            return;
        }

        Map<Integer, ItemStack> leftovers = player.getInventory().addItem(lead);
        for (ItemStack leftover : leftovers.values()) {
            dropLead(player, leftover);
        }
    }

    private void dropLead(Entity entity, ItemStack lead) {
        if (entity.getWorld() != null) {
            entity.getWorld().dropItemNaturally(entity.getLocation(), lead);
        }
    }
}
