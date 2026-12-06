// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeelements.temperature;

import java.util.EnumMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import javax.annotation.Nullable;

import com.SaintAlfonzo.creativeelements.CreativeElements;
import com.SaintAlfonzo.creativeelements.ElementsConfig;
import com.SaintAlfonzo.creativeelements.temperature.EffectRules.Feature;
import com.SaintAlfonzo.creativeelements.temperature.TempScale.Level;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerSleepInBedEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * What the player feels (plan_cold_sweat.md 2.6 and 2.13 last bullet; rows temperature #6, #7, #27): one effect per
 * level away from comfortable ({@link LevelEffect}), set once a second from {@link BodyTemperature} on the server;
 * the penalties and trade-offs of the 2.6 table read the active effect (see {@link EffectRules}); frost and heat
 * damage (EX-9) with the new-player grace (EX-16, {@link TempGrace}); no sleeping at hot, burning, cold or freezing;
 * the HUD state sent to the player ({@link TempSync}). Creative and spectator players get no level effect (CS-56).
 */
public final class TempEffects {

	private TempEffects() {}

	public static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, CreativeElements.MOD_ID);
	private static final Map<Level, RegistryObject<LevelEffect>> BY_LEVEL = new EnumMap<>(Level.class);

	static {
		reg(Level.FREEZING, 0x7497EA);
		reg(Level.COLD, 0x8CB4E8);
		reg(Level.CHILLY, 0xB8D4E6);
		reg(Level.WARM, 0xF2C46B);
		reg(Level.HOT, 0xE8862E);
		reg(Level.BURNING, 0xC8321E);
		// Warmed, Chilled, Spicy (row temperature #19)
		FoodTemp.register();
		// Sticky (blockrunner #32)
		Wetness.registerEffects();
	}

	private static void reg(Level level, int color) {
		BY_LEVEL.put(level, EFFECTS.register(level.id(), () -> new LevelEffect(level, color)));
	}

	/** Frost damage at freezing and heat damage at burning: ignore armor, not Resistance-type reductions of this pack. */
	public static final DamageSource HYPOTHERMIA = new DamageSource(CreativeElements.MOD_ID + ".hypothermia").bypassArmor();
	public static final DamageSource HEATSTROKE = new DamageSource(CreativeElements.MOD_ID + ".heatstroke").bypassArmor();

	private static final ResourceLocation ICE_RESISTANCE = new ResourceLocation("cold_sweat", "ice_resistance");

	/** Effectively permanent: the body temperature takes it off; shown as ambient (the permanent column). */
	private static final int DURATION = Integer.MAX_VALUE / 2;

	private static final Map<UUID, TempSync.State> LAST_SENT = new ConcurrentHashMap<>();

	public static void register(IEventBus modBus) {
		EFFECTS.register(modBus);
		MinecraftForge.EVENT_BUS.addListener(TempEffects::onHurt);
		MinecraftForge.EVENT_BUS.addListener(TempEffects::onBreakSpeed);
		MinecraftForge.EVENT_BUS.addListener(TempEffects::onJump);
		MinecraftForge.EVENT_BUS.addListener(TempEffects::onUseTick);
		MinecraftForge.EVENT_BUS.addListener(TempEffects::onPlayerTick);
		MinecraftForge.EVENT_BUS.addListener(TempEffects::onSleep);
		MinecraftForge.EVENT_BUS.addListener(TempEffects::onLogout);
		MinecraftForge.EVENT_BUS.addListener(TempGrace::onLogin);
		MinecraftForge.EVENT_BUS.addListener(FoodTemp::onFinish);
	}

	@Nullable
	public static LevelEffect effect(Level level) {
		RegistryObject<LevelEffect> r = BY_LEVEL.get(level);
		return r == null ? null : r.get();
	}

	/** The level of the level effect an entity has (comfortable when none). */
	public static Level activeLevel(LivingEntity entity) {
		if (entity.getActiveEffectsMap().isEmpty()) return Level.COMFORTABLE;
		for (Map.Entry<Level, RegistryObject<LevelEffect>> e : BY_LEVEL.entrySet()) {
			if (e.getValue().isPresent() && entity.hasEffect(e.getValue().get())) return e.getKey();
		}
		return Level.COMFORTABLE;
	}

	static EffectParams params() {
		return ElementsConfig.TEMPERATURE.effects.params();
	}

	private static boolean on() {
		return ElementsConfig.TEMPERATURE.effects.effects.get() && WorldTemperature.enabled();
	}

	/** No sprinting at freezing and burning (mixin NoSprintMixin on LivingEntity.setSprinting, both sides). */
	public static boolean noSprint(LivingEntity entity) {
		Level level = activeLevel(entity);
		return level != Level.COMFORTABLE && EffectRules.noSprint(level, FoodTemp.spicy(entity));
	}

	/** The entity has this feature now: its level effect adds it and spicy food does not cancel it. */
	static boolean feature(LivingEntity entity, Feature f) {
		Level level = activeLevel(entity);
		return level != Level.COMFORTABLE && EffectRules.active(level, f, FoodTemp.spicy(entity));
	}

	// ── once a second, server (BodyTemperature.onPlayerTick, after the drift) ──

	static void second(ServerPlayer player) {
		EffectParams e = params();
		Level level = BodyTemperature.level(player);
		boolean on = on() && !player.isCreative() && !player.isSpectator();
		setLevel(player, on ? level : Level.COMFORTABLE);
		int grace = TempGrace.tick(player, 20, e);
		boolean spicy = FoodTemp.spicy(player);
		if (on && player.isAlive()) {
			if (EffectRules.hungry(level, spicy) && e.hungerPerSecond > 0) player.causeFoodExhaustion((float) e.hungerPerSecond);
			int every = EffectRules.damageInterval(level, spicy, e, WorldTemperature.params());
			if (player.tickCount % every < 20) hurt(player, level, grace, spicy, e);
		}
		if (player.isAlive()) Clothing.second(player);
		sendState(player, level, grace);
	}

	private static void setLevel(Player player, Level level) {
		LevelEffect want = effect(level);
		// take the others off first: they share attribute modifier ids with the new one
		for (RegistryObject<LevelEffect> r : BY_LEVEL.values()) {
			if (r.isPresent() && r.get() != want && player.hasEffect(r.get())) player.removeEffect(r.get());
		}
		if (want != null && !player.hasEffect(want)) {
			player.addEffect(new MobEffectInstance(want, DURATION, 0, true, false, false));
		}
	}

	private static void hurt(ServerPlayer player, Level level, int grace, boolean spicy, EffectParams e) {
		DamageSource source;
		if (EffectRules.has(level, Feature.FROST_DAMAGE)) {
			// Cold Sweat's Ice Resistance keeps the cold out (CS-57)
			MobEffect ice = ForgeRegistries.MOB_EFFECTS.getValue(ICE_RESISTANCE);
			if (ice != null && player.hasEffect(ice)) return;
			source = HYPOTHERMIA;
		} else if (EffectRules.has(level, Feature.HEAT_DAMAGE)) {
			// does not stack with fire or lava damage unless spicy food brought it (2.13); Fire Resistance (CS-57) and a
			// full Felsic set (EX-13) keep the heat out
			boolean resist = player.hasEffect(MobEffects.FIRE_RESISTANCE) || Clothing.fullFelsic(player);
			if (EffectRules.heatDamageBlocked(player.isOnFire() || player.isInLava(), spicy, resist)) return;
			source = HEATSTROKE;
		} else {
			return;
		}
		float amount = EffectRules.damage(player.level.getDifficulty().getId(), player.getHealth(), grace, e);
		if (amount > 0) player.hurt(source, amount);
	}

	private static void sendState(ServerPlayer player, Level body, int grace) {
		double world = BodyTemperature.lastWorld(player);
		if (Double.isNaN(world)) world = BodyTemperature.get(player);
		TempParams p = WorldTemperature.params();
		float factor = (float) BodyTemperature.factor(player, new net.minecraft.core.BlockPos(player.getEyePosition()), p);
		double shift = Acclimation.get(player);
		double target = BodyTemperature.lastTarget(player);
		if (Double.isNaN(target)) target = world;
		TempSync.State s = new TempSync.State((float) BodyTemperature.felt(player), (float) world, (byte) body.ordinal(),
				(byte) TempScale.levelOf(ClothingRules.felt(world, shift), p).ordinal(), factor, grace, hasThermometer(player),
				(float) shift, (float) target);
		TempSync.State last = LAST_SENT.get(player.getUUID());
		if (s.differs(last)) {
			LAST_SENT.put(player.getUUID(), s);
			TempSync.sendState(player, s);
		}
	}

	private static String thermometerId;
	@Nullable private static Item thermometer;

	/** The Thermometer is carried or worn in a Curios slot (2.6 HUD: exact numbers and acclimation on hover). */
	static boolean hasThermometer(ServerPlayer player) {
		String id = ElementsConfig.TEMPERATURE.effects.thermometerItem.get();
		if (!id.equals(thermometerId)) {
			ResourceLocation rl = ResourceLocation.tryParse(id);
			thermometer = rl == null ? null : ForgeRegistries.ITEMS.getValue(rl);
			if (thermometer == net.minecraft.world.item.Items.AIR) thermometer = null;
			thermometerId = id;
		}
		Item item = thermometer;
		if (item == null) return false;
		if (player.getInventory().hasAnyOf(Set.of(item))) return true;
		return ModList.get().isLoaded("curios") && CuriosThermometer.worn(player, item);
	}

	// ── events ──

	/** Trade-off (CS-33): damage reduction at chilly, cold and freezing; not on this pack's temperature damage. */
	private static void onHurt(LivingHurtEvent event) {
		DamageSource src = event.getSource();
		if (src == HYPOTHERMIA || src == HEATSTROKE || src.isBypassMagic()) return;
		Level level = activeLevel(event.getEntity());
		double r = EffectRules.resistance(level, params());
		if (r > 0) event.setAmount((float) (event.getAmount() * (1.0 - r)));
	}

	/** Mining Fatigue at cold and hot. */
	private static void onBreakSpeed(PlayerEvent.BreakSpeed event) {
		Level level = activeLevel(event.getEntity());
		if (level != Level.COMFORTABLE && EffectRules.miningFatigue(level, FoodTemp.spicy(event.getEntity()))) {
			event.setNewSpeed((float) (event.getNewSpeed() * (1.0 - params().miningPenalty)));
		}
	}

	/** Lower jumps at cold; costly jumping at warm. */
	private static void onJump(LivingEvent.LivingJumpEvent event) {
		LivingEntity entity = event.getEntity();
		Level level = activeLevel(entity);
		if (level == Level.COMFORTABLE) return;
		EffectParams e = params();
		if (EffectRules.has(level, Feature.LOW_JUMP)) {
			Vec3 v = entity.getDeltaMovement();
			entity.setDeltaMovement(v.x, v.y * e.jumpFactor, v.z);
		}
		if (feature(entity, Feature.COSTLY_SPRINT) && entity instanceof Player player && !player.level.isClientSide) {
			player.causeFoodExhaustion((float) ((player.isSprinting() ? 0.2 : 0.05) * e.sprintJumpExtra));
		}
	}

	/** Slower bow draw at chilly: the draw is held back one tick in every few. */
	private static void onUseTick(LivingEntityUseItemEvent.Tick event) {
		if (!(event.getItem().getItem() instanceof BowItem)) return;
		LivingEntity entity = event.getEntity();
		if (!EffectRules.has(activeLevel(entity), Feature.SLOW_BOW)) return;
		int every = EffectRules.bowTickEvery(params());
		if (every > 0 && entity.tickCount % every == 0) event.setDuration(event.getDuration() + 1);
	}

	/** Costly sprinting at warm: the sprint's food exhaustion (0.1 a block) plus sprintJumpExtra of it. */
	private static void onPlayerTick(TickEvent.PlayerTickEvent event) {
		if (event.phase != TickEvent.Phase.END || event.player.level.isClientSide) return;
		Player player = event.player;
		if (!player.isSprinting() || player.isPassenger()) return;
		if (!feature(player, Feature.COSTLY_SPRINT)) return;
		double dx = player.getX() - player.xo, dz = player.getZ() - player.zo;
		double dist = Math.sqrt(dx * dx + dz * dz);
		if (dist > 0 && dist < 2) player.causeFoodExhaustion((float) (0.1 * dist * params().sprintJumpExtra));
	}

	/** No sleeping while hot, burning, cold or freezing (2.13). */
	private static void onSleep(PlayerSleepInBedEvent event) {
		Player player = event.getEntity();
		if (player.level.isClientSide || !on()) return;
		Level level = BodyTemperature.level(player);
		if (EffectRules.noSleep(level)) {
			event.setResult(Player.BedSleepingProblem.OTHER_PROBLEM);
			player.displayClientMessage(Component.translatable(level.steps() < 0
					? "creativeelements.temperature.no_sleep_cold" : "creativeelements.temperature.no_sleep_hot"), true);
		}
	}

	private static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
		LAST_SENT.remove(event.getEntity().getUUID());
		Clothing.forget(event.getEntity().getUUID());
	}

	/** Curios lookups in their own class, so nothing loads Curios classes without Curios. */
	private static final class CuriosThermometer {
		static boolean worn(Player player, Item item) {
			return top.theillusivec4.curios.api.CuriosApi.getCuriosHelper().findFirstCurio(player, item).isPresent();
		}
	}
}
