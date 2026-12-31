// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeworldgen.mixin;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * A structure template keeps the blocks of a kind (its jigsaw blocks) it was asked for in a plain HashMap. One template serves
 * the whole game, and structures are started on several threads at once: the game's world generation, Distant Horizons'
 * generator, structure searches. Two of them in the map at once is a ConcurrentModificationException, "Exception
 * generating new chunk" (feature_writeup/locate.md 3.3). The stored lists only depend on the template, so any order is right.
 */
@Mixin(value = StructureTemplate.Palette.class, remap = false)
public class StructureTemplatePaletteCacheMixin {

	@Shadow(remap = false) @Final @Mutable
	private Map<Block, List<StructureTemplate.StructureBlockInfo>> f_74646_;

	@Inject(method = "<init>", at = @At("RETURN"), require = 1, remap = false)
	private void creativeworldgen$concurrentCache(CallbackInfo ci) {
		f_74646_ = new ConcurrentHashMap<>();
	}
}
