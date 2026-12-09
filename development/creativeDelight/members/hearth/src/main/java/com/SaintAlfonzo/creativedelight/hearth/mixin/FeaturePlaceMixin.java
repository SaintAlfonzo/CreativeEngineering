// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.hearth.mixin;

import com.SaintAlfonzo.creativedelight.hearth.salt.SaltEvents;
import net.minecraft.world.level.levelgen.feature.Feature;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Feature#place(config, level, generator, random, origin) (m_225028_): marks the thread as placing a feature, so a Rock
 * Salt Block a feature sets in a loaded level ({@code /place feature}) stays The Salt's block instead of becoming a salt
 * lick ({@link SaltEvents#afterPlace}, seasoning #31). Every feature, nested ones included, passes this method.
 */
@Mixin(value = Feature.class, remap = false)
public abstract class FeaturePlaceMixin {
    @Inject(method = "m_225028_", at = @At("HEAD"), remap = false)
    private void hearthandharvest$enterFeature(CallbackInfoReturnable<Boolean> cir) {
        SaltEvents.FEATURE_DEPTH.get()[0]++;
    }

    @Inject(method = "m_225028_", at = @At("RETURN"), remap = false)
    private void hearthandharvest$leaveFeature(CallbackInfoReturnable<Boolean> cir) {
        int[] depth = SaltEvents.FEATURE_DEPTH.get();
        if (depth[0] > 0) {
            depth[0]--;
        }
    }
}
