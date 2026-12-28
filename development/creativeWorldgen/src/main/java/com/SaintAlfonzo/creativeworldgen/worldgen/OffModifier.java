// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeworldgen.worldgen;

import com.SaintAlfonzo.creativeworldgen.CreativeWorldgen;
import com.mojang.serialization.Codec;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraftforge.common.world.BiomeModifier;
import net.minecraftforge.common.world.ModifiableBiomeInfo;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Biome modifier type {@code creativeworldgen:off}: does nothing, like {@code forge:none}. The pack switches a mod's own
 * biome modifier off by writing this over its file (the biome rules, mob spawns, wild flowers and mushroom scripts,
 * and the hand-written overrides in kubejs/data).
 *
 * <p>Why not {@code forge:none}: its codec returns one shared instance, so every file after the first logs a boot
 * ERROR "Adding duplicate value 'NoneBiomeModifier@...' to registry" (69 on a fresh world, TODO pack/server #37).
 * This codec makes a new instance per file.
 */
public final class OffModifier implements BiomeModifier {

	public static final Codec<OffModifier> CODEC = Codec.unit(OffModifier::new);

	@Override
	public void modify(Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
	}

	@Override
	public Codec<? extends BiomeModifier> codec() {
		return Registration.OFF.get();
	}

	/** Holder class, so headless tests can load the codec without Forge's registries. */
	private static final class Registration {
		static final DeferredRegister<Codec<? extends BiomeModifier>> SERIALIZERS =
				DeferredRegister.create(ForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS, CreativeWorldgen.NS);
		static final RegistryObject<Codec<OffModifier>> OFF = SERIALIZERS.register("off", () -> CODEC);
	}

	public static void register(IEventBus modBus) {
		Registration.SERIALIZERS.register(modBus);
	}
}
