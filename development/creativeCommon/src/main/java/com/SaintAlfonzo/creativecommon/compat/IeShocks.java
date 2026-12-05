// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.compat;

import blusunrize.immersiveengineering.common.entities.RevolvershotEntity;
import blusunrize.immersiveengineering.common.util.IEDamageSources;
import com.SaintAlfonzo.creativecommon.effect.ShockRules;
import net.minecraft.world.damagesource.DamageSource;

/** Immersive Engineering's shock sources for {@code effect/Shocked}. Loaded only with the mod. */
public final class IeShocks {

	private IeShocks() {}

	/** Shocked level of a live wire hit (copper I, electrum II, steel III), 0 for any other source. */
	public static int wireLevel(DamageSource source) {
		return source instanceof IEDamageSources.ElectricDamageSource electric && "ieWireShock".equals(source.getMsgId())
				? ShockRules.wireLevel(electric.source.level) : 0;
	}

	/** A bullet from a revolver with Amplifier Electron Tubes. */
	public static boolean electroShot(DamageSource source) {
		return source.getDirectEntity() instanceof RevolvershotEntity shot && shot.bulletElectro;
	}
}
