// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.solraspberrypie.mixin.client;

import com.SaintAlfonzo.solraspberrypie.client.TastedCount;
import com.cazsius.solcarrot.tracking.ProgressInfo;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * The Food Dictionary's first page: "foods tasted" without the foods the pack removed ({@link TastedCount}, food-tuning
 * #91). The hearts gained below it stay Carrot's. Gated on solcarrot (RpMixinPlugin).
 */
@Mixin(targets = "com.cazsius.solcarrot.client.gui.StatListPage", remap = false)
public abstract class CarrotStatListMixin {
	@Redirect(method = "<init>", at = @At(value = "FIELD", opcode = Opcodes.GETFIELD,
			target = "Lcom/cazsius/solcarrot/tracking/ProgressInfo;foodsEaten:I"), require = 2)
	private int solrp$tasted(ProgressInfo info) {
		return TastedCount.shown(info);
	}
}
