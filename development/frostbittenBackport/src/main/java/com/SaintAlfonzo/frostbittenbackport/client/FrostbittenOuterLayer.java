// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.frostbittenbackport.client;

import com.SaintAlfonzo.frostbittenbackport.FrostbittenBackport;
import com.SaintAlfonzo.frostbittenbackport.entity.Frostbitten;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.ZombieModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;

/** The 26.4 frost layer over the Frostbitten (adults only, as in 26.4). */
public class FrostbittenOuterLayer extends RenderLayer<Frostbitten, ZombieModel<Frostbitten>> {
	public static final ResourceLocation TEXTURE = new ResourceLocation(FrostbittenBackport.MOD_ID, "textures/entity/frostbitten_outer_layer.png");
	private final ZombieModel<Frostbitten> model;

	public FrostbittenOuterLayer(RenderLayerParent<Frostbitten, ZombieModel<Frostbitten>> parent, EntityModelSet models) {
		super(parent);
		model = new ZombieModel<>(models.bakeLayer(ClientSetup.FROSTBITTEN_OUTER));
	}

	@Override
	public void render(PoseStack pose, MultiBufferSource buffers, int light, Frostbitten entity, float limbSwing,
					   float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
		if (entity.isBaby()) return;
		coloredCutoutModelCopyLayerRender(getParentModel(), model, TEXTURE, pose, buffers, light, entity, limbSwing,
				limbSwingAmount, ageInTicks, netHeadYaw, headPitch, partialTick, 1.0F, 1.0F, 1.0F);
	}
}
