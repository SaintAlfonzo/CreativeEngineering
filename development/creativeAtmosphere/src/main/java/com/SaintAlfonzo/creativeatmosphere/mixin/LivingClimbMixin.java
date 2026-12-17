package com.SaintAlfonzo.creativeatmosphere.mixin;

import com.SaintAlfonzo.creativeatmosphere.surface.PassThrough;
import com.SaintAlfonzo.creativeatmosphere.surface.SnowPileMotion;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Surrounded webs (plan_passthrough.md 4.3): RETURN of {@code LivingEntity#handleOnClimbable} ({@code m_21297_}), the
 * motion the land move of {@code travel} is about to use, the same place vanilla caps a ladder slide. In a surrounded
 * web {@code surface.PassThrough#surroundedMotion} sets the vertical speed: jump ({@code jumping}, {@code f_20899_};
 * players' input, mobs' jump control) climbs, sneak descends, otherwise the entity hangs. Common side: the local player
 * moves itself on the client, mobs on the server. {@code LivingEntity#getFrictionInfluencedSpeed} ({@code m_21330_}): a
 * hanging entity's sideways input takes the dense walk value ({@code PassThrough#surroundedInput}). Deep snow ({@code surface.SnowPileMotion#motion}, plan_cold_sweat.md
 * 6.2): climbing and the sideways lock under the stand height. SRG names, {@code remap = false}.
 */
@Mixin(value = LivingEntity.class, remap = false)
public abstract class LivingClimbMixin {

	@Shadow
	protected boolean f_20899_;

	@Inject(method = "m_21297_", at = @At("RETURN"), cancellable = true)
	private void creativecompat$surroundedClimb(Vec3 motion, CallbackInfoReturnable<Vec3> cir) {
		try {
			Vec3 out = PassThrough.surroundedMotion((LivingEntity) (Object) this, cir.getReturnValue(), f_20899_);
			if (out == null) out = SnowPileMotion.motion((LivingEntity) (Object) this, cir.getReturnValue(), f_20899_);
			if (out != null) cir.setReturnValue(out);
		} catch (Throwable t) {
			com.SaintAlfonzo.creativecompat.compat.HookFaults.once("LivingClimbMixin", t);
			// keep vanilla's motion if the lookup breaks
		}
	}

	@Inject(method = "m_21330_", at = @At("RETURN"), cancellable = true)
	private void creativecompat$surroundedInput(float friction, CallbackInfoReturnable<Float> cir) {
		try {
			float speed = cir.getReturnValueF();
			float out = PassThrough.surroundedInput((LivingEntity) (Object) this, speed);
			if (out != speed) cir.setReturnValue(out);
		} catch (Throwable t) {
			com.SaintAlfonzo.creativecompat.compat.HookFaults.once("LivingClimbMixin", t);
			// keep vanilla's speed if the lookup breaks
		}
	}
}
