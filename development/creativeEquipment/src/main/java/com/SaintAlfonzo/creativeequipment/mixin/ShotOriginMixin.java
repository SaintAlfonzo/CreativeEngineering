package com.SaintAlfonzo.creativeequipment.mixin;

import blusunrize.immersiveengineering.common.entities.ChemthrowerShotEntity;
import blusunrize.immersiveengineering.common.entities.RevolvershotEntity;
import blusunrize.immersiveengineering.common.entities.WolfpackShotEntity;
import com.SaintAlfonzo.creativeequipment.shield.HitOrigin;

import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Turret bullets and Chemthrower lava hurt without a position, so no shield could face them. While one of these shots hits
 * something ({@code onHit}, {@code m_6532_}), {@link HitOrigin} holds the place it came from: its position one step back.
 * All three classes override the method themselves.
 */
@Mixin(value = {RevolvershotEntity.class, WolfpackShotEntity.class, ChemthrowerShotEntity.class}, remap = false)
public abstract class ShotOriginMixin {

	@Inject(method = "m_6532_", at = @At("HEAD"))
	private void creativeequipment$enterHit(CallbackInfo ci) {
		Entity shot = (Entity) (Object) this;
		HitOrigin.shot(shot.position().subtract(shot.getDeltaMovement()));
	}

	@Inject(method = "m_6532_", at = @At("RETURN"))
	private void creativeequipment$leaveHit(CallbackInfo ci) {
		HitOrigin.shot(null);
	}
}
