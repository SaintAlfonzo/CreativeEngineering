// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeequipment.mixin;

import com.SaintAlfonzo.creativeequipment.compat.CuriosColumns;
import com.SaintAlfonzo.creativeequipment.compat.ShadedCurioSlot;
import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;
import top.theillusivec4.curios.common.inventory.CosmeticCurioSlot;
import top.theillusivec4.curios.common.inventory.CurioSlot;
import top.theillusivec4.curios.common.inventory.container.CuriosContainer;

/**
 * Curios menu without paging (interface #35; layout in compat/CuriosColumns): scrollToIndex, which builds the curio
 * slots on open and whenever a slot count changes (resetSlots), adds every visible slot instead of a page of 8, placed
 * in columns of 8 growing left; scrolling is off. Every curio slot is then in the menu, so Curios' shift-click and
 * the quiver order (CuriosPackQuickMoveMixin) see all of them. On the client a rebuild lays the open Curios screen
 * out again (CuriosScreenColumnsClient), so a slot opening or closing at runtime (the quiver slot) shows at once.
 */
@Mixin(value = CuriosContainer.class, remap = false)
public abstract class CuriosContainerColumnsMixin {

	@Shadow
	@Final
	private boolean isLocalWorld;

	/**
	 * The page size 8 in scrollToIndex (the slot loops and the last-page clamp): no limit. Curios builds the slots in
	 * the lambda it hands curiosHandler.ifPresent, so the constant and the slot constructors are in lambda$scrollToIndex$2.
	 */
	@ModifyConstant(method = "lambda$scrollToIndex$2", constant = @Constant(intValue = 8), remap = false, require = 1)
	private int creativeequipment$noPage(int pageSize) {
		return Integer.MAX_VALUE;
	}

	@Redirect(method = "lambda$scrollToIndex$2", at = @At(value = "NEW",
			target = "(Lnet/minecraft/world/entity/player/Player;Ltop/theillusivec4/curios/api/type/inventory/IDynamicStackHandler;ILjava/lang/String;IILnet/minecraft/core/NonNullList;)Ltop/theillusivec4/curios/common/inventory/CurioSlot;"),
			remap = false, require = 1)
	private CurioSlot creativeequipment$curioSlot(Player player, IDynamicStackHandler handler, int index, String identifier,
			int x, int y, NonNullList<Boolean> renders) {
		int k = CuriosColumns.indexFromCuriosY(y);
		return ShadedCurioSlot.of(player, handler, index, identifier, CuriosColumns.slotX(k, cosmetic()), CuriosColumns.slotY(k), renders);
	}

	@Redirect(method = "lambda$scrollToIndex$2", at = @At(value = "NEW",
			target = "(Lnet/minecraft/world/entity/player/Player;Ltop/theillusivec4/curios/api/type/inventory/IDynamicStackHandler;ILjava/lang/String;II)Ltop/theillusivec4/curios/common/inventory/CosmeticCurioSlot;"),
			remap = false, require = 1)
	private CosmeticCurioSlot creativeequipment$cosmeticSlot(Player player, IDynamicStackHandler handler, int index, String identifier,
			int x, int y) {
		int k = CuriosColumns.indexFromCuriosY(y);
		return new CosmeticCurioSlot(player, handler, index, identifier, CuriosColumns.cosmeticX(k, true), CuriosColumns.slotY(k));
	}

	/**
	 * Whether the columns are cosmetic-wide. Curios sets its cosmetic flag in the constructor's first pass (first page) and
	 * again while adding cosmetic slots, after the plain slots, so any cosmetic slot type is checked here up front.
	 */
	private boolean cosmetic() {
		CuriosContainer self = (CuriosContainer) (Object) this;
		if (self.hasCosmeticColumn()) return true;
		return self.curiosHandler.map(h -> h.getCurios().values().stream().anyMatch(s -> s.isVisible() && s.hasCosmetic()
				&& s.getSlots() > 0)).orElse(false);
	}

	@Inject(method = "scrollToIndex", at = @At("TAIL"), remap = false, require = 1)
	private void creativeequipment$relayout(int index, CallbackInfo ci) {
		if (isLocalWorld) com.SaintAlfonzo.creativeequipment.compat.CuriosScreenColumnsClient.relayout((CuriosContainer) (Object) this);
	}

	@Inject(method = "canScroll", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
	private void creativeequipment$noScroll(CallbackInfoReturnable<Boolean> cir) {
		cir.setReturnValue(false);
	}

	@Inject(method = "scrollTo", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
	private void creativeequipment$noScrollTo(float pos, CallbackInfo ci) {
		ci.cancel();
	}
}
