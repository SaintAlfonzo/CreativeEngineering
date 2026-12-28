// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.cats.CozyCats;
import net.cozy.cozysimprovedcats.entity.custom.ImprovedCatEntity;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Domestication Innovation gives every cat a saved command and holds its follow goal unless that is 2 (follow). Cozy cats
 * keep their mode elsewhere, so in Follow they stood still. This overrides the {@code getCommand} DI's mixin puts on
 * {@code Cat}: the command follows from Cozy's mode ({@link CozyCats#diCommand}).
 */
@Mixin(value = ImprovedCatEntity.class, remap = false)
public abstract class CozyCatDiCommandMixin {

	public int getCommand() {
		return CozyCats.diCommand((ImprovedCatEntity) (Object) this);
	}
}
