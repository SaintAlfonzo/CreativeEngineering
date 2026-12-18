// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.surface;

import javax.annotation.Nullable;

import com.SaintAlfonzo.creativeatmosphere.AtmosphereConfig;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingAttackEvent;

/**
 * Deep snow frost (plan_cold_sweat.md 6.1 to 6.3, rulings SN-7 to SN-9, SN-11, SN-H7 to H9, SN-H19; row
 * blockrunner #29): anyone whose feet are under the top of a snow pile of 8 or more layers freezes like in powder snow
 * (vanilla's frozen ticks, slowdown, overlay and damage; mixin DeepSnowFrostMixin marks them as in powder snow for
 * that tick). Players need warm clothing ({@code #minecraft:freeze_immune_wearables}) by depth, counted from the feet up
 * ({@link SnowPileMath#frostPieces}), and in powder snow by its depth ({@link SnowPileMath#powderPieces}); mobs keep
 * vanilla's rule (any one warm piece, SN-H8); cold-adapted mobs never freeze; pets are slowed but never hurt by
 * freezing (SN-H19). A rider freezes only when their own feet are in the pile (SN-H9): it goes by each entity's feet.
 */
public final class SnowFrost {

	private SnowFrost() {}

	private static final EquipmentSlot[] FEET_UP = {EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD};

	public static void register() {
		MinecraftForge.EVENT_BUS.addListener(SnowFrost::onAttack);
	}

	static boolean on() {
		return AtmosphereConfig.SPEC.isLoaded() && AtmosphereConfig.SNOW.deepSnowFrost.get();
	}

	/**
	 * The pile {@code e}'s feet are under the top of, when it is deep enough for frost; null otherwise. Cheap first
	 * check: a snow layer at or under the feet.
	 */
	@Nullable
	static SnowPiles.Pile deepPile(LivingEntity e) {
		Level level = e.level;
		BlockPos feet = new BlockPos(e.getX(), e.getY() + 1.0E-4, e.getZ());
		if (!(level.getBlockState(feet).getBlock() instanceof SnowLayerBlock)
				&& !(level.getBlockState(feet.below()).getBlock() instanceof SnowLayerBlock)) {
			return null;
		}
		SnowPiles.Pile pile = SnowPileMotion.under(e);
		if (pile == null || pile.layers() < AtmosphereConfig.SNOW.deepSnowFrostLayers.get()) return null;
		if (e.getY() >= pile.top() - 1.0 / 16.0) return null; // on the top (warm boots, light mobs)
		return pile;
	}

	/** HEAD of LivingEntity#aiStep, server: in a deep pile this tick counts as being in powder snow. */
	public static boolean inDeepSnow(LivingEntity e) {
		return on() && !e.level.isClientSide && !e.isSpectator() && deepPile(e) != null;
	}

	/**
	 * HEAD of LivingEntity#canFreeze: for a player in a deep pile or in powder snow, whether the warm pieces the depth
	 * needs are missing; null = vanilla's answer (mobs: any one warm piece; out of the snow).
	 */
	@Nullable
	public static Boolean canFreeze(LivingEntity e) {
		if (com.SaintAlfonzo.creativeatmosphere.temperature.FrostImmunity.has(e)) return Boolean.FALSE; // rows temperature #38, #130
		if (com.SaintAlfonzo.creativeatmosphere.temperature.FrozenMobs.immune(e)) return Boolean.FALSE; // row temperature #140
		if (clothesFreezeImmune(e)) return Boolean.FALSE; // vanilla's armor check, also for the clothing slots (D156)
		if (!(e instanceof Player player) || !on() || player.isSpectator()) return null;
		if (player.getType().is(EntityTypeTags.FREEZE_IMMUNE_ENTITY_TYPES)) return null;
		int pieces = 0;
		SnowPiles.Pile pile = deepPile(player);
		if (pile != null) {
			int depth = SnowLayers.standsOn(player)
					? SnowPileMath.depthUnder(pile.top() - player.getY())
					: Math.max(pile.depth(), SnowPileMath.depthUnder(pile.top() - player.getY()));
			pieces = SnowPileMath.frostPieces(depth);
		}
		pieces = Math.max(pieces, SnowPileMath.powderPieces(powderBlocks(player)));
		if (pieces == 0) return null;
		boolean[] warm = new boolean[FEET_UP.length];
		for (int i = 0; i < FEET_UP.length; i++) warm[i] = player.getItemBySlot(FEET_UP[i]).is(ItemTags.FREEZE_IMMUNE_WEARABLES);
		return !SnowPileMath.frostProtected(warm, pieces);
	}

	/**
	 * Vanilla's LivingEntity#canFreeze is false when any armor slot holds a {@code #minecraft:freeze_immune_wearables}
	 * piece; an MCA villager's clothing slots count the same (mob-and-block-tweaks #11, D156).
	 */
	static boolean clothesFreezeImmune(LivingEntity e) {
		if (!com.SaintAlfonzo.creativeatmosphere.temperature.VillagerOutfit.slotted(e)) return false;
		for (EquipmentSlot slot : FEET_UP) {
			if (com.SaintAlfonzo.creativeatmosphere.temperature.VillagerOutfit.over(e, slot).is(ItemTags.FREEZE_IMMUNE_WEARABLES)) return true;
		}
		return false;
	}

	/** Powder snow blocks from the feet up (0 to 3). */
	static int powderBlocks(LivingEntity e) {
		BlockPos feet = new BlockPos(e.getX(), e.getY() + 1.0E-4, e.getZ());
		int n = 0;
		for (int dy = 0; dy < 3 && e.level.getBlockState(feet.above(dy)).is(Blocks.POWDER_SNOW); dy++) n++;
		return n;
	}

	/** A tamed pet: wolves, cats, parrots and other tamables, tamed horses and their kin. */
	static boolean pet(LivingEntity e) {
		if (e instanceof TamableAnimal t) return t.isTame();
		if (e instanceof AbstractHorse h) return h.isTamed();
		return false;
	}

	/** Pets are slowed by deep snow and powder snow but never hurt by freezing (SN-H19). */
	private static void onAttack(LivingAttackEvent event) {
		if (event.getSource() == DamageSource.FREEZE && on() && pet(event.getEntity())) event.setCanceled(true);
	}
}
