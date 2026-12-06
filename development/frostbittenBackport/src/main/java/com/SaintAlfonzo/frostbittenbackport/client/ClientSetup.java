// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.frostbittenbackport.client;

import com.SaintAlfonzo.frostbittenbackport.FBRegistry;
import com.SaintAlfonzo.frostbittenbackport.FrostbittenBackport;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.eventbus.api.IEventBus;

/** Client registrations: the Frostbitten and ice ball renderers, model layers, the freezing particle. */
public final class ClientSetup {
	private ClientSetup() {}

	public static final ModelLayerLocation FROSTBITTEN = layer("main");
	public static final ModelLayerLocation FROSTBITTEN_OUTER = layer("outer");

	private static ModelLayerLocation layer(String name) {
		return new ModelLayerLocation(new ResourceLocation(FrostbittenBackport.MOD_ID, "frostbitten"), name);
	}

	public static void init(IEventBus bus) {
		bus.addListener(ClientSetup::renderers);
		bus.addListener(ClientSetup::layers);
		bus.addListener(ClientSetup::particles);
	}

	private static void renderers(EntityRenderersEvent.RegisterRenderers e) {
		e.registerEntityRenderer(FBRegistry.FROSTBITTEN.get(), FrostbittenRenderer::new);
		e.registerEntityRenderer(FBRegistry.ICE_BALL_ENTITY.get(), ThrownItemRenderer::new);
	}

	private static void layers(EntityRenderersEvent.RegisterLayerDefinitions e) {
		e.registerLayerDefinition(FROSTBITTEN, () -> body(CubeDeformation.NONE));
		e.registerLayerDefinition(FROSTBITTEN_OUTER, () -> body(new CubeDeformation(0.25F)));
	}

	private static void particles(RegisterParticleProvidersEvent e) {
		e.register(FBRegistry.FREEZING_PARTICLE.get(), FreezingParticle.Provider::new);
	}

	/**
	 * The 26.4 Frostbite body: the humanoid mesh with the left arm and left leg drawn from their own texture spots
	 * (left arm at 32,48, left leg at 16,48), as the drowned's.
	 */
	static LayerDefinition body(CubeDeformation g) {
		MeshDefinition mesh = HumanoidModel.createMesh(g, 0.0F);
		PartDefinition root = mesh.getRoot();
		root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(32, 48).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, g),
				PartPose.offset(5.0F, 2.0F, 0.0F));
		root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(16, 48).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, g),
				PartPose.offset(1.9F, 12.0F, 0.0F));
		return LayerDefinition.create(mesh, 64, 64);
	}
}
