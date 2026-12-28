// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature;

import com.SaintAlfonzo.creativeatmosphere.temperature.MobRules.Kind;
import fuzs.blockrunner.data.BlockSpeedManager;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Set;

/**
 * Frozen mobs (kind {@code frozen} in mob_temperature.csv: strays, Frostbitten, snow golems ...) take nothing from cold,
 * snow or ice (row temperature #140): no Frost effect, no freezing, no powder snow or deep snow slowdown, no slower
 * walk on snow and ice, and ice is not slippery under them.
 */
public final class FrozenMobs {

	private FrozenMobs() {}

	/** Slipperiness of an ordinary block. */
	public static final float GRIP = 0.6F;

	/** Effects that are cold itself; Slowness and the like from other sources still work. */
	private static final Set<ResourceLocation> COLD_EFFECTS = Set.of(
			new ResourceLocation("frostbittenbackport", "freezing"),
			new ResourceLocation("minecraft", "freezing"));

	public static boolean immune(Entity e) {
		return e instanceof Mob mob && MobTemperature.on() && MobTemperature.profile(mob).kind() == Kind.FROZEN;
	}

	/** Forge bus: the Frost effect never lands. */
	public static void onEffect(MobEffectEvent.Applicable event) {
		if (event.getEffectInstance() == null || !immune(event.getEntity())) return;
		ResourceLocation id = ForgeRegistries.MOB_EFFECTS.getKey(event.getEffectInstance().getEffect());
		if (id != null && COLD_EFFECTS.contains(id)) event.setResult(Event.Result.DENY);
	}

	/** Snow, powder snow or ice underfoot. */
	static boolean coldFloor(BlockState s) {
		return s.is(BlockTags.SNOW) || s.is(BlockTags.ICE) || s.is(Blocks.POWDER_SNOW) || s.getBlock() instanceof SnowLayerBlock;
	}

	/** After BlockRunner set its block speed: a slowdown from snow or ice comes off again. */
	public static void afterBlockRunner(LivingEntity entity) {
		if (!(entity instanceof Mob)) return;
		AttributeInstance speed = entity.getAttribute(Attributes.MOVEMENT_SPEED);
		AttributeModifier m = speed == null ? null : speed.getModifier(BlockSpeedManager.SPEED_MODIFIER_BLOCK_SPEED_UUID);
		if (m == null || m.getAmount() >= 0 || !immune(entity)) return;
		BlockPos pos = entity.getOnPos();
		if (coldFloor(entity.level.getBlockState(pos)) || coldFloor(entity.level.getBlockState(entity.blockPosition())))
			speed.removeModifier(BlockSpeedManager.SPEED_MODIFIER_BLOCK_SPEED_UUID);
	}

	/** Friction of the block under {@code e}: ice grips like any block for frozen mobs. */
	public static float friction(Entity e, BlockState s, float own) {
		return own > GRIP && coldFloor(s) && immune(e) ? GRIP : own;
	}
}
