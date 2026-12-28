// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.create6;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import java.util.List;
import java.util.stream.Collectors;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FurnaceBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.material.Material;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.ForgeRegistry;

/** FT03 (tooling/generators-and-tests #8): which blocks the wrench menu opens on and which values it offers. */
public class WrenchMenuRulesTest {
	static int fails = 0, checks = 0;

	static void check(boolean ok, String what) {
		checks++;
		if (!ok) {
			fails++;
			System.out.println("FAIL " + what);
		}
	}

	/** The offered properties' names, in menu order. */
	static String menu(BlockState s) {
		return WrenchMenuRules.turnsFor(s, EmptyBlockGetter.INSTANCE, BlockPos.ZERO).stream()
				.map(i -> WrenchMenuRules.TURNS.get(i).property().getName()).collect(Collectors.joining(","));
	}

	static void offers(BlockState s, String want, String what) {
		check(menu(s).equals(want), what + ": wanted [" + want + "], got [" + menu(s) + "]");
	}

	static class WrenchBarrel extends BarrelBlock implements IWrenchable {
		WrenchBarrel(Properties p) {
			super(p);
		}
	}

	static <T extends Block> T register(String id, T block, boolean item) {
		ForgeRegistries.BLOCKS.register(new ResourceLocation(id), block);
		if (item) ForgeRegistries.ITEMS.register(new ResourceLocation(id), new BlockItem(block, new Item.Properties()));
		return block;
	}

	public static void main(String[] args) {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		((ForgeRegistry<?>) ForgeRegistries.BLOCKS).unfreeze();
		((ForgeRegistry<?>) ForgeRegistries.ITEMS).unfreeze();
		((net.minecraft.core.MappedRegistry<?>) (Object) net.minecraft.core.Registry.BLOCK).unfreeze();
		((net.minecraft.core.MappedRegistry<?>) (Object) net.minecraft.core.Registry.ITEM).unfreeze();
		BlockBehaviour.Properties p = BlockBehaviour.Properties.of(Material.METAL).strength(2);

		offers(Blocks.OAK_LOG.defaultBlockState(), "axis", "log");
		offers(Blocks.FURNACE.defaultBlockState(), "facing", "furnace (vanilla block entity)");
		offers(Blocks.BARREL.defaultBlockState(), "facing", "barrel");
		offers(Blocks.HOPPER.defaultBlockState(), "facing", "hopper");
		offers(Blocks.LEVER.defaultBlockState(), "facing,face", "lever");
		offers(Blocks.OAK_STAIRS.defaultBlockState(), "facing", "stairs");
		offers(Blocks.STONE.defaultBlockState(), "", "stone has nothing to turn");
		offers(Blocks.OAK_DOOR.defaultBlockState(), "", "door (two halves)");
		offers(Blocks.RED_BED.defaultBlockState(), "", "bed (two parts)");
		offers(Blocks.PISTON.defaultBlockState(), "facing", "piston");
		offers(Blocks.PISTON.defaultBlockState().setValue(BlockStateProperties.EXTENDED, true), "", "extended piston");
		offers(Blocks.PISTON_HEAD.defaultBlockState(), "", "piston head (no item)");
		offers(Blocks.WALL_TORCH.defaultBlockState(), "facing", "wall torch");
		offers(Blocks.CHEST.defaultBlockState(), "facing", "single chest");
		offers(Blocks.CHEST.defaultBlockState().setValue(BlockStateProperties.CHEST_TYPE, ChestType.LEFT), "", "half of a double chest");
		offers(Blocks.END_PORTAL_FRAME.defaultBlockState(), "", "unbreakable block");
		offers(register("testmod:machine", new FurnaceBlock(p), true).defaultBlockState(), "", "another mod's block entity");
		offers(register("testmod:plain", new net.minecraft.world.level.block.StairBlock(Blocks.STONE.defaultBlockState(), p), true).defaultBlockState(), "facing", "another mod's plain block");
		offers(register("testmod:wrenchable", new WrenchBarrel(p), true).defaultBlockState(), "facing", "another mod's block entity with Create's wrench interface");
		offers(register("create:large_water_wheel", new WrenchBarrel(p), true).defaultBlockState(), "", "Create's large water wheel");
		offers(register("create:water_wheel_structure", new WrenchBarrel(p), true).defaultBlockState(), "", "the blocks around it");

		// the values
		BlockState hopper = Blocks.HOPPER.defaultBlockState().setValue(BlockStateProperties.FACING_HOPPER, Direction.EAST);
		List<BlockState> states = WrenchMenuRules.states(hopper, BlockStateProperties.FACING_HOPPER);
		check(states.get(0) == hopper && states.size() == 5 && states.stream().distinct().count() == 5, "a hopper's five facings, the current one first");
		check(WrenchMenuRules.with(hopper, BlockStateProperties.FACING_HOPPER, "north").map(s -> s.getValue(BlockStateProperties.FACING_HOPPER)).orElse(null) == Direction.NORTH,
				"a value picked by name");
		check(WrenchMenuRules.with(hopper, BlockStateProperties.FACING_HOPPER, "up").isEmpty() && WrenchMenuRules.with(hopper, BlockStateProperties.FACING_HOPPER, "").isEmpty(),
				"a value the block does not have (a changed client) is refused");
		check("east".equals(WrenchMenuRules.valueName(hopper, BlockStateProperties.FACING_HOPPER)), "the value's name");

		System.out.println(fails == 0 ? "ALL " + checks + " OK" : fails + " FAILED");
	}
}
