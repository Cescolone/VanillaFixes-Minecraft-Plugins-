package me.cescolone.vanillafixes;

import io.papermc.paper.entity.Leashable;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Boat;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.vehicle.VehicleDestroyEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.EulerAngle;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Experimental crossplay-first sailing for boats and chest boats.
 * Wind particles are sent directly to the boat's player passengers only.
 */
public final class SailingBoatListener implements Listener {

    private static final String SAIL_TAG = "vanillafixes_sailing_boat_sail";

    private final VanillaFixesPlugin plugin;
    private final org.bukkit.NamespacedKey sailMaterialKey;
    private final Map<UUID, UUID> sailVisuals = new HashMap<>();
    private final Map<UUID, WindState> winds = new HashMap<>();
    private BukkitTask task;
    private long tickCounter;

    private boolean enabled;
    private boolean requireSneak;
    private boolean consumeBanner;
    private boolean visualSail;
    private long scanPeriodTicks;
    private long windChangePeriodTicks;
    private long particlePeriodTicks;
    private int particleCount;
    private double clearWeatherMultiplier;
    private double rainMultiplier;
    private double thunderMultiplier;
    private double tailwindBoost;
    private double headwindPenalty;
    private double windForce;
    private double maxSpeed;

    public SailingBoatListener(VanillaFixesPlugin plugin) {
        this.plugin = plugin;
        this.sailMaterialKey = new org.bukkit.NamespacedKey(plugin, "sail_material");
    }

    public void reload() {
        shutdown();

        org.bukkit.configuration.ConfigurationSection section =
                plugin.getConfig().getConfigurationSection("sailing-boats");
        if (section == null) {
            enabled = false;
            plugin.getLogger().warning("Missing 'sailing-boats' section in config.yml.");
            return;
        }

        enabled = section.getBoolean("enabled", true);
        requireSneak = section.getBoolean("require-sneak-to-attach", true);
        consumeBanner = section.getBoolean("consume-banner", true);
        visualSail = section.getBoolean("visual-sail", true);
        scanPeriodTicks = Math.max(1L, section.getLong("scan-period-ticks", 1L));
        windChangePeriodTicks = Math.max(40L, section.getLong("wind-change-period-ticks", 600L));
        particlePeriodTicks = Math.max(1L, section.getLong("particle-period-ticks", 4L));
        particleCount = Math.max(1, Math.min(12, section.getInt("particle-count", 5)));
        clearWeatherMultiplier = clamp(section.getDouble("clear-weather-multiplier", 1.0), 0.5, 1.5);
        rainMultiplier = clamp(section.getDouble("rain-multiplier", 1.12), 0.5, 1.8);
        thunderMultiplier = clamp(section.getDouble("thunder-multiplier", 1.22), 0.5, 2.0);
        tailwindBoost = clamp(section.getDouble("tailwind-boost", 0.24), 0.0, 0.8);
        headwindPenalty = clamp(section.getDouble("headwind-penalty", 0.18), 0.0, 0.8);
        windForce = clamp(section.getDouble("wind-force", 0.004), 0.0, 0.03);
        maxSpeed = clamp(section.getDouble("max-speed", 1.10), 0.2, 2.0);

        if (enabled) {
            task = Bukkit.getScheduler().runTaskTimer(
                    plugin,
                    this::tick,
                    scanPeriodTicks,
                    scanPeriodTicks
            );
        }
    }

    public void shutdown() {
        if (task != null) {
            task.cancel();
            task = null;
        }
        for (UUID visualId : new ArrayList<>(sailVisuals.values())) {
            removeVisual(visualId);
        }
        sailVisuals.clear();
        winds.clear();
        tickCounter = 0L;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBoatUse(PlayerInteractEntityEvent event) {
        if (!enabled
                || event.getHand() != EquipmentSlot.HAND
                || !(event.getRightClicked() instanceof Boat boat)
                || (requireSneak && !event.getPlayer().isSneaking())) {
            return;
        }

        Player player = event.getPlayer();
        ItemStack held = player.getInventory().getItemInMainHand();
        if (isBanner(held)) {
            event.setCancelled(true);
            if (hasSail(boat)) {
                player.sendActionBar(ChatColor.YELLOW + "Questa barca ha già una vela.");
                return;
            }
            attachSail(boat, held);
            if (consumeBanner && player.getGameMode() != org.bukkit.GameMode.CREATIVE) {
                held.setAmount(held.getAmount() - 1);
            }
            player.sendActionBar(ChatColor.AQUA
                    + "Vela montata: le particelle seguiranno il vento solo per i passeggeri.");
            return;
        }

        if (held == null || held.getType().isAir()) {
            String materialName = sailMaterial(boat);
            if (materialName == null) {
                return;
            }
            event.setCancelled(true);
            detachSail(boat, player);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBoatDestroy(VehicleDestroyEvent event) {
        if (event.getVehicle() instanceof Boat boat && hasSail(boat)) {
            dropSail(boat);
            removeSailData(boat);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onSailVisualDamage(EntityDamageEvent event) {
        if (event.getEntity() instanceof ArmorStand stand
                && stand.getScoreboardTags().contains(SAIL_TAG)) {
            event.setCancelled(true);
        }
    }

    private void tick() {
        tickCounter += scanPeriodTicks;
        for (World world : Bukkit.getWorlds()) {
            WindState wind = windFor(world);
            for (Boat boat : world.getEntitiesByClass(Boat.class)) {
                if (!boat.isValid() || boat.isDead() || !hasSail(boat)) {
                    continue;
                }

                Material sailMaterial = sailMaterialType(boat);
                if (visualSail && sailMaterial != null) {
                    updateVisual(boat, sailMaterial);
                }

                List<Player> users = boatUsers(boat);
                if (users.isEmpty() || isExternallyTowed(boat)) {
                    continue;
                }

                applyWind(boat, wind);
                if (tickCounter % particlePeriodTicks == 0L) {
                    showWindOnlyToUsers(boat, wind, users);
                }
            }
        }
    }

    private void applyWind(Boat boat, WindState wind) {
        Vector forward = forward(boat.getYaw());
        Vector velocity = boat.getVelocity();
        Vector horizontal = velocity.clone().setY(0.0);
        double currentSpeed = horizontal.length();
        double alignment = forward.dot(wind.direction());
        double windMultiplier = alignment >= 0.0
                ? 1.0 + alignment * tailwindBoost
                : 1.0 + alignment * headwindPenalty;
        double weatherMultiplier = weatherMultiplier(boat.getWorld());

        if (currentSpeed < 0.001) {
            horizontal = wind.direction().clone().multiply(windForce * weatherMultiplier);
        } else {
            double targetSpeed = Math.min(maxSpeed,
                    currentSpeed * windMultiplier * weatherMultiplier);
            Vector target = horizontal.clone().normalize().multiply(targetSpeed);
            horizontal = horizontal.multiply(0.84).add(target.multiply(0.16));
        }

        boat.setVelocity(new Vector(horizontal.getX(), velocity.getY(), horizontal.getZ()));
    }

    private void showWindOnlyToUsers(Boat boat, WindState wind, List<Player> users) {
        Location center = boat.getLocation().clone().add(0.0, 1.35, 0.0);
        for (Player user : users) {
            for (int index = 0; index < particleCount; index++) {
                double distance = index * 0.45;
                Location point = center.clone().add(
                        wind.direction().getX() * distance,
                        Math.sin((tickCounter + index * 4.0) * 0.08) * 0.08,
                        wind.direction().getZ() * distance
                );
                user.spawnParticle(
                        org.bukkit.Particle.CLOUD,
                        point,
                        1,
                        0.025,
                        0.025,
                        0.025,
                        0.01
                );
            }
        }
    }

    private void updateVisual(Boat boat, Material sailMaterial) {
        ArmorStand stand = findVisual(boat.getUniqueId());
        if (stand == null || stand.isDead() || !stand.isValid()) {
            stand = boat.getWorld().spawn(
                    boat.getLocation().clone().add(0.0, 1.25, 0.0),
                    ArmorStand.class,
                    spawned -> {
                        spawned.setInvisible(true);
                        spawned.setGravity(false);
                        spawned.setInvulnerable(true);
                        spawned.setPersistent(false);
                        spawned.addScoreboardTag(SAIL_TAG);
                        spawned.getEquipment().setHelmet(new ItemStack(sailMaterial));
                        spawned.setHeadPose(new EulerAngle(Math.toRadians(-12.0), 0.0, 0.0));
                    }
            );
            sailVisuals.put(boat.getUniqueId(), stand.getUniqueId());
        }

        stand.teleport(boat.getLocation().clone().add(0.0, 1.25, 0.0));
        stand.setRotation(boat.getYaw(), 0.0f);
        if (stand.getEquipment().getHelmet() == null
                || stand.getEquipment().getHelmet().getType() != sailMaterial) {
            stand.getEquipment().setHelmet(new ItemStack(sailMaterial));
        }
    }

    private void attachSail(Boat boat, ItemStack banner) {
        boat.getPersistentDataContainer().set(
                sailMaterialKey,
                PersistentDataType.STRING,
                banner.getType().name()
        );
    }

    private void detachSail(Boat boat, Player player) {
        Material material = sailMaterialType(boat);
        if (material != null) {
            giveOrDrop(player, new ItemStack(material));
        }
        removeSailData(boat);
        player.sendActionBar(ChatColor.GRAY + "Vela rimossa.");
    }

    private void dropSail(Boat boat) {
        Material material = sailMaterialType(boat);
        if (material != null) {
            boat.getWorld().dropItemNaturally(boat.getLocation(), new ItemStack(material));
        }
        removeVisualForBoat(boat.getUniqueId());
    }

    private void giveOrDrop(Player player, ItemStack item) {
        Map<Integer, ItemStack> leftovers = player.getInventory().addItem(item);
        for (ItemStack leftover : leftovers.values()) {
            player.getWorld().dropItemNaturally(player.getLocation(), leftover);
        }
    }

    private void removeSailData(Boat boat) {
        boat.getPersistentDataContainer().remove(sailMaterialKey);
        removeVisualForBoat(boat.getUniqueId());
    }

    private List<Player> boatUsers(Boat boat) {
        List<Player> users = new ArrayList<>();
        for (Entity passenger : boat.getPassengers()) {
            if (passenger instanceof Player player
                    && player.isOnline()
                    && !player.isDead()
                    && player.getWorld() == boat.getWorld()) {
                users.add(player);
            }
        }
        return users;
    }

    private boolean isExternallyTowed(Boat boat) {
        return boat instanceof Leashable leashable && leashable.isLeashed();
    }

    private WindState windFor(World world) {
        long fullTime = world.getFullTime();
        WindState current = winds.get(world.getUID());
        if (current != null && fullTime < current.nextChange()) {
            return current;
        }

        double angle = ThreadLocalRandom.current().nextDouble(0.0, Math.PI * 2.0);
        Vector direction = new Vector(Math.cos(angle), 0.0, Math.sin(angle)).normalize();
        WindState next = new WindState(direction, fullTime + windChangePeriodTicks);
        winds.put(world.getUID(), next);
        return next;
    }

    private double weatherMultiplier(World world) {
        if (world.isThundering()) {
            return thunderMultiplier;
        }
        if (world.hasStorm()) {
            return rainMultiplier;
        }
        return clearWeatherMultiplier;
    }

    private Vector forward(float yaw) {
        double radians = Math.toRadians(yaw);
        return new Vector(-Math.sin(radians), 0.0, Math.cos(radians)).normalize();
    }

    private boolean hasSail(Boat boat) {
        return sailMaterial(boat) != null;
    }

    private String sailMaterial(Boat boat) {
        return boat.getPersistentDataContainer().get(sailMaterialKey, PersistentDataType.STRING);
    }

    private Material sailMaterialType(Boat boat) {
        String value = sailMaterial(boat);
        if (value == null) {
            return null;
        }
        Material material = Material.matchMaterial(value);
        return material != null && isBanner(new ItemStack(material)) ? material : null;
    }

    private boolean isBanner(ItemStack item) {
        return item != null && !item.getType().isAir()
                && item.getType().name().endsWith("_BANNER");
    }

    private ArmorStand findVisual(UUID boatId) {
        UUID visualId = sailVisuals.get(boatId);
        if (visualId == null) {
            return null;
        }
        for (World world : Bukkit.getWorlds()) {
            Entity entity = world.getEntity(visualId);
            if (entity instanceof ArmorStand stand) {
                return stand;
            }
        }
        return null;
    }

    private void removeVisualForBoat(UUID boatId) {
        UUID visualId = sailVisuals.remove(boatId);
        if (visualId != null) {
            removeVisual(visualId);
        }
    }

    private void removeVisual(UUID visualId) {
        for (World world : Bukkit.getWorlds()) {
            Entity entity = world.getEntity(visualId);
            if (entity != null) {
                entity.remove();
                return;
            }
        }
    }

    private double clamp(double value, double minimum, double maximum) {
        return Math.max(minimum, Math.min(maximum, value));
    }

    private record WindState(Vector direction, long nextChange) {
    }
}
