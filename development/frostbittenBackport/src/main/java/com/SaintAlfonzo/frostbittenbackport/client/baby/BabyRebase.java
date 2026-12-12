// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.frostbittenbackport.client.baby;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;

/**
 * Runs 1.19.2's humanoid animation, which writes absolute part positions for the adult body, on a baby mesh: the parts
 * start at the adult positions (with the baby's rotations), animate, then move into the baby frame (baby default +
 * animated offset from the adult default). Parts: head, body, right arm, left arm, right leg, left leg.
 */
public final class BabyRebase {
	static final PartPose[] ADULT = {
			PartPose.ZERO, PartPose.ZERO,
			PartPose.offset(-5.0F, 2.0F, 0.0F), PartPose.offset(5.0F, 2.0F, 0.0F),
			PartPose.offset(-1.9F, 12.0F, 0.1F), PartPose.offset(1.9F, 12.0F, 0.1F)};

	final PartPose[] baby;

	BabyRebase(HumanoidModel<?> model) {
		this.baby = store(model);
	}

	static ModelPart[] parts(HumanoidModel<?> m) {
		return new ModelPart[]{m.head, m.body, m.rightArm, m.leftArm, m.rightLeg, m.leftLeg};
	}

	static PartPose[] store(HumanoidModel<?> m) {
		ModelPart[] parts = parts(m);
		PartPose[] out = new PartPose[parts.length];
		for (int i = 0; i < parts.length; i++) out[i] = parts[i].storePose();
		return out;
	}

	void toAdult(HumanoidModel<?> m) {
		ModelPart[] parts = parts(m);
		for (int i = 0; i < parts.length; i++) {
			parts[i].x = ADULT[i].x;
			parts[i].y = ADULT[i].y;
			parts[i].z = ADULT[i].z;
			parts[i].xRot = baby[i].xRot;
			parts[i].yRot = baby[i].yRot;
			parts[i].zRot = baby[i].zRot;
		}
	}

	void toBaby(HumanoidModel<?> m) {
		ModelPart[] parts = parts(m);
		for (int i = 0; i < parts.length; i++) {
			parts[i].x = baby[i].x + (parts[i].x - ADULT[i].x);
			parts[i].y = baby[i].y + (parts[i].y - ADULT[i].y);
			parts[i].z = baby[i].z + (parts[i].z - ADULT[i].z);
		}
		m.hat.copyFrom(m.head);
	}

	/** The baby pose in the adult frame, for armor drawn with the 1.19.2 adult armor model at young = true. */
	void copyAsAdult(HumanoidModel<?> from, HumanoidModel<?> to) {
		ModelPart[] s = parts(from), t = parts(to);
		for (int i = 0; i < t.length; i++) {
			t[i].copyFrom(s[i]);
			t[i].x = ADULT[i].x + (s[i].x - baby[i].x);
			t[i].y = ADULT[i].y + (s[i].y - baby[i].y);
			t[i].z = ADULT[i].z + (s[i].z - baby[i].z);
		}
		to.hat.copyFrom(to.head);
	}
}
