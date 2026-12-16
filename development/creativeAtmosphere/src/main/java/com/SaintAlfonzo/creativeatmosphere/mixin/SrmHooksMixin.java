// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.mixin;

import com.SaintAlfonzo.creativecompat.compat.HookFaults;
import com.SaintAlfonzo.creativeatmosphere.compat.SnowRealMagic;
import com.SaintAlfonzo.creativeatmosphere.compat.SrmHeldSnow;
import com.SaintAlfonzo.creativeatmosphere.compat.StormSnow;
import com.SaintAlfonzo.creativeatmosphere.melting.Melting;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Snow! Real Magic's {@code Hooks} (snow_real_magic.md 4c):
 * <ul>
 *   <li>{@code placeLayersOn} (storm piling, falling snow landing, snow put into a plant by hand): new snow turns the
 *       block's snowy look back on (R19). Onto a layer block that is not snow (a salt layer) it adds nothing: SRM would
 *       grow the salt with snow layers (bug B3). Snow no player placed (falling snow, storm piling) is refused
 *       within {@code [melting] fireRange} of magma ({@code mod-integration #15}); in a storm it stops at
 *       the storm peak and is recorded as storm snow ({@code compat.StormSnow}, {@code mod-integration #63}). Onto a
 *       snow-holding fence, gate, wall, slab or stairs the layers go into its count ({@code compat.SrmHeldSnow},
 *       CS-39).</li>
 *   <li>{@code canSnowSurvive}: snow lies on a snow-holding block whose snow reaches its top (CS-39).</li>
 *   <li>{@code randomTick} (SRM's replacement of every snow-layer block's random tick): only snow and SRM's snowy
 *       plant pile up in storms; a salt layer keeps its own rules (B3). In a storm the layers a tick grows are
 *       recorded as storm snow ({@code StormSnow#beforeTick}, SRM-36).</li>
 * </ul>
 * Gated on {@code snowrealmagic}; {@code require = 0}.
 */
@Pseudo
@Mixin(targets = "snownee.snow.Hooks", remap = false)
public abstract class SrmHooksMixin {

	@Inject(method = "placeLayersOn", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
	private static void creativecompat$newSnow(Level level, BlockPos pos, int layers, boolean fallingEffect,
											   BlockPlaceContext context, boolean playSound, boolean canConvert,
											   CallbackInfoReturnable<Boolean> cir) {
		try {
			if (SnowRealMagic.notSnowLayer(level.getBlockState(pos))) {
				cir.setReturnValue(false);
				return;
			}
			if (context == null || context.getPlayer() == null) {
				// snow no player placed (falling snow landing, storm piling): none within fireRange of magma
				if (Melting.magmaBlocksFreezing(level, pos)) {
					cir.setReturnValue(false);
					return;
				}
				// storms pile to the storm peak and their layers are recorded for the melt after (mod-integration #63)
				if (!StormSnow.beforePlace(level, pos, fallingEffect)) {
					StormSnow.afterPlace(level);
					cir.setReturnValue(false);
					return;
				}
				placing.set(placing.get() + 1);
			}
			SnowRealMagic.lookOn(level, pos);
			// snow-holding fences, gates, walls, slabs, stairs take the layers into their count (CS-39)
			Boolean held = SrmHeldSnow.place(level, pos, layers, canConvert);
			if (held != null) {
				creativeatmosphere$stormRecord(level, pos, layers, fallingEffect, context, playSound, canConvert, cir);
				cir.setReturnValue(held);
			}
		} catch (Throwable t) {
			HookFaults.once("SrmHooksMixin#placeLayersOn", t);
		}
	}

	@Inject(method = "canSnowSurvive", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
	private static void creativeatmosphere$onFullHeld(BlockState state, BlockGetter level, BlockPos pos,
													CallbackInfoReturnable<Boolean> cir) {
		try {
			if (SrmHeldSnow.fullBelow(level, pos)) cir.setReturnValue(true);
		} catch (Throwable t) {
			HookFaults.once("SrmHooksMixin#canSnowSurvive", t);
		}
	}

	/** Nesting of natural placeLayersOn calls that went through {@link StormSnow#beforePlace} on this thread. */
	private static final ThreadLocal<Integer> placing = ThreadLocal.withInitial(() -> 0);

	@Inject(method = "placeLayersOn", at = @At("RETURN"), remap = false, require = 0)
	private static void creativeatmosphere$stormRecord(Level level, BlockPos pos, int layers, boolean fallingEffect,
													 BlockPlaceContext context, boolean playSound, boolean canConvert,
													 CallbackInfoReturnable<Boolean> cir) {
		try {
			int n = placing.get();
			if (n <= 0) return;
			placing.set(n - 1);
			StormSnow.afterPlace(level);
		} catch (Throwable t) {
			HookFaults.once("SrmHooksMixin#stormRecord", t);
		}
	}

	@Inject(method = "randomTick", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
	private static void creativecompat$snowOnly(BlockState state, ServerLevel level, BlockPos pos, RandomSource random,
												CallbackInfo ci) {
		if (SnowRealMagic.notSnowLayer(state)) {
			ci.cancel();
			return;
		}
		try {
			StormSnow.beforeTick(level, pos);
		} catch (Throwable t) {
			HookFaults.once("SrmHooksMixin#randomTick", t);
		}
	}

	/**
	 * SRM's storm piling in its snow random tick asks {@code isThundering}: only a blizzard counts (winter, a climate
	 * whose snow is seasonal; plan_cold_sweat.md 11.19, {@code Precipitation#blizzard}).
	 */
	@Redirect(method = "randomTick", remap = false, require = 0, at = @At(value = "INVOKE", remap = false,
			target = "Lnet/minecraft/server/level/ServerLevel;m_46470_()Z"))
	private static boolean creativeatmosphere$blizzardPiling(ServerLevel level, BlockState state, ServerLevel same,
			BlockPos pos, RandomSource random) {
		try {
			return com.SaintAlfonzo.creativeatmosphere.temperature.Precipitation.blizzard(level, pos);
		} catch (Throwable t) {
			HookFaults.once("SrmHooksMixin#blizzardPiling", t);
			return level.isThundering();
		}
	}

	/** Storm layers a random tick grew are recorded as storm snow (SRM-36, {@code mod-integration #128}). */
	@Inject(method = "randomTick", at = @At("RETURN"), remap = false, require = 0)
	private static void creativeatmosphere$stormTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random,
												  CallbackInfo ci) {
		try {
			StormSnow.afterTick(level);
		} catch (Throwable t) {
			HookFaults.once("SrmHooksMixin#stormTick", t);
		}
	}
}
