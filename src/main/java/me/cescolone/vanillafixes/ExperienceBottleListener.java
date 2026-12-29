package me.cescolone.vanillafixes;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ExpBottleEvent;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Increases the reward of the vanilla Bottle o' Enchanting without replacing
 * the item, projectile, particles or experience-orb behavior.
 */
public final class ExperienceBottleListener implements Listener {

    private final VanillaFixesPlugin plugin;
    private boolean enabled;
    private int minimumExperience;
    private int maximumExperience;

    public ExperienceBottleListener(VanillaFixesPlugin plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        enabled = plugin.getConfig().getBoolean("experience-bottle.enabled", true);
        minimumExperience = Math.max(1,
                plugin.getConfig().getInt("experience-bottle.minimum-experience", 16));
        maximumExperience = Math.max(minimumExperience,
                plugin.getConfig().getInt("experience-bottle.maximum-experience", 32));
    }

    public void shutdown() {
        // No scheduled task or persistent state.
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onExperienceBottle(ExpBottleEvent event) {
        if (!enabled) {
            return;
        }

        int experience = ThreadLocalRandom.current()
                .nextInt(minimumExperience, maximumExperience + 1);
        event.setExperience(experience);
    }
}
