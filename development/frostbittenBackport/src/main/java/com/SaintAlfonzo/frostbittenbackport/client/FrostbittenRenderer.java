// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.frostbittenbackport.client;

import com.SaintAlfonzo.frostbittenbackport.FrostbittenBackport;
import com.SaintAlfonzo.frostbittenbackport.client.baby.BabyFrostbittenModel;
import com.SaintAlfonzo.frostbittenbackport.client.baby.BabyLayers;
import com.SaintAlfonzo.frostbittenbackport.entity.Frostbitten;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.ZombieModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.AbstractZombieRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Zombie;

import java.util.ListIterator;

/**
 * The Frostbitten: the zombie model with the 26.4 Frostbite texture and its frost outer layer. Babies use 26.4's baby
 * zombie mesh, the 26.4 baby texture and baby armor, without the frost layer.
 */
public class FrostbittenRenderer extends AbstractZombieRenderer<Frostbitten, ZombieModel<Frostbitten>> {
	public static final ResourceLocation TEXTURE = new ResourceLocation(FrostbittenBackport.MOD_ID, "textures/entity/frostbitten.png");
	public static final ResourceLocation BABY_TEXTURE = new ResourceLocation(FrostbittenBackport.MOD_ID, "textures/entity/frostbitten_baby.png");

	private final ZombieModel<Frostbitten> adult;
	private final BabyFrostbittenModel baby;

	@SuppressWarnings("unchecked")
	public FrostbittenRenderer(EntityRendererProvider.Context ctx) {
		super(ctx, new ZombieModel<>(ctx.bakeLayer(ClientSetup.FROSTBITTEN)),
				new ZombieModel<>(ctx.bakeLayer(ModelLayers.ZOMBIE_INNER_ARMOR)),
				new ZombieModel<>(ctx.bakeLayer(ModelLayers.ZOMBIE_OUTER_ARMOR)));
		this.adult = this.model;
		this.baby = new BabyFrostbittenModel(ctx.bakeLayer(BabyLayers.BODY));
		for (ListIterator<RenderLayer<Frostbitten, ZombieModel<Frostbitten>>> it = layers.listIterator(); it.hasNext(); ) {
			RenderLayer<Frostbitten, ZombieModel<Frostbitten>> layer = it.next();
			if (layer instanceof HumanoidArmorLayer<?, ?, ?> armor) {
				it.set(new BabyLayers.Armor(this, (HumanoidArmorLayer<Frostbitten, ZombieModel<Frostbitten>, ZombieModel<Frostbitten>>) armor,
						new ZombieModel<>(ctx.bakeLayer(ModelLayers.ZOMBIE_INNER_ARMOR)),
						new ZombieModel<>(ctx.bakeLayer(ModelLayers.ZOMBIE_OUTER_ARMOR)), ctx.getModelSet()));
			} else if (layer instanceof ItemInHandLayer<?, ?>) {
				it.set(new BabyLayers.Held(this, ctx.getItemInHandRenderer()));
			} else if (layer instanceof CustomHeadLayer<?, ?> head) {
				it.set(new BabyLayers.Head(this, (CustomHeadLayer<Frostbitten, ZombieModel<Frostbitten>>) head));
			}
		}
		addLayer(new FrostbittenOuterLayer(this, ctx.getModelSet()));
	}

	@Override
	public void render(Frostbitten e, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
		this.model = e.isBaby() ? baby : adult;
		super.render(e, yaw, partialTick, pose, buffers, light);
	}

	@Override
	public ResourceLocation getTextureLocation(Zombie entity) {
		return entity.isBaby() ? BABY_TEXTURE : TEXTURE;
	}
}
