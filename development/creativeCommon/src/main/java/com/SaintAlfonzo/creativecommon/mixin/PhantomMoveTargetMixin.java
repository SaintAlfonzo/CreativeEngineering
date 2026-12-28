// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import com.SaintAlfonzo.creativecommon.effect.PhantomFear;

import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.phys.Vec3;

/** Lets {@code effect/PhantomFear} set the point a phantom flies to ({@code moveTargetPoint}, {@code f_33097_}). */
@Mixin(Phantom.class)
public abstract class PhantomMoveTargetMixin implements PhantomFear.Steered {

	@Shadow(remap = false)
	Vec3 f_33097_;

	@Override
	public void creativecommon$flyTo(Vec3 point) {
		f_33097_ = point;
	}
}
