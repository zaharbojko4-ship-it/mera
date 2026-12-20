package com.meramera.client;

import com.meramera.network.AbilityPayload;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/**
 * Client-only code. This class is only touched from {@code MeraMera} when running on the client.
 * Keys can be rebound in Options -> Controls -> "Mera Mera no Mi".
 */
public final class ClientEvents {
    public static final String CATEGORY = "key.categories.meramera";

    public static final KeyMapping HIKEN_KEY = new KeyMapping(
            "key.meramera.hiken", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R, CATEGORY);

    public static final KeyMapping FLAME_FORM_KEY = new KeyMapping(
            "key.meramera.flame_form", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, CATEGORY);

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(ClientEvents::onRegisterKeys);
        NeoForge.EVENT_BUS.addListener(ClientEvents::onClientTick);
    }

    private static void onRegisterKeys(RegisterKeyMappingsEvent event) {
        event.register(HIKEN_KEY);
        event.register(FLAME_FORM_KEY);
    }

    private static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();

        if (mc.player == null) {
            // Not in a world: throw away queued key presses.
            while (HIKEN_KEY.consumeClick()) { /* discard */ }
            while (FLAME_FORM_KEY.consumeClick()) { /* discard */ }
            return;
        }

        while (HIKEN_KEY.consumeClick()) {
            PacketDistributor.sendToServer(new AbilityPayload(AbilityPayload.HIKEN));
        }
        while (FLAME_FORM_KEY.consumeClick()) {
            PacketDistributor.sendToServer(new AbilityPayload(AbilityPayload.FLAME_FORM));
        }
    }

    private ClientEvents() {
    }
}
