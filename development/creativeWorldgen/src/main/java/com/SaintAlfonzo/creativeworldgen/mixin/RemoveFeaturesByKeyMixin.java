// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeworldgen.mixin;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraftforge.common.world.BiomeModifier;
import net.minecraftforge.common.world.ForgeBiomeModifiers;
import net.minecraftforge.common.world.ModifiableBiomeInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * {@code forge:remove_features} by id as well (wild-crops #20, SQ-WCD-01). Forge removes a feature only when the
 * biome's holder is the same object as the one the modifier's list resolved ({@code removeIf(features::contains)};
 * Holder.Reference has no equals). A feature a mod adds from Java with its BuiltinRegistries holder (Myrtrees adds
 * {@code minecraft:rubber_tree_placement} that way, through Architectury's ADD phase) is a different object from the
 * datapack registry's copy, so Forge leaves it in every biome. After Forge's own pass this removes, in the same steps
 * and biomes, every remaining feature whose id is in the modifier's list. Features without an id are untouched.
 */
@Mixin(value = ForgeBiomeModifiers.RemoveFeaturesBiomeModifier.class, remap = false)
public abstract class RemoveFeaturesByKeyMixin {

	@Inject(method = "modify", at = @At("TAIL"), remap = false)
	private void creativeworldgen$removeById(Holder<Biome> biome, BiomeModifier.Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder,
			CallbackInfo ci) {
		if (phase != BiomeModifier.Phase.REMOVE) return;
		ForgeBiomeModifiers.RemoveFeaturesBiomeModifier self = (ForgeBiomeModifiers.RemoveFeaturesBiomeModifier) (Object) this;
		if (!self.biomes().contains(biome)) return;
		Set<ResourceLocation> ids = new HashSet<>();
		for (Holder<PlacedFeature> h : self.features()) h.unwrapKey().ifPresent(k -> ids.add(k.location()));
		if (ids.isEmpty()) return;
		for (GenerationStep.Decoration step : self.steps()) {
			builder.getGenerationSettings().getFeatures(step).removeIf(h -> h.unwrapKey().map(k -> ids.contains(k.location())).orElse(false));
		}
	}
}
