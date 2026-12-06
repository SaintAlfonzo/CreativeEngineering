// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.frostbittenbackport.client;

import com.SaintAlfonzo.frostbittenbackport.FrostbittenBackport;
import com.SaintAlfonzo.frostbittenbackport.entity.Frostbitten;
import net.minecraft.client.model.ZombieModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.AbstractZombieRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Zombie;

/**
 * The Frostbitten: the zombie model with the 26.4 Frostbite texture and its frost outer layer. Babies are the adult
 * model scaled down, or, with Baby Mobs, its 26.1 baby zombie mesh and the 26.4 baby texture (that mod's kit).
 */
public class FrostbittenRenderer extends AbstractZombieRenderer<Frostbitten, ZombieModel<Frostbitten>> {
	public static final ResourceLocation TEXTURE = new ResourceLocation(FrostbittenBackport.MOD_ID, "textures/entity/frostbitten.png");

	public FrostbittenRenderer(EntityRendererProvider.Context ctx) {
		super(ctx, new ZombieModel<>(ctx.bakeLayer(ClientSetup.FROSTBITTEN)),
				new ZombieModel<>(ctx.bakeLayer(ModelLayers.ZOMBIE_INNER_ARMOR)),
				new ZombieModel<>(ctx.bakeLayer(ModelLayers.ZOMBIE_OUTER_ARMOR)));
		addLayer(new FrostbittenOuterLayer(this, ctx.getModelSet()));
	}

	@Override
	public ResourceLocation getTextureLocation(Zombie entity) {
		return TEXTURE;
	}
}
