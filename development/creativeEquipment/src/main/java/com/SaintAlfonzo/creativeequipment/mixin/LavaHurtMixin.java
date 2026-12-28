package com.SaintAlfonzo.creativeequipment.mixin;

import com.SaintAlfonzo.creativeequipment.shield.HitOrigin;

import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Marks the damage of touching lava ({@code Entity#lavaHurt}, {@code m_20093_}: lava and the lava cauldron), which no
 * shield blocks. The Chemthrower and the seething fan hurt with the same static source but not through this method.
 *
 * <p>Vanilla-class target, matched by SRG name with {@code remap = false} (same idiom as {@link LivingEntityShieldMixin}).
 */
@Mixin(Entity.class)
public abstract class LavaHurtMixin {

	@Inject(method = "m_20093_", at = @At("HEAD"), remap = false)
	private void creativeequipment$enterLava(CallbackInfo ci) {
		HitOrigin.realLava(true);
	}

	@Inject(method = "m_20093_", at = @At("RETURN"), remap = false)
	private void creativeequipment$leaveLava(CallbackInfo ci) {
		HitOrigin.realLava(false);
	}
}
