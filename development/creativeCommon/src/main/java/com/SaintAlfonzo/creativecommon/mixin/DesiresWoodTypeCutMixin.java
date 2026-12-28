// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import com.tterrag.registrate.util.nullness.NonNullSupplier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import uwu.lopyluna.create_dd.registry.DesiresWoodType;
import uwu.lopyluna.create_dd.registry.helper.woodtype.WoodEntry;

import java.util.Arrays;
import java.util.Objects;

/**
 * The two runtime readers of a Create: Dreams &amp; Desires wood entry, for a wood {@link DesiresWoodCutMixin} left out
 * (all its fields null; perf.md 11.4, TODO {@code performance-and-server #44}):
 * <ul>
 *   <li>the sliding door block entity type lists {@code ROSE.slidingDoor} among its valid blocks (class init); a null
 *       supplier there would throw when the type is built, so nulls are dropped from that list;</li>
 *   <li>{@code regStrippables(entry)} at common setup reads {@code entry.log.get()}; it is skipped for an entry with no
 *       log.</li>
 * </ul>
 * The other readers are not run in a game: the cutting recipe generator is data generation only, and the folding door
 * partial model of the cut wood only names a model file in the jar, never a block.
 */
@Mixin(value = DesiresWoodType.class, remap = false)
public abstract class DesiresWoodTypeCutMixin {

	@ModifyArg(method = "<clinit>", remap = false,
			at = @At(value = "INVOKE", remap = false,
					target = "Lcom/tterrag/registrate/builders/BlockEntityBuilder;validBlocks([Lcom/tterrag/registrate/util/nullness/NonNullSupplier;)Lcom/tterrag/registrate/builders/BlockEntityBuilder;"))
	@SuppressWarnings("rawtypes")
	private static NonNullSupplier[] creativecommon$dropCutDoors(NonNullSupplier[] blocks) {
		return Arrays.stream(blocks).filter(Objects::nonNull).toArray(NonNullSupplier[]::new);
	}

	@Inject(method = "regStrippables(Luwu/lopyluna/create_dd/registry/helper/woodtype/WoodEntry;)V", at = @At("HEAD"),
			cancellable = true, remap = false)
	private static void creativecommon$skipCutWood(WoodEntry entry, CallbackInfo ci) {
		if (entry == null || entry.log == null || entry.wood == null) ci.cancel();
	}
}
