// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.frostbittenbackport.worldgen.rule;

import com.SaintAlfonzo.frostbittenbackport.FrostbittenBackport;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleTestType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/**
 * 26.4's ore target predicates missing in 1.19.2 (row {@code creative-split #8}): {@code any_of}, {@code all_of} and
 * {@code height_match}. 1.19.2's rule tests see only the block state; {@code height_match} reads the position the ore
 * feature is testing, which {@link com.SaintAlfonzo.frostbittenbackport.mixin.OreFeatureMixin} records around
 * {@code OreFeature.canPlaceOre}. Outside an ore feature it never matches.
 */
public final class FBRuleTests {
	private FBRuleTests() {}

	public static final DeferredRegister<RuleTestType<?>> RULE_TESTS = DeferredRegister.create(Registry.RULE_TEST_REGISTRY, FrostbittenBackport.MOD_ID);

	/** The position an ore feature is testing; null outside {@code canPlaceOre}. */
	public static final ThreadLocal<BlockPos> ORE_POS = new ThreadLocal<>();

	public static final RegistryObject<RuleTestType<AnyOf>> ANY_OF = RULE_TESTS.register("any_of", () -> () -> AnyOf.CODEC);
	public static final RegistryObject<RuleTestType<AllOf>> ALL_OF = RULE_TESTS.register("all_of", () -> () -> AllOf.CODEC);
	public static final RegistryObject<RuleTestType<HeightMatch>> HEIGHT_MATCH = RULE_TESTS.register("height_match", () -> () -> HeightMatch.CODEC);

	public static final class AnyOf extends RuleTest {
		static final Codec<AnyOf> CODEC = RecordCodecBuilder.create(i -> i.group(
				RuleTest.CODEC.listOf().fieldOf("rules").forGetter(t -> t.rules)).apply(i, AnyOf::new));
		final List<RuleTest> rules;

		AnyOf(List<RuleTest> rules) {
			this.rules = rules;
		}

		@Override
		public boolean test(BlockState state, RandomSource random) {
			for (RuleTest r : rules) if (r.test(state, random)) return true;
			return false;
		}

		@Override
		protected RuleTestType<?> getType() {
			return ANY_OF.get();
		}
	}

	public static final class AllOf extends RuleTest {
		static final Codec<AllOf> CODEC = RecordCodecBuilder.create(i -> i.group(
				RuleTest.CODEC.listOf().fieldOf("rules").forGetter(t -> t.rules)).apply(i, AllOf::new));
		final List<RuleTest> rules;

		AllOf(List<RuleTest> rules) {
			this.rules = rules;
		}

		@Override
		public boolean test(BlockState state, RandomSource random) {
			for (RuleTest r : rules) if (!r.test(state, random)) return false;
			return true;
		}

		@Override
		protected RuleTestType<?> getType() {
			return ALL_OF.get();
		}
	}

	public static final class HeightMatch extends RuleTest {
		static final Codec<HeightMatch> CODEC = RecordCodecBuilder.create(i -> i.group(
				Codec.INT.fieldOf("min_inclusive").forGetter(t -> t.min),
				Codec.INT.fieldOf("max_inclusive").forGetter(t -> t.max)).apply(i, HeightMatch::new));
		final int min, max;

		HeightMatch(int min, int max) {
			this.min = min;
			this.max = max;
		}

		@Override
		public boolean test(BlockState state, RandomSource random) {
			BlockPos p = ORE_POS.get();
			return p != null && p.getY() >= min && p.getY() <= max;
		}

		@Override
		protected RuleTestType<?> getType() {
			return HEIGHT_MATCH.get();
		}
	}
}
