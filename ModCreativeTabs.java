package com.meramera.registry;

import com.meramera.MeraMera;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MeraMera.MODID);

    public static final Supplier<CreativeModeTab> MAIN = TABS.register("main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.meramera"))
                    .icon(() -> new ItemStack(ModItems.MERA_MERA_NO_MI.get()))
                    .displayItems((parameters, output) -> output.accept(ModItems.MERA_MERA_NO_MI.get()))
                    .build());

    private ModCreativeTabs() {
    }
}
