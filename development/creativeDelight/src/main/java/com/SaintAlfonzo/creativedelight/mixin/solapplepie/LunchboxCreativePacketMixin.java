// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.mixin.solapplepie;

import com.SaintAlfonzo.creativedelight.lunchbox.LunchboxSync;
import net.minecraft.network.protocol.game.ServerboundSetCreativeModeSlotPacket;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * A lunchbox moved in the creative menu keeps its food (LB-25). The menu sends the client's stack back with its plain tag,
 * not Forge's share tag, and the food is in neither ({@link LunchboxSync}). The server takes this packet from a player in
 * creative mode only, so nothing new can be written in survival.
 *
 * <p>SRG name with {@code remap = false} (no refmap in this build).
 */
@Mixin(ServerboundSetCreativeModeSlotPacket.class)
public abstract class LunchboxCreativePacketMixin {

	// m_5779_ write; writeItemStack is Forge's method, its flag picks the share tag
	@ModifyArg(method = "m_5779_", remap = false, at = @At(value = "INVOKE", remap = false,
			target = "Lnet/minecraft/network/FriendlyByteBuf;writeItemStack(Lnet/minecraft/world/item/ItemStack;Z)Lnet/minecraft/network/FriendlyByteBuf;"), index = 1)
	private boolean creativedelight$sendFood(ItemStack stack, boolean shareTag) {
		return shareTag || LunchboxSync.carries(stack);
	}
}
