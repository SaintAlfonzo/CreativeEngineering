// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.cats.CatGifts;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Cat;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Half of a Witchling cat's morning gifts come from the brewing table ({@code m_28215_} giveMorningGift, {@code m_79217_} LootTables.get). */
@Mixin(targets = "net.minecraft.world.entity.animal.Cat$CatRelaxOnOwnerGoal", remap = false)
public abstract class CatGiftTableMixin {

	@Shadow(remap = false)
	@Final
	private Cat f_28198_;

	@ModifyArg(method = "m_28215_", remap = false, at = @At(value = "INVOKE", remap = false,
			target = "Lnet/minecraft/world/level/storage/loot/LootTables;m_79217_(Lnet/minecraft/resources/ResourceLocation;)Lnet/minecraft/world/level/storage/loot/LootTable;"))
	private ResourceLocation creativecompat$giftTable(ResourceLocation usual) {
		return CatGifts.table(f_28198_, usual);
	}
}
