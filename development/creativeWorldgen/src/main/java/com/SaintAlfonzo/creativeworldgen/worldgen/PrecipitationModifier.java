// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeworldgen.worldgen;

import com.SaintAlfonzo.creativeworldgen.CreativeWorldgen;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.world.level.biome.Biome;
import net.minecraftforge.common.world.BiomeModifier;
import net.minecraftforge.common.world.ModifiableBiomeInfo;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Biome modifier type {@code creativeworldgen:precipitation}: sets the declared precipitation ({@code none}, {@code rain}
 * or {@code snow}) of the listed biomes in the modify phase, the data route for a biome's climate without copying its
 * whole biome JSON. Used by {@code forge/biome_modifier/frozen_snowfall.json}: frozen-typed biomes that declare no
 * precipitation declare snow (plan_cold_sweat.md 11.19, row temperature #117), so the renderer, Pretty Rain, Cool Rain and
 * the pack's snowfall draw and settle snow there in storms.
 */
public record PrecipitationModifier(HolderSet<Biome> biomes, Biome.Precipitation precipitation) implements BiomeModifier {

	public static final Codec<PrecipitationModifier> CODEC = RecordCodecBuilder.create(i -> i.group(
			Biome.LIST_CODEC.fieldOf("biomes").forGetter(PrecipitationModifier::biomes),
			Biome.Precipitation.CODEC.fieldOf("precipitation").forGetter(PrecipitationModifier::precipitation)
	).apply(i, PrecipitationModifier::new));

	@Override
	public void modify(Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
		if (phase == Phase.MODIFY && biomes.contains(biome)) builder.getClimateSettings().setPrecipitation(precipitation);
	}

	@Override
	public Codec<? extends BiomeModifier> codec() {
		return Registration.PRECIPITATION.get();
	}

	/** Holder class, so headless tests can load the codec without Forge's registries. */
	private static final class Registration {
		static final DeferredRegister<Codec<? extends BiomeModifier>> SERIALIZERS =
				DeferredRegister.create(ForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS, CreativeWorldgen.NS);
		static final RegistryObject<Codec<PrecipitationModifier>> PRECIPITATION =
				SERIALIZERS.register("precipitation", () -> CODEC);
	}

	public static void register(IEventBus modBus) {
		Registration.SERIALIZERS.register(modBus);
	}
}
