package me.cescolone.vanillafixes;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.Locale;
import java.util.Map;

public final class VanillaFixesPlugin extends JavaPlugin {

    private BukkitTask campfireRestTask;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        registerConfiguredRecipes();
        startCampfireRest();
        getLogger().info("VanillaFixes enabled: configured recipes and Campfire Rest loaded.");
    }

    @Override
    public void onDisable() {
        if (campfireRestTask != null) {
            campfireRestTask.cancel();
        }
    }

    private void startCampfireRest() {
        ConfigurationSection section = getConfig().getConfigurationSection("campfire-rest");
        if (section == null || !section.getBoolean("enabled", true)) {
            getLogger().info("Campfire Rest is disabled in config.");
            return;
        }

        double radius = Math.max(1.0, section.getDouble("radius", 5.0));
        long period = Math.max(20L, section.getLong("scan-period-ticks", 40L));
        int effectDuration = Math.max(20, section.getInt("effect-duration-ticks", 80));
        int amplifier = Math.max(0, section.getInt("regeneration-amplifier", 0));
        boolean includeSoulCampfire = section.getBoolean("include-soul-campfire", true);

        campfireRestTask = new CampfireRestTask(
                this,
                radius,
                effectDuration,
                amplifier,
                includeSoulCampfire
        ).runTaskTimer(this, period, period);
    }

    private void registerConfiguredRecipes() {
        ConfigurationSection recipes = getConfig().getConfigurationSection("recipes");
        if (recipes == null) {
            getLogger().warning("Missing 'recipes' section in config.yml.");
            return;
        }

        for (String id : recipes.getKeys(false)) {
            ConfigurationSection recipeSection = recipes.getConfigurationSection(id);
            if (recipeSection != null) {
                registerRecipe(id, recipeSection);
            }
        }
    }

    private void registerRecipe(String id, ConfigurationSection section) {
        if (!section.getBoolean("enabled", true)) {
            getLogger().info("Recipe disabled in config: " + id);
            return;
        }

        Material resultMaterial = materialFrom(section.getString("result"));
        if (resultMaterial == null || resultMaterial.isAir()) {
            getLogger().warning("Invalid result for recipe '" + id + "'.");
            return;
        }

        int amount = Math.max(1, section.getInt("amount", 1));
        String[] shape = section.getStringList("shape").toArray(String[]::new);

        if (shape.length == 0 || shape.length > 3 || !hasUniformShape(shape)) {
            getLogger().warning("Invalid shape for recipe '" + id + "'.");
            return;
        }

        ConfigurationSection ingredients = section.getConfigurationSection("ingredients");
        if (ingredients == null) {
            getLogger().warning("Missing ingredients for recipe '" + id + "'.");
            return;
        }

        ShapedRecipe recipe = new ShapedRecipe(
                new NamespacedKey(this, normalizeKey(id)),
                new ItemStack(resultMaterial, amount)
        );
        recipe.shape(shape);

        for (Map.Entry<String, Object> entry : ingredients.getValues(false).entrySet()) {
            String symbol = entry.getKey();
            if (symbol.length() != 1) {
                getLogger().warning("Ingredient key must be one character in recipe '" + id + "'.");
                return;
            }

            Material ingredient = materialFrom(String.valueOf(entry.getValue()));
            if (ingredient == null || ingredient.isAir()) {
                getLogger().warning("Invalid ingredient in recipe '" + id + "': " + entry.getValue());
                return;
            }

            recipe.setIngredient(symbol.charAt(0), ingredient);
        }

        if (!Bukkit.addRecipe(recipe)) {
            getLogger().warning("Recipe could not be registered: " + id);
            return;
        }

        getLogger().info("Registered recipe: " + id + " -> " + resultMaterial);
    }

    private boolean hasUniformShape(String[] shape) {
        int width = shape[0].length();
        if (width == 0 || width > 3) {
            return false;
        }

        for (String row : shape) {
            if (row.length() != width) {
                return false;
            }
        }

        return true;
    }

    private Material materialFrom(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        return Material.matchMaterial(value.trim().toUpperCase(Locale.ROOT));
    }

    private String normalizeKey(String id) {
        return id.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9._-]", "_");
    }
}
