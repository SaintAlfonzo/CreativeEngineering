// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.frostbittenbackport.client;

import com.SaintAlfonzo.frostbittenbackport.FrostbittenBackport;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.SkeletonRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.AbstractSkeleton;

/** The Parched: the skeleton renderer on the 26.4 Parched mesh and texture, skeleton armor layers. */
public class ParchedRenderer extends SkeletonRenderer {
	public static final ResourceLocation TEXTURE = new ResourceLocation(FrostbittenBackport.MOD_ID, "textures/entity/parched.png");

	public ParchedRenderer(EntityRendererProvider.Context ctx) {
		super(ctx, ClientSetup.PARCHED, ModelLayers.SKELETON_INNER_ARMOR, ModelLayers.SKELETON_OUTER_ARMOR);
	}

	@Override
	public ResourceLocation getTextureLocation(AbstractSkeleton entity) {
		return TEXTURE;
	}
}
