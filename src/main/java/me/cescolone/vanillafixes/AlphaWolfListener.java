package me.cescolone.vanillafixes;

import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Wolf;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityTargetLivingEntityEvent;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

public final class AlphaWolfListener implements Listener {
    private final VanillaFixesPlugin plugin;
    private final NamespacedKey alphaKey;

    private boolean enabled;
    private double naturalSpawnChance;
    private double scale;
    private double maxHealth;
    private double attackDamage;
    private double packRadius;
    private boolean showName;
    private String customName;

    public AlphaWolfListener(VanillaFixesPlugin plugin) {
        this.plugin = plugin;
        this.alphaKey = new NamespacedKey(plugin, "alpha_wolf");
    }

    public void reload() {
        ConfigurationSection section = plugin.getConfig().getConfigurationSection("alpha-wolf");
        enabled = section == null || section.getBoolean("enabled", true);
        naturalSpawnChance = section == null
                ? 0.05
                : clamp(section.getDouble("natural-spawn-chance", 0.05), 0.0, 1.0);
        scale = section == null
                ? 1.20
                : Math.max(1.0, section.getDouble("scale", 1.20));
        maxHealth = section == null
                ? 20.0
                : Math.max(1.0, section.getDouble("max-health", 20.0));
        attackDamage = section == null
                ? 6.0
                : Math.max(0.0, section.getDouble("attack-damage", 6.0));
        packRadius = section == null
                ? 12.0
                : Math.max(1.0, section.getDouble("pack-radius", 12.0));
        showName = section == null || section.getBoolean("show-name", true);
        customName = section == null
                ? "Lupo Alfa"
                : section.getString("custom-name", "Lupo Alfa");

        if (customName == null || customName.isBlank()) {
            customName = "Lupo Alfa";
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onNaturalWolfSpawn(CreatureSpawnEvent event) {
        if (!enabled
                || event.getSpawnReason() != CreatureSpawnEvent.SpawnReason.NATURAL
                || !(event.getEntity() instanceof Wolf wolf)
                || isAlpha(wolf)
                || Math.random() > naturalSpawnChance) {
            return;
        }

        applyAlphaAttributes(wolf);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onAlphaTarget(EntityTargetLivingEntityEvent event) {
        if (!enabled
                || !(event.getEntity() instanceof Wolf alpha)
                || !isAlpha(alpha)
                || !(event.getTarget() instanceof LivingEntity target)) {
            return;
        }

        for (Entity entity : alpha.getNearbyEntities(packRadius, packRadius, packRadius)) {
            if (!(entity instanceof Wolf packMember)
                    || packMember.equals(alpha)
                    || packMember.isTamed()
                    || packMember.isSitting()
                    || packMember.isDead()) {
                continue;
            }

            packMember.setTarget(target);
            packMember.setAngry(true);
        }
    }

    private void applyAlphaAttributes(Wolf wolf) {
        PersistentDataContainer data = wolf.getPersistentDataContainer();
        data.set(alphaKey, PersistentDataType.BYTE, (byte) 1);

        wolf.setCustomName(customName);
        wolf.setCustomNameVisible(showName);
        wolf.setPersistent(true);

        setAttribute(wolf, Attribute.SCALE, scale);
        setAttribute(wolf, Attribute.MAX_HEALTH, maxHealth);
        setAttribute(wolf, Attribute.ATTACK_DAMAGE, attackDamage);
        wolf.setHealth(maxHealth);
    }

    private boolean isAlpha(Wolf wolf) {
        return wolf.getPersistentDataContainer().has(alphaKey, PersistentDataType.BYTE);
    }

    private void setAttribute(Wolf wolf, Attribute attribute, double value) {
        AttributeInstance instance = wolf.getAttribute(attribute);
        if (instance != null) {
            instance.setBaseValue(value);
        } else {
            plugin.getLogger().warning(
                    "Wolf does not expose attribute " + attribute.getKey()
            );
        }
    }

    private double clamp(double value, double minimum, double maximum) {
        return Math.max(minimum, Math.min(maximum, value));
    }
}
