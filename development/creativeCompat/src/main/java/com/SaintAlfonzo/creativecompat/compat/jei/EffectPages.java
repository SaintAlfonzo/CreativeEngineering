// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.compat.jei;

import java.util.List;

import com.SaintAlfonzo.creativecompat.CompatConfig;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Size and provider list of JEED's effect pages in JEI ([jei] effectTextHeight, collapsedEffects). JEED lays out a
 * page of {@link #JEED_HEIGHT} pixels, {@link #JEED_TEXT} of them for the text and the provider slots at the bottom;
 * the page grows by what the text grows.
 */
public final class EffectPages {

	public static final int JEED_TEXT = 90;
	public static final int JEED_HEIGHT = 125;
	/** One row of provider slots, the height JEED takes off the text for it. */
	public static final int ONE_ROW = 20;
	/** Left edge of the middle one of JEED's seven slots. */
	public static final int MIDDLE_SLOT_X = 71;
	public static final int SLOT_PITCH = 19;

	/** JEED's effect page, as the mixins see it. */
	public interface Page {
		MobEffectInstance creativeengineering$effect();

		List<ItemStack> creativeengineering$providers();
	}

	private EffectPages() {}

	public static int textHeight() {
		return CompatConfig.JEI.effectTextHeight.get();
	}

	/** Pixels the page is taller than JEED's own. */
	public static int extra() {
		return textHeight() - JEED_TEXT;
	}

	/** True when the effect's providers share one slot that cycles through them. */
	public static boolean collapsed(MobEffect effect) {
		var id = ForgeRegistries.MOB_EFFECTS.getKey(effect);
		return id != null && CompatConfig.JEI.collapsedEffects.get().contains(id.toString());
	}

	public static boolean collapsed(Object page) {
		return page instanceof Page p && collapsed(p.creativeengineering$effect().getEffect());
	}
}
