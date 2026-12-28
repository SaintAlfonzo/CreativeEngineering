// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.cats.CatCare;
import net.cozy.cozysimprovedcats.entity.custom.ImprovedCatEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Cat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * A stored favorite that was merged away is read as the vanilla fish ({@link CatCare#favorite}), and any two tame cats in
 * love can have a kitten: Cozy's {@code canMate} (m_7848_) wants two genders when its gender system is on (D12).
 */
@Mixin(value = ImprovedCatEntity.class, remap = false)
public abstract class CozyCatEntityMixin {

	@Inject(method = "getFavoriteFood", at = @At("RETURN"), cancellable = true, remap = false)
	private void creativecompat$mergedFish(CallbackInfoReturnable<String> cir) {
		cir.setReturnValue(CatCare.favorite(cir.getReturnValue()));
	}

	@Inject(method = "m_7848_", at = @At("RETURN"), cancellable = true, remap = false)
	private void creativecompat$anyGender(Animal other, CallbackInfoReturnable<Boolean> cir) {
		Cat self = (Cat) (Object) this;
		if (!cir.getReturnValueZ() && other != self && other instanceof ImprovedCatEntity && self.isTame()
				&& ((Cat) other).isTame() && self.isInLove() && other.isInLove()) {
			cir.setReturnValue(true);
		}
	}
}
