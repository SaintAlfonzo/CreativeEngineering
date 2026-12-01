// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import com.SaintAlfonzo.creativecommon.perf.PerfLoad;
import com.mojang.datafixers.DataFixer;
import net.minecraft.SharedConstants;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.datafix.DataFixTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * T5 perf hook (perf.md 3.9): data fixer time from the callers of NbtUtils.update, so every mod's hook on update counts
 * (Steam 'n' Rails cancels at update's RETURN, which would skip a RETURN inject inside it). The ModifyArg passes the
 * fix type through unchanged and starts the timer; the INVOKE-after inject stops it. Callers: saved data
 * (DimensionDataStorage.readTagFromDisk m_78158_), chunks (ChunkStorage.upgradeChunkTag m_188288_), entity chunks
 * (EntityStorage.upgradeChunkTag m_156572_), players (PlayerDataStorage.load m_78435_), structure templates
 * (StructureTemplateManager.readStructure m_230404_), structure checks (StructureCheck.tryLoadFromStorage m_226733_).
 */
@Mixin(targets = {"net.minecraft.world.level.storage.DimensionDataStorage", "net.minecraft.world.level.chunk.storage.ChunkStorage",
		"net.minecraft.world.level.chunk.storage.EntityStorage", "net.minecraft.world.level.storage.PlayerDataStorage",
		"net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager",
		"net.minecraft.world.level.levelgen.structure.StructureCheck"}, remap = false)
public abstract class DataFixCallerPerfMixin {
	private static final String UPDATE4 = "Lnet/minecraft/nbt/NbtUtils;m_129213_(Lcom/mojang/datafixers/DataFixer;"
			+ "Lnet/minecraft/util/datafix/DataFixTypes;Lnet/minecraft/nbt/CompoundTag;I)Lnet/minecraft/nbt/CompoundTag;";
	private static final String UPDATE5 = "Lnet/minecraft/nbt/NbtUtils;m_129218_(Lcom/mojang/datafixers/DataFixer;"
			+ "Lnet/minecraft/util/datafix/DataFixTypes;Lnet/minecraft/nbt/CompoundTag;II)Lnet/minecraft/nbt/CompoundTag;";

	@ModifyArg(method = {"m_78158_", "m_188288_"}, remap = false, require = 0, index = 1,
			at = @At(value = "INVOKE", target = UPDATE5, remap = false))
	private DataFixTypes creativecommon$perfFixCall5(DataFixer fixer, DataFixTypes type, CompoundTag tag, int from, int to) {
		PerfLoad.fixCall(type, from, to);
		return type;
	}

	@ModifyArg(method = {"m_188288_", "m_156572_", "m_78435_", "m_230404_", "m_226733_"}, remap = false, require = 0, index = 1,
			at = @At(value = "INVOKE", target = UPDATE4, remap = false))
	private DataFixTypes creativecommon$perfFixCall4(DataFixer fixer, DataFixTypes type, CompoundTag tag, int from) {
		PerfLoad.fixCall(type, from, SharedConstants.getCurrentVersion().getWorldVersion());
		return type;
	}

	@Inject(method = {"m_78158_", "m_188288_", "m_156572_", "m_78435_", "m_230404_", "m_226733_"}, remap = false, require = 0,
			at = {@At(value = "INVOKE", target = UPDATE5, shift = At.Shift.AFTER, remap = false),
					@At(value = "INVOKE", target = UPDATE4, shift = At.Shift.AFTER, remap = false)})
	private void creativecommon$perfFixReturned(CallbackInfoReturnable<?> cir) {
		PerfLoad.fixReturned();
	}
}
