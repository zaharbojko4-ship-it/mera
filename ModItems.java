package com.meramera.registry;

import com.meramera.MeraMera;
import com.meramera.item.MeraMeraFruitItem;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MeraMera.MODID);

    public static final DeferredItem<MeraMeraFruitItem> MERA_MERA_NO_MI = ITEMS.registerItem(
            "mera_mera_no_mi",
            MeraMeraFruitItem::new,
            new Item.Properties()
                    .stacksTo(1)
                    .rarity(Rarity.EPIC)
                    .fireResistant() // the fruit itself does not burn in fire or lava
                    .food(new FoodProperties.Builder()
                            .nutrition(2)
                            .saturationModifier(0.2F)
                            .alwaysEdible()
                            .build()));

    private ModItems() {
    }
}
