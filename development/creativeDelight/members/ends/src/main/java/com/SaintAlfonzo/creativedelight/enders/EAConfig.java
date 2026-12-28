package com.SaintAlfonzo.creativedelight.enders;

import net.minecraftforge.common.ForgeConfigSpec;

/**
 * Common config (endersadditions-common.toml; a file under the former mod id enders_additions is carried over by
 * Creative Delight's constructor): growth chances of the End plants per soil tier.
 */
public final class EAConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.DoubleValue CHORUSFLAME_GROWTH_SLOW;
    public static final ForgeConfigSpec.DoubleValue CHORUSFLAME_GROWTH_FAST;
    public static final ForgeConfigSpec.DoubleValue VOIDPEPPER_TICK_SLOW;
    public static final ForgeConfigSpec.DoubleValue VOIDPEPPER_TICK_FAST;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        b.comment("Growth of the End plants. They are planted and grow on blocks in the block tag",
                "creativedelight:end_plant_soil_fast (tilled end stone) with the Fast chance. On blocks in",
                "creativedelight:end_plant_soil_slow (end stone) wild ones stand but do not grow; only when the fast tag",
                "is empty (no Ender Crop) do they grow there, with the Slow chance. Elsewhere they break.").push("growth");
        CHORUSFLAME_GROWTH_SLOW = b.comment("Chance per random tick that a Chorusflame on slow soil grows one stage (3 stages).")
                .defineInRange("chorusflameGrowthSlow", 0.1, 0.0, 1.0);
        CHORUSFLAME_GROWTH_FAST = b.comment("Chance per random tick that a Chorusflame on fast soil grows one stage. Ender's Delight 1.1.4: 0.2.")
                .defineInRange("chorusflameGrowthFast", 0.2, 0.0, 1.0);
        VOIDPEPPER_TICK_SLOW = b.comment("Chance per random tick that an unfruited Void Pepper Sprout attached to slow soil fruits.",
                        "Sprouts do not spread.")
                .defineInRange("voidpepperTickSlow", 0.5, 0.0, 1.0);
        VOIDPEPPER_TICK_FAST = b.comment("The same for a sprout attached to fast soil. Ender's Delight 1.1.4: 1.0 (acts on every random tick).")
                .defineInRange("voidpepperTickFast", 1.0, 0.0, 1.0);
        b.pop();
        SPEC = b.build();
    }

    private EAConfig() {
    }
}
