package com.meramera.network;

import com.meramera.MeraMera;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Client -> server: "the player pressed an ability key".
 * The server decides everything (cooldowns, water, permissions), so the client cannot cheat.
 */
public record AbilityPayload(int ability) implements CustomPacketPayload {
    public static final int HIKEN = 0;
    public static final int FLAME_FORM = 1;

    public static final CustomPacketPayload.Type<AbilityPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(MeraMera.MODID, "ability"));

    public static final StreamCodec<ByteBuf, AbilityPayload> STREAM_CODEC =
            ByteBufCodecs.VAR_INT.map(AbilityPayload::new, AbilityPayload::ability);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
