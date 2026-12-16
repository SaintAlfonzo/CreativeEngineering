// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.github.alexthe668.domesticationinnovation.server.entity.TameableUtils;
import java.util.UUID;
import net.cozy.cozysimprovedcats.entity.custom.ImprovedCatEntity;
import net.cozy.cozysimprovedcats.entity.state.CatRevivalTickets;
import net.cozy.cozysimprovedcats.entity.state.CatWorldState;
import net.minecraft.core.GlobalPos;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Pet beds revive cats, so a death gives no Cat Collar (PET-1). Collars already in a world, and ones Cozy had queued,
 * still work (PET-4), which is why {@code reviveEnabled} stays on. A cat without a pet bed dies for good (PET-11) and
 * its items drop; Cozy would have kept them for the collar.
 */
@Mixin(value = CatRevivalTickets.class, remap = false)
public abstract class CozyNoNewCollarMixin {

	@Redirect(method = "recordDeath", at = @At(value = "INVOKE",
			target = "Lnet/cozy/cozysimprovedcats/entity/state/CatWorldState;queueDelivery(Ljava/util/UUID;Ljava/util/UUID;Lnet/minecraft/core/GlobalPos;Lnet/minecraft/world/phys/Vec3;)Lnet/cozy/cozysimprovedcats/entity/state/CatWorldState$Change;",
			remap = false), remap = false)
	private static CatWorldState.Change creativecompat$noCollar(CatWorldState state, UUID pet, UUID ticket, GlobalPos at, Vec3 position) {
		return CatWorldState.Change.SUCCESS;
	}

	@Redirect(method = "recordDeath", at = @At(value = "INVOKE",
			target = "Lnet/cozy/cozysimprovedcats/entity/custom/ImprovedCatEntity;m_8061_(Lnet/minecraft/world/entity/EquipmentSlot;Lnet/minecraft/world/item/ItemStack;)V",
			remap = false), remap = false)
	private static void creativecompat$dropWithoutBed(ImprovedCatEntity cat, EquipmentSlot slot, ItemStack empty) {
		if (TameableUtils.getPetBedPos(cat) != null) cat.setItemSlot(slot, empty);
	}
}
