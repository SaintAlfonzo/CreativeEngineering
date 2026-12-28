// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.surface;

import com.SaintAlfonzo.creativeatmosphere.CreativeAtmosphere;
import com.SaintAlfonzo.creativeatmosphere.AtmosphereConfig;
import fuzs.blockrunner.data.BlockSpeedManager;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;

/**
 * Pylons walk by the face on top (owner ruling R5, plan_scratch_fixes_1213.md; TODO blockrunner #39). Pylons are in
 * BlockRunner's metal tier; a block in {@link #TAG} (kubejs surface_tags.js: the LV and MV pylons) walks at the soft
 * tier instead while rubber covers its top face. An upright pylon's top is an axis end and never has rubber, and HV
 * pylons take none (R120), so both stay metal.
 *
 * <p>Read from the block state only, so the client predicts the same speed: Creative Engineering's {@code PylonBlock}
 * keeps an {@code axis} and four {@code insulated_<side>} properties named after the upright pylon's faces, which turn
 * with the pylon. Along X the upright east face is on top, along Z the upright north face (PylonBlock.face).
 *
 * <p>Runs from {@code mixin/BlockRunnerBlockStateMixin} after BlockRunner sets its modifier; {@link RunSpeed} shows the
 * same speed in WTHIT.
 */
public final class RubberTop {

	private RubberTop() {}

	public static final TagKey<Block> TAG = BlockTags.create(new ResourceLocation(CreativeAtmosphere.MOD_ID, "blockrunner_rubber_top"));

	public static void afterBlockRunner(LivingEntity entity) {
		if (entity instanceof Player player && player.getAbilities().flying) {
			return; // BlockRunner gives no block speed while flying either
		}
		BlockState state = entity.getBlockStateOn();
		if (!soft(state)) {
			return;
		}
		AttributeInstance speed = entity.getAttribute(Attributes.MOVEMENT_SPEED);
		if (speed == null) {
			return;
		}
		speed.removeModifier(BlockSpeedManager.SPEED_MODIFIER_BLOCK_SPEED_UUID);
		double factor = softFactor();
		if (!RunSpeed.isNormal(factor)) {
			// the modifier BlockRunner itself adds for a factor (as CamoSpeed)
			double base = speed.getBaseValue();
			speed.addTransientModifier(new AttributeModifier(BlockSpeedManager.SPEED_MODIFIER_BLOCK_SPEED_UUID,
					"Block speed boost", factor * base - base, AttributeModifier.Operation.ADDITION));
		}
	}

	/** The soft tier's walk speed from {@code [surface.speed]}. */
	static double softFactor() {
		return AtmosphereConfig.SURFACE.speed.get(SurfaceTier.SOFT).get();
	}

	/** True when {@code state} is in {@link #TAG} and rubber covers its top face. */
	static boolean soft(BlockState state) {
		if (!state.is(TAG)) {
			return false;
		}
		Direction.Axis axis = null;
		for (Property<?> property : state.getProperties()) {
			if (property.getName().equals("axis") && state.getValue(property) instanceof Direction.Axis a) {
				axis = a;
			}
		}
		String top = axis == Direction.Axis.X ? "insulated_east" : axis == Direction.Axis.Z ? "insulated_north" : null;
		if (top == null) {
			return false;
		}
		for (Property<?> property : state.getProperties()) {
			if (property.getName().equals(top) && property instanceof BooleanProperty b) {
				return state.getValue(b);
			}
		}
		return false;
	}
}
