package me.cescolone.vanillafixes;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.enchantments.EnchantmentOffer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.enchantment.EnchantItemEvent;
import org.bukkit.event.enchantment.PrepareItemEnchantEvent;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.inventory.AnvilInventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Makes the vanilla wolf armor enchantable without adding custom enchantments,
 * custom items, resource packs or a custom inventory.
 */
public final class WolfArmorEnchantingListener implements Listener {

    private static final List<String> APPROVED_ENCHANTMENT_KEYS = List.of(
            "protection",
            "fire_protection",
            "blast_protection",
            "thorns",
            "unbreaking",
            "mending",
            "binding_curse",
            "vanishing_curse"
    );

    private final VanillaFixesPlugin plugin;
    private final Set<Enchantment> enabledEnchantments = new HashSet<>();
    private boolean enabled;
    private boolean enchantingTableEnabled;
    private boolean anvilEnabled;
    private boolean allowCurses;

    public WolfArmorEnchantingListener(VanillaFixesPlugin plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        ConfigurationValues values = readConfiguration();
        enabled = values.enabled();
        enchantingTableEnabled = values.enchantingTableEnabled();
        anvilEnabled = values.anvilEnabled();
        allowCurses = values.allowCurses();

        enabledEnchantments.clear();
        enabledEnchantments.addAll(values.enchantments());
    }

    public void shutdown() {
        enabledEnchantments.clear();
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPrepareItemEnchant(PrepareItemEnchantEvent event) {
        if (!enabled || !enchantingTableEnabled || !isWolfArmor(event.getItem())) {
            return;
        }

        EnchantmentOffer[] offers = event.getOffers();
        if (offers == null || offers.length == 0) {
            return;
        }

        List<Enchantment> candidates = availableEnchantments(event.getItem());
        if (candidates.isEmpty()) {
            return;
        }

        Collections.shuffle(candidates);
        int offerCount = Math.min(offers.length, candidates.size());
        for (int slot = 0; slot < offers.length; slot++) {
            if (slot >= offerCount) {
                offers[slot] = null;
                continue;
            }

            Enchantment enchantment = candidates.get(slot);
            int level = offeredLevel(enchantment, slot, event.getEnchantmentBonus(), event.getItem());
            int cost = Math.min(3, slot + 1);
            offers[slot] = new EnchantmentOffer(enchantment, level, cost);
        }

        // Wolf armor is not enchantable in vanilla Survival. The offers above
        // are the server-side replacement for that vanilla applicability check.
        event.setCancelled(false);
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onEnchantItem(EnchantItemEvent event) {
        if (!enabled || !enchantingTableEnabled || !isWolfArmor(event.getItem())) {
            return;
        }

        Map<Enchantment, Integer> additions = event.getEnchantsToAdd();
        additions.entrySet().removeIf(entry -> !isEnabledEnchant(entry.getKey())
                || !isCompatibleWithItem(event.getItem(), entry.getKey()));
        event.setCancelled(false);
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPrepareAnvil(PrepareAnvilEvent event) {
        if (!enabled || !anvilEnabled) {
            return;
        }

        AnvilInventory inventory = event.getInventory();
        ItemStack first = inventory.getItem(0);
        ItemStack second = inventory.getItem(1);
        if (!isWolfArmor(first) || second == null || second.getType() != Material.ENCHANTED_BOOK) {
            return;
        }

        ItemMeta secondMeta = second.getItemMeta();
        if (!(secondMeta instanceof EnchantmentStorageMeta bookMeta)) {
            return;
        }

        ItemStack result = first.clone();
        int accepted = 0;
        int repairCost = 0;

        for (Map.Entry<Enchantment, Integer> entry : bookMeta.getStoredEnchants().entrySet()) {
            Enchantment enchantment = entry.getKey();
            if (!isEnabledEnchant(enchantment) || !isCompatibleWithItem(result, enchantment)) {
                continue;
            }

            int bookLevel = Math.max(1, entry.getValue());
            int currentLevel = result.getEnchantmentLevel(enchantment);
            int mergedLevel = mergeLevel(enchantment, currentLevel, bookLevel);
            if (mergedLevel <= currentLevel) {
                continue;
            }

            result.addUnsafeEnchantment(enchantment, mergedLevel);
            accepted++;
            repairCost += Math.max(1, mergedLevel);
        }

        if (accepted == 0) {
            return;
        }

        event.setResult(result);
        inventory.setRepairCost(Math.max(1, repairCost));
    }

    private ConfigurationValues readConfiguration() {
        org.bukkit.configuration.ConfigurationSection section =
                plugin.getConfig().getConfigurationSection("wolf-armor-enchanting");
        if (section == null) {
            plugin.getLogger().warning("Missing 'wolf-armor-enchanting' section in config.yml.");
            return new ConfigurationValues(false, false, false, false, Set.of());
        }

        Set<Enchantment> enchantments = new HashSet<>();
        List<String> configured = section.getStringList("supported-enchantments");
        if (configured.isEmpty()) {
            configured = APPROVED_ENCHANTMENT_KEYS;
        }

        for (String value : configured) {
            String key = value.toLowerCase(Locale.ROOT).trim();
            if (!APPROVED_ENCHANTMENT_KEYS.contains(key)) {
                plugin.getLogger().warning("Ignoring unsupported wolf armor enchantment entry: " + value);
                continue;
            }

            Enchantment enchantment = Enchantment.getByKey(NamespacedKey.minecraft(key));
            if (enchantment != null) {
                enchantments.add(enchantment);
            }
        }

        return new ConfigurationValues(
                section.getBoolean("enabled", true),
                section.getBoolean("enchanting-table", true),
                section.getBoolean("anvil", true),
                section.getBoolean("allow-curses", true),
                enchantments
        );
    }

    private List<Enchantment> availableEnchantments(ItemStack item) {
        List<Enchantment> result = new ArrayList<>();
        for (Enchantment enchantment : enabledEnchantments) {
            if ((!allowCurses && isCurse(enchantment))
                    || item.getEnchantmentLevel(enchantment) >= enchantment.getMaxLevel()
                    || !isCompatibleWithItem(item, enchantment)) {
                continue;
            }
            result.add(enchantment);
        }
        return result;
    }

    private int offeredLevel(
            Enchantment enchantment,
            int slot,
            int enchantmentBonus,
            ItemStack item
    ) {
        int current = item.getEnchantmentLevel(enchantment);
        int bonusLevel = Math.max(0, Math.min(15, enchantmentBonus));
        int slotCeiling = switch (slot) {
            case 0 -> 1 + bonusLevel / 15;
            case 1 -> 1 + bonusLevel / 8;
            default -> 1 + bonusLevel / 5;
        };
        int upperBound = Math.min(enchantment.getMaxLevel(), Math.max(1, slotCeiling));
        int level = ThreadLocalRandom.current().nextInt(1, upperBound + 1);
        if (current > 0) {
            level = Math.min(enchantment.getMaxLevel(), Math.max(level, current + 1));
        }
        return level;
    }

    private int mergeLevel(Enchantment enchantment, int current, int incoming) {
        if (current == incoming && current < enchantment.getMaxLevel()) {
            return current + 1;
        }
        return Math.min(enchantment.getMaxLevel(), Math.max(current, incoming));
    }

    private boolean isCompatibleWithItem(ItemStack item, Enchantment incoming) {
        for (Enchantment existing : item.getEnchantments().keySet()) {
            if (!existing.equals(incoming) && incoming.conflictsWith(existing)) {
                return false;
            }
        }
        return true;
    }

    private boolean isEnabledEnchant(Enchantment enchantment) {
        return enabledEnchantments.contains(enchantment)
                && (allowCurses || !isCurse(enchantment));
    }

    private boolean isCurse(Enchantment enchantment) {
        return enchantment.equals(Enchantment.getByKey(NamespacedKey.minecraft("binding_curse")))
                || enchantment.equals(Enchantment.getByKey(NamespacedKey.minecraft("vanishing_curse")));
    }

    private boolean isWolfArmor(ItemStack item) {
        return item != null && item.getType() == Material.WOLF_ARMOR;
    }

    private record ConfigurationValues(
            boolean enabled,
            boolean enchantingTableEnabled,
            boolean anvilEnabled,
            boolean allowCurses,
            Set<Enchantment> enchantments
    ) {
    }
}
