// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature.client;

import com.SaintAlfonzo.creativeatmosphere.CreativeAtmosphere;
import com.SaintAlfonzo.creativeatmosphere.temperature.TempClientState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraftforge.client.event.EntityRenderersEvent;

/**
 * Frost on players (row temperature #33; FC-2): the Minecraft 26.4 Frostbite frost layer (copied, frost pixels at the
 * feet, hands and shoulders) drawn on the player's legs and arms by stage: 1 legs (snowy feet), 2 legs and the lower
 * half of the arms (hands), 3 legs and whole arms (shoulders). "Painted on" (FC-2): just over the skin, or over its
 * outer layer where the skin draws a sleeve or trouser leg ({@link SkinLayers}, row temperature #156),
 * or just over the armor worn there (boots or leggings on the legs, a chestplate on the arms), not bulging. The lower
 * arm is its own 6 px cube whose texture origin is moved down 6 px, so its sides show the lower half of the arm.
 */
public final class FrostLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {

	static final ResourceLocation TEXTURE = new ResourceLocation(CreativeAtmosphere.MOD_ID, "textures/entity/player_frost.png");

	/** Skin outer layer is 0.25, inner armor 0.5, outer armor 1.0: just over each. */
	static final ModelLayerLocation SKIN = loc("skin"), BARE = loc("bare"), INNER = loc("inner"), OUTER = loc("outer");

	private static ModelLayerLocation loc(String fit) {
		return new ModelLayerLocation(new ResourceLocation(CreativeAtmosphere.MOD_ID, "player_frost"), fit);
	}

	public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
		event.registerLayerDefinition(SKIN, () -> mesh(0.02f));
		event.registerLayerDefinition(BARE, () -> mesh(0.27f));
		event.registerLayerDefinition(INNER, () -> mesh(0.52f));
		event.registerLayerDefinition(OUTER, () -> mesh(1.02f));
	}

	public static void addLayers(EntityRenderersEvent.AddLayers event) {
		for (String skin : event.getSkins()) {
			if (event.getSkin(skin) instanceof PlayerRenderer renderer) {
				renderer.addLayer(new FrostLayer(renderer, event.getEntityModels()));
			}
		}
	}

	static LayerDefinition mesh(float grow) {
		CubeDeformation d = new CubeDeformation(grow);
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 16).addBox(-2, 0, -2, 4, 12, 4, d), PartPose.ZERO);
		root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(16, 48).addBox(-2, 0, -2, 4, 12, 4, d), PartPose.ZERO);
		root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(40, 16).addBox(-3, -2, -2, 4, 12, 4, d), PartPose.ZERO);
		root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(32, 48).addBox(-1, -2, -2, 4, 12, 4, d), PartPose.ZERO);
		root.addOrReplaceChild("right_hand", CubeListBuilder.create().texOffs(40, 22).addBox(-3, 4, -2, 4, 6, 4, d), PartPose.ZERO);
		root.addOrReplaceChild("left_hand", CubeListBuilder.create().texOffs(32, 54).addBox(-1, 4, -2, 4, 6, 4, d), PartPose.ZERO);
		root.addOrReplaceChild("right_arm_slim", CubeListBuilder.create().texOffs(40, 16).addBox(-2, -2, -2, 3, 12, 4, d), PartPose.ZERO);
		root.addOrReplaceChild("left_arm_slim", CubeListBuilder.create().texOffs(32, 48).addBox(-1, -2, -2, 3, 12, 4, d), PartPose.ZERO);
		root.addOrReplaceChild("right_hand_slim", CubeListBuilder.create().texOffs(40, 22).addBox(-2, 4, -2, 3, 6, 4, d), PartPose.ZERO);
		root.addOrReplaceChild("left_hand_slim", CubeListBuilder.create().texOffs(32, 54).addBox(-1, 4, -2, 3, 6, 4, d), PartPose.ZERO);
		return LayerDefinition.create(mesh, 64, 64);
	}

	private final ModelPart skin, bare, inner, outer;

	public FrostLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent, EntityModelSet models) {
		super(parent);
		skin = models.bakeLayer(SKIN);
		bare = models.bakeLayer(BARE);
		inner = models.bakeLayer(INNER);
		outer = models.bakeLayer(OUTER);
	}

	@Override
	public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player, float limbSwing,
			float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
		Integer stage = TempClientState.FROST.get(player.getId());
		if (stage == null || stage <= 0 || player.isInvisible()) return;
		PlayerModel<AbstractClientPlayer> model = getParentModel();
		VertexConsumer vc = buffers.getBuffer(RenderType.entityCutoutNoCullZOffset(TEXTURE));
		boolean slim = "slim".equals(player.getModelName());

		ModelPart legs = !player.getItemBySlot(EquipmentSlot.FEET).isEmpty() ? outer
				: !player.getItemBySlot(EquipmentSlot.LEGS).isEmpty() ? inner : null;
		int layers = SkinLayers.of(player);
		part(legs != null ? legs : fit(player, layers, SkinLayers.RIGHT_LEG), "right_leg", model.rightLeg, pose, vc, light);
		part(legs != null ? legs : fit(player, layers, SkinLayers.LEFT_LEG), "left_leg", model.leftLeg, pose, vc, light);
		if (stage >= 2) {
			ModelPart arms = !player.getItemBySlot(EquipmentSlot.CHEST).isEmpty() ? outer : null;
			String piece = stage >= 3 ? "_arm" : "_hand";
			String suffix = slim ? "_slim" : "";
			part(arms != null ? arms : fit(player, layers, SkinLayers.RIGHT_ARM), "right" + piece + suffix, model.rightArm, pose, vc, light);
			part(arms != null ? arms : fit(player, layers, SkinLayers.LEFT_ARM), "left" + piece + suffix, model.leftArm, pose, vc, light);
		}
	}

	/** The bare limb's mesh: over the outer layer when it is drawn there, else on the skin. */
	private ModelPart fit(AbstractClientPlayer player, int layers, SkinLayers.Limb limb) {
		return (layers & limb.bit()) != 0 && player.isModelPartShown(limb.part()) ? bare : skin;
	}

	private static void part(ModelPart root, String name, ModelPart pose, PoseStack stack, VertexConsumer vc, int light) {
		if (!pose.visible) return;
		ModelPart p = root.getChild(name);
		p.copyFrom(pose);
		p.render(stack, vc, light, OverlayTexture.NO_OVERLAY);
	}
}
