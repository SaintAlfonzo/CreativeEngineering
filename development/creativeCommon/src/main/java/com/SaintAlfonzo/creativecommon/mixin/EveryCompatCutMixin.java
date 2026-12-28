package com.SaintAlfonzo.creativecommon.mixin;

import com.SaintAlfonzo.creativecommon.compat.BlockCuts;
import net.mehvahdjukaar.every_compat.api.CompatModule;
import net.mehvahdjukaar.moonlight.api.set.BlockType;
import net.minecraft.core.Registry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Every Compat 2.5.36 has no switch that stops a wood's blocks from registering: {@code WoodConfigs.isEntryEnabled} is
 * read for tabs, tags, recipes and assets only. Every entry set ({@code SimpleEntrySet}, {@code ItemOnlyEntrySet},
 * {@code QuarkSimpleEntrySet}) asks {@code CompatModule.isEntryAlreadyRegistered(name, woodType, BLOCK)} before it builds a
 * block, and skips the block, its item and its place in the set's block entity type when the answer is true. Answering
 * true for the ids in {@link BlockCuts} drops them the way Every Compat drops a block another mod already provides
 * (perf.md 11.4, TODO {@code performance-and-server #42}). Sets that build on another set (Quark trapped chests,
 * Handcrafted counter and cupboard items) already check that set's blocks and skip as well.
 */
@Mixin(value = CompatModule.class, remap = false)
public abstract class EveryCompatCutMixin {

	@Shadow(remap = false)
	public abstract String shortenedId();

	@Inject(method = "isEntryAlreadyRegistered", at = @At("HEAD"), cancellable = true, remap = false)
	private void creativecommon$cutBlocks(String blockId, BlockType blockType, Registry<?> registry, CallbackInfoReturnable<Boolean> cir) {
		if (blockType == null || blockId == null) return;
		// SimpleEntrySet passes the bare name, QuarkSimpleEntrySet the full path: the registered id is
		// <module short id>/<wood namespace>/<name> either way
		String name = blockId.substring(blockId.lastIndexOf('/') + 1);
		if (BlockCuts.isEveryCompatCut(shortenedId() + "/" + blockType.getNamespace() + "/" + name)) cir.setReturnValue(true);
	}
}
