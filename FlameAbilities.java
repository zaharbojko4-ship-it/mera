package com.meramera.ability;

import com.meramera.Config;
import com.meramera.network.AbilityPayload;
import com.meramera.registry.ModAttachments;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Locale;

/**
 * All server-side logic of the Flame-Flame Fruit: state, abilities, fire immunity and the water weakness.
 */
public final class FlameAbilities {
    /** Vanilla default flying speed. */
    private static final float DEFAULT_FLY_SPEED = 0.05F;

    private FlameAbilities() {
    }

    // ------------------------------------------------------------------ state

    public static boolean hasPower(Player player) {
        return player.hasData(ModAttachments.HAS_POWER) && player.getData(ModAttachments.HAS_POWER);
    }

    public static boolean inFlameForm(Player player) {
        return player.hasData(ModAttachments.FLAME_FORM) && player.getData(ModAttachments.FLAME_FORM);
    }

    /** Gives or takes the power. Taking it also switches flame form off. */
    public static void setPower(ServerPlayer player, boolean value) {
        if (!value && inFlameForm(player)) {
            setFlameForm(player, false);
        }
        player.setData(ModAttachments.HAS_POWER, value);
    }

    /** Survival/adventure players are the ones affected by the water weakness and flight changes. */
    private static boolean isNormalMode(Player player) {
        return !player.isCreative() && !player.isSpectator();
    }

    /** A Devil Fruit user is helpless in water (creative/spectator excluded so testing is easy). */
    private static boolean isWeakenedByWater(Player player) {
        return player.isInWater() && isNormalMode(player);
    }

    // ------------------------------------------------------------------ requests from the client

    public static void handleAbility(ServerPlayer player, int ability) {
        if (!hasPower(player)) {
            player.displayClientMessage(Component.translatable("message.meramera.no_power"), true);
            return;
        }
        switch (ability) {
            case AbilityPayload.HIKEN -> useHiken(player);
            case AbilityPayload.FLAME_FORM -> toggleFlameForm(player);
            default -> {
            }
        }
    }

    // ------------------------------------------------------------------ Hiken

    private static void useHiken(ServerPlayer player) {
        if (isWeakenedByWater(player)) {
            player.displayClientMessage(Component.translatable("message.meramera.water_weakness"), true);
            return;
        }

        long now = player.level().getGameTime();
        long next = player.hasData(ModAttachments.NEXT_HIKEN_TICK) ? player.getData(ModAttachments.NEXT_HIKEN_TICK) : 0L;
        if (now < next) {
            String seconds = String.format(Locale.ROOT, "%.1f", (next - now) / 20.0D);
            player.displayClientMessage(Component.translatable("message.meramera.cooldown", seconds), true);
            return;
        }
        player.setData(ModAttachments.NEXT_HIKEN_TICK, now + Config.HIKEN_COOLDOWN_TICKS.get());

        FireFists.launch(player);
        player.swing(InteractionHand.MAIN_HAND, true);
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 1.5F, 0.7F);
    }

    // ------------------------------------------------------------------ flame form (flight)

    private static void toggleFlameForm(ServerPlayer player) {
        if (inFlameForm(player)) {
            setFlameForm(player, false);
            player.displayClientMessage(Component.translatable("message.meramera.flame_off"), true);
            return;
        }
        if (isWeakenedByWater(player)) {
            player.displayClientMessage(Component.translatable("message.meramera.water_weakness"), true);
            return;
        }
        if (isNormalMode(player) && player.getFoodData().getFoodLevel() <= 0) {
            player.displayClientMessage(Component.translatable("message.meramera.out_of_food"), true);
            return;
        }
        setFlameForm(player, true);
        player.displayClientMessage(Component.translatable("message.meramera.flame_on"), true);
    }

    public static void setFlameForm(ServerPlayer player, boolean enabled) {
        player.setData(ModAttachments.FLAME_FORM, enabled);

        if (isNormalMode(player)) {
            Abilities abilities = player.getAbilities();
            if (enabled) {
                abilities.mayfly = true;
                abilities.flying = true;
                abilities.setFlyingSpeed(Config.FLIGHT_SPEED.get().floatValue());
                // small hop so you lift off the ground
                Vec3 motion = player.getDeltaMovement();
                player.setDeltaMovement(motion.x, Math.max(motion.y, 0.35D), motion.z);
                player.hurtMarked = true;
            } else {
                abilities.mayfly = false;
                abilities.flying = false;
                abilities.setFlyingSpeed(DEFAULT_FLY_SPEED);
                // soft landing so the end of flight does not kill you
                player.fallDistance = 0;
                player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 60, 0, false, false, false));
            }
            player.onUpdateAbilities();
        }

        ServerLevel level = player.serverLevel();
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 1.0F, enabled ? 1.0F : 0.7F);
        level.sendParticles(ParticleTypes.FLAME, player.getX(), player.getY() + 1.0D, player.getZ(),
                40, 0.4D, 0.7D, 0.4D, 0.06D);
    }

    // ------------------------------------------------------------------ per-tick logic (server)

    public static void tickPlayer(ServerPlayer player) {
        if (!hasPower(player)) {
            // power taken away (e.g. /meramera revoke) while still flying
            if (inFlameForm(player)) {
                setFlameForm(player, false);
            }
            return;
        }

        // --- Immunity to fire and lava ---
        if (player.isOnFire()) {
            player.clearFire();
        }
        if (player.tickCount % 40 == 0) {
            // Hidden fire resistance: also gives the better visibility inside lava.
            player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 100, 0, true, false, false));
        }

        // --- Weakness to water ---
        if (isWeakenedByWater(player)) {
            applyWaterWeakness(player);
        }

        // --- Flame form ---
        if (inFlameForm(player)) {
            tickFlameForm(player);
        }
    }

    private static void applyWaterWeakness(ServerPlayer player) {
        if (inFlameForm(player)) {
            setFlameForm(player, false);
            player.displayClientMessage(Component.translatable("message.meramera.water_weakness"), true);
        }

        if (player.tickCount % 10 == 0) {
            player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 40, 1, false, false, true));
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1, false, false, true));
            player.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 40, 0, false, false, true));
        }

        // The sea rejects Devil Fruit users: sink unless standing on the bottom.
        if (Config.SINK_IN_WATER.get() && !player.onGround() && !player.isPassenger()) {
            Vec3 v = player.getDeltaMovement();
            double y = Math.max(Math.min(v.y, 0.0D) - 0.05D, -0.6D);
            player.setDeltaMovement(v.x * 0.9D, y, v.z * 0.9D);
            player.hurtMarked = true; // sync the new motion to the client
        }
    }

    private static void tickFlameForm(ServerPlayer player) {
        Abilities abilities = player.getAbilities();

        if (isNormalMode(player)) {
            // Keep flight enabled (other effects may have reset it).
            if (!abilities.mayfly) {
                abilities.mayfly = true;
                abilities.flying = true;
                abilities.setFlyingSpeed(Config.FLIGHT_SPEED.get().floatValue());
                player.onUpdateAbilities();
            }
            player.fallDistance = 0;

            if (abilities.flying) {
                player.causeFoodExhaustion(Config.FLIGHT_EXHAUSTION.get().floatValue());
            }
            if (player.getFoodData().getFoodLevel() <= 0) {
                setFlameForm(player, false);
                player.displayClientMessage(Component.translatable("message.meramera.out_of_food"), true);
                return;
            }
        }

        ServerLevel level = player.serverLevel();
        level.sendParticles(ParticleTypes.FLAME, player.getX(), player.getY() + 0.7D, player.getZ(),
                4, 0.3D, 0.4D, 0.3D, 0.02D);
        if (player.tickCount % 4 == 0) {
            level.sendParticles(ParticleTypes.LARGE_SMOKE, player.getX(), player.getY() + 0.5D, player.getZ(),
                    1, 0.3D, 0.3D, 0.3D, 0.01D);
        }

        // Burning aura around the user
        if (Config.FLAME_AURA.get() && player.tickCount % 20 == 0) {
            AABB box = player.getBoundingBox().inflate(2.5D);
            for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, box, t -> isValidTarget(player, t))) {
                target.igniteForSeconds(4.0F);
                target.hurt(level.damageSources().playerAttack(player), 2.0F);
            }
        }
    }

    // ------------------------------------------------------------------ helpers

    /** Who may be hurt by our fire: not yourself, not spectators, not your pets, not other players if PvP is off. */
    public static boolean isValidTarget(ServerPlayer owner, LivingEntity target) {
        if (target == owner || !target.isAlive() || target.isSpectator()) {
            return false;
        }
        if (target instanceof Player other && !owner.canHarmPlayer(other)) {
            return false;
        }
        if (target instanceof TamableAnimal pet && pet.isOwnedBy(owner)) {
            return false;
        }
        return true;
    }

    /** Called on login so a saved flying speed from flame form does not leak into the next session. */
    public static void resetFlyingSpeed(ServerPlayer player) {
        player.getAbilities().setFlyingSpeed(DEFAULT_FLY_SPEED);
        player.onUpdateAbilities();
    }
}
