// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature;

import java.util.EnumMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import javax.annotation.Nullable;

import com.SaintAlfonzo.creativecommon.damage.DamageFlag;
import com.SaintAlfonzo.creativecommon.damage.DamageTags;
import com.SaintAlfonzo.creativecommon.effect.SteadyRules;
import com.SaintAlfonzo.creativeatmosphere.CreativeAtmosphere;
import com.SaintAlfonzo.creativeatmosphere.AtmosphereConfig;
import com.SaintAlfonzo.creativeatmosphere.temperature.EffectRules.Feature;
import com.SaintAlfonzo.creativeatmosphere.temperature.TempScale.Level;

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

	public static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, CreativeAtmosphere.MOD_ID);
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
		// Frost Immunity and its potions (row temperature #130)
		FrostImmunity.registerEffect();
		// Sticky (blockrunner #32)
		Wetness.registerEffects();
	}

	private static void reg(Level level, int color) {
		BY_LEVEL.put(level, EFFECTS.register(level.id(), () -> new LevelEffect(level, color)));
	}

	/** Frost damage at freezing and heat damage at burning: ignore armor, not Resistance-type reductions of this pack. */
	public static final DamageSource HYPOTHERMIA = new DamageSource(CreativeAtmosphere.MOD_ID + ".hypothermia").bypassArmor();
	/** {@code data/creativeatmosphere/damage_tags/cold_lowers.json}. */
	static final ResourceLocation COLD_LOWERS = new ResourceLocation(CreativeAtmosphere.MOD_ID, "cold_lowers");
	public static final DamageSource HEATSTROKE = new DamageSource(CreativeAtmosphere.MOD_ID + ".heatstroke").bypassArmor();

	/** Effectively permanent: the body temperature takes it off; shown as ambient (the permanent column). */
	private static final int DURATION = Integer.MAX_VALUE / 2;

	private static final Map<UUID, TempSync.State> LAST_SENT = new ConcurrentHashMap<>();

	public static void register(IEventBus modBus) {
		EFFECTS.register(modBus);
		FrostImmunity.register(modBus);
		MinecraftForge.EVENT_BUS.addListener(TempEffects::onHurt);
		MinecraftForge.EVENT_BUS.addListener(TempEffects::onBreakSpeed);
		MinecraftForge.EVENT_BUS.addListener(TempEffects::onJump);
		MinecraftForge.EVENT_BUS.addListener(TempEffects::onUseTick);
		MinecraftForge.EVENT_BUS.addListener(TempEffects::onPlayerTick);
		MinecraftForge.EVENT_BUS.addListener(TempEffects::onSleep);
		MinecraftForge.EVENT_BUS.addListener(TempEffects::onLogout);
		MinecraftForge.EVENT_BUS.addListener(TempGrace::onLogin);
		// level effects event-driven (CS-106, row temperature #52)
		MinecraftForge.EVENT_BUS.addListener(TempEffects::onJoin);
		MinecraftForge.EVENT_BUS.addListener(TempEffects::onRespawn);
		MinecraftForge.EVENT_BUS.addListener(TempEffects::onDeath);
		MinecraftForge.EVENT_BUS.addListener(TempEffects::onGameMode);
		MinecraftForge.EVENT_BUS.addListener(TempEffects::onReload);
		MinecraftForge.EVENT_BUS.addListener(TempEffects::onEffectAdded);
		MinecraftForge.EVENT_BUS.addListener(FoodTemp::onFinish);
		MinecraftForge.EVENT_BUS.addListener(FoodTemp::onAttack);
		MinecraftForge.EVENT_BUS.addListener(FoodTemp::onApplicable);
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
		return AtmosphereConfig.TEMPERATURE.effects.params();
	}

	private static boolean on() {
		return AtmosphereConfig.TEMPERATURE.effects.effects.get() && WorldTemperature.enabled();
	}

	/**
	 * No sprinting at freezing (burning may sprint, CS-217; mixin NoSprintMixin on LivingEntity.setSprinting, both sides).
	 * Steady sprints: nothing but the Slowness effect slows it ({@link SteadyRules}).
	 */
	public static boolean noSprint(LivingEntity entity) {
		Level level = activeLevel(entity);
		return level != Level.COMFORTABLE && EffectRules.noSprint(level, FoodTemp.spicy(entity)) && !SteadyRules.isSteady(entity);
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
		boolean on = on() && !player.isCreative() && !player.isSpectator() && !TestImmunity.immune(player);
		evaluate(player, on ? level : Level.COMFORTABLE, false);
		int grace = TempGrace.tick(player, 20, e);
		boolean spicy = FoodTemp.spicy(player);
		if (on && player.isAlive()) {
			if (EffectRules.hungry(level, spicy) && e.hungerPerSecond > 0) player.causeFoodExhaustion((float) e.hungerPerSecond);
			int every = EffectRules.damageInterval(level, spicy, e, WorldTemperature.params());
			if (player.tickCount % every < 20) hurt(player, level, grace, spicy, e);
		}
		// the HUD state goes out every 2 s (row temperature #147), at once to a player who has none yet
		if (player.tickCount / 20 % 2 == 0 || !LAST_SENT.containsKey(player.getUUID())) sendState(player, level, grace);
		// visible body cues for other players (row temperature #96); none on test players (row temperature #112)
		if (TestImmunity.immune(player)) TempCues.set(player, 0);
		else TempCues.player(player, level, on, spicy);
	}

	// ── level effect swaps, event-driven (CS-106, row temperature #52) ──

	/** Per player: the level last applied, when, and the last safety check (game time). */
	private static final class SwapState {
		Level applied;
		long lastSwap = Long.MIN_VALUE / 2, lastCheck;
	}

	private static final Map<UUID, SwapState> SWAPS = new ConcurrentHashMap<>();
	/** Set while the pack itself adds a level effect, so {@link #onEffectAdded} tells it from /effect give. */
	private static boolean applying;

	/**
	 * Puts the wanted level effect on when the level changed and the cooldown allows (EffectRules.swap), or at once when
	 * {@code force}; once a minute (safetyCheck) a missing or wrong effect is put back.
	 */
	static void evaluate(ServerPlayer player, Level wanted, boolean force) {
		long now = player.level.getGameTime();
		EffectParams e = params();
		SwapState st = SWAPS.computeIfAbsent(player.getUUID(), u -> new SwapState());
		if (st.applied == null) {
			st.applied = activeLevel(player);
			st.lastCheck = now;
		}
		boolean missing = activeLevel(player) != st.applied
				|| (st.applied != Level.COMFORTABLE && !player.hasEffect(effect(st.applied)));
		if (EffectRules.safetyDue(now, st.lastCheck, e)) {
			st.lastCheck = now;
			if (missing) force = true;
		}
		if (EffectRules.swap(st.applied, wanted, now, st.lastSwap, force, missing, e) != EffectRules.Swap.APPLY) return;
		if (st.applied != wanted || missing) st.lastSwap = now;
		st.applied = wanted;
		setLevel(player, wanted);
	}

	/** Re-evaluate now (join, respawn, gamemode switch, reload); the swap cooldown holds these too (CS-136). */
	static void reevaluate(ServerPlayer player) {
		boolean on = on() && !player.isCreative() && !player.isSpectator() && !TestImmunity.immune(player);
		evaluate(player, on ? BodyTemperature.level(player) : Level.COMFORTABLE, false);
	}

	static void onJoin(PlayerEvent.PlayerLoggedInEvent event) {
		if (event.getEntity() instanceof ServerPlayer sp) reevaluate(sp);
	}

	static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
		if (event.getEntity() instanceof ServerPlayer sp) {
			SWAPS.remove(sp.getUUID());
			reevaluate(sp);
		}
	}

	/** Death: the effect goes with the body; the respawned player is evaluated fresh. */
	static void onDeath(net.minecraftforge.event.entity.living.LivingDeathEvent event) {
		if (event.getEntity() instanceof ServerPlayer sp) SWAPS.remove(sp.getUUID());
	}

	/**
	 * A gamemode switch: evaluated once the new mode is set. The event fires before the change, and
	 * MinecraftServer#execute on the server thread runs at once (CSW-78: no level effect right after survival), so the
	 * task is queued with {@link #later}.
	 */
	static void onGameMode(PlayerEvent.PlayerChangeGameModeEvent event) {
		if (event.getEntity() instanceof ServerPlayer sp && sp.getServer() != null) {
			later(sp, () -> reevaluate(sp));
		}
	}

	/** Runs {@code task} after the current server task (never inline, unlike MinecraftServer#execute on its thread). */
	static void later(ServerPlayer sp, Runnable task) {
		net.minecraft.server.MinecraftServer server = sp.getServer();
		if (server == null) return;
		server.tell(new net.minecraft.server.TickTask(server.getTickCount(), task));
	}

	/** /reload (and a player's datapack sync on join): every player affected is evaluated again. */
	static void onReload(net.minecraftforge.event.OnDatapackSyncEvent event) {
		if (event.getPlayer() != null) {
			reevaluate(event.getPlayer());
		} else {
			for (ServerPlayer sp : event.getPlayerList().getPlayers()) reevaluate(sp);
		}
	}

	/**
	 * {@code /effect give} (or any other mod) adding a level effect: the body moves to that level's middle (CS-106), so
	 * the next evaluation keeps it.
	 */
	static void onEffectAdded(net.minecraftforge.event.entity.living.MobEffectEvent.Added event) {
		if (applying || !(event.getEntity() instanceof ServerPlayer sp)) return;
		if (!(event.getEffectInstance().getEffect() instanceof LevelEffect le)) return;
		double body = BodyTemperature.get(sp), felt = BodyTemperature.felt(sp);
		BodyTemperature.set(sp, EffectRules.bodyForLevel(le.level, body, felt, WorldTemperature.params()));
		SwapState st = SWAPS.computeIfAbsent(sp.getUUID(), u -> new SwapState());
		// the other level effects come off next tick (not inside the add)
		later(sp, () -> {
			st.applied = le.level;
			st.lastSwap = sp.level.getGameTime();
			// a timed /effect give becomes the permanent effect
			MobEffectInstance now = sp.getEffect(le);
			if (now != null && now.getDuration() < DURATION / 2) sp.removeEffect(le);
			setLevel(sp, le.level);
		});
	}

	private static void setLevel(Player player, Level level) {
		LevelEffect want = effect(level);
		// take the others off first: they share attribute modifier ids with the new one
		for (RegistryObject<LevelEffect> r : BY_LEVEL.values()) {
			if (r.isPresent() && r.get() != want && player.hasEffect(r.get())) player.removeEffect(r.get());
		}
		if (want != null && !player.hasEffect(want)) {
			applying = true;
			try {
				player.addEffect(new MobEffectInstance(want, DURATION, 0, true, false, false));
			} finally {
				applying = false;
			}
		}
	}

	private static void hurt(ServerPlayer player, Level level, int grace, boolean spicy, EffectParams e) {
		DamageSource source;
		if (EffectRules.has(level, Feature.FROST_DAMAGE)) {
			// Frost Immunity keeps the cold out (CS-57, CA-7)
			if (FrostImmunity.has(player)) return;
			source = HYPOTHERMIA;
		} else if (EffectRules.has(level, Feature.HEAT_DAMAGE)) {
			// does not stack with fire or lava damage; Fire Resistance (CS-57) and Spicy (CA-15) keep the heat out
			boolean resist = player.hasEffect(MobEffects.FIRE_RESISTANCE);
			if (EffectRules.heatDamageBlocked(player.isOnFire() || player.isInLava(), spicy || resist)) return;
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
				(float) shift, (float) target, Influences.get(player));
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
		String id = AtmosphereConfig.TEMPERATURE.effects.thermometerItem.get();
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

	/** Trade-off (CS-33): damage reduction at chilly, cold and freezing, only on the damage of {@link #coldLowers}. */
	private static void onHurt(LivingHurtEvent event) {
		Level level = activeLevel(event.getEntity());
		double r = EffectRules.resistance(level, params());
		if (r > 0 && coldLowers(event.getSource())) event.setAmount((float) (event.getAmount() * (1.0 - r)));
	}

	/** Whether cold lowers this damage: attacks, explosions, heat and impacts ({@link #COLD_LOWERS}, temperature #191). */
	static boolean coldLowers(DamageSource source) {
		return EffectRules.coldLowers(source.isBypassMagic(), source.isMagic(), "thorns".equals(source.getMsgId()),
				DamageTags.is(source, COLD_LOWERS), DamageFlag.MELEE.matches(source));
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
			entity.setDeltaMovement(v.x, v.y * (level == Level.FREEZING ? e.jumpFactorFreezing : e.jumpFactor), v.z);
		}
		if (feature(entity, Feature.COSTLY_SPRINT) && entity instanceof Player player && !player.level.isClientSide) {
			// a sprint jump's own cost only where sprinting is costly (warm, hot; CS-217)
			boolean sprintCost = player.isSprinting() && EffectRules.costlySprint(level, FoodTemp.spicy(entity));
			player.causeFoodExhaustion((float) ((sprintCost ? 0.2 : 0.05) * e.sprintJumpExtra));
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

	/** Costly sprinting at warm and hot (not burning, CS-217): the sprint's food exhaustion (0.1 a block) plus sprintJumpExtra of it. */
	private static void onPlayerTick(TickEvent.PlayerTickEvent event) {
		if (event.phase != TickEvent.Phase.END || event.player.level.isClientSide) return;
		Player player = event.player;
		if (!player.isSprinting() || player.isPassenger()) return;
		if (!EffectRules.costlySprint(activeLevel(player), FoodTemp.spicy(player))) return;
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
					? "creativeatmosphere.temperature.no_sleep_cold" : "creativeatmosphere.temperature.no_sleep_hot"), true);
		}
	}

	private static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
		LAST_SENT.remove(event.getEntity().getUUID());
		SWAPS.remove(event.getEntity().getUUID());
		Clothing.forget(event.getEntity().getUUID());
	}

	/** Curios lookups in their own class, so nothing loads Curios classes without Curios. */
	private static final class CuriosThermometer {
		static boolean worn(Player player, Item item) {
			return top.theillusivec4.curios.api.CuriosApi.getCuriosHelper().findFirstCurio(player, item).isPresent();
		}
	}
}
