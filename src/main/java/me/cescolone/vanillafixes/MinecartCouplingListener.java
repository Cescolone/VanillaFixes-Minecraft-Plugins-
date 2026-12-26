package me.cescolone.vanillafixes;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Minecart;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.vehicle.VehicleDestroyEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class MinecartCouplingListener implements Listener {

    private final JavaPlugin plugin;
    private final File dataFile;
    private final List<Coupling> couplings = new ArrayList<>();
    private final Map<UUID, UUID> pendingMinecarts = new HashMap<>();
    private BukkitTask physicsTask;
    private boolean enabled;
    private double desiredDistance;
    private double pullStrength;
    private double maxPullSpeed;
    private long tickPeriod;

    public MinecartCouplingListener(JavaPlugin plugin) {
        this.plugin = plugin;
        dataFile = new File(plugin.getDataFolder(), "minecart-couplings.yml");
        loadData();
        reload();
    }

    public void reload() {
        stopPhysicsTask();

        ConfigurationSection section = plugin.getConfig()
                .getConfigurationSection("minecart-coupling");
        enabled = section == null || section.getBoolean("enabled", true);
        desiredDistance = Math.max(
                0.5,
                section == null ? 1.6 : section.getDouble("desired-distance", 1.6)
        );
        pullStrength = Math.max(
                0.01,
                section == null ? 0.08 : section.getDouble("pull-strength", 0.08)
        );
        maxPullSpeed = Math.max(
                0.1,
                section == null ? 0.65 : section.getDouble("max-pull-speed", 0.65)
        );
        tickPeriod = Math.max(
                1L,
                section == null ? 1L : section.getLong("tick-period", 1L)
        );

        if (enabled) {
            physicsTask = Bukkit.getScheduler().runTaskTimer(
                    plugin,
                    this::applyCouplingPhysics,
                    tickPeriod,
                    tickPeriod
            );
        }
    }

    public void shutdown() {
        stopPhysicsTask();
        saveData();
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onMinecartInteract(PlayerInteractEntityEvent event) {
        if (!enabled
                || event.getHand() != EquipmentSlot.HAND
                || !(event.getRightClicked() instanceof Minecart minecart)
                || !isHoldingChain(event.getPlayer())) {
            return;
        }

        event.setCancelled(true);
        Player player = event.getPlayer();

        if (player.isSneaking()) {
            int removed = removeCouplings(minecart);
            pendingMinecarts.remove(player.getUniqueId());
            if (removed > 0) {
                giveChains(player, removed);
                player.sendMessage(
                        "§aCarrelli scollegati: " + removed
                );
            } else {
                player.sendMessage("§eQuesto carrello non è collegato.");
            }
            return;
        }

        UUID pendingUuid = pendingMinecarts.get(player.getUniqueId());
        if (pendingUuid == null) {
            pendingMinecarts.put(player.getUniqueId(), minecart.getUniqueId());
            player.sendMessage(
                    "§ePrimo carrello selezionato. Clicca sul secondo carrello con una chain."
            );
            return;
        }

        if (pendingUuid.equals(minecart.getUniqueId())) {
            pendingMinecarts.remove(player.getUniqueId());
            player.sendMessage("§eSelezione annullata.");
            return;
        }

        Entity pendingEntity = findLoadedEntity(pendingUuid);
        pendingMinecarts.remove(player.getUniqueId());
        if (!(pendingEntity instanceof Minecart firstMinecart)
                || firstMinecart.getWorld() != minecart.getWorld()) {
            player.sendMessage("§cIl primo carrello non è più disponibile.");
            return;
        }

        if (hasCoupling(firstMinecart, minecart)) {
            player.sendMessage("§eQuesti carrelli sono già collegati.");
            return;
        }

        if (hasOutgoingCoupling(firstMinecart)) {
            player.sendMessage(
                    "§cIl primo carrello ha già un carrello collegato dietro."
            );
            return;
        }

        if (hasIncomingCoupling(minecart)) {
            player.sendMessage(
                    "§cIl secondo carrello è già collegato davanti a un altro."
            );
            return;
        }

        if (!consumeChain(player)) {
            player.sendMessage("§cServe una chain per creare il collegamento.");
            return;
        }

        couplings.add(new Coupling(
                firstMinecart.getUniqueId(),
                minecart.getUniqueId(),
                minecart.getWorld().getName()
        ));
        saveData();
        player.sendMessage("§aCarrelli collegati.");
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerQuit(PlayerQuitEvent event) {
        pendingMinecarts.remove(event.getPlayer().getUniqueId());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onVehicleDestroy(VehicleDestroyEvent event) {
        if (event.getVehicle() instanceof Minecart minecart
                && removeCouplings(minecart) > 0) {
            saveData();
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onEntityDeath(EntityDeathEvent event) {
        if (event.getEntity() instanceof Minecart minecart
                && removeCouplings(minecart) > 0) {
            saveData();
        }
    }

    private void applyCouplingPhysics() {
        if (!enabled) {
            return;
        }

        boolean changed = false;
        for (Iterator<Coupling> iterator = couplings.iterator(); iterator.hasNext();) {
            Coupling coupling = iterator.next();
            Entity leaderEntity = findLoadedEntity(coupling.leaderUuid());
            Entity followerEntity = findLoadedEntity(coupling.followerUuid());

            if (!(leaderEntity instanceof Minecart leader)
                    || !(followerEntity instanceof Minecart follower)
                    || !leader.isValid()
                    || !follower.isValid()
                    || !leader.getWorld().getName().equals(coupling.worldName())
                    || !follower.getWorld().getName().equals(coupling.worldName())) {
                continue;
            }

            if (leader.getWorld() != follower.getWorld()) {
                continue;
            }

            Vector delta = leader.getLocation().toVector()
                    .subtract(follower.getLocation().toVector());
            double distance = delta.length();
            if (distance <= desiredDistance) {
                continue;
            }

            Vector pull = delta.normalize().multiply(
                    Math.min(maxPullSpeed, (distance - desiredDistance) * pullStrength)
            );
            Vector nextVelocity = follower.getVelocity().clone()
                    .multiply(0.85)
                    .add(leader.getVelocity().clone().multiply(0.35))
                    .add(pull);

            if (nextVelocity.length() > maxPullSpeed) {
                nextVelocity.normalize().multiply(maxPullSpeed);
            }
            follower.setVelocity(nextVelocity);
        }

        if (changed) {
            saveData();
        }
    }

    private boolean isHoldingChain(Player player) {
        ItemStack item = player.getInventory().getItemInMainHand();
        return item.getType() == Material.IRON_CHAIN && item.getAmount() > 0;
    }

    private boolean consumeChain(Player player) {
        ItemStack item = player.getInventory().getItemInMainHand();
        if (item.getType() != Material.IRON_CHAIN || item.getAmount() <= 0) {
            return false;
        }

        if (item.getAmount() == 1) {
            player.getInventory().setItemInMainHand(null);
        } else {
            item.setAmount(item.getAmount() - 1);
        }
        return true;
    }

    private void giveChains(Player player, int amount) {
        Map<Integer, ItemStack> leftovers = player.getInventory().addItem(
                new ItemStack(Material.IRON_CHAIN, amount)
        );
        for (ItemStack leftover : leftovers.values()) {
            player.getWorld().dropItemNaturally(player.getLocation(), leftover);
        }
    }

    private int removeCouplings(Minecart minecart) {
        UUID uuid = minecart.getUniqueId();
        int removed = 0;
        Iterator<Coupling> iterator = couplings.iterator();
        while (iterator.hasNext()) {
            Coupling coupling = iterator.next();
            if (coupling.leaderUuid().equals(uuid)
                    || coupling.followerUuid().equals(uuid)) {
                iterator.remove();
                removed++;
            }
        }
        return removed;
    }

    private boolean hasCoupling(Minecart first, Minecart second) {
        UUID firstUuid = first.getUniqueId();
        UUID secondUuid = second.getUniqueId();
        return couplings.stream().anyMatch(coupling ->
                coupling.leaderUuid().equals(firstUuid)
                        && coupling.followerUuid().equals(secondUuid)
                || coupling.leaderUuid().equals(secondUuid)
                        && coupling.followerUuid().equals(firstUuid)
        );
    }

    private boolean hasOutgoingCoupling(Minecart minecart) {
        return couplings.stream().anyMatch(coupling ->
                coupling.leaderUuid().equals(minecart.getUniqueId())
        );
    }

    private boolean hasIncomingCoupling(Minecart minecart) {
        return couplings.stream().anyMatch(coupling ->
                coupling.followerUuid().equals(minecart.getUniqueId())
        );
    }

    private Entity findLoadedEntity(UUID uuid) {
        for (org.bukkit.World world : Bukkit.getWorlds()) {
            for (Entity entity : world.getEntities()) {
                if (entity.getUniqueId().equals(uuid)) {
                    return entity;
                }
            }
        }
        return null;
    }

    private void stopPhysicsTask() {
        if (physicsTask != null) {
            physicsTask.cancel();
            physicsTask = null;
        }
    }

    private void loadData() {
        if (!dataFile.exists()) {
            return;
        }

        YamlConfiguration configuration = YamlConfiguration.loadConfiguration(dataFile);
        ConfigurationSection section = configuration.getConfigurationSection("couplings");
        if (section == null) {
            return;
        }

        for (String key : section.getKeys(false)) {
            try {
                String path = "couplings." + key;
                UUID leaderUuid = UUID.fromString(
                        configuration.getString(path + ".leader-uuid", "")
                );
                UUID followerUuid = UUID.fromString(
                        configuration.getString(path + ".follower-uuid", "")
                );
                String worldName = configuration.getString(path + ".world", "");
                if (worldName.isBlank()) {
                    throw new IllegalArgumentException("missing world");
                }

                couplings.add(new Coupling(leaderUuid, followerUuid, worldName));
            } catch (RuntimeException exception) {
                plugin.getLogger().warning(
                        "Ignoring invalid minecart coupling entry: " + key
                );
            }
        }
    }

    private void saveData() {
        YamlConfiguration configuration = new YamlConfiguration();
        ConfigurationSection section = configuration.createSection("couplings");

        for (int index = 0; index < couplings.size(); index++) {
            Coupling coupling = couplings.get(index);
            String path = "couplings." + index;
            section.set(path + ".leader-uuid", coupling.leaderUuid().toString());
            section.set(path + ".follower-uuid", coupling.followerUuid().toString());
            section.set(path + ".world", coupling.worldName());
        }

        if (!dataFile.getParentFile().exists() && !dataFile.getParentFile().mkdirs()) {
            plugin.getLogger().warning(
                    "Could not create plugin data folder for minecart couplings."
            );
            return;
        }

        try {
            configuration.save(dataFile);
        } catch (IOException exception) {
            plugin.getLogger().log(
                    java.util.logging.Level.SEVERE,
                    "Could not save minecart coupling data.",
                    exception
            );
        }
    }

    private record Coupling(
            UUID leaderUuid,
            UUID followerUuid,
            String worldName
    ) {
    }
}
