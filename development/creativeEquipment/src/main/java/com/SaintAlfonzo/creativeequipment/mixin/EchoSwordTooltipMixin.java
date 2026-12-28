package com.SaintAlfonzo.creativeequipment.mixin;

import java.util.List;

import create_deep_dark.item.EchoSwordItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Drops the echo sword's own three tooltip lines ("On hit, inflicts to target:", Weakness, Darkness); the tool effect
 * framework writes the lines of its row ({@link EchoSwordEffectProcedureMixin}).
 */
@Mixin(value = EchoSwordItem.class, remap = false)
public abstract class EchoSwordTooltipMixin {

	@Redirect(method = "m_7373_", at = @At(value = "INVOKE", target = "Ljava/util/List;add(Ljava/lang/Object;)Z"))
	private boolean creativeequipment$noLine(List<Object> tooltip, Object line) {
		return false;
	}
}
