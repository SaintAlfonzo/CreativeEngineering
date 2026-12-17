// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeworldgen.visceralheap;

import com.SaintAlfonzo.creativeworldgen.CreativeWorldgen;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.JigsawReplacementProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Feature {@code creativeworldgen:heap_bone_wreck} (row mod-integration #199, D112): a shipwreck of bone in the Visceral Heap. It
 * takes a shipwreck template of the list, digs a pool of {@code fluid} of the hull's size into an open flat floor and sets
 * the hull in it, half sunk. Logs become bone blocks, planks, stairs, slabs and fences Philips Ruins' bone bricks (bone blocks
 * without that mod), everything else is dropped.
 *
 * <p>The conversion is a processor of this one placement, not {@code TemplateBlockSwaps}: that changes the template itself, and
 * so the ocean's wrecks. A feature may write one chunk around its own, so the wreck always lies around the chunk's middle.
 */
public final class HeapWreckFeature extends Feature<HeapWreckFeature.Config> {

	/** Open blocks needed over the floor's middle. */
	private static final int HEADROOM = 7;
	/** Blocks of the pool around the hull, with its rim still inside the 3x3 chunks. */
	private static final int MARGIN = 2, MOST_LENGTH = 26 + 2 * MARGIN;
	private static final float FLAT = 0.7F;
	/** Templates tried until one exists. */
	private static final int PICKS = 8;

	/**
	 * @param templates groups (one per mod) of template ids: first a group is picked, then one of its templates; those that
	 *                  do not exist are passed over, so a missing mod only shortens the list
	 * @param ground    blocks a pool may be dug into
	 * @param barrier   closes the pool where it would leak
	 */
	public record Config(List<List<ResourceLocation>> templates, HolderSet<Block> ground, BlockState fluid, BlockState barrier,
			float chestChance, ResourceLocation lootTable) implements FeatureConfiguration {

		public static final Codec<Config> CODEC = RecordCodecBuilder.create(i -> i.group(
				ResourceLocation.CODEC.listOf().listOf().fieldOf("templates").forGetter(Config::templates),
				RegistryCodecs.homogeneousList(Registry.BLOCK_REGISTRY).fieldOf("ground").forGetter(Config::ground),
				BlockState.CODEC.fieldOf("fluid").forGetter(Config::fluid),
				BlockState.CODEC.fieldOf("barrier").forGetter(Config::barrier),
				Codec.floatRange(0.0F, 1.0F).fieldOf("chest_chance").forGetter(Config::chestChance),
				ResourceLocation.CODEC.fieldOf("loot_table").forGetter(Config::lootTable)
		).apply(i, Config::new));
	}

	private static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(ForgeRegistries.FEATURES, CreativeWorldgen.MOD_ID);

	static {
		FEATURES.register("heap_bone_wreck", HeapWreckFeature::new);
	}

	private HeapWreckFeature() {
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
		StructureTemplate template = pick(cfg, level.getLevel().getServer().getStructureManager(), random);
		if (template == null) return false;
		Rotation rotation = Rotation.getRandom(random);
		Vec3i size = template.getSize(rotation);
		if (Math.max(size.getX(), size.getZ()) > MOST_LENGTH) return false;

		int cx = (context.origin().getX() & ~15) + 8, cz = (context.origin().getZ() & ~15) + 8;
		int depth = Mth.clamp(Math.min(size.getY(), 10) / 2, 2, 5);
		// the hull's lowest corner; y of the highest ground block, which becomes the pool's surface
		BlockPos corner = new BlockPos(cx - size.getX() / 2, 0, cz - size.getZ() / 2);
		Integer floor = floor(level, cfg, corner, size, cx, cz, context.origin().getY(), depth);
		if (floor == null) return false;

		digPool(level, cfg, random, corner, size, floor, depth);

		BlockPos low = corner.atY(floor - depth + 1);
		BlockPos start = template.getZeroPositionWithTransform(low, Mirror.NONE, rotation);
		StructurePlaceSettings settings = new StructurePlaceSettings().setRotation(rotation).setIgnoreEntities(true).setKeepLiquids(false)
				.setBoundingBox(new BoundingBox(cx - 24, level.getMinBuildHeight(), cz - 24, cx + 23, level.getMaxBuildHeight() - 1, cz + 23))
				.addProcessor(JigsawReplacementProcessor.INSTANCE).addProcessor(new ToBone(floor));
		template.placeInWorld(level, start, start, settings, random, Block.UPDATE_CLIENTS);

		if (random.nextFloat() < cfg.chestChance()) {
			BlockPos chest = chestPlace(level, template, settings, start, low, size);
			if (chest != null) {
				level.setBlock(chest, Blocks.CHEST.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,
						Direction.Plane.HORIZONTAL.getRandomDirection(random)), Block.UPDATE_CLIENTS);
				RandomizableContainerBlockEntity.setLootTable(level, random, chest, cfg.lootTable());
			}
		}
		return true;
	}

	@Nullable
	private static StructureTemplate pick(Config cfg, StructureTemplateManager templates, RandomSource random) {
		for (int i = 0; i < PICKS && !cfg.templates().isEmpty(); i++) {
			List<ResourceLocation> group = cfg.templates().get(random.nextInt(cfg.templates().size()));
			if (group.isEmpty()) continue;
			Optional<StructureTemplate> found = templates.get(group.get(random.nextInt(group.size())));
			if (found.isPresent() && found.get().getSize().getY() > 0) return found.get();
		}
		return null;
	}

	/** The open floor of the middle column nearest to {@code nearY} that is flat enough under the hull, or null. */
	@Nullable
	private static Integer floor(WorldGenLevel level, Config cfg, BlockPos corner, Vec3i size, int cx, int cz, int nearY, int depth) {
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		List<Integer> floors = new ArrayList<>();
		int open = 0;
		for (int y = Math.min(nearY + 48, level.getMaxBuildHeight() - 1); y >= Math.max(nearY - 48, level.getMinBuildHeight() + 5 + depth); y--) {
			BlockState state = level.getBlockState(pos.set(cx, y, cz));
			if (state.isAir()) {
				open++;
				continue;
			}
			if (open >= HEADROOM && state.is(cfg.ground())) floors.add(y);
			open = 0;
		}
		floors.sort(Comparator.comparingInt(y -> Math.abs(y - nearY)));
		for (int y : floors) {
			int flat = 0;
			for (int dx = 0; dx < size.getX(); dx++) {
				for (int dz = 0; dz < size.getZ(); dz++) {
					// one block of unevenness either way
					if (level.getBlockState(pos.set(corner.getX() + dx, y - 1, corner.getZ() + dz)).is(cfg.ground())
							&& level.isEmptyBlock(pos.setY(y + 2))) flat++;
				}
			}
			if (flat >= FLAT * size.getX() * size.getZ()) return y;
		}
		return null;
	}

	/** An oval pool, full depth under the hull and shallow at the rim, closed wherever a neighbor is not solid. */
	private static void digPool(WorldGenLevel level, Config cfg, RandomSource random, BlockPos corner, Vec3i size, int top, int depth) {
		float hx = size.getX() / 2.0F, hz = size.getZ() / 2.0F;
		float mx = corner.getX() + hx - 0.5F, mz = corner.getZ() + hz - 0.5F;
		List<BlockPos> pool = new ArrayList<>();
		for (int x = corner.getX() - MARGIN; x < corner.getX() + size.getX() + MARGIN; x++) {
			for (int z = corner.getZ() - MARGIN; z < corner.getZ() + size.getZ() + MARGIN; z++) {
				float u = (x - mx) / (hx + MARGIN), w = (z - mz) / (hz + MARGIN);
				float edge = 1.0F - (u * u * u * u + w * w * w * w) - random.nextFloat() * 0.15F;
				if (edge <= 0) continue;
				int deep = Mth.clamp(Mth.ceil(depth * edge * 2.5F), 1, depth);
				for (int y = top; y > top - deep; y--) pool.add(new BlockPos(x, y, z));
			}
		}
		pool.removeIf(p -> level.getBlockState(p).is(BlockTags.FEATURES_CANNOT_REPLACE));
		for (BlockPos p : pool) level.setBlock(p, cfg.fluid(), Block.UPDATE_CLIENTS);
		for (BlockPos p : pool) {
			for (Direction d : Direction.values()) {
				if (d == Direction.UP) continue;
				BlockPos side = p.relative(d);
				BlockState state = level.getBlockState(side);
				if (state.getBlock() == cfg.fluid().getBlock() || state.is(BlockTags.FEATURES_CANNOT_REPLACE)) continue;
				if (!state.getMaterial().isSolid()) level.setBlock(side, cfg.barrier(), Block.UPDATE_CLIENTS);
			}
		}
	}

	/** A chest place of the template, else the place nearest to the hull's middle that stands on something; its lid must open. */
	@Nullable
	private static BlockPos chestPlace(WorldGenLevel level, StructureTemplate template, StructurePlaceSettings settings, BlockPos start,
			BlockPos low, Vec3i size) {
		for (StructureTemplate.StructureBlockInfo info : template.filterBlocks(start, settings, Blocks.CHEST)) {
			if (free(level, info.pos)) return info.pos;
		}
		BlockPos middle = low.offset(size.getX() / 2, 1, size.getZ() / 2);
		return BlockPos.findClosestMatch(middle, 4, 3, p -> free(level, p)
				&& level.getBlockState(p.below()).isFaceSturdy(level, p.below(), Direction.UP)).orElse(null);
	}

	private static boolean free(WorldGenLevel level, BlockPos pos) {
		BlockState state = level.getBlockState(pos);
		BlockPos up = pos.above();
		return (state.isAir() || state.getMaterial().isLiquid()) && !level.getBlockState(up).isRedstoneConductor(level, up);
	}

	/** Wood to bone for one placement; above the floor the hull fills only open space, so it never cuts into a wall. */
	private static final class ToBone extends StructureProcessor {

		private final int floor;

		ToBone(int floor) {
			this.floor = floor;
		}

		@Nullable
		@Override
		public StructureTemplate.StructureBlockInfo process(LevelReader level, BlockPos offset, BlockPos pos,
				StructureTemplate.StructureBlockInfo raw, StructureTemplate.StructureBlockInfo info, StructurePlaceSettings settings,
				@Nullable StructureTemplate template) {
			BlockState bone = bone(info.state);
			if (bone == null) return null;
			BlockState old = level.getBlockState(info.pos);
			if (old.is(BlockTags.FEATURES_CANNOT_REPLACE) || info.pos.getY() > floor && !old.isAir()) return null;
			return new StructureTemplate.StructureBlockInfo(info.pos, bone, null);
		}

		/** Never saved: this processor exists only for the placement that made it. */
		@Override
		protected StructureProcessorType<?> getType() {
			return StructureProcessorType.NOP;
		}
	}

	/** The bone block for a block of a wreck, null for what is left out (doors, trapdoors, sails, chests, markers). */
	@Nullable
	private static BlockState bone(BlockState wood) {
		BlockState block = Blocks.BONE_BLOCK.defaultBlockState();
		if (wood.is(BlockTags.LOGS)) return Blocks.BONE_BLOCK.withPropertiesOf(wood);
		if (wood.is(BlockTags.PLANKS)) return philips("bone_bricks", block);
		BlockState made;
		if (wood.getBlock() instanceof StairBlock) made = philipsLike("bone_bricks_stairs", wood, block);
		else if (wood.getBlock() instanceof SlabBlock) made = philipsLike("bone_bricks_slab", wood, block);
		else if (wood.getBlock() instanceof FenceBlock) made = philips("bone_bricks_wall", block);
		else return null;
		return made.hasProperty(BlockStateProperties.WATERLOGGED) ? made.setValue(BlockStateProperties.WATERLOGGED, false) : made;
	}

	private static BlockState philips(String path, BlockState without) {
		ResourceLocation id = new ResourceLocation("philipsruins", path);
		return ForgeRegistries.BLOCKS.containsKey(id) ? ForgeRegistries.BLOCKS.getValue(id).defaultBlockState() : without;
	}

	/** With the properties both blocks have (facing, half, shape, slab type). */
	private static BlockState philipsLike(String path, BlockState wood, BlockState without) {
		BlockState made = philips(path, without);
		return made == without ? made : made.getBlock().withPropertiesOf(wood);
	}
}
