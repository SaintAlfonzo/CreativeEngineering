// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.corpse;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.SkeletonModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.SkeletonRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraftforge.fml.ModList;

/**
 * The looks of frozen corpses (snow drifts, {@code biomes #21}; plan_cold_sweat.md 2.8 WD-H7, WD-H8, the stray chest
 * frost ruling, FC-2), drawn by {@link CorpseRender} on the corpse's dummy skeleton, lying as every corpse does. Only
 * existing textures (EX-3): vanilla's stray, Frostbitten Backport's Frostbitten and its 26.4 frost layer.
 * <ul>
 * <li><b>Disrobed stray</b>: the stray model and texture without its clothes. Its frost is split by armor: the lower
 * half of the leg frost while boots are worn, the upper half of the arm frost while a chestplate is (only the top half
 * shows under a chestplate). Taking the piece out of the corpse takes its frost with it.</li>
 * <li><b>Frostbitten</b>: the Frostbitten body (zombie mesh, left limbs from their own texture spots, arms down), with
 * or without its whole frost layer.</li>
 * </ul>
 * Without Frostbitten Backport a Frostbitten corpse is drawn as the stray.
 */
public final class FrozenCorpseRender {
	private FrozenCorpseRender() {}

	static final ResourceLocation STRAY_TEXTURE = new ResourceLocation("textures/entity/skeleton/stray.png");
	static final ResourceLocation BITTEN_TEXTURE = new ResourceLocation("frostbittenbackport", "textures/entity/frostbitten.png");
	static final ResourceLocation FROST_TEXTURE = new ResourceLocation("frostbittenbackport", "textures/entity/frostbitten_outer_layer.png");
	static final boolean BITTEN = ModList.get().isLoaded("frostbittenbackport");

	private static SkeletonRenderer strayLook;
	private static BittenLook bittenLook;
	/** Frost layer of the Frostbitten look on for the draw in progress (render thread only). */
	private static boolean frostOn;

	/** Called when the Corpse renderer is built (each resource reload), from {@link CorpseRender#init}. */
	public static void init(EntityRendererProvider.Context context) {
		strayLook = new SkeletonRenderer(context, ModelLayers.STRAY, ModelLayers.STRAY_INNER_ARMOR, ModelLayers.STRAY_OUTER_ARMOR) {
			@Override
			public ResourceLocation getTextureLocation(AbstractSkeleton entity) {
				return STRAY_TEXTURE;
			}
		};
		strayLook.addLayer(new CorpseSkeletonLayer<>(strayLook, context.getModelSet()));
		if (BITTEN) {
			strayLook.addLayer(new StrayFrost(strayLook));
			bittenLook = new BittenLook(context);
		}
	}

	/** Draws the look for the corpse flags; false when nothing is set up (the caller draws the plain skeleton). */
	static boolean render(AbstractSkeleton dummy, byte flags, float entityYaw, PoseStack pose, MultiBufferSource buffer, int light) {
		if (strayLook == null) return false;
		if ((flags & CorpseState.FLAG_FROZEN_BITTEN) != 0 && bittenLook != null) {
			frostOn = (flags & CorpseState.FLAG_FROZEN_FROST) != 0;
			try {
				bittenLook.render(dummy, entityYaw, 1.0F, pose, buffer, light);
			} finally {
				frostOn = false;
			}
			return true;
		}
		strayLook.render(dummy, entityYaw, 1.0F, pose, buffer, light);
		return true;
	}

	/**
	 * The 26.4 Frostbitten body as Frostbitten Backport bakes it (frostbittenbackport client/ClientSetup#body): the
	 * humanoid mesh with the left arm at 32,48 and the left leg at 16,48.
	 */
	static MeshDefinition bittenMesh(CubeDeformation g) {
		MeshDefinition mesh = HumanoidModel.createMesh(g, 0.0F);
		PartDefinition root = mesh.getRoot();
		root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(32, 48).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, g),
				PartPose.offset(5.0F, 2.0F, 0.0F));
		root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(16, 48).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, g),
				PartPose.offset(1.9F, 12.0F, 0.0F));
		return mesh;
	}

	/**
	 * The stray's frost pieces from the Frostbitten frost texture: legs cut to their lower half (rows 6 to 12 of the
	 * leg, the boot height), arms to their upper half (rows 0 to 6), centered on the stray's thin limbs. A half box
	 * keeps the side texture rows of that half; its end cap at the cut shows the texture's other cap (inside the
	 * limb's outline, hardly visible).
	 */
	static ModelPart strayFrostRoot() {
		CubeDeformation g = new CubeDeformation(0.25F);
		MeshDefinition mesh = HumanoidModel.createMesh(g, 0.0F);
		PartDefinition root = mesh.getRoot();
		root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(40, 16).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 6.0F, 4.0F, g),
				PartPose.offset(-5.0F, 2.0F, 0.0F));
		root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(32, 48).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 6.0F, 4.0F, g),
				PartPose.offset(5.0F, 2.0F, 0.0F));
		root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 22).addBox(-2.0F, 6.0F, -2.0F, 4.0F, 6.0F, 4.0F, g),
				PartPose.offset(-2.0F, 12.0F, 0.0F));
		root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(16, 54).addBox(-2.0F, 6.0F, -2.0F, 4.0F, 6.0F, 4.0F, g),
				PartPose.offset(2.0F, 12.0F, 0.0F));
		return LayerDefinition.create(mesh, 64, 64).bakeRoot();
	}

	/** The disrobed stray's armor-bound frost (WD-H8, chest frost top half only). */
	static final class StrayFrost extends RenderLayer<AbstractSkeleton, SkeletonModel<AbstractSkeleton>> {
		private final HumanoidModel<AbstractSkeleton> model = new HumanoidModel<>(strayFrostRoot());

		StrayFrost(RenderLayerParent<AbstractSkeleton, SkeletonModel<AbstractSkeleton>> parent) {
			super(parent);
		}

		@Override
		public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractSkeleton entity, float limbSwing,
				float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
			boolean boots = !entity.getItemBySlot(EquipmentSlot.FEET).isEmpty();
			boolean chest = !entity.getItemBySlot(EquipmentSlot.CHEST).isEmpty();
			if (!boots && !chest) return;
			model.setAllVisible(false);
			model.rightLeg.visible = model.leftLeg.visible = boots;
			model.rightArm.visible = model.leftArm.visible = chest;
			coloredCutoutModelCopyLayerRender(getParentModel(), model, FROST_TEXTURE, pose, buffers, light, entity, limbSwing,
					limbSwingAmount, ageInTicks, netHeadYaw, headPitch, partialTick, 1.0F, 1.0F, 1.0F);
		}
	}

	/** The Frostbitten look on the corpse's dummy skeleton: arms down (a plain humanoid model, not the zombie's). */
	static final class BittenLook extends HumanoidMobRenderer<AbstractSkeleton, HumanoidModel<AbstractSkeleton>> {
		BittenLook(EntityRendererProvider.Context ctx) {
			super(ctx, new HumanoidModel<>(LayerDefinition.create(bittenMesh(CubeDeformation.NONE), 64, 64).bakeRoot()), 0.5F);
			addLayer(new HumanoidArmorLayer<>(this, new HumanoidModel<>(ctx.bakeLayer(ModelLayers.ZOMBIE_INNER_ARMOR)),
					new HumanoidModel<>(ctx.bakeLayer(ModelLayers.ZOMBIE_OUTER_ARMOR))));
			addLayer(new CorpseSkeletonLayer<>(this, ctx.getModelSet()));
			addLayer(new BittenFrost(this));
		}

		@Override
		public ResourceLocation getTextureLocation(AbstractSkeleton entity) {
			return BITTEN_TEXTURE;
		}
	}

	/** The Frostbitten's whole frost layer, for the "with frost" look. */
	static final class BittenFrost extends RenderLayer<AbstractSkeleton, HumanoidModel<AbstractSkeleton>> {
		private final HumanoidModel<AbstractSkeleton> model =
				new HumanoidModel<>(LayerDefinition.create(bittenMesh(new CubeDeformation(0.25F)), 64, 64).bakeRoot());

		BittenFrost(RenderLayerParent<AbstractSkeleton, HumanoidModel<AbstractSkeleton>> parent) {
			super(parent);
		}

		@Override
		public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractSkeleton entity, float limbSwing,
				float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
			if (!frostOn) return;
			coloredCutoutModelCopyLayerRender(getParentModel(), model, FROST_TEXTURE, pose, buffers, light, entity, limbSwing,
					limbSwingAmount, ageInTicks, netHeadYaw, headPitch, partialTick, 1.0F, 1.0F, 1.0F);
		}
	}
}
