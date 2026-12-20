package com.meramera;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Common config (config/meramera-common.toml). Every value can be tweaked without recompiling the mod.
 */
public final class Config {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    // ---------- Hiken (Fire Fist) ----------
    public static final ModConfigSpec.DoubleValue HIKEN_DAMAGE = BUILDER
            .comment("Damage dealt by Hiken at the centre of the blast (2.0 = one heart).")
            .defineInRange("hikenDamage", 14.0D, 0.0D, 1000.0D);

    public static final ModConfigSpec.IntValue HIKEN_COOLDOWN_TICKS = BUILDER
            .comment("Cooldown between Hiken uses, in ticks (20 ticks = 1 second).")
            .defineInRange("hikenCooldownTicks", 60, 0, 12000);

    public static final ModConfigSpec.DoubleValue HIKEN_SPEED = BUILDER
            .comment("How many blocks the fire fist travels per tick.")
            .defineInRange("hikenSpeed", 1.4D, 0.2D, 4.0D);

    public static final ModConfigSpec.IntValue HIKEN_LIFETIME_TICKS = BUILDER
            .comment("How long the fire fist flies before it bursts on its own (range = speed * lifetime).")
            .defineInRange("hikenLifetimeTicks", 40, 1, 400);

    public static final ModConfigSpec.DoubleValue HIKEN_BLAST_RADIUS = BUILDER
            .comment("Blast radius of the fire fist, in blocks.")
            .defineInRange("hikenBlastRadius", 3.0D, 0.5D, 16.0D);

    public static final ModConfigSpec.BooleanValue HIKEN_SETS_FIRE = BUILDER
            .comment("If true, the blast sets fire to nearby blocks (it can burn wooden buildings!).")
            .define("hikenSetsFire", true);

    public static final ModConfigSpec.BooleanValue HIKEN_DESTROYS_BLOCKS = BUILDER
            .comment("If true, the blast destroys blocks (up to the hardness below). Off by default to protect your world.")
            .define("hikenDestroysBlocks", false);

    public static final ModConfigSpec.DoubleValue HIKEN_MAX_BLOCK_HARDNESS = BUILDER
            .comment("Maximum block hardness the blast can destroy (stone = 1.5, iron ore = 3.0, obsidian = 50).")
            .defineInRange("hikenMaxBlockHardness", 3.0D, 0.0D, 100.0D);

    // ---------- Flame form ----------
    public static final ModConfigSpec.DoubleValue FLIGHT_SPEED = BUILDER
            .comment("Flying speed in flame form (vanilla creative flight is 0.05).")
            .defineInRange("flightSpeed", 0.1D, 0.01D, 1.0D);

    public static final ModConfigSpec.DoubleValue FLIGHT_EXHAUSTION = BUILDER
            .comment("Hunger exhaustion added every tick while flying in flame form (0 = free flight).")
            .defineInRange("flightExhaustionPerTick", 0.01D, 0.0D, 1.0D);

    public static final ModConfigSpec.BooleanValue FLAME_AURA = BUILDER
            .comment("If true, creatures close to you burn while you are in flame form.")
            .define("flameAura", true);

    // ---------- Weakness ----------
    public static final ModConfigSpec.BooleanValue SINK_IN_WATER = BUILDER
            .comment("If true, a Devil Fruit user cannot swim and sinks in water (they can still hop along the bottom).")
            .define("sinkInWater", true);

    // ---------- Misc ----------
    public static final ModConfigSpec.BooleanValue LOSE_POWER_ON_DEATH = BUILDER
            .comment("If true, the power is lost on death (the fruit 'reincarnates' somewhere else). Off by default.")
            .define("losePowerOnDeath", false);

    public static final ModConfigSpec SPEC = BUILDER.build();

    private Config() {
    }
}
