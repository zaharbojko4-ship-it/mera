package com.meramera.registry;

import com.meramera.MeraMera;
import com.mojang.serialization.Codec;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

/**
 * Per-player data (NeoForge data attachments). All of it lives on the server;
 * the client only sends "use ability" requests and never needs to know these values.
 */
public final class ModAttachments {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, MeraMera.MODID);

    /** True once the player has eaten the fruit. Saved with the player and kept after death. */
    public static final Supplier<AttachmentType<Boolean>> HAS_POWER = ATTACHMENTS.register("has_power",
            () -> AttachmentType.builder(() -> false)
                    .serialize(Codec.BOOL)
                    .copyOnDeath()
                    .build());

    /** True while the player is in flame form. Not saved: it is always off after relogging. */
    public static final Supplier<AttachmentType<Boolean>> FLAME_FORM = ATTACHMENTS.register("flame_form",
            () -> AttachmentType.builder(() -> false).build());

    /** Game time (ticks) when Hiken can be used again. Not saved. */
    public static final Supplier<AttachmentType<Long>> NEXT_HIKEN_TICK = ATTACHMENTS.register("next_hiken_tick",
            () -> AttachmentType.builder(() -> 0L).build());

    private ModAttachments() {
    }
}
