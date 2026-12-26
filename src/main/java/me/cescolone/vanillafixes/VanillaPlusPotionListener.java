package me.cescolone.vanillafixes;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.GameEvent;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.AreaEffectCloud;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Monster;
import org.bukkit.entity.Player;
import org.bukkit.entity.Raider;
import org.bukkit.entity.ThrownPotion;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.AreaEffectCloudApplyEvent;
import org.bukkit.event.entity.EntityTargetLivingEntityEvent;
import org.bukkit.event.entity.LingeringPotionSplashEvent;
import org.bukkit.event.entity.PotionSplashEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.event.world.GenericGameEvent;
import org.bukkit.inventory.BrewingRecipe;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.potion.PotionType;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class VanillaPlusPotionListener implements Listener {
    private static final int TICKS_PER_SECOND = 20;
    private static final double SPLASH_DURATION_MULTIPLIER = 0.75;
    private static final double LINGERING_DURATION_MULTIPLIER = 0.25;

    private final VanillaFixesPlugin plugin;
    private final NamespacedKey potionIdKey;
    private final NamespacedKey potionLevelKey;
    private final NamespacedKey potionExtendedKey;
    private final NamespacedKey cloudIdKey;
    private final NamespacedKey cloudLevelKey;
    private final NamespacedKey cloudExtendedKey;

    private final EnumMap<PotionKind, PotionSettings> settings =
            new EnumMap<>(PotionKind.class);
    private final Map<UUID, EnumMap<PotionKind, ActiveCustomEffect>> activeEffects =
            new HashMap<>();
    private final Set<NamespacedKey> registeredRecipeKeys = new HashSet<>();

    private BukkitTask activeEffectTask;
    private boolean enabled;
    private int scanPeriodTicks;
    private double isolationRadiusLevelOne;
    private double isolationRadiusLevelTwo;
    private double silenceRadiusLevelOne;
    private double silenceRadiusLevelTwo;

    public VanillaPlusPotionListener(VanillaFixesPlugin plugin) {
        this.plugin = plugin;
        potionIdKey = new NamespacedKey(plugin, "vanilla_plus_potion_id");
        potionLevelKey = new NamespacedKey(plugin, "vanilla_plus_potion_level");
        potionExtendedKey = new NamespacedKey(plugin, "vanilla_plus_potion_extended");
        cloudIdKey = new NamespacedKey(plugin, "vanilla_plus_cloud_potion_id");
        cloudLevelKey = new NamespacedKey(plugin, "vanilla_plus_cloud_potion_level");
        cloudExtendedKey = new NamespacedKey(plugin, "vanilla_plus_cloud_potion_extended");
    }

    public void reload() {
        stopTask();
        unregisterRecipes();
        activeEffects.clear();
        loadSettings();

        if (!enabled) {
            plugin.getLogger().info("Vanilla Plus potions are disabled in config.");
            return;
        }

        registerRecipes();
        activeEffectTask = Bukkit.getScheduler().runTaskTimer(
                plugin,
                this::tickActiveEffects,
                scanPeriodTicks,
                scanPeriodTicks
        );
    }

    public void shutdown() {
        stopTask();
        unregisterRecipes();
        activeEffects.clear();
    }

    private void loadSettings() {
        ConfigurationSection section =
                plugin.getConfig().getConfigurationSection("vanilla-plus-potions");

        enabled = section == null || section.getBoolean("enabled", true);
        scanPeriodTicks = section == null
                ? 10
                : Math.max(1, section.getInt("custom-effect-scan-period-ticks", 10));

        isolationRadiusLevelOne = section == null
                ? 8.0
                : Math.max(1.0, section.getDouble("isolation.radius-level-1", 8.0));
        isolationRadiusLevelTwo = section == null
                ? 16.0
                : Math.max(isolationRadiusLevelOne,
                section.getDouble("isolation.radius-level-2", 16.0));
        silenceRadiusLevelOne = section == null
                ? 8.0
                : Math.max(1.0, section.getDouble("silence.radius-level-1", 8.0));
        silenceRadiusLevelTwo = section == null
                ? 16.0
                : Math.max(silenceRadiusLevelOne,
                section.getDouble("silence.radius-level-2", 16.0));

        settings.clear();
        for (PotionKind kind : PotionKind.values()) {
            String path = "potions." + kind.id;
            boolean potionEnabled = section == null
                    || section.getBoolean(path + ".enabled", true);
            Material ingredient = kind.defaultIngredient;
            int levelOneDuration = kind.defaultLevelOneDuration;
            int levelTwoDuration = kind.defaultLevelTwoDuration;

            if (section != null) {
                String ingredientName = section.getString(path + ".ingredient");
                if (ingredientName != null) {
                    Material configured = Material.matchMaterial(ingredientName);
                    if (configured != null && !configured.isAir()) {
                        ingredient = configured;
                    } else {
                        plugin.getLogger().warning(
                                "Invalid ingredient for Vanilla Plus potion '" + kind.id
                                        + "': " + ingredientName
                        );
                    }
                }
                levelOneDuration = Math.max(20,
                        section.getInt(path + ".level-1-duration-ticks", levelOneDuration));
                levelTwoDuration = Math.max(20,
                        section.getInt(path + ".level-2-duration-ticks", levelTwoDuration));
            }

            settings.put(kind, new PotionSettings(
                    potionEnabled,
                    ingredient,
                    levelOneDuration,
                    levelTwoDuration
            ));
        }
    }

    private void registerRecipes() {
        for (PotionKind kind : PotionKind.values()) {
            PotionSettings potionSettings = settings.get(kind);
            if (potionSettings == null || !potionSettings.enabled) {
                continue;
            }

            ItemStack levelOne = potion(kind, 1, false, Material.POTION);
            ItemStack levelTwo = potion(kind, 2, false, Material.POTION);
            ItemStack levelOneExtended = potion(kind, 1, true, Material.POTION);
            ItemStack levelTwoExtended = potion(kind, 2, true, Material.POTION);

            registerBrewing(
                    kind.id + "_base",
                    levelOne,
                    awkwardPotion(),
                    potionSettings.ingredient
            );
            registerBrewing(
                    kind.id + "_level_two",
                    levelTwo,
                    levelOne,
                    Material.GLOWSTONE_DUST
            );
            registerBrewing(
                    kind.id + "_level_one_extended",
                    levelOneExtended,
                    levelOne,
                    Material.REDSTONE
            );
            registerBrewing(
                    kind.id + "_level_two_extended",
                    levelTwoExtended,
                    levelTwo,
                    Material.REDSTONE
            );
            registerBrewing(
                    kind.id + "_level_two_extended_upgrade",
                    levelTwoExtended,
                    levelOneExtended,
                    Material.GLOWSTONE_DUST
            );

            registerFormRecipes(kind, levelOne, false, "level_one");
            registerFormRecipes(kind, levelTwo, false, "level_two");
            registerFormRecipes(kind, levelOneExtended, true, "level_one_extended");
            registerFormRecipes(kind, levelTwoExtended, true, "level_two_extended");
        }
    }

    private void registerFormRecipes(
            PotionKind kind,
            ItemStack drinkable,
            boolean extended,
            String suffix
    ) {
        ItemStack splash = potion(kind, readLevel(drinkable), extended, Material.SPLASH_POTION);
        ItemStack lingering = potion(kind, readLevel(drinkable), extended, Material.LINGERING_POTION);

        registerBrewing(
                kind.id + "_" + suffix + "_splash",
                splash,
                drinkable,
                Material.GUNPOWDER
        );
        registerBrewing(
                kind.id + "_" + suffix + "_lingering",
                lingering,
                splash,
                Material.DRAGON_BREATH
        );
    }

    private void registerBrewing(
            String id,
            ItemStack result,
            ItemStack input,
            Material ingredient
    ) {
        NamespacedKey key = new NamespacedKey(plugin, "potion_" + id);
        BrewingRecipe recipe = new BrewingRecipe(
                key,
                result,
                new RecipeChoice.ExactChoice(input),
                new RecipeChoice.MaterialChoice(ingredient)
        );

        if (Bukkit.addRecipe(recipe)) {
            registeredRecipeKeys.add(key);
        } else {
            plugin.getLogger().warning("Could not register Vanilla Plus potion recipe: " + id);
        }
    }

    private ItemStack awkwardPotion() {
        ItemStack item = new ItemStack(Material.POTION);
        PotionMeta meta = (PotionMeta) item.getItemMeta();
        meta.setBasePotionType(PotionType.AWKWARD);
        item.setItemMeta(meta);
        return item;
    }

    private ItemStack potion(
            PotionKind kind,
            int level,
            boolean extended,
            Material material
    ) {
        PotionSettings potionSettings = settings.get(kind);
        ItemStack item = new ItemStack(material);
        PotionMeta meta = (PotionMeta) item.getItemMeta();
        meta.setBasePotionType(PotionType.WATER);
        meta.setDisplayName(
                Component.text(kind.displayName + " " + roman(level))
                        .decoration(TextDecoration.ITALIC, false)
        );
        meta.setColor(kind.color);

        PersistentDataContainer data = meta.getPersistentDataContainer();
        data.set(potionIdKey, PersistentDataType.STRING, kind.id);
        data.set(potionLevelKey, PersistentDataType.INTEGER, level);
        data.set(potionExtendedKey, PersistentDataType.BYTE, (byte) (extended ? 1 : 0));

        int duration = durationTicks(kind, level, extended);
        if (kind.vanillaEffectType != null) {
            meta.addCustomEffect(
                    new PotionEffect(
                            kind.vanillaEffectType,
                            duration,
                            level - 1,
                            false,
                            false,
                            true
                    ),
                    true
            );
        }

        item.setItemMeta(meta);
        return item;
    }

    private int readLevel(ItemStack item) {
        PotionInfo info = readPotion(item);
        return info == null ? 1 : info.level;
    }

    private PotionInfo readPotion(ItemStack item) {
        if (item == null || !isPotionMaterial(item.getType())
                || !item.hasItemMeta()) {
            return null;
        }

        ItemMeta itemMeta = item.getItemMeta();
        PersistentDataContainer data = itemMeta.getPersistentDataContainer();
        String id = data.get(potionIdKey, PersistentDataType.STRING);
        Integer level = data.get(potionLevelKey, PersistentDataType.INTEGER);
        Byte extendedValue = data.get(potionExtendedKey, PersistentDataType.BYTE);
        PotionKind kind = findKind(id);

        if (kind == null || level == null || level < 1 || level > 2) {
            return null;
        }

        boolean extended = extendedValue != null && extendedValue != 0;
        return new PotionInfo(kind, level, extended, item.getType());
    }

    private PotionKind findKind(String id) {
        if (id == null) {
            return null;
        }

        for (PotionKind kind : PotionKind.values()) {
            if (kind.id.equals(id)) {
                return kind;
            }
        }
        return null;
    }

    private boolean isPotionMaterial(Material material) {
        return material == Material.POTION
                || material == Material.SPLASH_POTION
                || material == Material.LINGERING_POTION;
    }

    private int durationTicks(PotionKind kind, int level, boolean extended) {
        PotionSettings potionSettings = settings.get(kind);
        if (potionSettings == null) {
            return 20;
        }

        int duration = level == 1
                ? potionSettings.levelOneDuration
                : potionSettings.levelTwoDuration;
        if (extended) {
            duration = (int) Math.round(duration * (8.0 / 3.0));
        }
        return Math.max(20, duration);
    }

    private int deliveryDuration(PotionInfo info) {
        int duration = durationTicks(info.kind, info.level, info.extended);
        if (info.material == Material.SPLASH_POTION) {
            return Math.max(1, (int) Math.floor(duration * SPLASH_DURATION_MULTIPLIER));
        }
        if (info.material == Material.LINGERING_POTION) {
            return Math.max(1, (int) Math.floor(duration * LINGERING_DURATION_MULTIPLIER));
        }
        return duration;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onConsume(PlayerItemConsumeEvent event) {
        PotionInfo info = readPotion(event.getItem());
        if (info == null || info.kind.vanillaEffectType != null) {
            return;
        }

        applyCustomEffect(event.getPlayer(), info.kind, info.level, deliveryDuration(info));
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onSplash(PotionSplashEvent event) {
        PotionInfo info = readPotion(event.getPotion().getItem());
        if (info == null || info.kind.vanillaEffectType != null) {
            return;
        }

        for (LivingEntity entity : event.getAffectedEntities()) {
            if (entity instanceof Player player) {
                int duration = (int) Math.floor(
                        deliveryDuration(info) * Math.max(0.0, event.getIntensity(entity))
                );
                applyCustomEffect(player, info.kind, info.level, Math.max(1, duration));
            }
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onLingering(LingeringPotionSplashEvent event) {
        if (!(event.getEntity() instanceof ThrownPotion thrownPotion)) {
            return;
        }

        PotionInfo info = readPotion(thrownPotion.getItem());
        if (info == null || info.kind.vanillaEffectType != null) {
            return;
        }

        AreaEffectCloud cloud = event.getAreaEffectCloud();
        PersistentDataContainer data = cloud.getPersistentDataContainer();
        data.set(cloudIdKey, PersistentDataType.STRING, info.kind.id);
        data.set(cloudLevelKey, PersistentDataType.INTEGER, info.level);
        data.set(cloudExtendedKey, PersistentDataType.BYTE, (byte) (info.extended ? 1 : 0));
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onCloudApply(AreaEffectCloudApplyEvent event) {
        PersistentDataContainer data = event.getEntity().getPersistentDataContainer();
        PotionKind kind = findKind(data.get(cloudIdKey, PersistentDataType.STRING));
        Integer level = data.get(cloudLevelKey, PersistentDataType.INTEGER);
        Byte extendedValue = data.get(cloudExtendedKey, PersistentDataType.BYTE);

        if (kind == null || level == null) {
            return;
        }

        boolean extended = extendedValue != null && extendedValue != 0;
        int duration = (int) Math.floor(
                durationTicks(kind, level, extended) * LINGERING_DURATION_MULTIPLIER
        );

        for (LivingEntity entity : event.getAffectedEntities()) {
            if (entity instanceof Player player) {
                applyCustomEffect(player, kind, level, Math.max(1, duration));
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onTarget(EntityTargetLivingEntityEvent event) {
        if (!(event.getTarget() instanceof Player player)
                || !(event.getEntity() instanceof Mob mob)
                || !isHostile(mob)) {
            return;
        }

        ActiveCustomEffect isolation = activeEffect(player, PotionKind.ISOLATION);
        if (isolation == null) {
            return;
        }

        double radius = isolation.level >= 2
                ? isolationRadiusLevelTwo
                : isolationRadiusLevelOne;
        if (mob.getWorld().equals(player.getWorld())
                && mob.getLocation().distanceSquared(player.getLocation()) <= radius * radius) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onGameEvent(GenericGameEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }

        ActiveCustomEffect silence = activeEffect(player, PotionKind.SILENCE);
        if (silence == null) {
            return;
        }

        double radius = silence.level >= 2
                ? silenceRadiusLevelTwo
                : silenceRadiusLevelOne;
        if (event.getLocation().getWorld() != null
                && event.getLocation().getWorld().equals(player.getWorld())
                && event.getLocation().distanceSquared(player.getLocation()) <= radius * radius) {
            event.setCancelled(true);
        }
    }

    private boolean isHostile(Mob mob) {
        return mob instanceof Monster || mob instanceof Raider;
    }

    private void applyCustomEffect(
            Player player,
            PotionKind kind,
            int level,
            int durationTicks
    ) {
        if (kind.vanillaEffectType != null) {
            return;
        }

        EnumMap<PotionKind, ActiveCustomEffect> playerEffects =
                activeEffects.computeIfAbsent(player.getUniqueId(),
                        ignored -> new EnumMap<>(PotionKind.class));
        ActiveCustomEffect current = playerEffects.get(kind);

        if (current == null) {
            playerEffects.put(kind, new ActiveCustomEffect(level, durationTicks));
        } else {
            current.level = Math.max(current.level, level);
            current.remainingTicks = Math.max(current.remainingTicks, durationTicks);
        }

        if (kind == PotionKind.ISOLATION && level >= 2) {
            clearHostileTargets(player, isolationRadiusLevelTwo);
        }
    }

    private void clearHostileTargets(Player player, double radius) {
        for (Entity entity : player.getNearbyEntities(radius, radius, radius)) {
            if (entity instanceof Mob mob
                    && isHostile(mob)
                    && mob.getTarget() != null
                    && mob.getTarget().getUniqueId().equals(player.getUniqueId())) {
                mob.setTarget(null);
            }
        }
    }

    private ActiveCustomEffect activeEffect(Player player, PotionKind kind) {
        EnumMap<PotionKind, ActiveCustomEffect> playerEffects =
                activeEffects.get(player.getUniqueId());
        return playerEffects == null ? null : playerEffects.get(kind);
    }

    private void tickActiveEffects() {
        Iterator<Map.Entry<UUID, EnumMap<PotionKind, ActiveCustomEffect>>> players =
                activeEffects.entrySet().iterator();

        while (players.hasNext()) {
            Map.Entry<UUID, EnumMap<PotionKind, ActiveCustomEffect>> playerEntry =
                    players.next();
            Player player = Bukkit.getPlayer(playerEntry.getKey());
            if (player == null || !player.isOnline()) {
                players.remove();
                continue;
            }

            Iterator<Map.Entry<PotionKind, ActiveCustomEffect>> effects =
                    playerEntry.getValue().entrySet().iterator();
            while (effects.hasNext()) {
                Map.Entry<PotionKind, ActiveCustomEffect> effect = effects.next();
                effect.getValue().remainingTicks -= scanPeriodTicks;
                if (effect.getValue().remainingTicks <= 0) {
                    effects.remove();
                }
            }

            if (playerEntry.getValue().isEmpty()) {
                players.remove();
            }
        }
    }

    private void stopTask() {
        if (activeEffectTask != null) {
            activeEffectTask.cancel();
            activeEffectTask = null;
        }
    }

    private void unregisterRecipes() {
        for (NamespacedKey key : registeredRecipeKeys) {
            Bukkit.removeRecipe(key);
        }
        registeredRecipeKeys.clear();
    }

    private String roman(int level) {
        return level == 2 ? "II" : "I";
    }

    private record PotionInfo(
            PotionKind kind,
            int level,
            boolean extended,
            Material material
    ) {
    }

    private record PotionSettings(
            boolean enabled,
            Material ingredient,
            int levelOneDuration,
            int levelTwoDuration
    ) {
    }

    private static final class ActiveCustomEffect {
        private int level;
        private int remainingTicks;

        private ActiveCustomEffect(int level, int remainingTicks) {
            this.level = level;
            this.remainingTicks = remainingTicks;
        }
    }

    private enum PotionKind {
        HASTE(
                "haste",
                "Pozione della Fretta",
                Material.SUGAR,
                PotionEffectType.HASTE,
                Color.fromRGB(255, 220, 80),
                3600,
                1800
        ),
        ISOLATION(
                "isolation",
                "Pozione dell'Isolamento",
                Material.OBSIDIAN,
                null,
                Color.fromRGB(45, 45, 65),
                3600,
                1800
        ),
        SILENCE(
                "silence",
                "Pozione del Silenzio",
                Material.ECHO_SHARD,
                null,
                Color.fromRGB(70, 125, 140),
                3600,
                1800
        ),
        LUCK(
                "luck",
                "Pozione della Fortuna migliorata",
                Material.RABBIT_FOOT,
                PotionEffectType.LUCK,
                Color.fromRGB(100, 220, 100),
                3600,
                1800
        );

        private final String id;
        private final String displayName;
        private final Material defaultIngredient;
        private final PotionEffectType vanillaEffectType;
        private final Color color;
        private final int defaultLevelOneDuration;
        private final int defaultLevelTwoDuration;

        PotionKind(
                String id,
                String displayName,
                Material defaultIngredient,
                PotionEffectType vanillaEffectType,
                Color color,
                int defaultLevelOneDuration,
                int defaultLevelTwoDuration
        ) {
            this.id = id;
            this.displayName = displayName;
            this.defaultIngredient = defaultIngredient;
            this.vanillaEffectType = vanillaEffectType;
            this.color = color;
            this.defaultLevelOneDuration = defaultLevelOneDuration;
            this.defaultLevelTwoDuration = defaultLevelTwoDuration;
        }
    }
}
