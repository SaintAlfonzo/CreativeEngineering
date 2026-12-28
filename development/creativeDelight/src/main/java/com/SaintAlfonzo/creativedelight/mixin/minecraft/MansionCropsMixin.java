// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.mixin.minecraft;

import com.SaintAlfonzo.creativedelight.farm.VillageFarmCrops;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.structures.WoodlandMansionPieces;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Crops in the woodland mansion's rooms grow what fits the biome (farming/crops #16, {@link VillageFarmCrops}). The mansion
 * is not a jigsaw structure, so its pieces get the processor from their place settings ({@code makeSettings}, SRG {@code m_230204_}).
 */
@Mixin(value = WoodlandMansionPieces.WoodlandMansionPiece.class, remap = false)
public abstract class MansionCropsMixin {

	@Inject(method = "m_230204_", at = @At("RETURN"), remap = false, require = 1)
	private static void creativedelight$crops(Mirror mirror, Rotation rotation, CallbackInfoReturnable<StructurePlaceSettings> cir) {
		cir.getReturnValue().addProcessor(new VillageFarmCrops("auto", true));
	}
}
