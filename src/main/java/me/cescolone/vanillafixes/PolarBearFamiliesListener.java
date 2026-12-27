package me.cescolone.vanillafixes;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.PolarBear;
import org.bukkit.entity.Salmon;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityTargetLivingEntityEvent;
import org.bukkit.event.player.PlayerInputEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class PolarBearFamiliesListener implements Listener {

    private final VanillaFixesPlugin plugin;
    private final NamespacedKey tamedKey;
    private final NamespacedKey ownerKey;
    private final NamespacedKey tamingProgressKey;
    private final NamespacedKey saddleKey;

    private final Map<UUID, InputState> riderInputs = new HashMap<>();
    private final Set<Material> tamingFoods = new HashSet<>();
    private BukkitTask task;

    private boolean enabled;
    private int tamingFoodCount;
    private double familyRadius;
    private double huntingRadius;
    private double followSpeed;
    private double ridingSpeed;
    private double jumpStrength;
    private long scanPeriodTicks;
    private boolean huntSalmon;
    private boolean ownerOnlyRiding;
    private boolean showName;
    private String tamedName;

    public PolarBearFamiliesListener(VanillaFixesPlugin plugin) {
        this.plugin = plugin;
        this.tamedKey = new NamespacedKey(plugin, "polar_bear_tamed");
        this.ownerKey = new NamespacedKey(plugin, "polar_bear_owner");
        this.tamingProgressKey = new NamespacedKey(plugin, "polar_bear_taming_progress");
        this.saddleKey = new NamespacedKey(plugin, "polar_bear_saddled");
    }

    public void reload() {
        shutdown();

        ConfigurationSection section = plugin.getConfig().getConfigurationSection("polar-bear");
        if (section == null) {
            enabled = false;
            plugin.getLogger().warning("Missing 'polar-bear' section in config.yml.");
            return;
        }

        enabled = section.getBoolean("enabled", true);
        tamingFoodCount = Math.max(1, section.getInt("taming-food-count", 3));
        familyRadius = Math.max(4.0, section.getDouble("family-radius", 12.0));
        huntingRadius = Math.max(4.0, section.getDouble("hunting-radius", 16.0));
        followSpeed = Math.max(0.05, section.getDouble("family-follow-speed", 0.22));
        ridingSpeed = Math.max(0.05, section.getDouble("riding-speed", 0.42));
        jumpStrength = Math.max(0.1, section.getDouble("jump-strength", 0.52));
        scanPeriodTicks = Math.max(1L, section.getLong("scan-period-ticks", 20L));
        huntSalmon = section.getBoolean("hunt-salmon", true);
        ownerOnlyRiding = section.getBoolean("owner-only-riding", true);
        showName = section.getBoolean("show-name", true);
        tamedName = section.getString("tamed-name", "Orso polare domestico");
        if (tamedName == null || tamedName.isBlank()) {
            tamedName = "Orso polare domestico";
        }

        tamingFoods.clear();
        for (String materialName : section.getStringList("taming-food")) {
            Material material = Material.matchMaterial(materialName);
            if (material == Material.COD || material == Material.SALMON) {
                tamingFoods.add(material);
            }
        }
        if (tamingFoods.isEmpty()) {
            tamingFoods.add(Material.COD);
            tamingFoods.add(Material.SALMON);
        }

        if (enabled) {
            task = Bukkit.getScheduler().runTaskTimer(plugin, this::tick, scanPeriodTicks, scanPeriodTicks);
        }
    }

    public void shutdown() {
        if (task != null) {
            task.cancel();
            task = null;
        }

        for (UUID riderId : riderInputs.keySet()) {
            Player rider = Bukkit.getPlayer(riderId);
            if (rider != null && rider.getVehicle() instanceof PolarBear bear) {
                bear.setAI(true);
            }
        }
        riderInputs.clear();
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPolarBearInteract(PlayerInteractEntityEvent event) {
        if (!enabled
                || event.getHand() != EquipmentSlot.HAND
                || !(event.getRightClicked() instanceof PolarBear bear)
                || !bear.isAdult()) {
            return;
        }

        Player player = event.getPlayer();
        ItemStack item = player.getInventory().getItem(event.getHand());
        if (item == null) {
            return;
        }

        if (!isTamed(bear)) {
            if (!tamingFoods.contains(item.getType())) {
                return;
            }

            event.setCancelled(true);
            consumeOne(player, item);
            tameProgress(bear, player);
            return;
        }

        if (!isOwner(bear, player)) {
            if (ownerOnlyRiding && (item.getType().isAir() || item.getType() == Material.SADDLE)) {
                event.setCancelled(true);
                player.sendActionBar(ChatColor.RED + "Questo orso polare appartiene a un altro giocatore.");
            }
            return;
        }

        if (item.getType() == Material.SADDLE && !isSaddled(bear)) {
            event.setCancelled(true);
            consumeOne(player, item);
            bear.getPersistentDataContainer().set(saddleKey, PersistentDataType.BYTE, (byte) 1);
            player.sendActionBar(ChatColor.GREEN + "Sella equipaggiata. Usa la mano vuota per salire.");
            bear.getWorld().playSound(bear.getLocation(), Sound.ENTITY_HORSE_SADDLE, SoundCategory.NEUTRAL, 0.8f, 1.0f);
            return;
        }

        if (!item.getType().isAir()) {
            return;
        }

        event.setCancelled(true);
        if (!isSaddled(bear)) {
            player.sendActionBar(ChatColor.YELLOW + "Questo orso polare ha bisogno di una sella.");
            return;
        }
        if (!bear.getPassengers().isEmpty()) {
            player.sendActionBar(ChatColor.YELLOW + "L'orso polare ha già un passeggero.");
            return;
        }

        bear.setAI(false);
        bear.addPassenger(player);
        riderInputs.put(player.getUniqueId(), InputState.EMPTY);
        player.sendActionBar(ChatColor.GREEN + "Sei salito sull'orso polare. Usa WASD e salta per guidarlo.");
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerInput(PlayerInputEvent event) {
        if (!enabled
                || !(event.getPlayer().getVehicle() instanceof PolarBear bear)
                || !isTamed(bear)
                || !isOwner(bear, event.getPlayer())) {
            return;
        }

        Player player = event.getPlayer();
        if (event.getInput().isSneak()) {
            bear.removePassenger(player);
            bear.setAI(true);
            riderInputs.remove(player.getUniqueId());
            return;
        }

        riderInputs.put(player.getUniqueId(), InputState.from(event));
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        UUID playerId = event.getPlayer().getUniqueId();
        if (event.getPlayer().getVehicle() instanceof PolarBear bear) {
            bear.removePassenger(event.getPlayer());
            bear.setAI(true);
        }
        riderInputs.remove(playerId);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPolarBearTarget(EntityTargetLivingEntityEvent event) {
        if (!(event.getEntity() instanceof PolarBear bear)
                || !isTamed(bear)
                || !(event.getTarget() instanceof Player)) {
            return;
        }

        event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onFamilyMemberDamaged(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof PolarBear victim)
                || !(event.getDamager() instanceof LivingEntity attacker)
                || attacker instanceof PolarBear
                || attacker instanceof Player player && isOwner(victim, player)) {
            return;
        }

        for (Entity entity : victim.getNearbyEntities(familyRadius, familyRadius, familyRadius)) {
            if (!(entity instanceof PolarBear familyMember)
                    || familyMember.isDead()
                    || familyMember.equals(victim)) {
                continue;
            }

            familyMember.setTarget(attacker);
            familyMember.setStanding(true);
        }
        victim.setStanding(true);
    }

    private void tick() {
        if (!enabled) {
            return;
        }

        steerRiders();
        for (World world : Bukkit.getWorlds()) {
            for (PolarBear bear : world.getEntitiesByClass(PolarBear.class)) {
                if (bear.isDead() || bear.isInsideVehicle()) {
                    continue;
                }

                if (huntSalmon && bear.isAdult() && !isTamed(bear) && bear.getTarget() == null) {
                    Salmon salmon = nearestSalmon(bear);
                    if (salmon != null) {
                        bear.setTarget(salmon);
                    }
                }

                if (!bear.isAdult() && !isTamed(bear)) {
                    keepFamilyTogether(bear);
                }
            }
        }
    }

    private void steerRiders() {
        for (Map.Entry<UUID, InputState> entry : new HashMap<>(riderInputs).entrySet()) {
            Player player = Bukkit.getPlayer(entry.getKey());
            if (player == null
                    || !player.isOnline()
                    || !(player.getVehicle() instanceof PolarBear bear)
                    || !isTamed(bear)
                    || !isOwner(bear, player)) {
                riderInputs.remove(entry.getKey());
                if (player != null && player.getVehicle() instanceof PolarBear bear) {
                    bear.setAI(true);
                }
                continue;
            }

            moveBear(bear, player, entry.getValue());
        }
    }

    private void moveBear(PolarBear bear, Player rider, InputState input) {
        double forward = (input.forward ? 1.0 : 0.0) - (input.backward ? 1.0 : 0.0);
        double sideways = (input.right ? 1.0 : 0.0) - (input.left ? 1.0 : 0.0);

        float yaw = rider.getLocation().getYaw();
        double radians = Math.toRadians(yaw);
        Vector direction = new Vector(-Math.sin(radians), 0.0, Math.cos(radians)).multiply(forward);
        direction.add(new Vector(Math.cos(radians), 0.0, Math.sin(radians)).multiply(sideways));

        if (direction.lengthSquared() > 0.0) {
            direction.normalize().multiply(ridingSpeed);
            bear.setRotation(yaw, 0.0f);
        } else {
            direction.zero();
        }

        double vertical = bear.getVelocity().getY();
        if (input.jump && bear.isOnGround()) {
            vertical = jumpStrength;
        }
        bear.setVelocity(new Vector(direction.getX(), vertical, direction.getZ()));
    }

    private Salmon nearestSalmon(PolarBear bear) {
        Salmon nearest = null;
        double nearestDistance = Double.MAX_VALUE;
        for (Entity entity : bear.getNearbyEntities(huntingRadius, huntingRadius, huntingRadius)) {
            if (!(entity instanceof Salmon salmon) || salmon.isDead()) {
                continue;
            }

            double distance = salmon.getLocation().distanceSquared(bear.getLocation());
            if (distance < nearestDistance) {
                nearestDistance = distance;
                nearest = salmon;
            }
        }
        return nearest;
    }

    private void keepFamilyTogether(PolarBear cub) {
        PolarBear adult = null;
        double nearestDistance = Double.MAX_VALUE;
        double searchRadius = familyRadius * 2.0;
        for (Entity entity : cub.getNearbyEntities(searchRadius, searchRadius, searchRadius)) {
            if (!(entity instanceof PolarBear candidate)
                    || !candidate.isAdult()
                    || isTamed(candidate)
                    || candidate.isDead()) {
                continue;
            }

            double distance = candidate.getLocation().distanceSquared(cub.getLocation());
            if (distance < nearestDistance) {
                nearestDistance = distance;
                adult = candidate;
            }
        }

        if (adult == null || nearestDistance <= familyRadius * familyRadius) {
            return;
        }

        Vector direction = cub.getLocation().toVector().subtract(adult.getLocation().toVector());
        if (direction.lengthSquared() == 0.0) {
            return;
        }

        direction.normalize().multiply(followSpeed);
        adult.setVelocity(new Vector(direction.getX(), adult.getVelocity().getY(), direction.getZ()));
    }

    private void tameProgress(PolarBear bear, Player player) {
        PersistentDataContainer data = bear.getPersistentDataContainer();
        int progress = data.getOrDefault(tamingProgressKey, PersistentDataType.INTEGER, 0) + 1;
        if (progress < tamingFoodCount) {
            data.set(tamingProgressKey, PersistentDataType.INTEGER, progress);
            player.sendActionBar(ChatColor.YELLOW + "Addomesticamento orso: " + progress + "/" + tamingFoodCount);
            return;
        }

        data.remove(tamingProgressKey);
        data.set(tamedKey, PersistentDataType.BYTE, (byte) 1);
        data.set(ownerKey, PersistentDataType.STRING, player.getUniqueId().toString());
        bear.setPersistent(true);
        bear.setTarget(null);
        bear.setCustomName(tamedName);
        bear.setCustomNameVisible(showName);
        bear.getWorld().spawnParticle(Particle.HEART, bear.getLocation().add(0.0, 1.0, 0.0), 8, 0.35, 0.35, 0.35);
        bear.getWorld().playSound(bear.getLocation(), Sound.ENTITY_POLAR_BEAR_AMBIENT, SoundCategory.NEUTRAL, 1.0f, 1.2f);
        player.sendActionBar(ChatColor.GREEN + "Orso polare addomesticato. Ora puoi equipaggiargli una sella.");
    }

    private boolean isTamed(PolarBear bear) {
        return bear.getPersistentDataContainer().has(tamedKey, PersistentDataType.BYTE);
    }

    private boolean isOwner(PolarBear bear, Player player) {
        String owner = bear.getPersistentDataContainer().get(ownerKey, PersistentDataType.STRING);
        return owner != null && owner.equals(player.getUniqueId().toString());
    }

    private boolean isSaddled(PolarBear bear) {
        return bear.getPersistentDataContainer().has(saddleKey, PersistentDataType.BYTE);
    }

    private void consumeOne(Player player, ItemStack item) {
        if (player.getGameMode() == GameMode.CREATIVE) {
            return;
        }

        item.setAmount(item.getAmount() - 1);
    }

    private static final class InputState {
        private static final InputState EMPTY = new InputState(false, false, false, false, false);

        private final boolean forward;
        private final boolean backward;
        private final boolean left;
        private final boolean right;
        private final boolean jump;

        private InputState(boolean forward, boolean backward, boolean left, boolean right, boolean jump) {
            this.forward = forward;
            this.backward = backward;
            this.left = left;
            this.right = right;
            this.jump = jump;
        }

        private static InputState from(PlayerInputEvent event) {
            return new InputState(
                    event.getInput().isForward(),
                    event.getInput().isBackward(),
                    event.getInput().isLeft(),
                    event.getInput().isRight(),
                    event.getInput().isJump()
            );
        }
    }
}
