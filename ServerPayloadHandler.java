package com.meramera.network;

import com.meramera.ability.FlameAbilities;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public final class ServerPayloadHandler {

    public static void handle(final AbilityPayload payload, final IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                FlameAbilities.handleAbility(player, payload.ability());
            }
        });
    }

    private ServerPayloadHandler() {
    }
}
