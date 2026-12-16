// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature.coldsweat;

import com.SaintAlfonzo.creativeatmosphere.temperature.BlockHeat;
import com.SaintAlfonzo.creativeatmosphere.temperature.BodyTemperature;
import com.SaintAlfonzo.creativeatmosphere.temperature.HeatRules;
import com.SaintAlfonzo.creativeatmosphere.temperature.Surroundings;
import com.SaintAlfonzo.creativeatmosphere.temperature.WaterTemp;
import com.SaintAlfonzo.creativeatmosphere.temperature.Wetness;
import com.SaintAlfonzo.creativeatmosphere.temperature.WorldTemperature;
import com.momosoftworks.coldsweat.api.event.common.item.WaterskinEvent;
import com.momosoftworks.coldsweat.api.temperature.modifier.WaterTempModifier;
import com.momosoftworks.coldsweat.api.util.Temperature;
import com.momosoftworks.coldsweat.config.ConfigSettings;
import com.momosoftworks.coldsweat.util.registries.ModItems;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.server.ServerStartedEvent;

/**
 * Waterskins keep their water's temperature (plan_cold_sweat.md 2.9; row temperature #10; CS-64's open hotbar part).
 * The skin's own "Temperature" (Cold Sweat's, -50 to 50) is the one value: water - 50 on the pack scale, set when it is
 * filled (from the water there, warmed by sources, or a cauldron's own); Cold Sweat's Boiler, Icebox and campfire still
 * change it. A skin filled at exactly 50 is marked so it does not read as neutral (neutral = chilly water).
 * Drinking moves the body toward the water at most {@code drinkPoints} (in the Nether only down, never below hot);
 * pouring it over the head does the same and soaks the player at the water's temperature. Held in the hotbar or
 * offhand, a skin pulls the surroundings toward its water ({@link Surroundings#held}). Poured into a cauldron, it
 * mixes its water in. One fill gives Cold Sweat's Waterskin Uses (4) drinks, pours or cauldron levels ({@link #use},
 * mixin ColdSweatWaterskinUsesMixin, row temperature #129). Used on lava it turns one block to stone, in the Nether too
 * ({@link #onLava}, row temperature #128). Also switches Cold Sweat's Cold Soul Fire off (the pack's soul fire rule, CSD-2) and clears its
 * wetness when the pack's is dried off.
 */
public final class WaterskinBridge {

	private WaterskinBridge() {}

	public static final String MARK = "creativeatmosphere:water";

	static void register() {
		MinecraftForge.EVENT_BUS.addListener(WaterskinBridge::onFill);
		MinecraftForge.EVENT_BUS.addListener(WaterskinBridge::onFinish);
		MinecraftForge.EVENT_BUS.addListener(WaterskinBridge::onRightClickBlock);
		MinecraftForge.EVENT_BUS.addListener(net.minecraftforge.eventbus.api.EventPriority.HIGH, WaterskinBridge::onLava);
		MinecraftForge.EVENT_BUS.addListener(WaterskinBridge::onServerStarted);
		MinecraftForge.EVENT_BUS.addListener(WaterskinBridge::onPlayerTick);
		Surroundings.held = WaterskinBridge::held;
		Wetness.dryHook = player -> Temperature.removeModifiers(player, Temperature.Trait.WORLD, m -> m instanceof WaterTempModifier);
		Supercooled.register(); // after onFinish, so its freezing soak is the last (row temperature #88)
	}

	/** The water a filled waterskin holds, 0 to 100. */
	public static double water(ItemStack skin) {
		CompoundTag tag = com.SaintAlfonzo.creativeatmosphere.OldKeys.tag(skin);
		double cs = tag == null ? 0 : tag.getDouble("Temperature");
		boolean marked = tag != null && tag.getBoolean(MARK);
		return HeatRules.skinWater(cs, marked, BlockHeat.heat());
	}

	private static void onFill(WaterskinEvent.Fill event) {
		Level level = event.getLevel();
		if (level.isClientSide || !WorldTemperature.enabled()) return;
		BlockPos pos = event.getSourcePos();
		double water = level.getBlockState(pos).is(Blocks.WATER_CAULDRON) ? WaterTemp.at(level, pos) : WaterTemp.heated(level, pos);
		ItemStack result = event.getResultWaterskin().copy();
		CompoundTag tag = result.getOrCreateTag();
		tag.putDouble("Temperature", HeatRules.skinColdSweat(water));
		tag.putBoolean(MARK, true);
		event.setResultWaterskin(result);
	}

	/** Drink (remaining 0) or pour over the head (Cold Sweat posts Finish with 1). */
	private static void onFinish(LivingEntityUseItemEvent.Finish event) {
		if (!(event.getEntity() instanceof ServerPlayer player) || !WorldTemperature.enabled()) return;
		ItemStack used = event.getItem();
		if (!used.is(ModItems.FILLED_WATERSKIN)) return;
		double water = water(used);
		double body = BodyTemperature.get(player);
		boolean nether = player.level.dimension() == Level.NETHER;
		BodyTemperature.set(player, HeatRules.drink(body, water, nether, WorldTemperature.params(), BlockHeat.heat()));
		if (event.getDuration() == 1) Wetness.soak(player, 1, water);
	}

	/** A filled waterskin poured into a cauldron mixes its water in (Cold Sweat's own useOn adds the level after). */
	private static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
		if (!(event.getLevel() instanceof ServerLevel level) || !WorldTemperature.enabled()) return;
		ItemStack stack = event.getItemStack();
		if (!stack.is(ModItems.FILLED_WATERSKIN)) return;
		BlockState state = level.getBlockState(event.getPos());
		int levels;
		if (state.is(Blocks.CAULDRON)) levels = 0;
		else if (state.is(Blocks.WATER_CAULDRON)) levels = state.getValue(LayeredCauldronBlock.LEVEL);
		else return;
		if (levels >= 3) return;
		WaterTemp.pour(level, event.getPos(), levels, water(stack), 1);
	}

	/**
	 * One use of a filled waterskin (row temperature #129): true when the skin still holds water after it, its wear one
	 * higher; false when this was the last use and Cold Sweat empties it. Cold Sweat itself counts only drinks.
	 */
	public static boolean use(ItemStack skin, net.minecraft.world.entity.LivingEntity user) {
		if (!skin.is(ModItems.FILLED_WATERSKIN)) return false;
		int most = skin.getMaxDamage();
		if (most <= 1 || skin.getDamageValue() + 1 >= most) return false;
		if (!(user instanceof net.minecraft.world.entity.player.Player p && p.getAbilities().instabuild)) skin.setDamageValue(skin.getDamageValue() + 1);
		return true;
	}

	/**
	 * A filled waterskin used on lava (CA-6, row temperature #128): one use turns the block looked at to obsidian (a
	 * source) or cobblestone (flowing), in every dimension, the Nether included.
	 */
	private static void onLava(PlayerInteractEvent.RightClickItem event) {
		ItemStack stack = event.getItemStack();
		if (!stack.is(ModItems.FILLED_WATERSKIN)) return;
		net.minecraft.world.entity.player.Player player = event.getEntity();
		Level level = event.getLevel();
		if (!(player.pick(player.getReachDistance(), 1, true) instanceof net.minecraft.world.phys.BlockHitResult hit)
				|| hit.getType() != net.minecraft.world.phys.HitResult.Type.BLOCK) return;
		BlockPos pos = hit.getBlockPos();
		BlockState state = level.getBlockState(pos);
		if (!(state.getBlock() instanceof net.minecraft.world.level.block.LiquidBlock)
				|| !state.getFluidState().is(net.minecraft.tags.FluidTags.LAVA)) return;
		if (!level.mayInteract(player, pos) || !player.mayUseItemAt(pos, hit.getDirection(), stack)) return;
		if (!level.isClientSide) {
			BlockState stone = (state.getFluidState().isSource() ? Blocks.OBSIDIAN : Blocks.COBBLESTONE).defaultBlockState();
			level.setBlockAndUpdate(pos, net.minecraftforge.event.ForgeEventFactory.fireFluidPlaceBlockEvent(level, pos, pos, stone));
			level.levelEvent(1501, pos, 0);
			com.momosoftworks.coldsweat.common.item.FilledWaterskinItem.consumeWaterskin(stack, player, event.getHand());
			player.getCooldowns().addCooldown(ModItems.FILLED_WATERSKIN, 10);
			player.getCooldowns().addCooldown(ModItems.WATERSKIN, 10);
		}
		event.setCancellationResult(net.minecraft.world.InteractionResult.sidedSuccess(level.isClientSide));
		event.setCanceled(true);
	}

	/** Filled waterskins in the hotbar and offhand (Cold Sweat's own carried-skin rule needs |Temperature| >= 0.1). */
	private static int held(ServerPlayer player, double[] out) {
		int n = 0;
		for (int i = 0; i < 9 && n < out.length - 1; i++) {
			ItemStack s = player.getInventory().getItem(i);
			if (s.is(ModItems.FILLED_WATERSKIN) && Math.abs(s.getOrCreateTag().getDouble("Temperature")) >= 0.1) out[n++] = water(s);
		}
		ItemStack off = player.getOffhandItem();
		if (off.is(ModItems.FILLED_WATERSKIN) && Math.abs(off.getOrCreateTag().getDouble("Temperature")) >= 0.1) out[n++] = water(off);
		return n;
	}

	private static void onServerStarted(ServerStartedEvent event) {
		coldSoulFireOff();
	}

	/** Once a minute: Cold Sweat reloads its settings on sync, so keep its Cold Soul Fire off (CSD-2). */
	private static void onPlayerTick(TickEvent.PlayerTickEvent event) {
		if (event.phase == TickEvent.Phase.END && !event.player.level.isClientSide && event.player.tickCount % 1200 == 13) {
			coldSoulFireOff();
		}
	}

	private static void coldSoulFireOff() {
		try {
			if (com.SaintAlfonzo.creativeatmosphere.AtmosphereConfig.TEMPERATURE.heat.soulFire.get()
					&& Boolean.TRUE.equals(ConfigSettings.COLD_SOUL_FIRE.get())) ConfigSettings.COLD_SOUL_FIRE.set(false);
		} catch (RuntimeException notLoaded) {
			// settings not loaded yet
		}
	}
}
