package me.cescolone.vanillafixes;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Color;
import org.bukkit.EntityEffect;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.AbstractSkeleton;
import org.bukkit.entity.Creeper;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Ghast;
import org.bukkit.entity.Hoglin;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.MagmaCube;
import org.bukkit.entity.Monster;
import org.bukkit.entity.Parrot;
import org.bukkit.entity.Piglin;
import org.bukkit.entity.PiglinBrute;
import org.bukkit.entity.Player;
import org.bukkit.entity.Phantom;
import org.bukkit.entity.Pillager;
import org.bukkit.entity.Tameable;
import org.bukkit.entity.Vex;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;

import java.util.EnumMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public final class ParrotSentinelListener {

    private final VanillaFixesPlugin plugin;
    private final Map<AlertGroup, Color> colors = new EnumMap<>(AlertGroup.class);
    private final Map<UUID, Long> nextAlertAt = new java.util.HashMap<>();
    private BukkitTask task;

    private boolean enabled;
    private long scanPeriodTicks;
    private double detectionRadius;
    private double detectionRadiusSquared;
    private double deliveryRadius;
    private double deliveryRadiusSquared;
    private double criticalCreeperRadius;
    private double criticalCreeperRadiusSquared;
    private long alertCooldownTicks;
    private long criticalAlertCooldownTicks;
    private boolean requireLineOfSight;
    private int particleCount;
    private int criticalParticleCount;
    private float normalVolume;
    private float criticalVolume;
    private boolean criticalChatEnabled;
    private double criticalChatRadius;
    private double criticalChatRadiusSquared;
    private String criticalChatFormat;
    private final List<String> criticalChatMessages = new ArrayList<>();

    public ParrotSentinelListener(VanillaFixesPlugin plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        shutdown();

        ConfigurationSection section = plugin.getConfig().getConfigurationSection("parrot-sentinel");
        if (section == null) {
            enabled = false;
            plugin.getLogger().warning("Missing 'parrot-sentinel' section in config.yml.");
            return;
        }

        enabled = section.getBoolean("enabled", true);
        scanPeriodTicks = Math.max(1L, section.getLong("scan-period-ticks", 5L));
        double detection = Math.max(4.0, section.getDouble("detection-radius", 16.0));
        detectionRadius = detection;
        detectionRadiusSquared = detection * detection;

        double delivery = Math.max(detection, section.getDouble("delivery-radius", 32.0));
        deliveryRadius = delivery;
        deliveryRadiusSquared = delivery * delivery;

        double critical = Math.max(4.0, section.getDouble("critical-creeper-radius", 12.0));
        criticalCreeperRadius = critical;
        criticalCreeperRadiusSquared = critical * critical;

        alertCooldownTicks = Math.max(scanPeriodTicks, section.getLong("alert-cooldown-ticks", 80L));
        criticalAlertCooldownTicks = Math.max(scanPeriodTicks,
                section.getLong("critical-creeper-cooldown-ticks", 80L));
        requireLineOfSight = section.getBoolean("require-line-of-sight", true);
        particleCount = Math.max(1, section.getInt("particle-count", 12));
        criticalParticleCount = Math.max(particleCount, section.getInt("critical-particle-count", 24));
        normalVolume = clampVolume(section.getDouble("normal-volume", 1.2));
        criticalVolume = clampVolume(section.getDouble("critical-volume", 2.0));
        criticalChatEnabled = section.getBoolean("critical-creeper-chat-enabled", true);
        criticalChatRadius = Math.max(0.0, section.getDouble("critical-creeper-chat-radius", 32.0));
        criticalChatRadiusSquared = criticalChatRadius * criticalChatRadius;
        criticalChatFormat = section.getString(
                "critical-creeper-chat-format", "&a[{parrot}] &f{message}");
        loadCriticalChatMessages(section.getStringList("critical-creeper-chat-messages"));

        loadColors(section.getConfigurationSection("colors"));

        if (enabled) {
            task = Bukkit.getScheduler().runTaskTimer(plugin, this::scanSentinels,
                    scanPeriodTicks, scanPeriodTicks);
        }
    }

    public void shutdown() {
        if (task != null) {
            task.cancel();
            task = null;
        }
        nextAlertAt.clear();
    }

    private void scanSentinels() {
        if (!enabled) {
            return;
        }

        long now = Bukkit.getCurrentTick();

        for (Player owner : Bukkit.getOnlinePlayers()) {
            if (!isValidPlayer(owner) || !hasShoulderParrot(owner)) {
                continue;
            }

            Alert alert = findAlert(owner, owner, now);
            if (alert != null) {
                emitAlert(owner, owner, alert, now);
            }
        }

        for (World world : Bukkit.getWorlds()) {
            for (Parrot parrot : world.getEntitiesByClass(Parrot.class)) {
                if (parrot.isDead() || !parrot.isTamed() || !parrot.isSitting()
                        || !(parrot.getOwner() instanceof Player owner)
                        || !isValidPlayer(owner)
                        || owner.getWorld() != parrot.getWorld()
                        || owner.getLocation().distanceSquared(parrot.getLocation())
                        > deliveryRadiusSquared) {
                    continue;
                }

                Alert alert = findAlert(parrot, owner, now);
                if (alert != null) {
                    emitAlert(parrot, owner, alert, now);
                }
            }
        }
    }

    private Alert findAlert(LivingEntity source, Player owner, long now) {
        Long next = nextAlertAt.get(owner.getUniqueId());
        if (next != null && now < next) {
            return null;
        }

        Location center = source.getLocation();
        Alert best = null;

        for (Entity entity : source.getWorld().getNearbyEntities(
                center,
                detectionRadius,
                detectionRadius,
                detectionRadius,
                candidate -> candidate instanceof Monster && !candidate.isDead())) {
            if (!(entity instanceof Monster monster)) {
                continue;
            }

            double sourceDistance = source.getLocation().distanceSquared(monster.getLocation());
            if (sourceDistance > detectionRadiusSquared) {
                continue;
            }

            if (requireLineOfSight && !source.hasLineOfSight(monster)) {
                continue;
            }

            boolean criticalCreeper = isCriticalCreeper(monster, owner);
            AlertGroup group = groupFor(monster);
            Alert candidate = new Alert(monster, group, criticalCreeper);
            if (best == null || candidate.priority() > best.priority()
                    || (candidate.priority() == best.priority()
                    && sourceDistance < best.distanceSquared())) {
                best = candidate.withDistanceSquared(sourceDistance);
            }
        }

        return best;
    }

    private void emitAlert(LivingEntity source, Player owner, Alert alert, long now) {
        long cooldown = alert.critical() ? criticalAlertCooldownTicks : alertCooldownTicks;
        nextAlertAt.put(owner.getUniqueId(), now + cooldown);

        Color color = colors.getOrDefault(alert.group(), alert.group().defaultColor());
        Particle.DustOptions dust = new Particle.DustOptions(color,
                alert.critical() ? 1.8f : 1.2f);

        Location sourceLocation = source.getLocation().clone().add(0.0, 0.5, 0.0);
        Location threatLocation = alert.threat().getLocation().clone().add(0.0, 1.0, 0.0);
        int count = alert.critical() ? criticalParticleCount : particleCount;

        source.getWorld().spawnParticle(
                Particle.DUST, sourceLocation, count, 0.35, 0.35, 0.35, 0.0, dust);
        source.getWorld().spawnParticle(
                Particle.DUST, threatLocation, Math.max(2, count / 2),
                0.25, 0.5, 0.25, 0.0, dust);

        if (alert.critical()) {
            source.getWorld().spawnParticle(
                    Particle.DUST, owner.getLocation().clone().add(0.0, 1.0, 0.0),
                    count, 0.45, 0.65, 0.45, 0.0, dust);
            source.getWorld().playSound(
                    owner.getLocation(),
                    Sound.ENTITY_CREEPER_PRIMED,
                    SoundCategory.HOSTILE,
                    criticalVolume,
                    0.8f);
            owner.sendActionBar(ChatColor.GREEN + "Sentinella: Creeper alle spalle!");
            sendCriticalChat(source, owner);
        } else {
            source.getWorld().playSound(
                    owner.getLocation(),
                    Sound.ENTITY_PARROT_AMBIENT,
                    SoundCategory.NEUTRAL,
                    normalVolume,
                    alert.group().pitch());
            owner.sendActionBar(alert.group().message());
        }
    }

    private boolean isCriticalCreeper(Monster monster, Player owner) {
        if (!(monster instanceof Creeper creeper)) {
            return false;
        }

        double distanceSquared = owner.getLocation().distanceSquared(creeper.getLocation());
        if (distanceSquared > criticalCreeperRadiusSquared
                || !isBehind(owner, creeper)) {
            return false;
        }

        if (creeper.isIgnited() || creeper.getTarget() == owner) {
            return true;
        }

        Vector toOwner = owner.getLocation().toVector()
                .subtract(creeper.getLocation().toVector());
        Vector velocity = creeper.getVelocity();
        if (velocity.lengthSquared() < 0.0025 || toOwner.lengthSquared() == 0.0) {
            return false;
        }

        return velocity.normalize().dot(toOwner.normalize()) > 0.15;
    }

    private boolean isBehind(Player owner, Entity threat) {
        Vector facing = owner.getLocation().getDirection().setY(0.0);
        Vector toThreat = threat.getLocation().toVector()
                .subtract(owner.getLocation().toVector()).setY(0.0);

        if (facing.lengthSquared() == 0.0 || toThreat.lengthSquared() == 0.0) {
            return false;
        }

        return facing.normalize().dot(toThreat.normalize()) < -0.35;
    }

    private AlertGroup groupFor(Monster monster) {
        EntityType type = monster.getType();

        if (type == EntityType.CREEPER) {
            return AlertGroup.CREEPER;
        }
        if (monster instanceof AbstractSkeleton
                || monster instanceof Pillager
                || type == EntityType.BOGGED) {
            return AlertGroup.RANGED;
        }
        if (type == EntityType.DROWNED
                || type == EntityType.GUARDIAN
                || type == EntityType.ELDER_GUARDIAN) {
            return AlertGroup.AQUATIC;
        }
        if (monster instanceof Phantom || monster instanceof Vex
                || type == EntityType.BREEZE) {
            return AlertGroup.FLYING;
        }
        if (monster instanceof Ghast
                || monster instanceof Hoglin
                || monster instanceof MagmaCube
                || monster instanceof Piglin
                || monster instanceof PiglinBrute
                || type == EntityType.ZOGLIN
                || type == EntityType.WITHER
                || type == EntityType.BLAZE) {
            return AlertGroup.NETHER;
        }
        return AlertGroup.MELEE;
    }

    private boolean hasShoulderParrot(Player player) {
        return isParrot(player.getShoulderEntityLeft())
                || isParrot(player.getShoulderEntityRight());
    }

    private void sendCriticalChat(LivingEntity source, Player owner) {
        if (!criticalChatEnabled) {
            return;
        }

        String message = criticalChatMessages.get(
                ThreadLocalRandom.current().nextInt(criticalChatMessages.size()));
        String parrotName = parrotName(source, owner);
        String formatted = criticalChatFormat
                .replace("{parrot}", parrotName)
                .replace("{message}", message);
        formatted = ChatColor.translateAlternateColorCodes('&', formatted);

        owner.sendMessage(formatted);
        if (criticalChatRadius <= 0.0) {
            return;
        }

        for (Entity entity : owner.getWorld().getNearbyEntities(
                owner.getLocation(), criticalChatRadius, criticalChatRadius, criticalChatRadius,
                candidate -> candidate instanceof Player && candidate != owner)) {
            if (entity instanceof Player nearby && isValidPlayer(nearby)
                    && nearby.getLocation().distanceSquared(owner.getLocation()) <= criticalChatRadiusSquared) {
                nearby.sendMessage(formatted);
            }
        }
    }

    private String parrotName(LivingEntity source, Player owner) {
        if (source instanceof Parrot parrot && parrot.getCustomName() != null
                && !parrot.getCustomName().isBlank()) {
            return parrot.getCustomName();
        }
        Entity[] shoulders = {owner.getShoulderEntityLeft(), owner.getShoulderEntityRight()};
        for (Entity shoulder : shoulders) {
            if (isParrot(shoulder) && shoulder.getCustomName() != null
                    && !shoulder.getCustomName().isBlank()) {
                return shoulder.getCustomName();
            }
        }
        return "Pappagallo";
    }

    private void loadCriticalChatMessages(List<String> configured) {
        criticalChatMessages.clear();
        for (String message : configured) {
            if (message != null && !message.isBlank()) {
                criticalChatMessages.add(message);
            }
        }
        if (criticalChatMessages.isEmpty()) {
            criticalChatMessages.add("Creeper alle spalle!");
            criticalChatMessages.add("SSSS… quello verde è troppo vicino!");
            criticalChatMessages.add("Girati, esplosivo dietro di te!");
            criticalChatMessages.add("BOOM? Io non resterei qui!");
            criticalChatMessages.add("Attenzione: faccia verde sospetta in avvicinamento!");
        }
    }

    private boolean isParrot(Entity entity) {
        return entity != null && entity.getType() == EntityType.PARROT;
    }

    private boolean isValidPlayer(Player player) {
        return player.isOnline()
                && !player.isDead()
                && player.getGameMode() != org.bukkit.GameMode.SPECTATOR;
    }

    private void loadColors(ConfigurationSection colorsSection) {
        colors.clear();
        for (AlertGroup group : AlertGroup.values()) {
            String fallback = group.defaultColor().getRed() + ","
                    + group.defaultColor().getGreen() + ","
                    + group.defaultColor().getBlue();
            String raw = colorsSection == null
                    ? fallback
                    : colorsSection.getString(group.key(), fallback);
            colors.put(group, parseColor(raw, group.defaultColor()));
        }
    }

    private Color parseColor(String raw, Color fallback) {
        if (raw == null) {
            return fallback;
        }

        String[] parts = raw.split(",");
        if (parts.length != 3) {
            return fallback;
        }

        try {
            int red = clampColor(Integer.parseInt(parts[0].trim()));
            int green = clampColor(Integer.parseInt(parts[1].trim()));
            int blue = clampColor(Integer.parseInt(parts[2].trim()));
            return Color.fromRGB(red, green, blue);
        } catch (NumberFormatException exception) {
            return fallback;
        }
    }

    private int clampColor(int value) {
        return Math.max(0, Math.min(255, value));
    }

    private float clampVolume(double value) {
        return (float) Math.max(0.1, Math.min(4.0, value));
    }

    private enum AlertGroup {
        CREEPER("creeper", Color.fromRGB(55, 255, 45),
                0.75f, ChatColor.GREEN + "Sentinella: Creeper"),
        RANGED("ranged", Color.fromRGB(255, 215, 45),
                1.1f, ChatColor.YELLOW + "Sentinella: minaccia a distanza"),
        AQUATIC("aquatic", Color.fromRGB(45, 180, 255),
                1.35f, ChatColor.AQUA + "Sentinella: minaccia acquatica"),
        FLYING("flying", Color.fromRGB(190, 75, 255),
                1.55f, ChatColor.LIGHT_PURPLE + "Sentinella: minaccia volante"),
        NETHER("nether", Color.fromRGB(255, 125, 35),
                0.9f, ChatColor.GOLD + "Sentinella: minaccia del Nether"),
        MELEE("melee", Color.fromRGB(255, 65, 65),
                1.0f, ChatColor.RED + "Sentinella: minaccia ostile");

        private final String key;
        private final Color defaultColor;
        private final float pitch;
        private final String message;

        AlertGroup(String key, Color defaultColor, float pitch, String message) {
            this.key = key;
            this.defaultColor = defaultColor;
            this.pitch = pitch;
            this.message = message;
        }

        private String key() {
            return key;
        }

        private Color defaultColor() {
            return defaultColor;
        }

        private float pitch() {
            return pitch;
        }

        private String message() {
            return message;
        }
    }

    private record Alert(Entity threat, AlertGroup group, boolean critical, double distanceSquared) {

        private Alert(Entity threat, AlertGroup group, boolean critical) {
            this(threat, group, critical, Double.MAX_VALUE);
        }

        private Alert withDistanceSquared(double value) {
            return new Alert(threat, group, critical, value);
        }

        private int priority() {
            return critical ? 100 : 10;
        }
    }
}
