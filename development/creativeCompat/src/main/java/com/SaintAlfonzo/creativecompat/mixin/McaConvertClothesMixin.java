// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.compat.VillagerClothes;
import forge.net.mca.entity.VillagerEntityMCA;
import forge.net.mca.entity.ZombieVillagerEntityMCA;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * An MCA villager turning into a zombie villager and back keeps its clothing slots; on infection its real armor goes into
 * the storage the zombie takes over, as the game would destroy it ({@link VillagerClothes}, mob-and-block-tweaks #11).
 */
@Mixin(value = {VillagerEntityMCA.class, ZombieVillagerEntityMCA.class}, remap = false)
public abstract class McaConvertClothesMixin {

	@Inject(method = "m_21406_", at = @At("HEAD"), require = 1)
	private void ce$armorToStorage(EntityType<?> type, boolean keep, CallbackInfoReturnable<Mob> cir) {
		Object self = this;
		if (self instanceof VillagerEntityMCA villager && !villager.level.isClientSide && !keep
				&& type == EntityType.ZOMBIE_VILLAGER && !villager.isRemoved()) VillagerClothes.beforeInfection(villager);
	}

	@Inject(method = "m_21406_", at = @At("RETURN"), require = 1)
	private void ce$clothesAlong(EntityType<?> type, boolean keep, CallbackInfoReturnable<Mob> cir) {
		LivingEntity self = (LivingEntity) (Object) this;
		if (!self.level.isClientSide && cir.getReturnValue() != null) VillagerClothes.afterConversion(self, cir.getReturnValue());
	}
}
