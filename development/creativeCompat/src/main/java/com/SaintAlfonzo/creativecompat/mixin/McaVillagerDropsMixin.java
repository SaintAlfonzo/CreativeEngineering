// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.compat.VillagerClothes;
import forge.net.mca.entity.VillagerEntityMCA;
import net.minecraft.world.damagesource.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** MCA empties the worn slots before its death drops: worn clothes and armor drop first ({@link VillagerClothes}). */
@Mixin(value = VillagerEntityMCA.class, remap = false)
public abstract class McaVillagerDropsMixin {

	@Inject(method = "m_6667_", at = @At("HEAD"), require = 1)
	private void ce$dropWorn(DamageSource cause, CallbackInfo ci) {
		VillagerEntityMCA self = (VillagerEntityMCA) (Object) this;
		if (!self.level.isClientSide) VillagerClothes.dropOnDeath(self, self.getInventory());
	}
}
