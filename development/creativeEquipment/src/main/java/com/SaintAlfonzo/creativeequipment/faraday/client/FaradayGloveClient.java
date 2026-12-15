// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeequipment.faraday.client;

import com.SaintAlfonzo.creativeequipment.CEQConfig;
import com.SaintAlfonzo.creativeequipment.CreativeEquipment;
import com.SaintAlfonzo.creativeequipment.faraday.FaradayGlove;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RenderArmEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** The worn Faraday Gloves on a player's arms, in third and first person. Only loaded with Curios. */
public final class FaradayGloveClient extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {

	private static final ResourceLocation TEXTURE = new ResourceLocation(CreativeEquipment.NS, "textures/item/faraday_glove_model.png");
	private static final ModelPart GLOVE = bake();

	private FaradayGloveClient(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
		super(parent);
	}

	/** The 4x4x5 box of the texture's layout, its far end (the fingers) pointing down the arm. */
	private static ModelPart bake() {
		MeshDefinition mesh = new MeshDefinition();
		mesh.getRoot().addOrReplaceChild("glove",
				CubeListBuilder.create().texOffs(0, 0).addBox(-2, -2, -2.5F, 4, 4, 5, new CubeDeformation(0.5F)),
				PartPose.rotation((float) Math.PI / 2, 0, 0));
		return LayerDefinition.create(mesh, 32, 32).bakeRoot();
	}

	/** Main thread, client setup: the item texture option. */
	public static void itemTexture() {
		ItemProperties.register(FaradayGlove.ITEM.get(), new ResourceLocation(CreativeEquipment.NS, "feet"),
				(stack, level, entity, seed) -> CEQConfig.FARADAY_GLOVE.itemTexture.get().equals("feet") ? 1 : 0);
	}

	/** MOD bus. */
	public static void addLayers(EntityRenderersEvent.AddLayers event) {
		for (String skin : event.getSkins()) {
			if (event.getSkin(skin) instanceof PlayerRenderer renderer) renderer.addLayer(new FaradayGloveClient(renderer));
		}
	}

	@Override
	public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player, float limbSwing,
			float limbSwingAmount, float partialTick, float ageInTicks, float headYaw, float headPitch) {
		if (player.isInvisible() || !FaradayGlove.drawn(player)) return;
		for (HumanoidArm arm : HumanoidArm.values()) draw(getParentModel(), arm, player, pose, buffers, light, TEXTURE);
	}

	/** First person: the glove on the bare arm, posed as PlayerRenderer.renderHand poses it. */
	@SubscribeEvent
	public static void onRenderArm(RenderArmEvent event) {
		AbstractClientPlayer player = event.getPlayer();
		if (!FaradayGlove.drawn(player)
				|| !(Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(player) instanceof PlayerRenderer renderer)) return;
		PlayerModel<AbstractClientPlayer> model = renderer.getModel();
		model.attackTime = 0;
		model.crouching = false;
		model.swimAmount = 0;
		model.setupAnim(player, 0, 0, 0, 0, 0);
		(event.getArm() == HumanoidArm.RIGHT ? model.rightArm : model.leftArm).xRot = 0;
		draw(model, event.getArm(), player, event.getPoseStack(), event.getMultiBufferSource(), event.getPackedLight(),
				TEXTURE);
	}

	/** One glove on an arm; {@code texture} has this class's 4x4x5 box layout (also compat/client/FalconryGloveLayer). */
	public static void draw(PlayerModel<AbstractClientPlayer> model, HumanoidArm arm, AbstractClientPlayer player,
			PoseStack pose, MultiBufferSource buffers, int light, ResourceLocation texture) {
		boolean right = arm == HumanoidArm.RIGHT;
		float center = player.getModelName().equals("slim") ? 0.5F : 1; // x of the arm's middle, in pixels
		pose.pushPose();
		(right ? model.rightArm : model.leftArm).translateAndRotate(pose);
		pose.translate((right ? -center : center) / 16, 7.5 / 16, 0);
		GLOVE.render(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(texture)), light, OverlayTexture.NO_OVERLAY);
		pose.popPose();
	}
}
