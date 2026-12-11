// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.frostbittenbackport.mixin;

import net.minecraft.world.entity.ai.goal.RangedBowAttackGoal;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** The skeleton bow goal, so the Parched can set its slower shot interval. */
@Mixin(AbstractSkeleton.class)
public interface AbstractSkeletonAccessor {
	@Accessor("bowGoal")
	RangedBowAttackGoal<AbstractSkeleton> frostbittenbackport$bowGoal();
}
