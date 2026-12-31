// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.storage.ShareTagContents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * What an old Wardrobe backpack still holds is sent to the client with or without a tag on it ({@link ShareTagContents}).
 * Wardrobe's own methods send it only with one, write it into the live stack's tag as {@code Inventory}, and fail on a tag
 * without that key.
 */
@Mixin(targets = {"net.mcreator.warbrode.item.BackpackItem", "net.mcreator.warbrode.item.LargeBackpackItem", "net.mcreator.warbrode.item.TravelBackpackItem"}, remap = false)
public abstract class WardrobeBackpackContentsMixin implements ShareTagContents.Carrier {

	@Inject(method = "getShareTag", at = @At("HEAD"), cancellable = true, require = 1, remap = false)
	private void creativecompat$sendContents(ItemStack stack, CallbackInfoReturnable<CompoundTag> cir) {
		cir.setReturnValue(ShareTagContents.write(stack, "Inventory"));
	}

	@Inject(method = "readShareTag", at = @At("HEAD"), cancellable = true, require = 1, remap = false)
	private void creativecompat$readContents(ItemStack stack, CompoundTag nbt, CallbackInfo ci) {
		ShareTagContents.read(stack, nbt, "Inventory");
		ci.cancel();
	}
}
