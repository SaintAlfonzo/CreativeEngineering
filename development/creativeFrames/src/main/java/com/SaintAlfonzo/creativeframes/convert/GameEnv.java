// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes.convert;

import com.copycatsplus.copycats.foundation.copycat.ICopycatBlock;
import com.simibubi.create.AllTags.AllBlockTags;
import com.simibubi.create.content.decoration.copycat.CopycatBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.registries.ForgeRegistries;
import xfacthd.framedblocks.api.FramedBlocksAPI;
import xfacthd.framedblocks.api.block.IFramedBlock;
import xfacthd.framedblocks.api.util.Utils;

/**
 * The converter's questions, answered by the registries and by the tests both mods run themselves when a block loads. The
 * copycat test is the strict one a copycat runs with a level (a full cube with collision), since a contraption or a
 * schematic later loads the block with one. Anything unexpected counts as refused: the old block stays.
 */
public final class GameEnv implements FrameConverter.Env {

	public static final GameEnv INSTANCE = new GameEnv();

	private GameEnv() {}

	@Override
	public String itemOf(CompoundTag saved) {
		Item item = item(saved);
		return item == Items.AIR ? null : ForgeRegistries.ITEMS.getKey(item).toString();
	}

	private static Item item(CompoundTag saved) {
		ResourceLocation id = ResourceLocation.tryParse(saved.getString("Name"));
		if (id == null || !ForgeRegistries.BLOCKS.containsKey(id)) return Items.AIR;
		Block block = ForgeRegistries.BLOCKS.getValue(id);
		return block.asItem() instanceof BlockItem bi && bi.getBlock() == block ? bi : Items.AIR;
	}

	@Override
	public boolean accepts(String target, CompoundTag saved) {
		ResourceLocation id = ResourceLocation.tryParse(target);
		if (id == null || !ForgeRegistries.BLOCKS.containsKey(id)) return false;
		Block block = ForgeRegistries.BLOCKS.getValue(id);
		BlockState state = NbtUtils.readBlockState(saved);
		try {
			if (block instanceof IFramedBlock) return framed(state);
			ItemStack stack = new ItemStack(item(saved));
			BlockState plain = state.getBlock().defaultBlockState();
			if (block instanceof ICopycatBlock cb) {
				return same(state, cb.getAcceptedBlockState(null, BlockPos.ZERO, stack, null)) && (cb.isAcceptedRegardless(plain) || cube(plain));
			}
			if (block instanceof CopycatBlock cb) {
				return same(state, cb.getAcceptedBlockState(null, BlockPos.ZERO, stack, null)) && (cb.isAcceptedRegardless(plain) || cube(plain));
			}
		} catch (RuntimeException e) {
			return false;   // a block that needs a level for its shape
		}
		return false;
	}

	private static boolean same(BlockState state, BlockState accepted) {
		return accepted != null && accepted.is(state.getBlock());
	}

	private static boolean cube(BlockState state) {
		if (AllBlockTags.COPYCAT_ALLOW.matches(state)) return true;
		VoxelShape shape = state.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
		return !shape.isEmpty() && shape.bounds().equals(Shapes.block().bounds())
				&& !state.getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO).isEmpty();
	}

	/** FramedBlockEntity.isValidBlock, which deletes what it refuses when the block loads. */
	public static boolean framed(BlockState state) {
		if (state.getBlock() instanceof IFramedBlock || state.is(Utils.BLACKLIST)) return false;
		if (state.hasBlockEntity() && !FramedBlocksAPI.getInstance().allowBlockEntities() && !state.is(Utils.BE_WHITELIST)) return false;
		return state.isSolidRender(EmptyBlockGetter.INSTANCE, BlockPos.ZERO) || state.is(Utils.FRAMEABLE);
	}
}
