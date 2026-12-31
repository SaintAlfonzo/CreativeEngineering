// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.storage.ShareTagContents;
import net.minecraft.network.protocol.game.ServerboundSetCreativeModeSlotPacket;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * The creative menu sends the share tag, which holds the contents, of the items in {@link ShareTagContents} instead of
 * their plain tag. Creative Delight does the same for lunchboxes; either mixin leaves the other's answer in place.
 *
 * <p>SRG name with {@code remap = false} (no refmap in this build).
 */
@Mixin(ServerboundSetCreativeModeSlotPacket.class)
public abstract class CreativeSlotContentsMixin {

	// m_5779_ write; writeItemStack is Forge's method, its flag picks the share tag
	@ModifyArg(method = "m_5779_", remap = false, require = 1, at = @At(value = "INVOKE", remap = false,
			target = "Lnet/minecraft/network/FriendlyByteBuf;writeItemStack(Lnet/minecraft/world/item/ItemStack;Z)Lnet/minecraft/network/FriendlyByteBuf;"), index = 1)
	private boolean creativecompat$sendContents(ItemStack stack, boolean shareTag) {
		return shareTag || ShareTagContents.carries(stack);
	}
}
