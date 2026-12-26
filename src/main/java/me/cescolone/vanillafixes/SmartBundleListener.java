package me.cescolone.vanillafixes;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BundleMeta;

import java.util.List;

public final class SmartBundleListener implements Listener {

    private final VanillaFixesPlugin plugin;
    private boolean enabled;
    private boolean notifyPlayer;
    private String message;

    public SmartBundleListener(VanillaFixesPlugin plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        ConfigurationSection section = plugin.getConfig().getConfigurationSection("bundle-smart");
        if (section == null) {
            enabled = false;
            plugin.getLogger().warning("Missing 'bundle-smart' section in config.yml.");
            return;
        }

        enabled = section.getBoolean("enabled", true);
        notifyPlayer = section.getBoolean("notify-player", true);
        message = ChatColor.translateAlternateColorCodes(
                '&',
                section.getString("message", "&cQuesto bundle contiene gia un altro tipo di oggetto.")
        );
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onInventoryClick(InventoryClickEvent event) {
        if (!enabled || !(event.getWhoClicked() instanceof Player player) || !event.isRightClick()) {
            return;
        }

        ItemStack current = event.getCurrentItem();
        ItemStack cursor = event.getCursor();

        ItemStack bundle;
        ItemStack candidate;

        if (isBundle(current) && !isBundle(cursor)) {
            bundle = current;
            candidate = cursor;
        } else if (isBundle(cursor) && !isBundle(current)) {
            bundle = cursor;
            candidate = current;
        } else {
            return;
        }

        if (isEmpty(candidate) || canAccept(bundle, candidate)) {
            return;
        }

        event.setCancelled(true);
        if (notifyPlayer) {
            player.sendMessage(message);
        }
    }

    private boolean canAccept(ItemStack bundle, ItemStack candidate) {
        BundleMeta meta = (BundleMeta) bundle.getItemMeta();
        if (meta == null || !meta.hasItems()) {
            return true;
        }

        Material existingType = firstItemType(meta.getItems());
        return existingType == null || existingType == candidate.getType();
    }

    private Material firstItemType(List<ItemStack> items) {
        for (ItemStack item : items) {
            if (!isEmpty(item)) {
                return item.getType();
            }
        }

        return null;
    }

    private boolean isBundle(ItemStack item) {
        return !isEmpty(item) && item.getType() == Material.BUNDLE && item.getItemMeta() instanceof BundleMeta;
    }

    private boolean isEmpty(ItemStack item) {
        return item == null || item.getType().isAir() || item.getAmount() <= 0;
    }
}
