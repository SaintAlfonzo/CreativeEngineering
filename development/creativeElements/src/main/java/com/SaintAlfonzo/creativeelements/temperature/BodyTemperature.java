// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeelements.temperature;

import javax.annotation.Nullable;

import com.SaintAlfonzo.creativeelements.ElementsConfig;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;

/**
 * Body temperature (plan_cold_sweat.md 2.1, EX-11; row temperature #1): each player's own 0 to 100 value, drifting
 * toward the world temperature at the player's eyes once a second: 1 level per 15 s by default, faster standing in
 * snow, with sky access and with no armor; slower per worn armor piece (warm clothing more, cool clothing less). Kept
 * in the player's persistent data, server side; a respawned player starts comfortable. Effects (phase 3) read
 * {@link #get} / {@link #level}; phase 4 insulation moves the target the body drifts to.
 */
public final class BodyTemperature {

	private BodyTemperature() {}

	public static final String BODY = "creativeelements:body_temperature";
	/** The last world temperature the body drifted toward (what the HUD will compare against). */
	public static final String WORLD = "creativeelements:world_temperature";

	private static volatile String tagSource;
	@Nullable private static volatile TagKey<Item> warmTag, coolTag;

	/** The player's body temperature (server side; comfortable before the first drift). */
	public static double get(Player player) {
		CompoundTag data = player.getPersistentData();
		return data.contains(BODY) ? data.getDouble(BODY) : TempScale.comfortableCenter(WorldTemperature.params());
	}

	public static TempScale.Level level(Player player) {
		return TempScale.levelOf(get(player), WorldTemperature.params());
	}

	/** The world temperature last used for the drift, or NaN before the first. */
	public static double lastWorld(Player player) {
		CompoundTag data = player.getPersistentData();
		return data.contains(WORLD) ? data.getDouble(WORLD) : Double.NaN;
	}

	public static void set(Player player, double value) {
		player.getPersistentData().putDouble(BODY, TempScale.clamp(value));
	}

	public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
		if (event.phase != TickEvent.Phase.END || event.player.level.isClientSide || event.player.tickCount % 20 != 0) return;
		Player player = event.player;
		if (!WorldTemperature.enabled()) {
			if (player instanceof net.minecraft.server.level.ServerPlayer sp) TempEffects.second(sp);
			return;
		}
		TempParams p = WorldTemperature.params();
		BlockPos eyes = new BlockPos(player.getEyePosition());
		double world = WorldTemperature.at(player.level, eyes);
		player.getPersistentData().putDouble(WORLD, world);
		double factor = factor(player, eyes, p);
		set(player, TempCurves.drift(get(player), world, 1.0, factor, p));
		// phase 3: the level effect, damage, grace and the HUD state follow the new value (TempEffects)
		if (player instanceof net.minecraft.server.level.ServerPlayer sp) TempEffects.second(sp);
	}

	/** The drift speed share for the player now (EX-11). */
	public static double factor(Player player, BlockPos eyes, TempParams p) {
		Level level = player.level;
		BlockPos feet = player.blockPosition();
		boolean inSnow = player.isInPowderSnow || level.getBlockState(feet).is(BlockTags.SNOW)
				|| level.getBlockState(feet.below()).is(BlockTags.SNOW);
		boolean sky = level.canSeeSky(eyes);
		refreshTags();
		int plain = 0, warm = 0, cool = 0;
		for (EquipmentSlot slot : EquipmentSlot.values()) {
			if (slot.getType() != EquipmentSlot.Type.ARMOR) continue;
			ItemStack stack = player.getItemBySlot(slot);
			if (stack.isEmpty()) continue;
			if (warmTag != null && stack.is(warmTag)) warm++;
			else if (coolTag != null && stack.is(coolTag)) cool++;
			else if (stack.getItem() instanceof ArmorItem) plain++;
		}
		return TempCurves.driftFactor(inSnow, sky, plain, warm, cool, p);
	}

	private static void refreshTags() {
		TempConfig cfg = ElementsConfig.TEMPERATURE;
		String source = cfg.warmClothingTag.get() + "|" + cfg.coolClothingTag.get();
		if (source.equals(tagSource)) return;
		warmTag = itemTag(cfg.warmClothingTag.get());
		coolTag = itemTag(cfg.coolClothingTag.get());
		tagSource = source;
	}

	@Nullable
	private static TagKey<Item> itemTag(String id) {
		if (id == null || id.isBlank()) return null;
		ResourceLocation rl = ResourceLocation.tryParse(id.startsWith("#") ? id.substring(1) : id);
		return rl == null ? null : TagKey.create(Registry.ITEM_REGISTRY, rl);
	}

	/** Death: the new body starts comfortable (persistent data is not copied); dimension changes keep it. */
	public static void onClone(PlayerEvent.Clone event) {
		if (!event.isWasDeath()) {
			CompoundTag old = event.getOriginal().getPersistentData();
			if (old.contains(BODY)) event.getEntity().getPersistentData().putDouble(BODY, old.getDouble(BODY));
		}
	}
}
