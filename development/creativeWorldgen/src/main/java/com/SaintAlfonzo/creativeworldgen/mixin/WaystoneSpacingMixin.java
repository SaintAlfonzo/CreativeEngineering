// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeworldgen.mixin;

import net.minecraft.world.level.levelgen.structure.pools.SinglePoolElement;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Empty marker: after it is applied, {@code WorldgenMixinPlugin#postApply} edits the distance check Waystones' mixin
 * merged into this class ({@code worldgen.WaystoneSpacing}). Mixin 0.8.5 cannot inject into another mixin's handler.
 * The priority puts it after Waystones' mixin.
 */
@Mixin(value = SinglePoolElement.class, remap = false, priority = 1500)
public abstract class WaystoneSpacingMixin {}
