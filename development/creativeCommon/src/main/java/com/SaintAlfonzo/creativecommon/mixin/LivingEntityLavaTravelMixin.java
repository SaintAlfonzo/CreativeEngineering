// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import com.SaintAlfonzo.creativecommon.effect.LavaMovement;

import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.FlyingAnimal;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Movement in lava ({@link LavaMovement}, TODO items/item-physics #7). Forge 1.19.2 {@code LivingEntity#travel}
 * ({@code m_7023_}) calls {@code isInLava()} ({@code m_20077_}) once, as the test of the lava branch, after the water
 * branch was passed over; Lava Swimmer and fire-immune mobs run the water branch there and skip the rest. Everyone else
 * keeps the vanilla lava branch with its {@code moveRelative(0.02F, ...)} (the second {@code m_19920_} call) scaled.
 * Light lava walkers stand on lava ({@code canStandOnFluid}, {@code m_203441_}).
 */
@Mixin(value = LivingEntity.class, remap = false)
public abstract class LivingEntityLavaTravelMixin {

	@Shadow
	protected abstract float m_6108_(); // getWaterSlowDown

	@Shadow
	protected abstract boolean m_6129_(); // isAffectedByFluids

	@Inject(method = "m_7023_", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/LivingEntity;m_20077_()Z", ordinal = 0), cancellable = true, require = 1)
	private void creativecommon$lavaTravel(Vec3 input, CallbackInfo ci) {
		LivingEntity self = (LivingEntity) (Object) this;
		if (LavaMovement.travel(self, input, m_6129_(), m_6108_())) {
			self.calculateEntityAnimation(self, self instanceof FlyingAnimal);
			ci.cancel();
		}
	}

	@ModifyArg(method = "m_7023_", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/LivingEntity;m_19920_(FLnet/minecraft/world/phys/Vec3;)V", ordinal = 1),
			index = 0, require = 1)
	private float creativecommon$lavaAccel(float accel) {
		return accel * LavaMovement.baseAccelScale();
	}

	@Inject(method = "m_203441_", at = @At("HEAD"), cancellable = true)
	private void creativecommon$lavaWalker(FluidState fluid, CallbackInfoReturnable<Boolean> cir) {
		if (fluid.is(FluidTags.LAVA) && LavaMovement.isLavaWalker((LivingEntity) (Object) this)) cir.setReturnValue(true);
	}
}
