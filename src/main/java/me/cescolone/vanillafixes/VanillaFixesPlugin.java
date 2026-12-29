package me.cescolone.vanillafixes;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class VanillaFixesPlugin extends JavaPlugin {

    private static final Set<String> VANILLA_RECIPE_IDS = Set.of("saddle", "name_tag", "name-tag");
    private final Set<NamespacedKey> registeredRecipeKeys = new HashSet<>();
    private BukkitTask campfireRestTask;
    private GoatHornGroupListener goatHornGroupListener;
    private DoubleDoorGateListener doubleDoorGateListener;
    private SmartBundleListener smartBundleListener;
    private UniversalBetterTowingListener universalBetterTowingListener;
    private MountSyncListener mountSyncListener;
    private MinecartCouplingListener minecartCouplingListener;
    private LeashChainPhysicsListener leashChainPhysicsListener;
    private DualMountListener dualMountListener;
    private PortalConvoyListener portalConvoyListener;
    private LeashPersistenceListener leashPersistenceListener;
    private LeashRecoveryListener leashRecoveryListener;
    private FletchingTableListener fletchingTableListener;
    private VanillaPlusPotionListener vanillaPlusPotionListener;
    private AlphaWolfListener alphaWolfListener;
    private DolphinNavigatorListener dolphinNavigatorListener;
    private BeePollinationListener beePollinationListener;
    private BatEcholocationListener batEcholocationListener;
    private PolarBearFamiliesListener polarBearFamiliesListener;
    private BearFishingExpeditionListener bearFishingExpeditionListener;
    private StrayHunterBehaviorListener strayHunterBehaviorListener;
    private PhantomRoostListener phantomRoostListener;
    private HoglinHerdsListener hoglinHerdsListener;
    private ParrotSentinelListener parrotSentinelListener;
    private RealWagonPrototypeManager realWagonPrototypeManager;
    private RealWagonPrototypeListener realWagonPrototypeListener;
    private AllayLogisticsListener allayLogisticsListener;
    private StrippedWoodCraftingListener strippedWoodCraftingListener;
    private ElytraThermalsListener elytraThermalsListener;
    private ClimbableChainListener climbableChainListener;
    private WolfArmorEnchantingListener wolfArmorEnchantingListener;
    private ExperienceBottleListener experienceBottleListener;
    private GrizzlyBearListener grizzlyBearListener;
    private HappyGhastEnhancementListener happyGhastEnhancementListener;
    private CopperGolemLogisticsPlusListener copperGolemLogisticsPlusListener;
    private AuroraListener auroraListener;
    private SailingBoatListener sailingBoatListener;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        realWagonPrototypeManager = new RealWagonPrototypeManager(this);
        realWagonPrototypeListener = new RealWagonPrototypeListener(this, realWagonPrototypeManager);
        getServer().getPluginManager().registerEvents(realWagonPrototypeListener, this);
        allayLogisticsListener = new AllayLogisticsListener(this);
        getServer().getPluginManager().registerEvents(allayLogisticsListener, this);
        strippedWoodCraftingListener = new StrippedWoodCraftingListener(this);
        getServer().getPluginManager().registerEvents(strippedWoodCraftingListener, this);
        elytraThermalsListener = new ElytraThermalsListener(this);
        getServer().getPluginManager().registerEvents(elytraThermalsListener, this);
        climbableChainListener = new ClimbableChainListener(this);
        getServer().getPluginManager().registerEvents(climbableChainListener, this);
        wolfArmorEnchantingListener = new WolfArmorEnchantingListener(this);
        getServer().getPluginManager().registerEvents(wolfArmorEnchantingListener, this);
        experienceBottleListener = new ExperienceBottleListener(this);
        getServer().getPluginManager().registerEvents(experienceBottleListener, this);
        grizzlyBearListener = new GrizzlyBearListener(this);
        getServer().getPluginManager().registerEvents(grizzlyBearListener, this);
        happyGhastEnhancementListener = new HappyGhastEnhancementListener(this);
        getServer().getPluginManager().registerEvents(happyGhastEnhancementListener, this);
        copperGolemLogisticsPlusListener = new CopperGolemLogisticsPlusListener(this);
        getServer().getPluginManager().registerEvents(copperGolemLogisticsPlusListener, this);
        auroraListener = new AuroraListener(this);
        sailingBoatListener = new SailingBoatListener(this);
        getServer().getPluginManager().registerEvents(sailingBoatListener, this);
        registerVanillaFixesCommand();
        goatHornGroupListener = new GoatHornGroupListener(this);
        getServer().getPluginManager().registerEvents(goatHornGroupListener, this);
        doubleDoorGateListener = new DoubleDoorGateListener(this);
        getServer().getPluginManager().registerEvents(doubleDoorGateListener, this);
        smartBundleListener = new SmartBundleListener(this);
        getServer().getPluginManager().registerEvents(smartBundleListener, this);
        universalBetterTowingListener = new UniversalBetterTowingListener(this);
        getServer().getPluginManager().registerEvents(universalBetterTowingListener, this);
        mountSyncListener = new MountSyncListener(this);
        getServer().getPluginManager().registerEvents(mountSyncListener, this);
        minecartCouplingListener = new MinecartCouplingListener(this);
        getServer().getPluginManager().registerEvents(minecartCouplingListener, this);
        leashChainPhysicsListener = new LeashChainPhysicsListener(this);
        getServer().getPluginManager().registerEvents(leashChainPhysicsListener, this);
        dualMountListener = new DualMountListener(this);
        getServer().getPluginManager().registerEvents(dualMountListener, this);
        portalConvoyListener = new PortalConvoyListener(this);
        getServer().getPluginManager().registerEvents(portalConvoyListener, this);
        leashPersistenceListener = new LeashPersistenceListener(this);
        getServer().getPluginManager().registerEvents(leashPersistenceListener, this);
        leashRecoveryListener = new LeashRecoveryListener(this);
        getServer().getPluginManager().registerEvents(leashRecoveryListener, this);
        fletchingTableListener = new FletchingTableListener(this);
        getServer().getPluginManager().registerEvents(fletchingTableListener, this);
        vanillaPlusPotionListener = new VanillaPlusPotionListener(this);
        getServer().getPluginManager().registerEvents(vanillaPlusPotionListener, this);
        alphaWolfListener = new AlphaWolfListener(this);
        getServer().getPluginManager().registerEvents(alphaWolfListener, this);
        dolphinNavigatorListener = new DolphinNavigatorListener(this);
        getServer().getPluginManager().registerEvents(dolphinNavigatorListener, this);
        beePollinationListener = new BeePollinationListener(this);
        getServer().getPluginManager().registerEvents(beePollinationListener, this);
        batEcholocationListener = new BatEcholocationListener(this);
        polarBearFamiliesListener = new PolarBearFamiliesListener(this);
        getServer().getPluginManager().registerEvents(polarBearFamiliesListener, this);
        bearFishingExpeditionListener = new BearFishingExpeditionListener(this);
        getServer().getPluginManager().registerEvents(bearFishingExpeditionListener, this);
        strayHunterBehaviorListener = new StrayHunterBehaviorListener(this);
        getServer().getPluginManager().registerEvents(strayHunterBehaviorListener, this);
        phantomRoostListener = new PhantomRoostListener(this);
        getServer().getPluginManager().registerEvents(phantomRoostListener, this);
        hoglinHerdsListener = new HoglinHerdsListener(this);
        getServer().getPluginManager().registerEvents(hoglinHerdsListener, this);
        parrotSentinelListener = new ParrotSentinelListener(this);
        reloadPluginConfiguration();
        getLogger().info("VanillaFixes enabled.");
    }

    @Override
    public void onDisable() {
        if (leashChainPhysicsListener != null) {
            leashChainPhysicsListener.shutdown();
        }
        if (minecartCouplingListener != null) {
            minecartCouplingListener.shutdown();
        }
        if (mountSyncListener != null) {
            mountSyncListener.shutdown();
        }
        if (leashPersistenceListener != null) {
            leashPersistenceListener.shutdown();
        }
        if (vanillaPlusPotionListener != null) {
            vanillaPlusPotionListener.shutdown();
        }
        if (dolphinNavigatorListener != null) {
            dolphinNavigatorListener.shutdown();
        }
        if (beePollinationListener != null) {
            beePollinationListener.shutdown();
        }
        if (batEcholocationListener != null) {
            batEcholocationListener.shutdown();
        }
        if (polarBearFamiliesListener != null) {
            polarBearFamiliesListener.shutdown();
        }
        if (bearFishingExpeditionListener != null) {
            bearFishingExpeditionListener.shutdown();
        }
        if (strayHunterBehaviorListener != null) {
            strayHunterBehaviorListener.shutdown();
        }
        if (phantomRoostListener != null) {
            phantomRoostListener.shutdown();
        }
        if (hoglinHerdsListener != null) {
            hoglinHerdsListener.shutdown();
        }
        if (parrotSentinelListener != null) {
            parrotSentinelListener.shutdown();
        }
        if (realWagonPrototypeManager != null) {
            realWagonPrototypeManager.shutdown();
        }
        if (allayLogisticsListener != null) {
            allayLogisticsListener.shutdown();
        }
        if (strippedWoodCraftingListener != null) {
            strippedWoodCraftingListener.shutdown();
        }
        if (elytraThermalsListener != null) {
            elytraThermalsListener.shutdown();
        }
        if (climbableChainListener != null) {
            climbableChainListener.shutdown();
        }
        if (wolfArmorEnchantingListener != null) {
            wolfArmorEnchantingListener.shutdown();
        }
        if (experienceBottleListener != null) {
            experienceBottleListener.shutdown();
        }
        if (grizzlyBearListener != null) {
            grizzlyBearListener.shutdown();
        }
        if (happyGhastEnhancementListener != null) {
            happyGhastEnhancementListener.shutdown();
        }
        if (copperGolemLogisticsPlusListener != null) {
            copperGolemLogisticsPlusListener.shutdown();
        }
        if (auroraListener != null) {
            auroraListener.shutdown();
        }
        if (sailingBoatListener != null) {
            sailingBoatListener.shutdown();
        }
        stopCampfireRest();
        unregisterRecipes();
    }

    public void reloadPluginConfiguration() {
        reloadConfig();
        unregisterRecipes();
        registerConfiguredRecipes();
        restartCampfireRest();
        if (goatHornGroupListener != null) {
            goatHornGroupListener.reload();
        }
        if (doubleDoorGateListener != null) {
            doubleDoorGateListener.reload();
        }
        if (smartBundleListener != null) {
            smartBundleListener.reload();
        }
        if (universalBetterTowingListener != null) {
            universalBetterTowingListener.reload();
        }
        if (mountSyncListener != null) {
            mountSyncListener.reload();
        }
        if (minecartCouplingListener != null) {
            minecartCouplingListener.reload();
        }
        if (leashChainPhysicsListener != null) {
            leashChainPhysicsListener.reload();
        }
        if (dualMountListener != null) {
            dualMountListener.reload();
        }
        if (portalConvoyListener != null) {
            portalConvoyListener.reload();
        }
        if (leashPersistenceListener != null) {
            leashPersistenceListener.reload();
        }
        if (leashRecoveryListener != null) {
            leashRecoveryListener.reload();
        }
        if (fletchingTableListener != null) {
            fletchingTableListener.reload();
        }
        if (vanillaPlusPotionListener != null) {
            vanillaPlusPotionListener.reload();
        }
        if (alphaWolfListener != null) {
            alphaWolfListener.reload();
        }
        if (dolphinNavigatorListener != null) {
            dolphinNavigatorListener.reload();
        }
        if (beePollinationListener != null) {
            beePollinationListener.reload();
        }
        if (batEcholocationListener != null) {
            batEcholocationListener.reload();
        }
        if (polarBearFamiliesListener != null) {
            polarBearFamiliesListener.reload();
        }
        if (bearFishingExpeditionListener != null) {
            bearFishingExpeditionListener.reload();
        }
        if (strayHunterBehaviorListener != null) {
            strayHunterBehaviorListener.reload();
        }
        if (phantomRoostListener != null) {
            phantomRoostListener.reload();
        }
        if (hoglinHerdsListener != null) {
            hoglinHerdsListener.reload();
        }
        if (parrotSentinelListener != null) {
            parrotSentinelListener.reload();
        }
        if (realWagonPrototypeManager != null) {
            realWagonPrototypeManager.reload();
        }
        if (allayLogisticsListener != null) {
            allayLogisticsListener.reload();
        }
        if (strippedWoodCraftingListener != null) {
            strippedWoodCraftingListener.reload();
        }
        if (elytraThermalsListener != null) {
            elytraThermalsListener.reload();
        }
        if (climbableChainListener != null) {
            climbableChainListener.reload();
        }
        if (wolfArmorEnchantingListener != null) {
            wolfArmorEnchantingListener.reload();
        }
        if (experienceBottleListener != null) {
            experienceBottleListener.reload();
        }
        if (grizzlyBearListener != null) {
            grizzlyBearListener.reload();
        }
        if (happyGhastEnhancementListener != null) {
            happyGhastEnhancementListener.reload();
        }
        if (copperGolemLogisticsPlusListener != null) {
            copperGolemLogisticsPlusListener.reload();
        }
        if (auroraListener != null) {
            auroraListener.reload();
        }
        if (sailingBoatListener != null) {
            sailingBoatListener.reload();
        }
    }

    public LeashPersistenceListener getLeashPersistenceListener() {

        return leashPersistenceListener;
    }

    public RealWagonPrototypeManager getRealWagonPrototypeManager() {
        return realWagonPrototypeManager;
    }

    public DolphinNavigatorListener getDolphinNavigatorListener() {
        return dolphinNavigatorListener;
    }

    public PhantomRoostListener getPhantomRoostListener() {
        return phantomRoostListener;
    }

    public GrizzlyBearListener getGrizzlyBearListener() {
        return grizzlyBearListener;
    }

    private void registerVanillaFixesCommand() {
        VanillaFixesCommand command = new VanillaFixesCommand(this);
        if (getCommand("vanillafixes") == null) {
            getLogger().severe("Command 'vanillafixes' is missing from plugin.yml.");
            return;
        }

        getCommand("vanillafixes").setExecutor(command);
        getCommand("vanillafixes").setTabCompleter(command);
    }

    private void restartCampfireRest() {
        stopCampfireRest();

        ConfigurationSection section = getConfig().getConfigurationSection("campfire-rest");
        if (section == null || !section.getBoolean("enabled", true)) {
            getLogger().info("Campfire Rest is disabled in config.");
            return;
        }

        double radius = Math.max(1.0, section.getDouble("radius", 5.0));
        long period = Math.max(20L, section.getLong("scan-period-ticks", 40L));
        int effectDuration = Math.max((int) Math.min(Integer.MAX_VALUE, period * 2L),
                section.getInt("effect-duration-ticks", 80));
        int amplifier = Math.max(0, section.getInt("regeneration-amplifier", 0));
        boolean includeSoulCampfire = section.getBoolean("include-soul-campfire", true);

        campfireRestTask = new CampfireRestTask(
                radius,
                effectDuration,
                amplifier,
                includeSoulCampfire
        ).runTaskTimer(this, period, period);
    }

    private void stopCampfireRest() {
        if (campfireRestTask != null) {
            campfireRestTask.cancel();
            campfireRestTask = null;
        }
    }

    private void unregisterRecipes() {
        for (NamespacedKey key : registeredRecipeKeys) {
            Bukkit.removeRecipe(key);
        }
        registeredRecipeKeys.clear();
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
        String normalizedId = normalizeKey(id);
        if (VANILLA_RECIPE_IDS.contains(normalizedId)) {
            getLogger().info("Skipping recipe already provided by vanilla: " + id);
            return;
        }

        if (!section.getBoolean("enabled", true)) {
            getLogger().info("Recipe disabled in config: " + id);
            return;
        }

        Material resultMaterial = materialFrom(section.getString("result"));
        if (resultMaterial == null || resultMaterial.isAir()) {
            getLogger().warning("Invalid result for recipe '" + id + "'.");
            return;
        }

        int amount = Math.max(1, Math.min(
                section.getInt("amount", 1),
                resultMaterial.getMaxStackSize()
        ));
        String[] shape = section.getStringList("shape").toArray(String[]::new);

        if (shape.length == 0 || shape.length > 3 || !hasUniformShape(shape)) {
            getLogger().warning("Invalid shape for recipe '" + id + "'.");
            return;
        }

        ConfigurationSection ingredients = section.getConfigurationSection("ingredients");
        if (ingredients == null || !hasValidIngredients(id, shape, ingredients)) {
            return;
        }

        NamespacedKey key = new NamespacedKey(this, normalizedId);
        ShapedRecipe recipe = new ShapedRecipe(key, new ItemStack(resultMaterial, amount));
        recipe.shape(shape);

        for (Map.Entry<String, Object> entry : ingredients.getValues(false).entrySet()) {
            Material ingredient = materialFrom(String.valueOf(entry.getValue()));
            if (ingredient != null && !ingredient.isAir()) {
                recipe.setIngredient(entry.getKey().charAt(0), ingredient);
            }
        }

        if (!Bukkit.addRecipe(recipe)) {
            getLogger().warning("Recipe could not be registered: " + id);
            return;
        }

        registeredRecipeKeys.add(key);
        getLogger().info("Registered recipe: " + id + " -> " + resultMaterial);
    }

    private boolean hasValidIngredients(
            String id,
            String[] shape,
            ConfigurationSection ingredients
    ) {
        Set<Character> symbolsInShape = new HashSet<>();
        for (String row : shape) {
            for (char symbol : row.toCharArray()) {
                if (symbol != ' ') {
                    symbolsInShape.add(symbol);
                }
            }
        }

        for (String key : ingredients.getKeys(false)) {
            if (key.length() != 1 || !symbolsInShape.contains(key.charAt(0))) {
                getLogger().warning("Unused or invalid ingredient key in recipe '" + id + "': " + key);
                return false;
            }

            Material ingredient = materialFrom(ingredients.getString(key));
            if (ingredient == null || ingredient.isAir()) {
                getLogger().warning("Invalid ingredient in recipe '" + id + "': " + ingredients.getString(key));
                return false;
            }
        }

        for (char symbol : symbolsInShape) {
            if (!ingredients.contains(String.valueOf(symbol))) {
                getLogger().warning("Missing ingredient for symbol '" + symbol + "' in recipe '" + id + "'.");
                return false;
            }
        }

        return true;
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
        String key = id.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9._-]", "_");
        return key.isBlank() ? "recipe" : key;
    }
}
