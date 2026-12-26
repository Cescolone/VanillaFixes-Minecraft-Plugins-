package me.cescolone.vanillafixes;

import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.MusicInstrumentMeta;

public final class GoatHornGroupListener implements Listener {

    private final VanillaFixesPlugin plugin;
    private boolean enabled;
    private double radiusSquared;
    private float volume;
    private float pitch;
    private int cooldownTicks;

    public GoatHornGroupListener(VanillaFixesPlugin plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        ConfigurationSection section = plugin.getConfig().getConfigurationSection("goat-horn-group");
        if (section == null) {
            enabled = false;
            plugin.getLogger().warning("Missing 'goat-horn-group' section in config.yml.");
            return;
        }

        enabled = section.getBoolean("enabled", true);
        double radius = Math.max(1.0, section.getDouble("radius", 32.0));
        radiusSquared = radius * radius;
        volume = (float) Math.max(0.1, section.getDouble("volume", 2.0));
        pitch = (float) Math.max(0.1, section.getDouble("pitch", 1.0));
        cooldownTicks = Math.max(0, section.getInt("cooldown-ticks", 140));
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (!enabled
                || !event.hasItem()
                || event.getItem() == null
                || event.getItem().getType() != Material.GOAT_HORN) {
            return;
        }

        switch (event.getAction()) {
            case RIGHT_CLICK_AIR, RIGHT_CLICK_BLOCK -> {
                Player source = event.getPlayer();
                if (source.hasCooldown(Material.GOAT_HORN)) {
                    event.setCancelled(true);
                    return;
                }

                event.setCancelled(true);
                source.setCooldown(Material.GOAT_HORN, cooldownTicks);
                broadcastHorn(source, getHornSound(event.getItem()));
            }
            default -> {
                // Left clicks and physical interactions do not use a goat horn.
            }
        }
    }

    private void broadcastHorn(Player source, Sound sound) {
        for (Player recipient : source.getWorld().getPlayers()) {
            if (recipient.getLocation().distanceSquared(source.getLocation()) <= radiusSquared) {
                recipient.playSound(
                        source.getLocation(),
                        sound,
                        SoundCategory.RECORDS,
                        volume,
                        pitch
                );
            }
        }
    }

    private Sound getHornSound(ItemStack item) {
        ItemMeta meta = item.getItemMeta();
        if (meta instanceof MusicInstrumentMeta instrumentMeta
                && instrumentMeta.getInstrument() != null
                && instrumentMeta.getInstrument().getSound() != null) {
            return instrumentMeta.getInstrument().getSound();
        }

        return Sound.ITEM_GOAT_HORN_SOUND_0;
    }
}
