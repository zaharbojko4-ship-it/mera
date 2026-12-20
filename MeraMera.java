package com.meramera;

import com.meramera.client.ClientEvents;
import com.meramera.event.ServerEvents;
import com.meramera.network.AbilityPayload;
import com.meramera.network.ServerPayloadHandler;
import com.meramera.registry.ModAttachments;
import com.meramera.registry.ModCreativeTabs;
import com.meramera.registry.ModItems;
import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.slf4j.Logger;

/**
 * Mera Mera no Mi (Flame-Flame Fruit) - a fan-made NeoForge mod for Minecraft 1.21.1.
 */
@Mod(MeraMera.MODID)
public class MeraMera {
    public static final String MODID = "meramera";
    public static final Logger LOGGER = LogUtils.getLogger();

    public MeraMera(IEventBus modEventBus, ModContainer modContainer) {
        // Registries
        ModItems.ITEMS.register(modEventBus);
        ModAttachments.ATTACHMENTS.register(modEventBus);
        ModCreativeTabs.TABS.register(modEventBus);

        // Networking (client -> server: "use ability" packets)
        modEventBus.addListener(MeraMera::registerPayloads);

        // Config: config/meramera-common.toml
        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);

        // Game-bus listeners (ticks, damage, commands...)
        ServerEvents.register();

        // Client-only code (key bindings). The branch keeps client classes from loading on a dedicated server.
        if (FMLEnvironment.dist.isClient()) {
            ClientEvents.register(modEventBus);
        }

        LOGGER.info("Mera Mera no Mi loaded - the flames are ready.");
    }

    private static void registerPayloads(final RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar registrar = event.registrar("1");
        registrar.playToServer(AbilityPayload.TYPE, AbilityPayload.STREAM_CODEC, ServerPayloadHandler::handle);
    }
}
