// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.frostbittenbackport.client.baby;

import com.SaintAlfonzo.frostbittenbackport.entity.Frostbitten;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.ZombieModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/**
 * The baby Frostbitten: Minecraft 26.4's baby zombie mesh (the Frostbite's baby uses it), drawn at its own size, never
 * with 1.19.2's half-size young scaling. The hat part sits at the root, as 1.19.2's humanoid model wants it.
 */
public class BabyFrostbittenModel extends ZombieModel<Frostbitten> {
	private final BabyRebase rebase;

	public BabyFrostbittenModel(ModelPart root) {
		super(root);
		this.rebase = new BabyRebase(this);
	}

	BabyRebase rebase() {
		return rebase;
	}

	public static LayerDefinition createBodyLayer() {
		CubeDeformation g = CubeDeformation.NONE;
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(16, 16).addBox(-2.0F, -2.5F, -1.0F, 4.0F, 5.0F, 2.0F, g),
				PartPose.offset(0.0F, 17.5F, 0.0F));
		root.addOrReplaceChild("head", CubeListBuilder.create()
						.texOffs(3, 3).addBox(-3.0F, -6.25F, -3.0F, 6.0F, 6.0F, 6.0F, new CubeDeformation(0.0F))
						.texOffs(35, 3).addBox(-3.0F, -6.15F, -3.0F, 6.0F, 6.0F, 6.0F, new CubeDeformation(0.25F)),
				PartPose.offset(0.0F, 15.25F, 0.0F));
		root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.offset(0.0F, 15.25F, 0.0F));
		root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(36, 16).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 5.0F, 2.0F, g),
				PartPose.offset(-3.0F, 15.5F, 0.0F));
		root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(28, 16).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 5.0F, 2.0F, g),
				PartPose.offset(3.0F, 15.5F, 0.0F));
		root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(8, 16).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F, g),
				PartPose.offset(-1.0F, 20.0F, 0.0F));
		root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(0, 16).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F, g),
				PartPose.offset(1.0F, 20.0F, 0.0F));
		return LayerDefinition.create(mesh, 64, 64);
	}

	@Override
	public void setupAnim(Frostbitten e, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		rebase.toAdult(this);
		super.setupAnim(e, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
		rebase.toBaby(this);
		young = false; // the mesh is already baby sized; the layers see an unscaled body too
	}

	@Override
	public void renderToBuffer(PoseStack pose, VertexConsumer vc, int light, int overlay, float r, float g, float b, float a) {
		young = false;
		super.renderToBuffer(pose, vc, light, overlay, r, g, b, a);
	}
}
