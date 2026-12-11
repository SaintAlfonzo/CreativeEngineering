// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeelements.temperature;

import java.util.HashMap;
import java.util.Map;

import javax.annotation.Nullable;

import com.SaintAlfonzo.creativeelements.ElementsConfig;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Wetness and drying (plan_cold_sweat.md 2.9, 2.10; rows temperature #11, #13, blockrunner #32). Players only, server
 * side, in persistent data: a wetness 0 to 1 and the temperature of the water it came from. Water soaks fully, rain up
 * to {@code rainMax}; a pour or Create's fan washing soaks at the water's temperature. Drying starts once there is no
 * water or rain and then follows only the temperature (faster in the Nether, never in the End). Burning or a drying item
 * (sponge) removes it; a full diving set ignores it. A wet player's surroundings move toward the water's temperature
 * ({@link HeatRules#wet}). Chocolate, honey and milk leave the player Sticky instead (Slowness I and lower jumps) until
 * water or rain touches them or {@code stickyTicks} pass.
 *
 * Lava (2.10): the body is at least hot at once and at least burning after {@code lavaBurningTicks} ({@link #onTick}).
 */
public final class Wetness {

	private Wetness() {}

	public static final String WET = "creativeelements:wetness";
	public static final String WET_TEMP = "creativeelements:wet_temperature";
	private static final String LAVA = "creativeelements:lava_ticks";

	static RegistryObject<MobEffect> sticky;

	private static volatile TagKey<Item> helmet, chest, boots;
	private static volatile Map<Item, Item> drying;

	/** Called from TempEffects' static block, before the register is attached to the bus. */
	static void registerEffects() {
		sticky = TempEffects.EFFECTS.register("sticky", StickyEffect::new);
	}

	public static void onConfig() {
		helmet = chest = boots = null;
		drying = null;
		WaterTemp.onConfig();
	}

	// ── state ───────────────────────────────────────────────────────────

	public static double get(Player player) {
		return player.getPersistentData().getDouble(WET);
	}

	public static double waterTemp(Player player) {
		CompoundTag d = player.getPersistentData();
		return d.contains(WET_TEMP) ? d.getDouble(WET_TEMP) : BlockHeat.heat().neutralSkin;
	}

	static void set(Player player, double wet, double temp) {
		CompoundTag d = player.getPersistentData();
		if (wet <= 0) {
			d.remove(WET);
			d.remove(WET_TEMP);
		} else {
			d.putDouble(WET, Math.min(1, wet));
			d.putDouble(WET_TEMP, TempScale.clamp(temp));
		}
	}

	/** Soak a player by {@code amount} of water at {@code temp} (a pour, fan washing); the wetter water wins the mix. */
	public static void soak(Player player, double amount, double temp) {
		if (!enabled() || player.level.isClientSide) return;
		double wet = get(player);
		double add = Math.max(0, Math.min(1, wet + amount) - wet);
		set(player, Math.max(wet, Math.min(1, wet + amount)), HeatRules.mixWater(wet, waterTemp(player), Math.max(add, 1e-6), temp));
		clearSticky(player);
	}

	/** The wetness the temperature feels: none with a full diving set. */
	public static double effective(Player player) {
		return diving(player) ? 0 : get(player);
	}

	static boolean enabled() {
		try {
			return ElementsConfig.TEMPERATURE.heat.wetness.get();
		} catch (IllegalStateException notLoaded) {
			return false;
		}
	}

	// ── once a second (from BodyTemperature) ────────────────────────────

	/**
	 * Soak, dry or stay; {@code surroundings} is the temperature before wetness, {@code drying} the same with only the
	 * sources that have no wall in between (drying speed, CS-68). Returns the surroundings with wetness applied.
	 */
	static double second(ServerPlayer player, double surroundings, double drying, TempParams p, HeatParams h) {
		if (!enabled()) {
			if (player.getPersistentData().contains(WET)) set(player, 0, 0);
			return surroundings;
		}
		Level level = player.level;
		boolean nether = level.dimension() == Level.NETHER, end = level.dimension() == Level.END;
		double wet = get(player), temp = waterTemp(player);
		BlockPos feet = player.blockPosition();
		if (player.isOnFire() || player.isInLava()) {
			wet = 0;
		} else if (player.isInWaterOrBubble()) {
			wet = 1;
			temp = WaterTemp.at(level, feet);
			clearSticky(player);
		} else if (player.isInWaterRainOrBubble()) {
			double next = HeatRules.rain(wet, h);
			temp = HeatRules.mixWater(wet, temp, next - wet, WaterTemp.base(level, feet));
			wet = next;
			clearSticky(player);
		} else if (wet > 0) {
			wet = Math.max(0, wet - HeatRules.dryPerSecond(drying, nether, end, h));
		}
		if (diving(player)) wet = 0;
		set(player, wet, temp);
		if (stickyFluid(player)) {
			MobEffect e = sticky.get();
			player.addEffect(new MobEffectInstance(e, h.stickyTicks, 0, false, true, true));
		}
		return HeatRules.wet(surroundings, wet, temp, h);
	}

	private static boolean stickyFluid(Player player) {
		Level level = player.level;
		FluidState feet = level.getFluidState(player.blockPosition());
		if (!feet.isEmpty() && FluidHeat.sticky(feet.getType())) return true;
		FluidState eyes = level.getFluidState(new BlockPos(player.getEyePosition()));
		return !eyes.isEmpty() && FluidHeat.sticky(eyes.getType());
	}

	/**
	 * Sticky fluid contact (CS-71, row temperature #74): 2 with the eyes in one (swimming), 1 with the feet in one or
	 * standing on one (the block under the feet), 0 none.
	 */
	public static int stickyContact(LivingEntity entity) {
		try {
			Level level = entity.level;
			FluidState eyes = level.getFluidState(new BlockPos(entity.getEyePosition()));
			if (!eyes.isEmpty() && FluidHeat.sticky(eyes.getType())) return 2;
			BlockPos feet = entity.blockPosition();
			FluidState f = level.getFluidState(feet);
			if (!f.isEmpty() && FluidHeat.sticky(f.getType())) return 1;
			FluidState under = level.getFluidState(feet.below());
			if (!under.isEmpty() && FluidHeat.sticky(under.getType()) && entity.isOnGround()) return 1;
		} catch (RuntimeException notReady) {
			return 0;
		}
		return 0;
	}

	private static void clearSticky(LivingEntity entity) {
		if (sticky != null && sticky.isPresent() && entity.hasEffect(sticky.get())) entity.removeEffect(sticky.get());
	}

	// ── diving sets ─────────────────────────────────────────────────────

	/** A full diving set: one item of each diving tag worn (helmet, backtank, boots), any tier. */
	public static boolean diving(LivingEntity entity) {
		if (helmet == null) {
			var cfg = ElementsConfig.TEMPERATURE.heat;
			helmet = tag(cfg.divingHelmetTag.get());
			chest = tag(cfg.divingChestTag.get());
			boots = tag(cfg.divingBootsTag.get());
		}
		return is(entity, EquipmentSlot.HEAD, helmet) && is(entity, EquipmentSlot.CHEST, chest) && is(entity, EquipmentSlot.FEET, boots);
	}

	private static boolean is(LivingEntity e, EquipmentSlot slot, @Nullable TagKey<Item> tag) {
		return tag != null && e.getItemBySlot(slot).is(tag);
	}

	@Nullable
	private static TagKey<Item> tag(String id) {
		ResourceLocation rl = ResourceLocation.tryParse(id.startsWith("#") ? id.substring(1) : id);
		return rl == null ? null : TagKey.create(Registry.ITEM_REGISTRY, rl);
	}

	// ── events ──────────────────────────────────────────────────────────

	/** Drying items (sponge -> wet sponge): Forge bus, HIGH, canceled so Cold Sweat's own drying does not run too. */
	public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
		Player player = event.getEntity();
		if (player.level.isClientSide || !enabled() || get(player) <= 0) return;
		ItemStack stack = event.getItemStack();
		Item result = drying().get(stack.getItem());
		if (result == null) return;
		set(player, 0, 0);
		if (dryHook != null) dryHook.accept(player);
		if (!player.getAbilities().instabuild) {
			stack.shrink(1);
			ItemStack out = new ItemStack(result);
			if (!player.getInventory().add(out)) player.drop(out, false);
		}
		player.swing(event.getHand(), true);
		player.level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BUCKET_FILL,
				SoundSource.PLAYERS, 1.0F, 1.0F);
		event.setCancellationResult(InteractionResult.SUCCESS);
		event.setCanceled(true);
	}

	/** Set by the Cold Sweat bridge: clear Cold Sweat's own wetness too (its drips). */
	@Nullable public static java.util.function.Consumer<Player> dryHook;

	private static Map<Item, Item> drying() {
		Map<Item, Item> m = drying;
		if (m != null) return m;
		m = new HashMap<>();
		for (String s : ElementsConfig.TEMPERATURE.heat.dryingItems.get()) {
			int eq = s.indexOf('=');
			if (eq <= 0) continue;
			ResourceLocation a = ResourceLocation.tryParse(s.substring(0, eq).trim());
			ResourceLocation b = ResourceLocation.tryParse(s.substring(eq + 1).trim());
			if (a == null || b == null || !ForgeRegistries.ITEMS.containsKey(a) || !ForgeRegistries.ITEMS.containsKey(b)) continue;
			m.put(ForgeRegistries.ITEMS.getValue(a), ForgeRegistries.ITEMS.getValue(b));
		}
		drying = m;
		return m;
	}

	/** Create's fan washing (CreateWashingWetMixin): wet at the water's temperature there. */
	public static void washed(Entity entity, Level level) {
		if (level.isClientSide || !(entity instanceof Player player) || !WorldTemperature.enabled()) return;
		if (player.tickCount % 10 != 0) return;
		soak(player, 1, WaterTemp.base(level, player.blockPosition()));
	}

	/** Every tick, server: lava makes the body hot at once and burning after a second (2.10). */
	public static void onTick(TickEvent.PlayerTickEvent event) {
		if (event.phase != TickEvent.Phase.END || event.player.level.isClientSide) return;
		Player player = event.player;
		CompoundTag d = player.getPersistentData();
		if (!player.isInLava() || !WorldTemperature.enabled() || player.isCreative() || player.isSpectator()) {
			if (d.contains(LAVA)) d.remove(LAVA);
			return;
		}
		int ticks = d.getInt(LAVA) + 1;
		d.putInt(LAVA, ticks);
		double body = BodyTemperature.get(player);
		double next = HeatRules.lavaBody(body, ticks, WorldTemperature.params(), BlockHeat.heat());
		if (next != body) BodyTemperature.set(player, next);
	}

	/** Sticky: lower jumps (both sides; the effect is synced). */
	public static void onJump(LivingEvent.LivingJumpEvent event) {
		LivingEntity e = event.getEntity();
		if (sticky == null || !sticky.isPresent() || !e.hasEffect(sticky.get())) return;
		Vec3 v = e.getDeltaMovement();
		e.setDeltaMovement(v.x, v.y * BlockHeat.heat().stickyJump, v.z);
	}

	/** Sticky (blockrunner #32): Slowness I's speed loss; the jump part is {@link #onJump}. */
	static final class StickyEffect extends MobEffect {
		StickyEffect() {
			super(MobEffectCategory.HARMFUL, 0xC08A3E);
			addAttributeModifier(Attributes.MOVEMENT_SPEED, "1f0e8f7a-5c3b-4d7e-9a61-2b4c6d8e0f15",
					-HeatParams.DEFAULTS.stickySlow, AttributeModifier.Operation.MULTIPLY_TOTAL);
		}
	}
}
