// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeworldgen.visceralheap;

import com.SaintAlfonzo.creativeworldgen.CreativeWorldgen;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Feature {@code creativeworldgen:heap_teeth} (row mod-integration #195, plan_scratchpad_1214.md R39): teeth of bone blocks
 * in the Visceral Heap, standing on the floor or hanging from the ceiling. A sharp one tapers to a point and leans a
 * little; a round one keeps its width and has a rounded end. It starts in open air, looks up or down for a surface of the
 * {@code base} blocks and fills only air, so it never cuts into the flesh or blocks the far side.
 */
public final class HeapTeethFeature extends Feature<HeapTeethFeature.Config> {

	/** Blocks looked up or down for the surface. */
	private static final int REACH = 32;
	/** Open blocks kept between the tip and the far side. */
	private static final int GAP = 3;

	public record Config(HolderSet<Block> base, IntProvider height, float sharpChance, float hangingChance) implements FeatureConfiguration {

		public static final Codec<Config> CODEC = RecordCodecBuilder.create(i -> i.group(
				RegistryCodecs.homogeneousList(Registry.BLOCK_REGISTRY).fieldOf("base").forGetter(Config::base),
				IntProvider.codec(2, 24).fieldOf("height").forGetter(Config::height),
				Codec.floatRange(0.0F, 1.0F).fieldOf("sharp_chance").forGetter(Config::sharpChance),
				Codec.floatRange(0.0F, 1.0F).fieldOf("hanging_chance").forGetter(Config::hangingChance)
		).apply(i, Config::new));
	}

	private static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(ForgeRegistries.FEATURES, CreativeWorldgen.MOD_ID);

	static {
		FEATURES.register("heap_teeth", HeapTeethFeature::new);
	}

	private HeapTeethFeature() {
		super(Config.CODEC);
	}

	public static void register(IEventBus modBus) {
		FEATURES.register(modBus);
	}

	@Override
	public boolean place(FeaturePlaceContext<Config> context) {
		Config cfg = context.config();
		WorldGenLevel level = context.level();
		RandomSource random = context.random();
		if (!level.isEmptyBlock(context.origin())) return false;
		int dir = random.nextFloat() < cfg.hangingChance() ? -1 : 1;
		BlockPos.MutableBlockPos root = context.origin().mutable();
		int steps = 0;
		while (level.isEmptyBlock(root)) {
			if (++steps > REACH) return false;
			root.move(0, -dir, 0);
		}
		if (!level.getBlockState(root).is(cfg.base())) return false;
		int height = cfg.height().sample(random);
		int open = 0;
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		while (open < height + GAP && level.isEmptyBlock(pos.setWithOffset(root, 0, dir * (open + 1), 0))) open++;
		height = Math.min(height, open - GAP);
		if (height < 3) return false;

		boolean sharp = random.nextFloat() < cfg.sharpChance();
		float radius = sharp ? 0.7F + height * 0.12F + random.nextFloat() * 0.5F : 1.0F + random.nextFloat() * 1.2F;
		radius = Math.min(radius, 2.6F);
		float leanX = sharp ? (random.nextFloat() - 0.5F) * 0.5F : 0.0F;
		float leanZ = sharp ? (random.nextFloat() - 0.5F) * 0.5F : 0.0F;
		BlockState bone = Blocks.BONE_BLOCK.defaultBlockState();
		// one block into the surface, so a tooth on a slope has no gap under its edge
		for (int h = -1; h < height; h++) {
			float t = Math.max(0, h) / (float) height;
			float r = sharp ? radius * (1.0F - t) : h == height - 1 ? Math.max(0.0F, radius - 0.9F) : radius;
			float cx = leanX * Math.max(0, h) * t, cz = leanZ * Math.max(0, h) * t;
			int x0 = Math.round(cx), z0 = Math.round(cz);
			int w = (int) Math.ceil(r);
			for (int dx = -w; dx <= w; dx++) {
				for (int dz = -w; dz <= w; dz++) {
					if (dx * dx + dz * dz > r * r + 0.3F) continue;
					pos.setWithOffset(root, x0 + dx, dir * (h + 1), z0 + dz);
					if (level.isEmptyBlock(pos)) level.setBlock(pos, bone, Block.UPDATE_CLIENTS);
				}
			}
		}
		return true;
	}
}
