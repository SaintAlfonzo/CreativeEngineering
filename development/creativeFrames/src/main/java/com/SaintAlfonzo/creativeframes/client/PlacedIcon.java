// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes.client;

import com.jozufozu.flywheel.core.model.ModelUtil;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.BakedModelWrapper;
import net.minecraftforge.client.model.data.ModelData;

/** An item drawn as the empty placed block, for shapes that no model file gives in framed wood. */
public final class PlacedIcon extends BakedModelWrapper<BakedModel> {

	private final BlockState state;
	private final BakedModel block;

	/** @param icon gives how the item is held and turned */
	public PlacedIcon(BakedModel icon, BlockState state, BakedModel block) {
		super(icon);
		this.state = state;
		this.block = block;
	}

	@Override
	public List<BakedQuad> getQuads(BlockState none, Direction side, RandomSource random) {
		return block.getQuads(state, side, random, ModelUtil.VIRTUAL_DATA, null);
	}

	@Override
	public List<BakedQuad> getQuads(BlockState none, Direction side, RandomSource random, ModelData data, RenderType layer) {
		return getQuads(none, side, random);
	}

	@Override
	public BakedModel applyTransform(ItemTransforms.TransformType type, PoseStack pose, boolean leftHand) {
		super.applyTransform(type, pose, leftHand);
		return this;
	}

	@Override
	public List<BakedModel> getRenderPasses(ItemStack stack, boolean fabulous) {
		return List.of(this);
	}
}
