package com.meramera.item;

import com.meramera.ability.FlameAbilities;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * The Flame-Flame Fruit. Eating it (right-click and hold, like food) grants the power for good.
 * Only one fruit per player: a second one is simply refused.
 */
public class MeraMeraFruitItem extends Item {

    public MeraMeraFruitItem(Properties properties) {
        super(properties);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!level.isClientSide && entity instanceof ServerPlayer player) {
            if (FlameAbilities.hasPower(player)) {
                // Already has the power: do not consume the fruit.
                player.displayClientMessage(Component.translatable("message.meramera.already_has_power"), true);
                return stack;
            }

            FlameAbilities.setPower(player, true);

            // "Terrible taste" - a short bout of nausea, as in the story.
            player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 200, 0));

            ServerLevel serverLevel = (ServerLevel) level;
            serverLevel.sendParticles(ParticleTypes.FLAME, player.getX(), player.getY() + 1.0D, player.getZ(),
                    60, 0.5D, 0.8D, 0.5D, 0.08D);
            serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 1.2F, 0.6F);

            player.displayClientMessage(Component.translatable("message.meramera.power_granted",
                    Component.keybind("key.meramera.hiken"),
                    Component.keybind("key.meramera.flame_form")).withStyle(ChatFormatting.GOLD), false);
        }
        return super.finishUsingItem(stack, level, entity);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.meramera.mera_mera_no_mi.tooltip.1").withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.translatable("item.meramera.mera_mera_no_mi.tooltip.2").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("item.meramera.mera_mera_no_mi.tooltip.3").withStyle(ChatFormatting.DARK_AQUA));
    }
}
