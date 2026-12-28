// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.frostbittenbackport.client.baby;

import com.SaintAlfonzo.frostbittenbackport.FrostbittenBackport;
import com.SaintAlfonzo.frostbittenbackport.entity.Frostbitten;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Vector3f;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.ZombieModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.DyeableLeatherItem;
import net.minecraft.world.item.ItemStack;

import java.util.EnumMap;
import java.util.Map;

/** The layers that change for the baby Frostbitten: armor, the held item and head items. Adults use the plain layers. */
public final class BabyLayers {
	private BabyLayers() {}

	public static ModelLayerLocation armorLayer(EquipmentSlot slot) {
		return new ModelLayerLocation(new ResourceLocation(FrostbittenBackport.MOD_ID, "frostbitten_baby"), "armor_" + slot.getName());
	}

	public static final ModelLayerLocation BODY = new ModelLayerLocation(new ResourceLocation(FrostbittenBackport.MOD_ID, "frostbitten_baby"), "main");

	public static Iterable<EquipmentSlot> slots() {
		return java.util.List.of(BabyArmorModel.SLOTS);
	}

	/**
	 * Armor. On a baby, vanilla armor uses 26.4's baby armor piece and its {@code equipment/humanoid_baby} texture; armor
	 * from other mods has no baby texture and keeps 1.19.2's half-size baby armor. Adults: the plain armor layer.
	 */
	public static final class Armor extends RenderLayer<Frostbitten, ZombieModel<Frostbitten>> {
		private final HumanoidArmorLayer<Frostbitten, ZombieModel<Frostbitten>, ZombieModel<Frostbitten>> plain;
		private final ZombieModel<Frostbitten> inner, outer;
		private final Map<EquipmentSlot, BabyArmorModel> baby = new EnumMap<>(EquipmentSlot.class);

		public Armor(RenderLayerParent<Frostbitten, ZombieModel<Frostbitten>> parent,
					 HumanoidArmorLayer<Frostbitten, ZombieModel<Frostbitten>, ZombieModel<Frostbitten>> plain,
					 ZombieModel<Frostbitten> inner, ZombieModel<Frostbitten> outer, EntityModelSet models) {
			super(parent);
			this.plain = plain;
			this.inner = inner;
			this.outer = outer;
			for (EquipmentSlot slot : BabyArmorModel.SLOTS) baby.put(slot, new BabyArmorModel(models.bakeLayer(armorLayer(slot))));
		}

		@Override
		public void render(PoseStack pose, MultiBufferSource buffers, int light, Frostbitten e, float limbSwing, float limbSwingAmount,
						   float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
			if (!e.isBaby() || !(getParentModel() instanceof BabyFrostbittenModel body)) {
				plain.render(pose, buffers, light, e, limbSwing, limbSwingAmount, partialTick, ageInTicks, netHeadYaw, headPitch);
				return;
			}
			for (EquipmentSlot slot : BabyArmorModel.SLOTS) {
				ItemStack stack = e.getItemBySlot(slot);
				if (!(stack.getItem() instanceof ArmorItem armor) || armor.getSlot() != slot) continue;
				ResourceLocation tex = babyTexture(stack, false);
				if (tex != null) {
					BabyArmorModel model = baby.get(slot);
					model.follow(body);
					if (armor instanceof DyeableLeatherItem dye) {
						int c = dye.getColor(stack);
						draw(pose, buffers, light, stack.hasFoil(), model, tex, (c >> 16 & 255) / 255.0F, (c >> 8 & 255) / 255.0F, (c & 255) / 255.0F);
						draw(pose, buffers, light, stack.hasFoil(), model, babyTexture(stack, true), 1.0F, 1.0F, 1.0F);
					} else {
						draw(pose, buffers, light, stack.hasFoil(), model, tex, 1.0F, 1.0F, 1.0F);
					}
				} else {
					oldBabyArmor(pose, buffers, light, e, slot, stack, armor, body);
				}
			}
		}

		/** 1.19.2's baby armor: the adult armor model posed in the adult frame, drawn at young = true. */
		private void oldBabyArmor(PoseStack pose, MultiBufferSource buffers, int light, Frostbitten e, EquipmentSlot slot, ItemStack stack,
								  ArmorItem armor, BabyFrostbittenModel body) {
			ZombieModel<Frostbitten> model = slot == EquipmentSlot.LEGS ? inner : outer;
			body.rebase().copyAsAdult(body, model);
			model.young = true;
			model.setAllVisible(false);
			switch (slot) {
				case HEAD -> { model.head.visible = true; model.hat.visible = true; }
				case CHEST -> { model.body.visible = true; model.rightArm.visible = true; model.leftArm.visible = true; }
				case LEGS -> { model.body.visible = true; model.rightLeg.visible = true; model.leftLeg.visible = true; }
				case FEET -> { model.rightLeg.visible = true; model.leftLeg.visible = true; }
				default -> { }
			}
			boolean foil = stack.hasFoil();
			if (armor instanceof DyeableLeatherItem dye) {
				int c = dye.getColor(stack);
				draw(pose, buffers, light, foil, model, plain.getArmorResource(e, stack, slot, null), (c >> 16 & 255) / 255.0F, (c >> 8 & 255) / 255.0F, (c & 255) / 255.0F);
				draw(pose, buffers, light, foil, model, plain.getArmorResource(e, stack, slot, "overlay"), 1.0F, 1.0F, 1.0F);
			} else {
				draw(pose, buffers, light, foil, model, plain.getArmorResource(e, stack, slot, null), 1.0F, 1.0F, 1.0F);
			}
		}

		private static void draw(PoseStack pose, MultiBufferSource buffers, int light, boolean foil, HumanoidModel<?> model,
								 ResourceLocation tex, float r, float g, float b) {
			VertexConsumer vc = ItemRenderer.getArmorFoilBuffer(buffers, RenderType.armorCutoutNoCull(tex), false, foil);
			model.renderToBuffer(pose, vc, light, OverlayTexture.NO_OVERLAY, r, g, b, 1.0F);
		}

		/** 26.4's baby armor texture for a vanilla armor piece, or null for armor from other mods. */
		static ResourceLocation babyTexture(ItemStack stack, boolean overlay) {
			if (!(stack.getItem() instanceof ArmorItem armor) || !(armor.getMaterial() instanceof ArmorMaterials material)) return null;
			if (!"minecraft".equals(Registry.ITEM.getKey(stack.getItem()).getNamespace())) return null;
			String name = material == ArmorMaterials.TURTLE ? "turtle_scute" : material.getName();
			return new ResourceLocation(FrostbittenBackport.MOD_ID,
					"textures/entity/equipment/humanoid_baby/" + name + (overlay ? "_overlay" : "") + ".png");
		}
	}

	/** Held items: a baby holds them full size, (0, 1, -4.5)/16 from the hand (26.4), adults as 1.19.2. */
	public static final class Held extends ItemInHandLayer<Frostbitten, ZombieModel<Frostbitten>> {
		private final ItemInHandRenderer items;

		public Held(RenderLayerParent<Frostbitten, ZombieModel<Frostbitten>> parent, ItemInHandRenderer items) {
			super(parent, items);
			this.items = items;
		}

		@Override
		protected void renderArmWithItem(LivingEntity e, ItemStack stack, ItemTransforms.TransformType transform, HumanoidArm arm,
										 PoseStack pose, MultiBufferSource buffers, int light) {
			if (!e.isBaby()) {
				super.renderArmWithItem(e, stack, transform, arm, pose, buffers, light);
				return;
			}
			if (stack.isEmpty()) return;
			pose.pushPose();
			getParentModel().translateToHand(arm, pose);
			pose.mulPose(Vector3f.XP.rotationDegrees(-90.0F));
			pose.mulPose(Vector3f.YP.rotationDegrees(180.0F));
			boolean left = arm == HumanoidArm.LEFT;
			pose.translate(0.0D, 1.0D / 16.0D, -4.5D / 16.0D);
			items.renderItem(e, stack, transform, left, pose, buffers, light);
			pose.popPose();
		}
	}

	/**
	 * Head items (skulls, pumpkins, banners): 1.19.2 shrinks them to 0.7 and lowers them for any baby, sized for the old
	 * half-size body; on the baby mesh they are drawn full size on the head (26.4). The plain layer's baby transform is
	 * undone before it runs.
	 */
	public static final class Head extends RenderLayer<Frostbitten, ZombieModel<Frostbitten>> {
		private final CustomHeadLayer<Frostbitten, ZombieModel<Frostbitten>> plain;

		public Head(RenderLayerParent<Frostbitten, ZombieModel<Frostbitten>> parent, CustomHeadLayer<Frostbitten, ZombieModel<Frostbitten>> plain) {
			super(parent);
			this.plain = plain;
		}

		@Override
		public void render(PoseStack pose, MultiBufferSource buffers, int light, Frostbitten e, float limbSwing, float limbSwingAmount,
						   float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
			if (!e.isBaby()) {
				plain.render(pose, buffers, light, e, limbSwing, limbSwingAmount, partialTick, ageInTicks, netHeadYaw, headPitch);
				return;
			}
			pose.pushPose();
			pose.translate(0.0D, -1.0D, 0.0D);
			pose.scale(1.0F / 0.7F, 1.0F / 0.7F, 1.0F / 0.7F);
			pose.translate(0.0D, -0.03125D, 0.0D);
			plain.render(pose, buffers, light, e, limbSwing, limbSwingAmount, partialTick, ageInTicks, netHeadYaw, headPitch);
			pose.popPose();
		}
	}
}
