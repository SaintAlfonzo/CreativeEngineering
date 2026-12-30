// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.solraspberrypie.mixin.client;

import com.SaintAlfonzo.solraspberrypie.client.TastedCount;
import com.cazsius.solcarrot.tracking.ProgressInfo;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.Slice;

/**
 * The milestone line of the Food Dictionary's first page: its foods tasted label, that label's tooltip and the check for the
 * total show the count without removed foods ({@link TastedCount}, food-tuning #91). The first two reads place the line
 * between Carrot's milestones and keep its own number. Gated on solcarrot (RpMixinPlugin).
 */
@Mixin(targets = "com.cazsius.solcarrot.client.gui.ProgressGraph", remap = false)
public abstract class CarrotProgressGraphMixin {
	@Redirect(method = "<init>", at = @At(value = "FIELD", opcode = Opcodes.GETFIELD,
			target = "Lcom/cazsius/solcarrot/tracking/ProgressInfo;foodsEaten:I"),
			slice = @Slice(from = @At(value = "FIELD", opcode = Opcodes.GETFIELD, ordinal = 2,
					target = "Lcom/cazsius/solcarrot/tracking/ProgressInfo;foodsEaten:I")), require = 3)
	private int solrp$tasted(ProgressInfo info) {
		return TastedCount.shown(info);
	}
}
