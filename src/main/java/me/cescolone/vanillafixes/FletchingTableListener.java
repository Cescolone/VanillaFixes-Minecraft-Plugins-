package me.cescolone.vanillafixes;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.entity.AbstractArrow;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.block.Action;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.configuration.ConfigurationSection;

import java.util.List;

public final class FletchingTableListener implements Listener {

    private static final int RESULT_SLOT = 0;
    private static final int[] NORMAL_ARROW_SLOTS = {2, 5, 8};
    private static final int[] SPECIAL_ARROW_SLOTS = {1, 2, 3, 4, 6, 7, 8, 9};

    private final JavaPlugin plugin;
    private final NamespacedKey arrowTypeKey;
    private final NamespacedKey projectileArrowTypeKey;

    private boolean enabled;
    private boolean normalArrowsEnabled;
    private String title;
    private SpecialArrowSettings fireArrow;
    private SpecialArrowSettings frostArrow;
    private SpecialArrowSettings trackingArrow;

    public FletchingTableListener(JavaPlugin plugin) {
        this.plugin = plugin;
        arrowTypeKey = new NamespacedKey(plugin, "fletching_arrow_type");
        projectileArrowTypeKey = new NamespacedKey(plugin, "fletching_projectile_type");
        reload();
    }

    public void reload() {
        ConfigurationSection section = plugin.getConfig().getConfigurationSection("fletching-table");
        if (section == null) {
            enabled = false;
            plugin.getLogger().warning("Missing 'fletching-table' section in config.yml.");
            return;
        }

        enabled = section.getBoolean("enabled", true);
        normalArrowsEnabled = section.getBoolean("normal-arrows-enabled", true);
        title = ChatColor.translateAlternateColorCodes(
                '&',
                section.getString("title", "&8Fletching Table")
        );

        fireArrow = loadArrowSettings(
                section,
                "fire-arrow",
                ArrowType.FIRE,
                Material.FIRE_CHARGE,
                100,
                0
        );
        frostArrow = loadArrowSettings(
                section,
                "frost-arrow",
                ArrowType.FROST,
                Material.PACKED_ICE,
                100,
                0
        );
        trackingArrow = loadArrowSettings(
                section,
                "tracking-arrow",
                ArrowType.TRACKING,
                Material.GLOW_INK_SAC,
                200,
                0
        );
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onFletchingTableInteract(PlayerInteractEvent event) {
        if (!enabled
                || event.getHand() == null
                || event.getHand() != org.bukkit.inventory.EquipmentSlot.HAND
                || event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }

        Block block = event.getClickedBlock();
        if (block == null || block.getType() != Material.FLETCHING_TABLE) {
            return;
        }

        event.setCancelled(true);
        FletchingHolder holder = new FletchingHolder(block.getLocation());
        Inventory inventory = Bukkit.createInventory(holder, InventoryType.WORKBENCH, title);
        holder.setInventory(inventory);
        event.getPlayer().openInventory(inventory);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onInventoryClick(InventoryClickEvent event) {
        Inventory top = event.getView().getTopInventory();
        if (!isFletchingInventory(top) || !(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        int rawSlot = event.getRawSlot();
        if (rawSlot == RESULT_SLOT) {
            handleResultClick(event, player, top);
            return;
        }

        if (rawSlot >= 1 && rawSlot <= 9) {
            scheduleRefresh(top, player);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onInventoryDrag(InventoryDragEvent event) {
        Inventory top = event.getView().getTopInventory();
        if (!isFletchingInventory(top)) {
            return;
        }

        if (event.getRawSlots().contains(RESULT_SLOT)) {
            event.setCancelled(true);
            return;
        }

        for (int slot = 1; slot <= 9; slot++) {
            if (event.getRawSlots().contains(slot)) {
                if (event.getWhoClicked() instanceof Player player) {
                    scheduleRefresh(top, player);
                }
                return;
            }
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onProjectileLaunch(ProjectileLaunchEvent event) {
        if (!(event.getEntity() instanceof AbstractArrow arrow)) {
            return;
        }

        String arrowType = getArrowType(arrow.getItemStack());
        if (arrowType != null) {
            arrow.getPersistentDataContainer().set(
                    projectileArrowTypeKey,
                    PersistentDataType.STRING,
                    arrowType
            );
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onProjectileHit(ProjectileHitEvent event) {
        if (!(event.getEntity() instanceof AbstractArrow arrow)) {
            return;
        }

        String arrowType = arrow.getPersistentDataContainer().get(
                projectileArrowTypeKey,
                PersistentDataType.STRING
        );
        if (arrowType == null || !(event.getHitEntity() instanceof LivingEntity target)) {
            return;
        }

        switch (arrowType) {
            case "FIRE" -> target.setFireTicks(Math.max(target.getFireTicks(), fireArrow.durationTicks()));
            case "FROST" -> target.addPotionEffect(new PotionEffect(
                    PotionEffectType.SLOWNESS,
                    frostArrow.durationTicks(),
                    frostArrow.amplifier(),
                    false,
                    true,
                    true
            ));
            case "TRACKING" -> target.addPotionEffect(new PotionEffect(
                    PotionEffectType.GLOWING,
                    trackingArrow.durationTicks(),
                    trackingArrow.amplifier(),
                    false,
                    true,
                    true
            ));
            default -> {
            }
        }
    }

    private void handleResultClick(InventoryClickEvent event, Player player, Inventory top) {
        event.setCancelled(true);

        ItemStack result = top.getItem(RESULT_SLOT);
        if (isEmpty(result)) {
            return;
        }

        if (event.isShiftClick()) {
            int crafted = 0;
            while (crafted < 64) {
                ItemStack currentResult = top.getItem(RESULT_SLOT);
                MatchedRecipe recipe = matchRecipe(top);
                if (isEmpty(currentResult) || recipe == null || !canFit(player.getInventory(), currentResult)) {
                    break;
                }

                player.getInventory().addItem(currentResult.clone());
                consumeRecipe(top, recipe);
                updateResult(top);
                crafted++;
            }

            if (crafted > 0) {
                player.updateInventory();
            }
            return;
        }

        if (!event.isLeftClick() && !event.isRightClick()) {
            return;
        }

        ItemStack cursor = event.getCursor();
        if (isEmpty(cursor)) {
            event.setCursor(result.clone());
            consumeCurrentRecipe(top);
            updateResult(top);
            return;
        }

        if (!cursor.isSimilar(result)
                || cursor.getAmount() + result.getAmount() > cursor.getMaxStackSize()) {
            return;
        }

        cursor.setAmount(cursor.getAmount() + result.getAmount());
        event.setCursor(cursor);
        consumeCurrentRecipe(top);
        updateResult(top);
    }

    private void scheduleRefresh(Inventory inventory, Player player) {
        Bukkit.getScheduler().runTask(plugin, () -> {
            if (isFletchingInventory(inventory)) {
                updateResult(inventory);
                player.updateInventory();
            }
        });
    }

    private void updateResult(Inventory inventory) {
        MatchedRecipe recipe = matchRecipe(inventory);
        inventory.setItem(RESULT_SLOT, recipe == null ? null : createResult(recipe));
    }

    private MatchedRecipe matchRecipe(Inventory inventory) {
        if (normalArrowsEnabled
                && isMaterial(inventory, 2, Material.FLINT)
                && isMaterial(inventory, 5, Material.STICK)
                && isMaterial(inventory, 8, Material.FEATHER)
                && onlySlotsUsed(inventory, NORMAL_ARROW_SLOTS)) {
            return new MatchedRecipe(ArrowType.NORMAL, 4, NORMAL_ARROW_SLOTS, null);
        }

        SpecialArrowSettings[] settings = {fireArrow, frostArrow, trackingArrow};
        for (SpecialArrowSettings setting : settings) {
            if (!setting.enabled()
                    || !isMaterial(inventory, 5, setting.ingredient())
                    || !allPlainArrows(inventory, SPECIAL_ARROW_SLOTS)
                    || !onlySlotsUsed(inventory, SPECIAL_ARROW_SLOTS)) {
                continue;
            }

            return new MatchedRecipe(
                    setting.type(),
                    setting.amount(),
                    SPECIAL_ARROW_SLOTS,
                    setting
            );
        }

        return null;
    }

    private ItemStack createResult(MatchedRecipe recipe) {
        if (recipe.type() == ArrowType.NORMAL) {
            return new ItemStack(Material.ARROW, recipe.amount());
        }

        ItemStack result = new ItemStack(Material.ARROW, recipe.amount());
        ItemMeta meta = result.getItemMeta();
        meta.setDisplayName(ChatColor.GOLD + recipe.settings().displayName());
        meta.setLore(List.of(ChatColor.GRAY + recipe.settings().description()));
        meta.getPersistentDataContainer().set(
                arrowTypeKey,
                PersistentDataType.STRING,
                recipe.type().name()
        );
        result.setItemMeta(meta);
        return result;
    }

    private void consumeCurrentRecipe(Inventory inventory) {
        MatchedRecipe recipe = matchRecipe(inventory);
        if (recipe != null) {
            consumeRecipe(inventory, recipe);
        }
    }

    private void consumeRecipe(Inventory inventory, MatchedRecipe recipe) {
        for (int slot : recipe.slots()) {
            ItemStack item = inventory.getItem(slot);
            if (isEmpty(item)) {
                continue;
            }

            if (item.getAmount() <= 1) {
                inventory.setItem(slot, null);
            } else {
                item.setAmount(item.getAmount() - 1);
                inventory.setItem(slot, item);
            }
        }
    }

    private SpecialArrowSettings loadArrowSettings(
            ConfigurationSection parent,
            String key,
            ArrowType type,
            Material defaultIngredient,
            int defaultDuration,
            int defaultAmplifier
    ) {
        ConfigurationSection section = parent.getConfigurationSection(key);
        if (section == null) {
            return new SpecialArrowSettings(
                    true,
                    type,
                    defaultIngredient,
                    8,
                    defaultDuration,
                    defaultAmplifier,
                    type.displayName(),
                    type.description()
            );
        }

        Material ingredient = Material.matchMaterial(
                section.getString("ingredient", defaultIngredient.name()).toUpperCase()
        );
        if (ingredient == null || ingredient.isAir()) {
            plugin.getLogger().warning("Invalid ingredient for fletching recipe '" + key + "'.");
            ingredient = defaultIngredient;
        }

        return new SpecialArrowSettings(
                section.getBoolean("enabled", true),
                type,
                ingredient,
                Math.max(1, Math.min(64, section.getInt("amount", 8))),
                Math.max(1, section.getInt("duration-ticks", defaultDuration)),
                Math.max(0, section.getInt("amplifier", defaultAmplifier)),
                section.getString("display-name", type.displayName()),
                section.getString("description", type.description())
        );
    }

    private boolean allPlainArrows(Inventory inventory, int[] slots) {
        for (int slot : slots) {
            ItemStack item = inventory.getItem(slot);
            if (isEmpty(item) || item.getType() != Material.ARROW || getArrowType(item) != null) {
                return false;
            }
        }
        return true;
    }

    private boolean onlySlotsUsed(Inventory inventory, int[] allowedSlots) {
        for (int slot = 1; slot <= 9; slot++) {
            if (contains(allowedSlots, slot)) {
                continue;
            }

            if (!isEmpty(inventory.getItem(slot))) {
                return false;
            }
        }
        return true;
    }

    private boolean contains(int[] values, int target) {
        for (int value : values) {
            if (value == target) {
                return true;
            }
        }
        return false;
    }

    private boolean isMaterial(Inventory inventory, int slot, Material material) {
        ItemStack item = inventory.getItem(slot);
        return !isEmpty(item) && item.getType() == material;
    }

    private String getArrowType(ItemStack item) {
        if (isEmpty(item) || item.getItemMeta() == null) {
            return null;
        }

        return item.getItemMeta().getPersistentDataContainer().get(
                arrowTypeKey,
                PersistentDataType.STRING
        );
    }

    private boolean isFletchingInventory(Inventory inventory) {
        return inventory.getHolder() instanceof FletchingHolder;
    }

    private boolean canFit(Inventory inventory, ItemStack item) {
        int remaining = item.getAmount();
        for (ItemStack current : inventory.getStorageContents()) {
            if (isEmpty(current)) {
                remaining -= item.getMaxStackSize();
            } else if (current.isSimilar(item)) {
                remaining -= current.getMaxStackSize() - current.getAmount();
            }

            if (remaining <= 0) {
                return true;
            }
        }

        return false;
    }

    private boolean isEmpty(ItemStack item) {
        return item == null || item.getType().isAir() || item.getAmount() <= 0;
    }

    private enum ArrowType {
        NORMAL("Frecce normali", "Munizioni standard"),
        FIRE("Freccia incendiaria", "Incendia il bersaglio"),
        FROST("Freccia congelante", "Applica lentezza al bersaglio"),
        TRACKING("Freccia tracciante", "Rende luminoso il bersaglio");

        private final String displayName;
        private final String description;

        ArrowType(String displayName, String description) {
            this.displayName = displayName;
            this.description = description;
        }

        public String displayName() {
            return displayName;
        }

        public String description() {
            return description;
        }
    }

    private record SpecialArrowSettings(
            boolean enabled,
            ArrowType type,
            Material ingredient,
            int amount,
            int durationTicks,
            int amplifier,
            String displayName,
            String description
    ) {
    }

    private record MatchedRecipe(
            ArrowType type,
            int amount,
            int[] slots,
            SpecialArrowSettings settings
    ) {
    }

    private static final class FletchingHolder implements InventoryHolder {

        private final Block block;
        private Inventory inventory;

        private FletchingHolder(org.bukkit.Location location) {
            this.block = location.getBlock();
        }

        private void setInventory(Inventory inventory) {
            this.inventory = inventory;
        }

        @Override
        public Inventory getInventory() {
            return inventory;
        }

        @SuppressWarnings("unused")
        public Block getBlock() {
            return block;
        }
    }
}
