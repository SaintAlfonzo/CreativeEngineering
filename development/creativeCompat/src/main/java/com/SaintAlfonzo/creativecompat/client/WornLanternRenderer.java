// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.client;

import com.github.alexthe668.domesticationinnovation.server.block.DIBlockRegistry;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Vector3f;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.CuriosRendererRegistry;
import top.theillusivec4.curios.api.client.ICurioRenderer;

/**
 * A worn Wayward Lantern hangs at the right hip just below the hand, its own block model made small (PET-34); the spyglass has the left. The
 * slot's render toggle hides it. Only loaded with Curios and Domestication Innovation.
 */
public final class WornLanternRenderer implements ICurioRenderer {

	private static final float SCALE = 0.35F;
	/** On the body, in pixels: out from the middle, down from the neck; one pixel further out over leggings. */
	private static final float OUT = 6.0F;
	private static final float DOWN = 14.8F;

	private WornLanternRenderer() {}

	public static void register() {
		CuriosRendererRegistry.register(DIBlockRegistry.WAYWARD_LANTERN.get().asItem(), WornLanternRenderer::new);
	}

	@Override
	public <T extends LivingEntity, M extends EntityModel<T>> void render(ItemStack stack, SlotContext slot, PoseStack pose,
			RenderLayerParent<T, M> parent, MultiBufferSource buffers, int light, float limbSwing, float limbSwingAmount,
			float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
		if (!(parent.getModel() instanceof HumanoidModel<?> model)) return;
		LivingEntity entity = slot.entity();
		float out = entity.getItemBySlot(EquipmentSlot.LEGS).isEmpty() ? OUT : OUT + 1;
		pose.pushPose();
		model.body.translateAndRotate(pose);
		pose.translate(-out / 16, DOWN / 16, 0);
		// the player model is drawn upside down
		pose.mulPose(Vector3f.ZP.rotationDegrees(180));
		pose.scale(SCALE, SCALE, SCALE);
		Minecraft.getInstance().getItemRenderer().renderStatic(entity, stack, ItemTransforms.TransformType.NONE, false, pose,
				buffers, entity.level, light, OverlayTexture.NO_OVERLAY, entity.getId());
		pose.popPose();
	}
}
