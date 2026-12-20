package com.meramera.ability;

import com.meramera.Config;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;

/**
 * Hiken (Fire Fist): a big ball of flame that flies forward, hits the first creature or block in its way
 * and bursts. It is simulated on the server (no custom entity), so it needs no renderer or extra registry.
 */
public final class FireFists {

    private static final class Fist {
        final ServerLevel level;
        final UUID owner;
        final Vec3 direction;
        Vec3 pos;
        int ticksLeft;

        Fist(ServerLevel level, UUID owner, Vec3 pos, Vec3 direction, int ticksLeft) {
            this.level = level;
            this.owner = owner;
            this.pos = pos;
            this.direction = direction;
            this.ticksLeft = ticksLeft;
        }
    }

    private static final List<Fist> ACTIVE = new ArrayList<>();

    private FireFists() {
    }

    public static void launch(ServerPlayer owner) {
        Vec3 look = owner.getLookAngle().normalize();
        Vec3 start = owner.getEyePosition().add(look.scale(1.5D));
        ACTIVE.add(new Fist(owner.serverLevel(), owner.getUUID(), start, look, Config.HIKEN_LIFETIME_TICKS.get()));
    }

    public static void clear() {
        ACTIVE.clear();
    }

    /** Called once per server tick. */
    public static void tick() {
        if (ACTIVE.isEmpty()) {
            return;
        }
        Iterator<Fist> it = ACTIVE.iterator();
        while (it.hasNext()) {
            if (!step(it.next())) {
                it.remove();
            }
        }
    }

    /** @return false when the fist is finished and must be removed. */
    private static boolean step(Fist fist) {
        ServerLevel level = fist.level;
        ServerPlayer owner = level.getServer().getPlayerList().getPlayer(fist.owner);
        if (owner == null || owner.isRemoved()) {
            return false; // the owner left the game
        }

        double speed = Config.HIKEN_SPEED.get();
        int substeps = Math.max(1, (int) Math.ceil(speed / 0.5D)); // small steps so it cannot skip through walls
        Vec3 delta = fist.direction.scale(speed / substeps);

        for (int i = 0; i < substeps; i++) {
            Vec3 next = fist.pos.add(delta);
            BlockPos blockPos = BlockPos.containing(next);

            if (level.isOutsideBuildHeight(blockPos) || !level.hasChunkAt(blockPos)) {
                return false;
            }

            BlockState state = level.getBlockState(blockPos);
            if (!state.getCollisionShape(level, blockPos).isEmpty()) {
                burst(level, owner, fist.pos, fist.direction); // hit a wall: burst in the last free spot
                return false;
            }

            fist.pos = next;
            if (touchesTarget(level, owner, fist.pos)) {
                burst(level, owner, fist.pos, fist.direction);
                return false;
            }
        }

        // Visual: a roaring ball of fire
        Vec3 p = fist.pos;
        level.sendParticles(ParticleTypes.FLAME, p.x, p.y, p.z, 30, 0.6D, 0.6D, 0.6D, 0.03D);
        level.sendParticles(ParticleTypes.SMALL_FLAME, p.x, p.y, p.z, 12, 0.8D, 0.8D, 0.8D, 0.02D);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, p.x, p.y, p.z, 4, 0.5D, 0.5D, 0.5D, 0.01D);

        if (--fist.ticksLeft <= 0) {
            burst(level, owner, fist.pos, fist.direction);
            return false;
        }
        return true;
    }

    private static boolean touchesTarget(ServerLevel level, ServerPlayer owner, Vec3 pos) {
        AABB box = new AABB(pos, pos).inflate(1.0D);
        return !level.getEntitiesOfClass(LivingEntity.class, box, e -> FlameAbilities.isValidTarget(owner, e)).isEmpty();
    }

    /** The explosion of flame: damage, fire, optional block destruction, effects. */
    private static void burst(ServerLevel level, ServerPlayer owner, Vec3 center, Vec3 flightDirection) {
        double radius = Config.HIKEN_BLAST_RADIUS.get();
        float maxDamage = Config.HIKEN_DAMAGE.get().floatValue();

        // --- creatures ---
        AABB area = new AABB(center, center).inflate(radius);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, area, e -> FlameAbilities.isValidTarget(owner, e))) {
            Vec3 targetCentre = target.position().add(0.0D, target.getBbHeight() * 0.5D, 0.0D);
            double distance = targetCentre.distanceTo(center);
            if (distance > radius + target.getBbWidth() * 0.5D) {
                continue;
            }

            // full damage in the middle, half damage at the edge
            float scale = (float) (1.0D - 0.5D * Math.min(1.0D, distance / radius));

            target.igniteForSeconds(6.0F);
            target.hurt(level.damageSources().playerAttack(owner), maxDamage * scale);

            Vec3 away = new Vec3(targetCentre.x - center.x, 0.0D, targetCentre.z - center.z);
            if (away.lengthSqr() < 1.0E-4D) {
                away = new Vec3(flightDirection.x, 0.0D, flightDirection.z);
            }
            away = away.normalize();
            // knockback(strength, x, z) pushes AWAY from the (x, z) direction given
            target.knockback(1.0D, -away.x, -away.z);
            target.hurtMarked = true;
        }

        // --- blocks ---
        if (Config.HIKEN_DESTROYS_BLOCKS.get()) {
            destroyBlocks(level, owner, center, radius);
        }
        if (Config.HIKEN_SETS_FIRE.get()) {
            igniteBlocks(level, center, radius);
        }

        // --- effects ---
        level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, center.x, center.y, center.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        level.sendParticles(ParticleTypes.FLAME, center.x, center.y, center.z, 120, radius * 0.4D, radius * 0.4D, radius * 0.4D, 0.15D);
        level.sendParticles(ParticleTypes.LAVA, center.x, center.y, center.z, 25, radius * 0.4D, radius * 0.4D, radius * 0.4D, 0.0D);
        level.playSound(null, center.x, center.y, center.z, SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 2.5F, 0.5F);
        level.playSound(null, center.x, center.y, center.z, SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 2.0F, 0.5F);
    }

    private static void destroyBlocks(ServerLevel level, ServerPlayer owner, Vec3 center, double radius) {
        int r = (int) Math.ceil(radius);
        BlockPos middle = BlockPos.containing(center);
        double maxHardness = Config.HIKEN_MAX_BLOCK_HARDNESS.get();

        for (BlockPos scan : BlockPos.betweenClosed(middle.offset(-r, -r, -r), middle.offset(r, r, r))) {
            if (scan.distToCenterSqr(center) > radius * radius) {
                continue;
            }
            BlockPos pos = scan.immutable();
            BlockState state = level.getBlockState(pos);
            if (state.isAir()) {
                continue;
            }
            float hardness = state.getDestroySpeed(level, pos);
            if (hardness < 0.0F || hardness > maxHardness) {
                continue; // bedrock, obsidian, liquids... stay intact
            }
            level.destroyBlock(pos, true, owner);
        }
    }

    private static void igniteBlocks(ServerLevel level, Vec3 center, double radius) {
        RandomSource random = level.getRandom();
        for (int i = 0; i < 24; i++) {
            BlockPos pos = BlockPos.containing(
                    center.x + (random.nextDouble() - 0.5D) * 2.0D * radius,
                    center.y + (random.nextDouble() - 0.5D) * 2.0D * radius,
                    center.z + (random.nextDouble() - 0.5D) * 2.0D * radius);
            if (level.isEmptyBlock(pos) && BaseFireBlock.canBePlacedAt(level, pos, Direction.UP)) {
                level.setBlockAndUpdate(pos, BaseFireBlock.getState(level, pos));
            }
        }
    }
}
