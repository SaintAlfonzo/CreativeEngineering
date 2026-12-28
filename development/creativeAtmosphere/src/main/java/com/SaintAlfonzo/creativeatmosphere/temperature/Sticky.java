// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import javax.annotation.Nullable;

import com.SaintAlfonzo.creativecommon.effect.SteadyRules;
import com.SaintAlfonzo.creativeatmosphere.surface.RunSpeed;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.Tags;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.registries.ForgeRegistries;

import com.SaintAlfonzo.creativeatmosphere.AtmosphereConfig;

/**
 * Sticky (CS-164, row temperature #74; rules in {@link StickyRules}). Players and mobs, except slimes and magma cubes
 * (sticky mobs) and bosses. Being under a sticky fluid leaves full sticky, standing in one or touching a sticky block
 * ({@code stickyBlocks}: honey, slime) half sticky, until water or rain touches them or {@code stickyTicks} pass. While
 * sticky and grounded outside the fluid: {@code stickySpeed} movement unless the block slows more, and lower jumps
 * ({@link Wetness#onJump}). In a sticky fluid every entity drags close to lava ({@code stickyFluidDrag}); Sugar Rush
 * moves as in water, Steady is not slowed at all ({@link SteadyRules}). The temperature side is {@link ClothingRules#stickyShare} (read in {@link Clothing#target}).
 */
public final class Sticky {

	private Sticky() {}

	/** The movement modifier (same UUID as the old effect's fixed Slowness I modifier, so a saved one is replaced). */
	static final UUID SPEED = UUID.fromString("1f0e8f7a-5c3b-4d7e-9a61-2b4c6d8e0f15");
	private static final ResourceLocation SUGAR_RUSH = new ResourceLocation("neapolitan", "sugar_rush");

	private static volatile Set<Block> blocks;
	private static volatile List<TagKey<Block>> blockTags;
	private static volatile MobEffect sugarRush;
	private static volatile boolean sugarRushLooked;

	public static void onConfig() {
		blocks = null;
		blockTags = null;
	}

	static boolean present() {
		return Wetness.sticky != null && Wetness.sticky.isPresent();
	}

	/** Slimes and magma cubes are sticky themselves; bosses ignore it; spectators touch nothing. */
	public static boolean exempt(LivingEntity e) {
		return e instanceof Slime || e.getType().is(Tags.EntityTypes.BOSSES) || e.isSpectator();
	}

	/** The running sticky level ({@link StickyRules#NONE}, HALF, FULL). */
	public static int level(LivingEntity e) {
		if (!present()) return StickyRules.NONE;
		MobEffectInstance i = e.getEffect(Wetness.sticky.get());
		return i == null ? StickyRules.NONE : StickyRules.levelOf(i.getAmplifier());
	}

	public static boolean isStickyFluid(FluidState f) {
		return !f.isEmpty() && FluidHeat.sticky(f.getType());
	}

	static boolean feetIn(LivingEntity e) {
		return isStickyFluid(e.level.getFluidState(e.blockPosition()));
	}

	static boolean eyesIn(LivingEntity e) {
		BlockPos eyes = new BlockPos(e.getEyePosition());
		FluidState f = e.level.getFluidState(eyes);
		return isStickyFluid(f) && e.getEyeY() < eyes.getY() + f.getHeight(e.level, eyes);
	}

	/** In a sticky fluid (feet or eyes); cheap when the entity is in no Forge fluid type or in water or lava. */
	public static boolean inFluid(LivingEntity e) {
		try {
			if (!e.isInFluidType() || e.isInWater() || e.isInLava()) return false;
			return feetIn(e) || eyesIn(e);
		} catch (RuntimeException notReady) {
			return false;
		}
	}

	/** The sticky fluid at the eyes, else at the feet, or null (the drip color, client). */
	@Nullable
	public static Fluid fluidAt(LivingEntity e) {
		FluidState f = e.level.getFluidState(new BlockPos(e.getEyePosition()));
		if (isStickyFluid(f)) return f.getType();
		f = e.level.getFluidState(e.blockPosition());
		return isStickyFluid(f) ? f.getType() : null;
	}

	/** A sticky block touching the entity's box (the block stood on included), or null. */
	@Nullable
	public static BlockState touchedBlock(LivingEntity e) {
		AABB box = e.getBoundingBox().inflate(0.01);
		BlockPos lo = new BlockPos(Math.floor(box.minX), Math.floor(box.minY), Math.floor(box.minZ));
		BlockPos hi = new BlockPos(Math.floor(box.maxX), Math.floor(box.maxY), Math.floor(box.maxZ));
		for (BlockPos p : BlockPos.betweenClosed(lo, hi)) {
			BlockState s = e.level.getBlockState(p);
			if (stickyBlock(s)) return s;
		}
		return null;
	}

	static boolean stickyBlock(BlockState s) {
		Set<Block> b = blocks;
		List<TagKey<Block>> t = blockTags;
		if (b == null || t == null) {
			b = new HashSet<>();
			t = new ArrayList<>();
			try {
				for (String id : AtmosphereConfig.TEMPERATURE.heat.stickyBlocks.get()) {
					String raw = id.trim();
					if (raw.startsWith("#")) {
						ResourceLocation rl = ResourceLocation.tryParse(raw.substring(1));
						if (rl != null) t.add(TagKey.create(Registry.BLOCK_REGISTRY, rl));
					} else {
						ResourceLocation rl = ResourceLocation.tryParse(raw);
						if (rl != null && ForgeRegistries.BLOCKS.containsKey(rl)) b.add(ForgeRegistries.BLOCKS.getValue(rl));
					}
				}
			} catch (IllegalStateException notLoaded) {
				return false;
			}
			blocks = b;
			blockTags = t;
		}
		if (b.contains(s.getBlock())) return true;
		for (TagKey<Block> tag : t) if (s.is(tag)) return true;
		return false;
	}

	static boolean sugarRush(LivingEntity e) {
		if (!sugarRushLooked) {
			sugarRush = ForgeRegistries.MOB_EFFECTS.getValue(SUGAR_RUSH);
			if (sugarRush != null && !SUGAR_RUSH.equals(ForgeRegistries.MOB_EFFECTS.getKey(sugarRush))) sugarRush = null;
			sugarRushLooked = true;
		}
		return sugarRush != null && e.hasEffect(sugarRush);
	}

	/** Once a second, server: a contact sets or raises the level; water and rain clear it (players: Wetness). */
	static void second(LivingEntity e, HeatParams h) {
		if (!present() || exempt(e)) return;
		if (e.isInWaterRainOrBubble()) {
			clear(e);
			return;
		}
		int c = StickyRules.contact(eyesIn(e), feetIn(e), touchedBlock(e) != null);
		if (c == StickyRules.NONE) return;
		int lv = StickyRules.combine(level(e), c);
		e.addEffect(new MobEffectInstance(Wetness.sticky.get(), h.stickyTicks, StickyRules.amplifier(lv), false, false, true));
	}

	static void clear(LivingEntity e) {
		if (present() && e.hasEffect(Wetness.sticky.get())) e.removeEffect(Wetness.sticky.get());
	}

	/**
	 * Every tick, both sides (the local player moves client side): fluid drag, the Sticky speed modifier; mobs once a
	 * second (staggered by id) also get their contact read, server side.
	 */
	public static void onLivingTick(LivingEvent.LivingTickEvent event) {
		LivingEntity e = event.getEntity();
		if (!present()) return;
		HeatParams h = BlockHeat.heat();
		boolean inFluid = inFluid(e);
		if (inFluid && !(e instanceof Player p && p.getAbilities().flying)) {
			double keep = SteadyRules.isSteady(e) ? 1 : StickyRules.fluidKeep(sugarRush(e), h.stickyFluidDrag);
			if (keep < 1) {
				Vec3 v = e.getDeltaMovement();
				e.setDeltaMovement(v.scale(keep));
			}
		}
		AttributeInstance speed = e.getAttribute(Attributes.MOVEMENT_SPEED);
		if (speed != null) {
			int lv = exempt(e) ? StickyRules.NONE : level(e);
			double m = lv == StickyRules.NONE ? 1
					: StickyRules.speedMultiplier(lv, e.isOnGround(), inFluid, blockFactor(e), h.stickySpeed);
			AttributeModifier cur = speed.getModifier(SPEED);
			if (m >= 0.9999) {
				if (cur != null) speed.removeModifier(SPEED);
			} else if (cur == null || Math.abs(cur.getAmount() - (m - 1)) > 1e-4) {
				if (cur != null) speed.removeModifier(SPEED);
				speed.addTransientModifier(new AttributeModifier(SPEED, "Sticky", m - 1, AttributeModifier.Operation.MULTIPLY_TOTAL));
			}
		}
		if (!e.level.isClientSide && !(e instanceof Player) && (e.tickCount + e.getId()) % 20 == 0 && WorldTemperature.enabled()) {
			second(e, h);
		}
	}

	/** The slowdown of the block stood on (1 = none): vanilla's speed factor and the pack's surface speed, the lower. */
	static double blockFactor(LivingEntity e) {
		try {
			Level level = e.level;
			BlockPos pos = new BlockPos(e.getX(), e.getBoundingBox().minY - 0.5000001, e.getZ());
			BlockState state = level.getBlockState(pos);
			double f = state.getBlock().getSpeedFactor();
			RunSpeed.Info info = RunSpeed.at(level, pos, state, e instanceof Player p ? p : null);
			if (info != null && info.factor() > 0) f = Math.min(f, info.factor());
			return f;
		} catch (RuntimeException | LinkageError notAvailable) {
			return 1;
		}
	}
}
