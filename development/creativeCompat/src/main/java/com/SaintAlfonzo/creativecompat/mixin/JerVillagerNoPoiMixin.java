// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import java.util.Set;
import java.util.function.Predicate;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.level.block.state.BlockState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Just Enough Resources drops the trade page of a villager profession without a job site block: it takes the first
 * job site that matches and throws when there is none. Such a profession has an empty set, which its page can draw.
 */
@Pseudo
@Mixin(targets = "jeresources.util.VillagersHelper", remap = false)
public abstract class JerVillagerNoPoiMixin {

	@Inject(method = "getPoiBlocks(Ljava/util/function/Predicate;)Ljava/util/Set;", at = @At("HEAD"), cancellable = true)
	private static void creativecompat$noJobSite(Predicate<Holder<PoiType>> site, CallbackInfoReturnable<Set<BlockState>> cir) {
		if (Registry.POINT_OF_INTEREST_TYPE.holders().noneMatch(site)) cir.setReturnValue(Set.of());
	}
}
