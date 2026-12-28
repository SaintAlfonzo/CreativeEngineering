package com.SaintAlfonzo.creativedelight.hearth;

import net.minecraftforge.common.ForgeConfigSpec;

/** hearthandharvest-common.toml: switches and chances of the ported systems (hearth_and_harvest.md 4.4). */
public final class HHConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue BOTTLE_MILKING;
    public static final ForgeConfigSpec.BooleanValue CHICKEN_PLUCKING;
    public static final ForgeConfigSpec.BooleanValue LITTERS;
    public static final ForgeConfigSpec.IntValue LITTER_MAX_EXTRA;
    public static final ForgeConfigSpec.BooleanValue TRUFFLE_LITTER_BOOST;
    public static final ForgeConfigSpec.IntValue TRUFFLE_LITTER_BONUS;
    public static final ForgeConfigSpec.BooleanValue MANURE_FROM_FED_ANIMALS;
    public static final ForgeConfigSpec.DoubleValue TAPPER_CHANCE;
    public static final ForgeConfigSpec.DoubleValue CORN_HUSK_HARVEST_CHANCE;
    public static final ForgeConfigSpec.BooleanValue SALT_CAVES_ENABLED;
    public static final ForgeConfigSpec.IntValue SALT_CAVE_RARITY;
    public static final ForgeConfigSpec.IntValue SALT_CAVE_MIN_Y;
    public static final ForgeConfigSpec.IntValue SALT_CAVE_MAX_Y;
    public static final ForgeConfigSpec.BooleanValue CORN_MAZE_ENABLED;
    public static final ForgeConfigSpec.BooleanValue HOPS_REQUIRE_FARMLAND;
    public static final ForgeConfigSpec.IntValue TROUGH_ANIMAL_CAP;
    public static final ForgeConfigSpec.IntValue SPRINKLER_RESCAN_TICKS;
    public static final ForgeConfigSpec.IntValue STOMPING_BASIN_SLOT_LIMIT;
    public static final ForgeConfigSpec.IntValue STOMPING_BASIN_HEAVY_ARMOR;
    public static final ForgeConfigSpec.IntValue STOMPING_BASIN_HEAVY_BONUS;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        b.push("animals");
        BOTTLE_MILKING = b.comment("A glass bottle milks cows and goats.").define("bottleMilking", true);
        CHICKEN_PLUCKING = b.comment("Sneak-use on a chicken plucks a feather.").define("chickenPlucking", true);
        LITTERS = b.comment("Breeding pigs and rabbits can give extra babies (a litter).").define("litters", true);
        LITTER_MAX_EXTRA = b.comment("Each breeding adds 0 to this many extra babies, evenly (2: litters of 1 to 3, 2 on average).")
                .defineInRange("litterMaxExtra", 2, 0, 4);
        TRUFFLE_LITTER_BOOST = b.comment("Pigs bred with a truffle roll their extra babies twice and keep the higher roll (on top of Fungi Delight's own extra piglets).")
                .define("truffleLitterBoost", true);
        TRUFFLE_LITTER_BONUS = b.comment("Extra babies added to that roll for pigs bred with a truffle.")
                .defineInRange("truffleLitterBonus", 1, 0, 4);
        MANURE_FROM_FED_ANIMALS = b.comment("Animals drop manure 30 to 60 s after being fed or, for sheep, after grazing.").define("manureFromFedAnimals", true);
        b.pop();
        b.push("farming");
        TAPPER_CHANCE = b.comment("Chance every 2 s that a tree tapper collects 10 mB of sap.").defineInRange("tapperChance", 0.5D, 0.0D, 1.0D);
        CORN_HUSK_HARVEST_CHANCE = b.comment("Chance of a Corn Husk when harvesting corn.").defineInRange("cornHuskHarvestChance", 0.25D, 0.0D, 1.0D);
        HOPS_REQUIRE_FARMLAND = b.comment("Ignored since 2026-11-14: hops grow as a vine on a wall or on Vinery's grapevine lattice, never on farmland. Kept so old files load.").define("hopsRequireFarmland", true);
        b.pop();
        b.push("machines");
        TROUGH_ANIMAL_CAP = b.comment("Water Trough stops breeding when this many animals stand within 20x8x20 blocks of it.").defineInRange("troughBreedingCap", 16, 1, 256);
        SPRINKLER_RESCAN_TICKS = b.comment("Ticks between a Field Sprinkler's scans of its area for farmland, crops and fire (20 = 1 s).").defineInRange("sprinklerRescanTicks", 100, 20, 1200);
        STOMPING_BASIN_SLOT_LIMIT = b.comment("Items that fit in one Stomping Basin slot (one slot alone, four in a 2x2 group).").defineInRange("stompingBasinSlotLimit", 64, 1, 512);
        STOMPING_BASIN_HEAVY_ARMOR = b.comment("Armor points from which a landing in a Stomping Basin counts as heavy (iron is 15, full armor 20).").defineInRange("stompingBasinHeavyArmor", 11, 0, 30);
        STOMPING_BASIN_HEAVY_BONUS = b.comment("Extra pressing of a heavy landing in percent. At 34 three heavy landings press four recipes.").defineInRange("stompingBasinHeavyBonus", 34, 0, 1000);
        b.pop();
        b.push("worldgen");
        SALT_CAVES_ENABLED = b.comment("Generate salt caves.").define("saltCaves", true);
        SALT_CAVE_RARITY = b.comment("One salt cave attempt in this many chunks of a salt cave biome.").defineInRange("saltCaveRarity", 24, 1, 100000);
        SALT_CAVE_MIN_Y = b.comment("Lowest center height of a salt cave.").defineInRange("saltCaveMinY", -40, -64, 300);
        SALT_CAVE_MAX_Y = b.comment("Highest center height of a salt cave.").defineInRange("saltCaveMaxY", 30, -64, 300);
        CORN_MAZE_ENABLED = b.comment("Generate corn mazes (their rate is in the pack's structure tables).").define("cornMaze", true);
        b.pop();
        com.SaintAlfonzo.creativedelight.hearth.salt.SaltConfig.define(b);
        com.SaintAlfonzo.creativedelight.hearth.crow.CrowConfig.define(b);
        SPEC = b.build();
    }

    private HHConfig() {
    }
}
