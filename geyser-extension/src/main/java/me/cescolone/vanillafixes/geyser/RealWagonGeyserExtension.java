package me.cescolone.vanillafixes.geyser;

import org.geysermc.event.subscribe.Subscribe;
import org.geysermc.geyser.api.entity.custom.CustomEntityDefinition;
import org.geysermc.geyser.api.entity.data.GeyserEntityDataTypes;
import org.geysermc.geyser.api.event.java.ServerSpawnEntityEvent;
import org.geysermc.geyser.api.event.lifecycle.GeyserDefineEntitiesEvent;
import org.geysermc.geyser.api.event.lifecycle.GeyserDefineResourcePacksEvent;
import org.geysermc.geyser.api.extension.Extension;
import org.geysermc.geyser.api.pack.PackCodec;
import org.geysermc.geyser.api.pack.ResourcePack;
import org.geysermc.geyser.api.util.Identifier;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

public final class RealWagonGeyserExtension implements Extension {

    private static final Identifier JAVA_PROTOTYPE_MINECART =
            Identifier.of("minecraft", "command_block_minecart");
    private static final Path DEFAULT_REGISTRY =
            Path.of("plugins", "VanillaFixes", "real-wagon-entities.txt");

    private final CustomEntityDefinition realWagonDefinition =
            CustomEntityDefinition.of(Identifier.of("vanillafixes", "real_wagon"));

    @Subscribe
    public void onDefineEntities(GeyserDefineEntitiesEvent event) {
        event.register(realWagonDefinition);
    }

    @Subscribe
    public void onDefineResourcePacks(GeyserDefineResourcePacksEvent event) {
        try {
            Path pack = dataFolder().resolve("real-wagon-bedrock.mcpack");
            Files.createDirectories(pack.getParent());

            try (InputStream input = getClass().getResourceAsStream("/real-wagon-bedrock.mcpack")) {
                if (input == null) {
                    throw new IOException("Embedded Bedrock pack is missing from the extension JAR.");
                }
                Files.copy(input, pack, StandardCopyOption.REPLACE_EXISTING);
            }

            event.register(ResourcePack.create(PackCodec.path(pack)));
            logger().info("Registered the embedded Real Wagon Bedrock resource pack.");
        } catch (IOException | RuntimeException exception) {
            logger().error("Could not register the Real Wagon Bedrock resource pack: "
                    + exception.getMessage());
        }
    }

    @Subscribe
    public void onServerSpawnEntity(ServerSpawnEntityEvent event) {
        if (!event.entityType().is(JAVA_PROTOTYPE_MINECART)
                || !isRegisteredPrototype(event.uuid())) {
            return;
        }

        event.definition(realWagonDefinition);
        event.preSpawnConsumer(entity -> {
            entity.override(GeyserEntityDataTypes.SCALE, 1.0f);
            entity.override(GeyserEntityDataTypes.WIDTH, 2.8f);
            entity.override(GeyserEntityDataTypes.HEIGHT, 1.6f);
        });
    }

    private boolean isRegisteredPrototype(UUID uuid) {
        if (uuid == null) {
            return false;
        }

        Path registry = Path.of(
                System.getProperty("vanillafixes.wagon-registry",
                        DEFAULT_REGISTRY.toString())
        );
        if (!Files.exists(registry)) {
            return false;
        }

        try {
            Set<String> registered = Files.readAllLines(registry).stream()
                    .map(String::trim)
                    .filter(line -> !line.isBlank())
                    .collect(Collectors.toSet());
            return registered.contains(uuid.toString());
        } catch (IOException exception) {
            logger().warning("Could not read Real Wagon registry: " + exception.getMessage());
            return false;
        }
    }
}
