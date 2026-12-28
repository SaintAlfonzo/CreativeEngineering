// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeworldgen.worldgen;

import com.SaintAlfonzo.creativeworldgen.CreativeWorldgen;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Structure processor {@code creativeworldgen:ore_by_depth} (row structure-contents #1): every {@code replace} block of a
 * piece becomes one ore, picked by weight from the first of {@code bands} whose {@code min_y} is at or below the piece's
 * lowest layer. The pick comes from the piece's position, so the whole pile is one ore, also across chunk borders.
 * Used by the processor list {@code creativeworldgen:ore_pile_by_depth} for the iron ore pile of Terralith's old refinery.
 */
public final class OreByDepthProcessor extends StructureProcessor {

	record Ore(Block block, int weight) {
		static final Codec<Ore> CODEC = RecordCodecBuilder.create(i -> i.group(
				Registry.BLOCK.byNameCodec().fieldOf("block").forGetter(Ore::block),
				ExtraCodecs.POSITIVE_INT.optionalFieldOf("weight", 1).forGetter(Ore::weight)
		).apply(i, Ore::new));
	}

	record Band(int minY, List<Ore> ores) {
		static final Codec<Band> CODEC = RecordCodecBuilder.create(i -> i.group(
				Codec.INT.fieldOf("min_y").forGetter(Band::minY),
				ExtraCodecs.nonEmptyList(Ore.CODEC.listOf()).fieldOf("ores").forGetter(Band::ores)
		).apply(i, Band::new));
	}

	public static final Codec<OreByDepthProcessor> CODEC = RecordCodecBuilder.create(i -> i.group(
			Registry.BLOCK.byNameCodec().fieldOf("replace").forGetter(p -> p.replace),
			ExtraCodecs.nonEmptyList(Band.CODEC.listOf()).fieldOf("bands").forGetter(p -> p.bands)
	).apply(i, OreByDepthProcessor::new));

	private static final DeferredRegister<StructureProcessorType<?>> TYPES =
			DeferredRegister.create(Registry.STRUCTURE_PROCESSOR_REGISTRY, CreativeWorldgen.NS);
	private static final RegistryObject<StructureProcessorType<OreByDepthProcessor>> TYPE = TYPES.register("ore_by_depth", () -> () -> CODEC);

	public static void register(IEventBus modBus) {
		TYPES.register(modBus);
	}

	private final Block replace;
	private final List<Band> bands;

	OreByDepthProcessor(Block replace, List<Band> bands) {
		this.replace = replace;
		this.bands = bands;
	}

	@Nullable
	@Override
	public StructureTemplate.StructureBlockInfo processBlock(LevelReader level, BlockPos piece, BlockPos pivot, StructureTemplate.StructureBlockInfo raw,
			StructureTemplate.StructureBlockInfo placed, StructurePlaceSettings settings) {
		if (!placed.state.is(replace)) return placed;
		Block ore = pick(piece);
		return ore == null ? placed : new StructureTemplate.StructureBlockInfo(placed.pos, ore.defaultBlockState(), null);
	}

	/** The ore of the piece at {@code piece}, or null below every band. */
	@Nullable
	Block pick(BlockPos piece) {
		for (Band band : bands) {
			if (piece.getY() < band.minY) continue;
			int total = 0;
			for (Ore o : band.ores) total += o.weight;
			int roll = RandomSource.create(Mth.getSeed(piece)).nextInt(total);
			for (Ore o : band.ores) {
				roll -= o.weight;
				if (roll < 0) return o.block;
			}
		}
		return null;
	}

	@Override
	protected StructureProcessorType<?> getType() {
		return TYPE.get();
	}
}
