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

	public static final ModelLayerLocation PARCHED = new ModelLayerLocation(new ResourceLocation(FrostbittenBackport.MOD_ID, "parched"), "main");

	private static ModelLayerLocation layer(String name) {
		return new ModelLayerLocation(new ResourceLocation(FrostbittenBackport.MOD_ID, "frostbitten"), name);
	}

	public static void init(IEventBus bus) {
		bus.addListener(ClientSetup::renderers);
		bus.addListener(ClientSetup::layers);
		bus.addListener(ClientSetup::particles);
		bus.addListener(com.SaintAlfonzo.frostbittenbackport.client.assets.FBAssets::addPack);
		net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(com.SaintAlfonzo.frostbittenbackport.client.assets.FBAssets::onLogin);
	}

	private static void renderers(EntityRenderersEvent.RegisterRenderers e) {
		e.registerEntityRenderer(FBRegistry.FROSTBITTEN.get(), FrostbittenRenderer::new);
		e.registerEntityRenderer(FBRegistry.PARCHED.get(), ParchedRenderer::new);
		e.registerEntityRenderer(FBRegistry.ICE_BALL_ENTITY.get(), ThrownItemRenderer::new);
	}

	private static void layers(EntityRenderersEvent.RegisterLayerDefinitions e) {
		e.registerLayerDefinition(FROSTBITTEN, () -> body(CubeDeformation.NONE));
		e.registerLayerDefinition(FROSTBITTEN_OUTER, () -> body(new CubeDeformation(0.25F)));
		e.registerLayerDefinition(PARCHED, ClientSetup::parched);
		e.registerLayerDefinition(com.SaintAlfonzo.frostbittenbackport.client.baby.BabyLayers.BODY,
				com.SaintAlfonzo.frostbittenbackport.client.baby.BabyFrostbittenModel::createBodyLayer);
		for (net.minecraft.world.entity.EquipmentSlot slot : com.SaintAlfonzo.frostbittenbackport.client.baby.BabyLayers.slots()) {
			e.registerLayerDefinition(com.SaintAlfonzo.frostbittenbackport.client.baby.BabyLayers.armorLayer(slot),
					() -> com.SaintAlfonzo.frostbittenbackport.client.baby.BabyArmorModel.createLayer(slot));
		}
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

	/**
	 * The 26.4 Parched mesh: skeleton limbs with a wrapping layer on the same 64x64 texture (body at 16,48 and 0.025
	 * out, head at 0,32 and 0.2 out, 3-wide sleeves and legs), arms 0.5 farther out than a skeleton's.
	 */
	static LayerDefinition parched() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		root.addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(16, 16).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F)
				.texOffs(28, 0).addBox(-4.0F, 10.0F, -2.0F, 8.0F, 1.0F, 4.0F)
				.texOffs(16, 48).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, new CubeDeformation(0.025F)), PartPose.ZERO);
		root.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F)
				.texOffs(0, 32).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.2F)), PartPose.ZERO);
		root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
		root.addOrReplaceChild("right_arm", CubeListBuilder.create()
				.texOffs(40, 16).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 12.0F, 2.0F)
				.texOffs(42, 33).addBox(-1.55F, -2.025F, -1.5F, 3.0F, 12.0F, 3.0F), PartPose.offset(-5.5F, 2.0F, 0.0F));
		root.addOrReplaceChild("left_arm", CubeListBuilder.create()
				.texOffs(56, 16).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 12.0F, 2.0F)
				.texOffs(40, 48).addBox(-1.45F, -2.025F, -1.5F, 3.0F, 12.0F, 3.0F), PartPose.offset(5.5F, 2.0F, 0.0F));
		root.addOrReplaceChild("right_leg", CubeListBuilder.create()
				.texOffs(0, 16).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 12.0F, 2.0F)
				.texOffs(0, 49).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 12.0F, 3.0F), PartPose.offset(-2.0F, 12.0F, 0.0F));
		root.addOrReplaceChild("left_leg", CubeListBuilder.create()
				.texOffs(0, 16).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 12.0F, 2.0F)
				.texOffs(4, 49).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 12.0F, 3.0F), PartPose.offset(2.0F, 12.0F, 0.0F));
		return LayerDefinition.create(mesh, 64, 64);
	}
}
