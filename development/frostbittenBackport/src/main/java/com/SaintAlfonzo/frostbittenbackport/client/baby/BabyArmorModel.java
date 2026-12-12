// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.frostbittenbackport.client.baby;

import com.google.common.collect.Iterables;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;

import java.util.List;

/**
 * One slot of Minecraft 26.4's baby humanoid armor: only that slot's cubes (head; chest = body and arms; legs = legs and
 * waist; feet = the two feet), posed from the baby body by {@link #follow}.
 */
public class BabyArmorModel extends HumanoidModel<LivingEntity> {
	static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
	private static final CubeDeformation OUTER = new CubeDeformation(0.0F, 0.3F, 0.3F);
	private static final CubeDeformation INNER = new CubeDeformation(-0.1F, 0.3F, 0.3F);

	private final ModelPart waist;
	private final PartPose[] defaults;

	public BabyArmorModel(ModelPart root) {
		super(root);
		this.waist = root.getChild("waist");
		this.defaults = BabyRebase.store(this);
	}

	@Override
	protected Iterable<ModelPart> bodyParts() {
		return Iterables.concat(super.bodyParts(), List.of(waist));
	}

	/** Same rotations as the body, positions moved by the same amount from their defaults. */
	void follow(BabyFrostbittenModel body) {
		PartPose[] bodyDefaults = body.rebase().baby;
		ModelPart[] from = BabyRebase.parts(body), to = BabyRebase.parts(this);
		for (int i = 0; i < to.length; i++) {
			ModelPart t = to[i], s = from[i];
			t.x = defaults[i].x + (s.x - bodyDefaults[i].x);
			t.y = defaults[i].y + (s.y - bodyDefaults[i].y);
			t.z = defaults[i].z + (s.z - bodyDefaults[i].z);
			t.xRot = s.xRot;
			t.yRot = s.yRot;
			t.zRot = s.zRot;
		}
		hat.copyFrom(head);
		young = false;
		setAllVisible(true);
	}

	public static LayerDefinition createLayer(EquipmentSlot slot) {
		CubeDeformation g = slot == EquipmentSlot.LEGS ? INNER : OUTER;
		boolean head = slot == EquipmentSlot.HEAD, chest = slot == EquipmentSlot.CHEST;
		boolean legs = slot == EquipmentSlot.LEGS, feet = slot == EquipmentSlot.FEET;
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		root.addOrReplaceChild("head", keep(head, CubeListBuilder.create().texOffs(0, 0).addBox(-4.5F, -7.0F, -4.5F, 9.0F, 8.0F, 8.0F, g)),
				PartPose.offset(0.0F, 15.0F, 0.0F));
		root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.offset(0.0F, 15.0F, 0.0F));
		root.addOrReplaceChild("body", keep(chest, CubeListBuilder.create().texOffs(0, 17).addBox(-3.0F, -3.0F, -1.5F, 6.0F, 5.0F, 3.0F, g)),
				PartPose.offset(0.0F, 18.0F, 0.0F));
		root.addOrReplaceChild("waist", keep(legs, CubeListBuilder.create().texOffs(0, 36).addBox(-3.0F, -1.2F, -1.49F, 5.9F, 2.0F, 2.9F, g.extend(-0.1F))),
				PartPose.offset(0.0F, 19.0F, 0.0F));
		root.addOrReplaceChild("right_arm", keep(chest, CubeListBuilder.create().texOffs(30, 25).addBox(-1.0F, 0.0F, -1.53F, 2.0F, 5.0F, 3.0F, g)),
				PartPose.offset(-3.5F, 15.5F, 0.0F));
		root.addOrReplaceChild("left_arm", keep(chest, CubeListBuilder.create().texOffs(30, 17).addBox(-1.0F, 0.0F, -1.53F, 2.0F, 5.0F, 3.0F, g)),
				PartPose.offset(3.5F, 15.5F, 0.0F));
		// 26.4's names: the foot under left_leg is "right_foot" and the other way round
		PartDefinition leftLeg = root.addOrReplaceChild("left_leg",
				keep(legs, CubeListBuilder.create().texOffs(18, 24).addBox(-2.0F, -0.2F, -2.0F, 3.0F, 4.0F, 3.0F, g.extend(-0.1F))),
				PartPose.offset(1.5F, 20.0F, 0.5F));
		PartDefinition rightLeg = root.addOrReplaceChild("right_leg",
				keep(legs, CubeListBuilder.create().texOffs(18, 17).addBox(-1.0F, -0.2F, -2.0F, 3.0F, 4.0F, 3.0F, g.extend(-0.1F))),
				PartPose.offset(-1.5F, 20.0F, 0.5F));
		leftLeg.addOrReplaceChild("right_foot", keep(feet, CubeListBuilder.create().texOffs(0, 25).addBox(-2.0F, 2.9F, -2.0F, 3.0F, 1.0F, 3.0F, g)),
				PartPose.ZERO);
		rightLeg.addOrReplaceChild("left_foot", keep(feet, CubeListBuilder.create().texOffs(0, 29).mirror().addBox(-1.0F, 2.9F, -2.0F, 3.0F, 1.0F, 3.0F, g).mirror(false)),
				PartPose.ZERO);
		return LayerDefinition.create(mesh, 64, 64);
	}

	private static CubeListBuilder keep(boolean keep, CubeListBuilder cubes) {
		return keep ? cubes : CubeListBuilder.create();
	}
}
