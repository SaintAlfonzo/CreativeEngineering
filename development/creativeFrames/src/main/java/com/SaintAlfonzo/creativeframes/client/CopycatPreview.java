// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes.client;

import com.copycatsplus.copycats.content.copycat.slab.CopycatSlabBlock;
import com.copycatsplus.copycats.foundation.copycat.ICopycatBlock;
import com.copycatsplus.copycats.foundation.copycat.model.CopycatModelCore;
import com.copycatsplus.copycats.foundation.copycat.model.forge.CopycatModelForge;
import com.copycatsplus.copycats.foundation.copycat.multistate.IMultiStateCopycatBlock;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.decoration.copycat.CopycatBlock;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.registries.ForgeRegistries;
import xfacthd.framedblocks.api.ghost.GhostRenderBehaviour;

/** FramedBlocks' placement preview for the copycat blocks (plan CF18). */
public final class CopycatPreview implements GhostRenderBehaviour {

	/** Every item that places a copycat block, other mods' ones too. */
	public static Item[] items() {
		return ForgeRegistries.ITEMS.getValues().stream()
				.filter(i -> i instanceof BlockItem b && (b.getBlock() instanceof ICopycatBlock || b.getBlock() instanceof CopycatBlock)).toArray(Item[]::new);
	}

	@Override
	public boolean mayRender(ItemStack stack, ItemStack proxied) {
		return true;
	}

	@Override
	public boolean hasSecondBlock(ItemStack stack, ItemStack proxied) {
		return block(stack) instanceof DoorBlock;
	}

	@Override
	public BlockState getRenderState(ItemStack stack, ItemStack proxied, BlockHitResult hit, BlockPlaceContext context, BlockState hitState, boolean secondPass) {
		BlockState state;
		try {
			state = block(stack).getStateForPlacement(context);
		} catch (RuntimeException e) {
			return null;   // a block that looks at its place more closely than a preview can offer
		}
		if (state == null || !state.canSurvive(context.getLevel(), context.getClickedPos())) return null;
		if (secondPass) return state.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER);
		BlockState there = context.getLevel().getBlockState(context.getClickedPos());
		return there.getBlock() == state.getBlock() ? added(there, state) : state;
	}

	/** Only the part this click adds to the block that stands there. */
	private static BlockState added(BlockState there, BlockState next) {
		if (there == next) return null;
		if (next.hasProperty(CopycatSlabBlock.SLAB_TYPE) && next.getValue(CopycatSlabBlock.SLAB_TYPE) == SlabType.DOUBLE)
			return next.setValue(CopycatSlabBlock.SLAB_TYPE, there.getValue(CopycatSlabBlock.SLAB_TYPE) == SlabType.TOP ? SlabType.BOTTOM : SlabType.TOP);
		BlockState out = next;
		for (Property<?> p : List.copyOf(next.getProperties()))
			if (p instanceof BooleanProperty part && !p.getName().equals("waterlogged") && next.getValue(part) && there.getValue(part)) out = out.setValue(part, false);
		return out;
	}

	@Override
	public BlockPos getRenderPos(ItemStack stack, ItemStack proxied, BlockHitResult hit, BlockPlaceContext context, BlockState hitState, BlockPos pos, boolean secondPass) {
		return secondPass ? pos.above() : pos;
	}

	@Override
	public boolean canRenderAt(ItemStack stack, ItemStack proxied, BlockHitResult hit, BlockPlaceContext context, BlockState hitState, BlockState state, BlockPos pos) {
		return GhostRenderBehaviour.super.canRenderAt(stack, proxied, hit, context, hitState, state, pos)
				&& (!hasSecondBlock(stack, proxied) || context.getLevel().getBlockState(pos.above()).canBeReplaced(context));
	}

	/** Copycat models draw nothing without the block inside; the preview shows the empty frame. */
	@Override
	public ModelData appendModelData(ItemStack stack, ItemStack proxied, BlockPlaceContext context, BlockState state, boolean secondPass, ModelData data) {
		Map<String, BlockState> parts = new HashMap<>();
		Set<String> names = state.getBlock() instanceof IMultiStateCopycatBlock multi ? multi.storageProperties() : Set.of(CopycatModelCore.MATERIAL_KEY);
		for (String name : names) parts.put(name, AllBlocks.COPYCAT_BASE.getDefaultState());
		return data.derive().with(CopycatModelForge.MATERIALS_PROPERTY, parts).build();
	}

	private static Block block(ItemStack stack) {
		return ((BlockItem) stack.getItem()).getBlock();
	}
}
