// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes.client;

import com.copycatsplus.copycats.foundation.copycat.model.forge.CopycatModelForge;
import com.jozufozu.flywheel.core.model.ModelUtil;
import com.simibubi.create.AllBlocks;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.BakedModelWrapper;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.client.model.data.ModelProperty;
import xfacthd.framedblocks.api.util.FramedBlockData;

/** A copycat block whose empty parts are drawn as the framed block of the same shape; filled parts stay the copycat's (plan CF26). */
public final class EmptyFrameModel extends BakedModelWrapper<BakedModel> {

	/** Marks data whose empty parts were taken out, so none left means all are empty. */
	private static final ModelProperty<Boolean> SORTED = new ModelProperty<>();

	/** @param state the framed block's state that {@code model} draws */
	public record Part(BlockState state, BakedModel model) {}

	private final Map<String, Part> parts;

	public EmptyFrameModel(BakedModel copycat, Map<String, Part> parts) {
		super(copycat);
		this.parts = parts;
	}

	private static boolean filled(BlockState material) {
		return material != null && !AllBlocks.COPYCAT_BASE.has(material);
	}

	private boolean anyFilled(Map<String, BlockState> materials) {
		return parts.keySet().stream().anyMatch(part -> filled(materials.get(part)));
	}

	@Override
	public ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData blockEntity) {
		ModelData data = super.getModelData(level, pos, state, blockEntity);
		Map<String, BlockState> materials = CopycatModelForge.getMaterials(data);
		if (materials.isEmpty()) return data;
		Map<String, BlockState> kept = new LinkedHashMap<>(materials);
		kept.values().removeIf(material -> !filled(material));
		return data.derive().with(CopycatModelForge.MATERIALS_PROPERTY, kept).with(SORTED, true).build();
	}

	@Override
	public List<BakedQuad> getQuads(BlockState state, Direction side, RandomSource random, ModelData data, RenderType layer) {
		Map<String, BlockState> materials = CopycatModelForge.getMaterials(data);
		boolean filled = anyFilled(materials);
		// The copycat draws nothing before its data arrives; contraptions and FramedBlocks' placement preview come without any
		if (!filled && materials.isEmpty() && !data.has(SORTED) && !ModelUtil.isVirtual(data) && !data.has(FramedBlockData.PROPERTY)) return List.of();
		List<BakedQuad> quads = new ArrayList<>();
		if (layer == null || layer == RenderType.cutout()) {
			parts.forEach((name, part) -> {
				// Data that did not come through getModelData still names empty parts: the copycat draws those itself
				if (!filled || !materials.containsKey(name)) quads.addAll(part.model().getQuads(part.state(), side, random, ModelData.EMPTY, RenderType.cutout()));
			});
		}
		if (filled) quads.addAll(super.getQuads(state, side, random, data, layer));
		return quads;
	}

	@Override
	public TextureAtlasSprite getParticleIcon(ModelData data) {
		if (anyFilled(CopycatModelForge.getMaterials(data))) return super.getParticleIcon(data);
		return parts.values().iterator().next().model().getParticleIcon(ModelData.EMPTY);
	}
}
