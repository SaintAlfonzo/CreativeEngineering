// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.solraspberrypie.mixin;

import com.cazsius.solcarrot.SOLCarrotConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.ArrayList;
import java.util.List;

/**
 * The bundled Spice of Life: Carrot Edition is only the Food Dictionary: Raspberry Pie's ladder owns the hearts, so
 * Carrot's own server config defaults grant none (raspberry-pie-publish #38, owner ruling N4). {@code heartsPerMilestone}
 * defaults to 0 and {@code milestones} to one unreachable milestone (100000 foods), so no milestone message or particles
 * fire either. Only the defaults change: a {@code solcarrot-server.toml} that sets other values keeps them. Gated on
 * solcarrot at the tested version (RpMixinPlugin).
 */
@Mixin(value = SOLCarrotConfig.Server.class, remap = false)
public abstract class CarrotConfigDefaultsMixin {

	@ModifyArg(method = "<init>", index = 1, at = @At(value = "INVOKE", ordinal = 1,
			target = "Lnet/minecraftforge/common/ForgeConfigSpec$Builder;defineInRange(Ljava/lang/String;III)Lnet/minecraftforge/common/ForgeConfigSpec$IntValue;"))
	private int solrp$noMilestoneHearts(int heartsPerMilestone) {
		return 0;
	}

	@ModifyArg(method = "<init>", index = 1, at = @At(value = "INVOKE", ordinal = 0,
			target = "Lnet/minecraftforge/common/ForgeConfigSpec$Builder;defineList(Ljava/lang/String;Ljava/util/List;Ljava/util/function/Predicate;)Lnet/minecraftforge/common/ForgeConfigSpec$ConfigValue;"))
	private List<?> solrp$unreachableMilestone(List<?> milestones) {
		return new ArrayList<>(List.of(100000));
	}
}
