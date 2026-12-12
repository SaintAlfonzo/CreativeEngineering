// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.frostbittenbackport.mixin;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionBrewing;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Opens {@code PotionBrewing.addMix}, so the Freezing brews are plain potion mixes that other brewing machines read too. */
@Mixin(PotionBrewing.class)
public interface PotionBrewingInvoker {
	@Invoker("addMix")
	static void frostbittenbackport$addMix(Potion from, Item ingredient, Potion to) {
		throw new AssertionError();
	}
}
