package me.cescolone.vanillafixes;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.inventory.CraftingInventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Keyed;
import org.bukkit.inventory.Recipe;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.ShapelessRecipe;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class StrippedWoodCraftingListener implements Listener {

    private static final Map<Material, Material> STRIPPED_WOOD = Map.ofEntries(
            Map.entry(Material.OAK_LOG, Material.STRIPPED_OAK_LOG),
            Map.entry(Material.OAK_WOOD, Material.STRIPPED_OAK_WOOD),
            Map.entry(Material.SPRUCE_LOG, Material.STRIPPED_SPRUCE_LOG),
            Map.entry(Material.SPRUCE_WOOD, Material.STRIPPED_SPRUCE_WOOD),
            Map.entry(Material.BIRCH_LOG, Material.STRIPPED_BIRCH_LOG),
            Map.entry(Material.BIRCH_WOOD, Material.STRIPPED_BIRCH_WOOD),
            Map.entry(Material.JUNGLE_LOG, Material.STRIPPED_JUNGLE_LOG),
            Map.entry(Material.JUNGLE_WOOD, Material.STRIPPED_JUNGLE_WOOD),
            Map.entry(Material.ACACIA_LOG, Material.STRIPPED_ACACIA_LOG),
            Map.entry(Material.ACACIA_WOOD, Material.STRIPPED_ACACIA_WOOD),
            Map.entry(Material.DARK_OAK_LOG, Material.STRIPPED_DARK_OAK_LOG),
            Map.entry(Material.DARK_OAK_WOOD, Material.STRIPPED_DARK_OAK_WOOD),
            Map.entry(Material.MANGROVE_LOG, Material.STRIPPED_MANGROVE_LOG),
            Map.entry(Material.MANGROVE_WOOD, Material.STRIPPED_MANGROVE_WOOD),
            Map.entry(Material.CHERRY_LOG, Material.STRIPPED_CHERRY_LOG),
            Map.entry(Material.CHERRY_WOOD, Material.STRIPPED_CHERRY_WOOD),
            Map.entry(Material.PALE_OAK_LOG, Material.STRIPPED_PALE_OAK_LOG),
            Map.entry(Material.PALE_OAK_WOOD, Material.STRIPPED_PALE_OAK_WOOD),
            Map.entry(Material.CRIMSON_STEM, Material.STRIPPED_CRIMSON_STEM),
            Map.entry(Material.CRIMSON_HYPHAE, Material.STRIPPED_CRIMSON_HYPHAE),
            Map.entry(Material.WARPED_STEM, Material.STRIPPED_WARPED_STEM),
            Map.entry(Material.WARPED_HYPHAE, Material.STRIPPED_WARPED_HYPHAE)
    );

    private static final List<Material> AXES = List.of(
            Material.WOODEN_AXE,
            Material.STONE_AXE,
            Material.IRON_AXE,
            Material.GOLDEN_AXE,
            Material.DIAMOND_AXE,
            Material.NETHERITE_AXE
    );

    private final VanillaFixesPlugin plugin;
    private final Set<NamespacedKey> recipeKeys = new HashSet<>();
    private boolean enabled;

    public StrippedWoodCraftingListener(VanillaFixesPlugin plugin) {
        this.plugin = plugin;
    }

    public void reload() {
        unregisterRecipes();
        enabled = plugin.getConfig().getBoolean("crafting-strip-wood.enabled", true);
        if (!enabled) {
            return;
        }

        RecipeChoice.MaterialChoice axeChoice = new RecipeChoice.MaterialChoice(AXES);
        for (Map.Entry<Material, Material> entry : STRIPPED_WOOD.entrySet()) {
            NamespacedKey key = new NamespacedKey(
                    plugin,
                    "craft_strip_" + entry.getKey().name().toLowerCase()
            );
            ShapelessRecipe recipe = new ShapelessRecipe(
                    key,
                    new ItemStack(entry.getValue())
            );
            recipe.addIngredient(axeChoice);
            recipe.addIngredient(entry.getKey());

            if (Bukkit.addRecipe(recipe)) {
                recipeKeys.add(key);
            } else {
                plugin.getLogger().warning("Could not register stripped wood crafting recipe: " + key);
            }
        }
    }

    public void shutdown() {
        unregisterRecipes();
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPrepareCraft(PrepareItemCraftEvent event) {
        if (!enabled || !isStrippingRecipe(event.getRecipe())) {
            return;
        }

        ItemStack result = currentResult(event.getInventory());
        event.getInventory().setResult(result);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
    public void onCraft(CraftItemEvent event) {
        if (!enabled || !isStrippingRecipe(event.getRecipe())) {
            return;
        }

        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        if (event.getClick() == ClickType.SHIFT_LEFT) {
            craftBatch(event.getInventory(), player);
        } else if (event.getClick() == ClickType.LEFT) {
            craftSingle(event.getInventory(), player, event.getCursor());
        }

        event.getInventory().setResult(currentResult(event.getInventory()));
    }

    private void craftSingle(CraftingInventory inventory, Player player, ItemStack cursor) {
        CraftInputs inputs = findInputs(inventory);
        if (!inputs.valid()) {
            return;
        }

        ItemStack output = new ItemStack(STRIPPED_WOOD.get(inputs.wood().getType()));
        if (!canMergeIntoCursor(cursor, output)) {
            return;
        }

        if (!consumeAndDamage(inventory, player, inputs)) {
            return;
        }

        if (cursor == null || cursor.getType().isAir()) {
            // CraftItemEvent exposes the live cursor stack through the inventory view.
            player.setItemOnCursor(output);
        } else {
            cursor.setAmount(cursor.getAmount() + 1);
            player.setItemOnCursor(cursor);
        }
    }

    private void craftBatch(CraftingInventory inventory, Player player) {
        while (true) {
            CraftInputs inputs = findInputs(inventory);
            if (!inputs.valid()) {
                return;
            }

            ItemStack output = new ItemStack(STRIPPED_WOOD.get(inputs.wood().getType()));
            if (!canAddToPlayerInventory(player, output)) {
                return;
            }

            if (!consumeAndDamage(inventory, player, inputs)) {
                return;
            }

            player.getInventory().addItem(output);
            if (inputs.axeBroke()) {
                return;
            }
        }
    }

    private boolean consumeAndDamage(
            CraftingInventory inventory,
            Player player,
            CraftInputs inputs
    ) {
        ItemStack wood = inputs.wood();
        if (wood.getAmount() <= 1) {
            inventory.setItem(inputs.woodSlot(), null);
        } else {
            ItemStack remaining = wood.clone();
            remaining.setAmount(wood.getAmount() - 1);
            inventory.setItem(inputs.woodSlot(), remaining);
        }

        ItemStack damagedAxe = inputs.axe().damage(1, player);
        if (damagedAxe == null || damagedAxe.getType().isAir()) {
            inventory.setItem(inputs.axeSlot(), null);
            inputs.setAxeBroke(true);
        } else {
            inventory.setItem(inputs.axeSlot(), damagedAxe);
        }
        return true;
    }

    private boolean canMergeIntoCursor(ItemStack cursor, ItemStack output) {
        if (cursor == null || cursor.getType().isAir()) {
            return true;
        }
        return cursor.isSimilar(output)
                && cursor.getAmount() < cursor.getMaxStackSize();
    }

    private boolean canAddToPlayerInventory(Player player, ItemStack output) {
        for (ItemStack item : player.getInventory().getStorageContents()) {
            if (item == null || item.getType().isAir()) {
                return true;
            }
            if (item.isSimilar(output) && item.getAmount() < item.getMaxStackSize()) {
                return true;
            }
        }
        return false;
    }

    private ItemStack currentResult(CraftingInventory inventory) {
        CraftInputs inputs = findInputs(inventory);
        if (!inputs.valid()) {
            return null;
        }
        return new ItemStack(STRIPPED_WOOD.get(inputs.wood().getType()));
    }

    private CraftInputs findInputs(CraftingInventory inventory) {
        ItemStack axe = null;
        ItemStack wood = null;
        int axeSlot = -1;
        int woodSlot = -1;

        for (int slot = 0; slot < inventory.getMatrix().length; slot++) {
            ItemStack item = inventory.getMatrix()[slot];
            if (item == null || item.getType().isAir()) {
                continue;
            }

            if (isAxe(item.getType())) {
                if (axe != null) {
                    return CraftInputs.invalid();
                }
                axe = item;
                axeSlot = slot;
                continue;
            }

            if (STRIPPED_WOOD.containsKey(item.getType())) {
                if (wood != null || (wood != null && wood.getType() != item.getType())) {
                    return CraftInputs.invalid();
                }
                wood = item;
                woodSlot = slot;
                continue;
            }

            return CraftInputs.invalid();
        }

        if (axe == null || wood == null) {
            return CraftInputs.invalid();
        }

        return new CraftInputs(axe, axeSlot, wood, woodSlot);
    }

    private boolean isAxe(Material material) {
        return AXES.contains(material);
    }

    private boolean isStrippingRecipe(Recipe recipe) {
        return recipe instanceof Keyed keyed && recipeKeys.contains(keyed.getKey());
    }

    private void unregisterRecipes() {
        for (NamespacedKey key : recipeKeys) {
            Bukkit.removeRecipe(key);
        }
        recipeKeys.clear();
    }

    private static final class CraftInputs {
        private final ItemStack axe;
        private final int axeSlot;
        private final ItemStack wood;
        private final int woodSlot;
        private boolean axeBroke;

        private CraftInputs(ItemStack axe, int axeSlot, ItemStack wood, int woodSlot) {
            this.axe = axe;
            this.axeSlot = axeSlot;
            this.wood = wood;
            this.woodSlot = woodSlot;
        }

        private static CraftInputs invalid() {
            return new CraftInputs(null, -1, null, -1);
        }

        private boolean valid() {
            return axe != null && wood != null;
        }

        private ItemStack axe() {
            return axe;
        }

        private int axeSlot() {
            return axeSlot;
        }

        private ItemStack wood() {
            return wood;
        }

        private int woodSlot() {
            return woodSlot;
        }

        private boolean axeBroke() {
            return axeBroke;
        }

        private void setAxeBroke(boolean axeBroke) {
            this.axeBroke = axeBroke;
        }
    }
}
