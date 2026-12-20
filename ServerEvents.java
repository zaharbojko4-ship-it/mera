package com.meramera.event;

import com.meramera.Config;
import com.meramera.ability.FireFists;
import com.meramera.ability.FlameAbilities;
import com.meramera.command.MeraCommands;
import com.meramera.registry.ModAttachments;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * Game-bus (gameplay) event handlers.
 */
public final class ServerEvents {

    public static void register() {
        IEventBus bus = NeoForge.EVENT_BUS;
        bus.addListener(ServerEvents::onPlayerTick);
        bus.addListener(ServerEvents::onServerTick);
        bus.addListener(ServerEvents::onIncomingDamage);
        bus.addListener(ServerEvents::onPlayerLogin);
        bus.addListener(ServerEvents::onPlayerClone);
        bus.addListener(ServerEvents::onServerStopped);
        bus.addListener(ServerEvents::onRegisterCommands);
    }

    private static void onPlayerTick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            FlameAbilities.tickPlayer(player);
        }
    }

    private static void onServerTick(ServerTickEvent.Post event) {
        FireFists.tick();
    }

    /** Fire, lava and burning do no damage to someone who ate the fruit. */
    private static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (event.getEntity() instanceof ServerPlayer player
                && FlameAbilities.hasPower(player)
                && event.getSource().is(DamageTypeTags.IS_FIRE)) {
            event.setCanceled(true);
        }
    }

    private static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && FlameAbilities.hasPower(player)) {
            FlameAbilities.resetFlyingSpeed(player);
        }
    }

    private static void onPlayerClone(PlayerEvent.Clone event) {
        if (event.isWasDeath() && Config.LOSE_POWER_ON_DEATH.get()) {
            event.getEntity().setData(ModAttachments.HAS_POWER, false);
        }
    }

    private static void onServerStopped(ServerStoppedEvent event) {
        // The JVM can host several worlds in a row (singleplayer): never keep fists from the previous one.
        FireFists.clear();
    }

    private static void onRegisterCommands(RegisterCommandsEvent event) {
        MeraCommands.register(event.getDispatcher());
    }

    private ServerEvents() {
    }
}
