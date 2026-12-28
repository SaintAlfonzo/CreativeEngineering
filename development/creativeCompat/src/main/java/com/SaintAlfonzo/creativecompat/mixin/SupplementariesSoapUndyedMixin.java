// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.compat.UndyedLook;
import com.SaintAlfonzo.creativecompat.dyeing.BlockSwap;
import com.SaintAlfonzo.creativecompat.dyeing.WorldDye;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Soap on a placed block. Its color step is {@link WorldDye#wash}: the undyed look of sets with no base
 * ({@link UndyedLook}), blocks in {@code #creativecompat:no_soap_wash} left alone, and the block entity kept in place;
 * Supplementaries copied it after the old block's removal code had run, which doubled a pot's items. Its last step first
 * asks {@link WorldDye#clean} (colors in block entities, moss, rust, dirt), and takes wax and patina off both halves of a
 * door at once.
 */
@Pseudo
@Mixin(targets = "net.mehvahdjukaar.supplementaries.common.misc.SoapWashableHelper", remap = false)
public abstract class SupplementariesSoapUndyedMixin {

	/** Whether the last step changed the block; per thread, the client answers the same click. */
	@Unique
	private static final ThreadLocal<Boolean> creativecompat$CHANGED = ThreadLocal.withInitial(() -> false);

	@Inject(method = "tryChangingColor", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
	private static void creativeengineering$undyedBlock(Level level, BlockPos pos, BlockState state, CallbackInfoReturnable<Boolean> cir) {
		cir.setReturnValue(WorldDye.wash(level, pos, state));
	}

	@Inject(method = "tryUnoxidise", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
	private static void creativecompat$cleanTwin(Level level, BlockPos pos, BlockState state, CallbackInfoReturnable<Boolean> cir) {
		boolean cleaned = WorldDye.clean(level, pos, state);
		creativecompat$CHANGED.set(cleaned);
		if (cleaned) cir.setReturnValue(true);
	}

	@Redirect(method = "tryUnoxidise", remap = false, require = 1, at = @At(value = "INVOKE", remap = false,
			target = "Lnet/minecraft/world/level/Level;m_7731_(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z"))
	private static boolean creativecompat$wholeBlock(Level level, BlockPos pos, BlockState clean, int flags) {
		BlockState state = level.getBlockState(pos);
		boolean changed = level.isClientSide ? BlockSwap.fits(level, pos, state, clean.getBlock())
				: BlockSwap.swap(level, pos, state, clean.getBlock());
		creativecompat$CHANGED.set(changed);
		return changed;
	}

	/** No soap is used for a block that could not change. */
	@Inject(method = "tryUnoxidise", at = @At("RETURN"), cancellable = true, remap = false, require = 1)
	private static void creativecompat$onlyWhenChanged(Level level, BlockPos pos, BlockState state, CallbackInfoReturnable<Boolean> cir) {
		if (cir.getReturnValueZ() && !creativecompat$CHANGED.get()) cir.setReturnValue(false);
	}
}
