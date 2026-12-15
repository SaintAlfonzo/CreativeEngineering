// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeequipment.compat.client;

import com.SaintAlfonzo.creativeequipment.compat.PackSlotRules;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Vector3f;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.CuriosRendererRegistry;
import top.theillusivec4.curios.api.client.ICurioRenderer;

/**
 * A worn spyglass (spyglass or belt slot) hangs on the left hip, lens down: vanilla's own hand model of the spyglass on
 * the body (creative-compat-publish #53). The slot's render toggle hides it, as for any curio. Only loaded with Curios.
 */
public final class SpyglassRenderer implements ICurioRenderer {

	private static final float SCALE = 0.7F;
	/** On the body, in pixels: out from the middle, down from the neck; one pixel further out over leggings. */
	private static final float OUT = 5.0F;
	private static final float DOWN = 11.0F;

	private SpyglassRenderer() {
	}

	public static void register() {
		CuriosRendererRegistry.register(Items.SPYGLASS, SpyglassRenderer::new);
	}

	@Override
	public <T extends LivingEntity, M extends EntityModel<T>> void render(ItemStack stack, SlotContext slot, PoseStack pose,
			RenderLayerParent<T, M> parent, MultiBufferSource buffers, int light, float limbSwing, float limbSwingAmount,
			float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
		if (!slot.identifier().equals(PackSlotRules.SPYGLASS) && !slot.identifier().equals(PackSlotRules.BELT)) return;
		if (!(parent.getModel() instanceof HumanoidModel<?> model)) return;
		LivingEntity entity = slot.entity();
		float out = entity.getItemBySlot(EquipmentSlot.LEGS).isEmpty() ? OUT : OUT + 1;
		pose.pushPose();
		model.body.translateAndRotate(pose);
		pose.translate(out / 16, DOWN / 16, 0);
		pose.mulPose(Vector3f.XP.rotationDegrees(15));
		pose.scale(SCALE, SCALE, SCALE);
		Minecraft.getInstance().getItemRenderer().renderStatic(entity, stack, ItemTransforms.TransformType.NONE, false, pose,
				buffers, entity.level, light, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, entity.getId());
		pose.popPose();
	}
}
