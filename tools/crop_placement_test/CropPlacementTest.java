// SPDX-License-Identifier: GPL-3.0-only
import com.SaintAlfonzo.creativedelight.delightful.block.MiniFruitPlantBlock;
import com.SaintAlfonzo.creativedelight.enders.block.ChorusFlameBlock;
import com.SaintAlfonzo.creativedelight.enders.block.EndPlantBlock;
import com.SaintAlfonzo.creativedelight.enders.block.EndSoil;
import com.SaintAlfonzo.creativedelight.enders.block.VoidpepperBlock;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.Bootstrap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Material;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraftforge.common.Tags;
import sun.misc.Unsafe;

import java.lang.reflect.Field;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Where the crops can be planted and where they stay standing (plan_1.4.0_build.md B52): the melon, pumpkin and mini fruit
 * plants go on farmland only, mini cantaloupes already on sand stay; the End plants go on tilled end stone, wild ones stand
 * on end stone. Each block is asked for its placement state and its survival on every ground.
 */
public class CropPlacementTest {
	static int fails = 0, checks = 0;
	static final BlockPos POS = new BlockPos(0, 64, 0);
	static final Unsafe U;
	static {
		try {
			Field f = Unsafe.class.getDeclaredField("theUnsafe");
			f.setAccessible(true);
			U = (Unsafe) f.get(null);
		} catch (ReflectiveOperationException e) {
			throw new RuntimeException(e);
		}
	}

	/** A level that is one ground block with air around it; made without its constructor. */
	static class OneBlockLevel extends ServerLevel {
		BlockState ground;

		OneBlockLevel() {
			super(null, null, null, null, null, null, null, false, 0, List.of(), false);
		}

		@Override
		public BlockState getBlockState(BlockPos pos) {
			return pos.equals(POS.below()) ? ground : Blocks.AIR.defaultBlockState();
		}

		@Override
		public FluidState getFluidState(BlockPos pos) {
			return getBlockState(pos).getFluidState();
		}
	}

	static class Placing extends BlockPlaceContext {
		Level level;

		Placing() {
			super(null, null, null, null);
		}

		@Override
		public Level getLevel() {
			return level;
		}

		@Override
		public BlockPos getClickedPos() {
			return POS;
		}
	}

	static void check(boolean ok, String what) {
		checks++;
		if (!ok) {
			fails++;
			System.out.println("FAIL " + what);
		}
	}

	static OneBlockLevel on(Block ground) throws InstantiationException {
		OneBlockLevel level = (OneBlockLevel) U.allocateInstance(OneBlockLevel.class);
		level.ground = ground.defaultBlockState();
		return level;
	}

	/** Whether the block's item can plant it on {@code ground}: a placement state that also survives, as BlockItem asks. */
	static boolean plants(Block block, Block ground) throws InstantiationException {
		Placing context = (Placing) U.allocateInstance(Placing.class);
		context.level = on(ground);
		BlockState state = block.getStateForPlacement(context);
		return state != null && state.canSurvive(context.level, POS);
	}

	static boolean stays(Block block, Block ground) throws InstantiationException {
		return block.defaultBlockState().canSurvive(on(ground), POS);
	}

	static void row(String name, Block block, Set<Block> planted, Set<Block> standing) throws InstantiationException {
		for (Block ground : List.of(Blocks.FARMLAND, Blocks.DIRT, Blocks.GRASS_BLOCK, Blocks.SAND, Blocks.RED_SAND, Blocks.TERRACOTTA,
				Blocks.MUD, Blocks.STONE, Blocks.END_STONE, Blocks.PURPUR_BLOCK)) {
			String at = name + " on " + Registry.BLOCK.getKey(ground).getPath();
			check(plants(block, ground) == planted.contains(ground), at + ": planting should be " + planted.contains(ground));
			check(stays(block, ground) == standing.contains(ground), at + ": standing should be " + standing.contains(ground));
		}
	}

	static void bind(Map<TagKey<Block>, List<Block>> tags) throws ReflectiveOperationException {
		Map<TagKey<Block>, List<Holder<Block>>> named = new HashMap<>();
		Map<Block, List<TagKey<Block>>> of = new HashMap<>();
		tags.forEach((tag, blocks) -> {
			named.put(tag, blocks.stream().map(b -> (Holder<Block>) b.builtInRegistryHolder()).toList());
			blocks.forEach(b -> of.computeIfAbsent(b, k -> new java.util.ArrayList<>()).add(tag));
		});
		Registry.BLOCK.resetTags();
		Registry.BLOCK.bindTags(named);
		var m = Holder.Reference.class.getDeclaredMethod("bindTags", Collection.class);
		m.setAccessible(true);
		for (Block b : Registry.BLOCK) m.invoke(b.builtInRegistryHolder(), of.getOrDefault(b, List.of()));
	}

	public static void main(String[] args) throws Exception {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		((MappedRegistry<Block>) (Registry<Block>) Registry.BLOCK).unfreeze();
		BlockBehaviour.Properties plant = BlockBehaviour.Properties.of(Material.PLANT).noCollission();
		Block cantaloupe = new MiniFruitPlantBlock(plant, new ResourceLocation("delightful:cantaloupe"), () -> Items.STICK, true);
		Block melon = new MiniFruitPlantBlock(plant, new ResourceLocation("delightful:mini_melon"), () -> Items.STICK, false);
		Block amberveil = new EndPlantBlock(plant, Shapes.block());
		Block flame = new ChorusFlameBlock(plant);
		Block pepper = new VoidpepperBlock(plant);

		// purpur stands in for tilled end stone (Ender Crop is not on the classpath)
		Map<TagKey<Block>, List<Block>> tags = new HashMap<>();
		tags.put(BlockTags.DIRT, List.of(Blocks.DIRT, Blocks.GRASS_BLOCK, Blocks.MUD));
		tags.put(BlockTags.SAND, List.of(Blocks.SAND, Blocks.RED_SAND));
		tags.put(Tags.Blocks.SAND, List.of(Blocks.SAND, Blocks.RED_SAND));
		tags.put(EndSoil.SLOW, List.of(Blocks.END_STONE));
		tags.put(EndSoil.FAST, List.of(Blocks.PURPUR_BLOCK));
		bind(tags);

		Set<Block> farmland = Set.of(Blocks.FARMLAND);
		row("melon stem", Blocks.MELON_STEM, farmland, farmland);
		row("pumpkin stem", Blocks.PUMPKIN_STEM, farmland, farmland);
		row("mini melon plant", melon, farmland, farmland);
		row("mini cantaloupe plant", cantaloupe, farmland, Set.of(Blocks.FARMLAND, Blocks.SAND, Blocks.RED_SAND));
		// the wild fruits are plain blocks: they stand on every ground
		Set<Block> all = Set.of(Blocks.FARMLAND, Blocks.DIRT, Blocks.GRASS_BLOCK, Blocks.SAND, Blocks.RED_SAND, Blocks.TERRACOTTA,
				Blocks.MUD, Blocks.STONE, Blocks.END_STONE, Blocks.PURPUR_BLOCK);
		row("melon", Blocks.MELON, all, all);

		Set<Block> tilled = Set.of(Blocks.PURPUR_BLOCK), either = Set.of(Blocks.PURPUR_BLOCK, Blocks.END_STONE);
		row("amberveil", amberveil, tilled, either);
		row("chorusflame", flame, tilled, either);
		row("void pepper", pepper, tilled, either);
		check(EndSoil.grows(Blocks.PURPUR_BLOCK.defaultBlockState()) && !EndSoil.grows(Blocks.END_STONE.defaultBlockState()), "End plants grow on tilled end stone only");

		// without Ender Crop nothing is tilled: end stone takes its place
		tags.remove(EndSoil.FAST);
		bind(tags);
		row("amberveil, no tilled end stone", amberveil, Set.of(Blocks.END_STONE), Set.of(Blocks.END_STONE));
		check(EndSoil.grows(Blocks.END_STONE.defaultBlockState()), "without tilled end stone the End plants grow on end stone");

		System.out.println(fails == 0 ? "ALL " + checks + " OK" : fails + " FAILED of " + checks);
	}
}
