// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.effect;

import java.util.Map;
import java.util.WeakHashMap;

import com.SaintAlfonzo.creativecommon.CommonConfig;
import com.SaintAlfonzo.creativecommon.CreativeCommon;
import com.SaintAlfonzo.creativecommon.compat.IeShocks;
import com.SaintAlfonzo.creativecommon.damage.DamageTags;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Shocked (TODO effects #29, #30): levels I to III stop walking and crouching, then looking around and switching items,
 * then using items. What each level stops for players is enforced by {@code client/ShockedClient} and
 * {@code mixin/ServerGamePacketListenerShockedMixin}, for mobs by {@code mixin/MobShockedMixin}; the numbers are
 * {@link ShockRules}.
 * <p>
 * Common API: {@link #shock}, {@link #push}, {@link #fullFaraday}, {@link #immune}; death messages {@link ShockDeaths}.
 * <p>
 * Immunity (plan_shocked_electrified.md R85): a live wire hold that reaches its largest throw ({@link WireHold}) gives
 * 3 s in which nothing electric acts: no Shocked, no electric damage, no push, no hold.
 */
public final class Shocked {

	private static final DeferredRegister<MobEffect> EFFECTS =
			DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, CreativeCommon.MODID);
	public static final RegistryObject<MobEffect> EFFECT = EFFECTS.register("shocked", ShockedEffect::new);

	/** A worn piece of every armor slot in this tag blocks every electric source. */
	private static final TagKey<Item> FARADAY_ARMOR =
			TagKey.create(Registry.ITEM_REGISTRY, new ResourceLocation(CreativeCommon.NS, "faraday_armor"));
	private static final ResourceLocation ELECTRIC = DamageTags.id("electric");
	private static final EquipmentSlot[] ARMOR = {
			EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

	/** Game time an entity last received a passed-on shock. Server thread. */
	private static final Map<LivingEntity, Long> RECEIVED = new WeakHashMap<>();
	/** Game time an entity was last pushed by contact, so an overlap does not push every tick. Server thread. */
	private static final Map<LivingEntity, Long> PUSHED = new WeakHashMap<>();

	/** Game time an entity's immunity to electricity ends. Server thread. */
	private static final Map<LivingEntity, Long> IMMUNE = new WeakHashMap<>();
	/** Recent positions of each player (the server does not know their movement), for the approach (R75). */
	private static final Map<Player, double[]> TRAIL = new WeakHashMap<>();
	private static final int TRAIL_TICKS = 5;

	private static boolean immersive;

	private Shocked() {}

	public static void register(IEventBus modBus) {
		EFFECTS.register(modBus);
		immersive = ModList.get().isLoaded("immersiveengineering");
	}

	/** Shocked's level on {@code entity}, 0 when not shocked. */
	public static int level(LivingEntity entity) {
		if (entity.getActiveEffectsMap().isEmpty()) return 0;
		MobEffectInstance instance = entity.getEffect(EFFECT.get());
		return instance == null ? 0 : Math.min(ShockRules.MAX_LEVEL, instance.getAmplifier() + 1);
	}

	/** The level that acts right now: one lower in the air. */
	public static int acting(LivingEntity entity) {
		int level = level(entity);
		return level == 0 ? 0 : ShockRules.acting(level, airborne(entity));
	}

	private static boolean airborne(LivingEntity entity) {
		return !entity.isOnGround() && !entity.isPassenger() && !entity.isInWater() && !entity.isInLava() && !entity.onClimbable();
	}

	/** True when the entity wears the full Faraday set, which blocks every electric source. */
	public static boolean fullFaraday(LivingEntity entity) {
		for (EquipmentSlot slot : ARMOR) {
			if (!entity.getItemBySlot(slot).is(FARADAY_ARMOR)) return false;
		}
		return true;
	}

	/** True when the worn piece in {@code slot} is Faraday armor. */
	public static boolean faraday(LivingEntity entity, EquipmentSlot slot) {
		return entity.getItemBySlot(slot).is(FARADAY_ARMOR);
	}

	/**
	 * Gives Shocked at {@code level} for {@code ticks}. The full Faraday set and immunity refuse it
	 * ({@link #onApplicable}).
	 */
	public static boolean shock(LivingEntity entity, int level, int ticks) {
		if (level <= 0 || ticks <= 0 || immune(entity) || !entity.addEffect(new MobEffectInstance(EFFECT.get(), ticks, level - 1))) return false;
		ShockDeaths.mark(entity, ticks);
		return true;
	}

	/** Starts the immunity to electricity (R85) and ends Shocked. */
	static void startImmunity(LivingEntity entity) {
		IMMUNE.put(entity, entity.level.getGameTime() + CommonConfig.SHOCKED.immunitySeconds.get() * 20L);
		ShockDeaths.mark(entity);
		entity.removeEffect(EFFECT.get());
	}

	/** True while {@code entity} is immune to electricity: no Shocked, no electric damage, no push. */
	public static boolean immune(LivingEntity entity) {
		Long until = IMMUNE.get(entity);
		return until != null && ShockRules.immune(until, entity.level.getGameTime());
	}

	/**
	 * Pushes {@code entity} horizontally, away from ({@code fromX}, {@code fromZ}) and back the way it came (its change
	 * of position over the last few ticks, R75). Immunity stops it.
	 */
	public static void push(LivingEntity entity, double fromX, double fromZ, double strength) {
		if (immune(entity)) return;
		double[] d = direction(entity, fromX, fromZ);
		Vec3 old = entity.getDeltaMovement();
		entity.setDeltaMovement(d[0] * strength, old.y, d[1] * strength);
		entity.hurtMarked = true;
		ShockDeaths.mark(entity);
		if (entity instanceof ServerPlayer player) ShockedMoves.allow(player);
	}

	/** Horizontal unit direction away from ({@code fromX}, {@code fromZ}) and back along the approach (R37, R75). */
	public static double[] direction(LivingEntity entity, double fromX, double fromZ) {
		double ax, az;
		double[] trail = entity instanceof Player player ? TRAIL.get(player) : null;
		if (trail != null) {
			int oldest = (int) trail[0]; // the slot written next holds the oldest position
			ax = entity.getX() - trail[1 + 2 * oldest];
			az = entity.getZ() - trail[2 + 2 * oldest];
		} else {
			ax = entity.getX() - entity.xo;
			az = entity.getZ() - entity.zo;
		}
		return ShockRules.pushDirection(entity.getX() - fromX, entity.getZ() - fromZ, ax, az);
	}

	// ---------------------------------------------------------------- shocked entities, every server tick

	static void tick(LivingEntity entity, int level) {
		if (entity.isSpectator()) return;
		if (entity instanceof ServerPlayer player) ShockedUse.tick(player, level);
		if (ShockRules.acting(level, airborne(entity)) >= ShockRules.USE && entity.isUsingItem()) entity.stopUsingItem();
		long now = entity.level.getGameTime();
		for (LivingEntity other : entity.level.getEntitiesOfClass(LivingEntity.class, entity.getBoundingBox().inflate(0.05))) {
			if (other != entity) touch(entity, level, other, now);
		}
	}

	private static void touch(LivingEntity from, int level, LivingEntity to, long now) {
		if (!to.isAlive() || !to.isPushable() || to.isSpectator() || from.isPassengerOfSameVehicle(to) || fullFaraday(to)) return;
		if (to instanceof Player player && player.getAbilities().invulnerable) return;
		int given = ShockRules.contactLevel(level);
		long sinceReceived = now - RECEIVED.getOrDefault(from, Long.MIN_VALUE / 2);
		boolean passes = ShockRules.passes(given, level(to), sinceReceived);
		// The push has its own pause, or two overlapping mobs would fly apart on every tick.
		if (now - PUSHED.getOrDefault(to, Long.MIN_VALUE / 2) >= ShockRules.PASS_COOLDOWN) {
			PUSHED.put(to, now);
			push(to, from.getX(), from.getZ(), CommonConfig.SHOCKED.contactPush.get());
		}
		if (passes && shock(to, given, ShockRules.contactTicks(given))) RECEIVED.put(to, now);
	}

	// ---------------------------------------------------------------- events

	@SubscribeEvent
	public static void onApplicable(MobEffectEvent.Applicable event) {
		if (event.getEffectInstance().getEffect() == EFFECT.get() && (fullFaraday(event.getEntity()) || immune(event.getEntity()))) {
			event.setResult(Event.Result.DENY);
		}
	}

	/** Runs the live wire holds of mobs and players (R90, R92). */
	@SubscribeEvent
	public static void onLivingTick(LivingEvent.LivingTickEvent event) {
		LivingEntity entity = event.getEntity();
		if (!entity.level.isClientSide) WireHold.tick(entity);
	}

	/** Records each player's recent positions for the approach of a push. */
	@SubscribeEvent
	public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
		if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
		double[] trail = TRAIL.get(player);
		if (trail == null) {
			trail = new double[1 + 2 * TRAIL_TICKS];
			for (int i = 0; i < TRAIL_TICKS; i++) {
				trail[1 + 2 * i] = player.getX();
				trail[2 + 2 * i] = player.getZ();
			}
			TRAIL.put(player, trail);
		}
		int slot = (int) trail[0];
		trail[1 + 2 * slot] = player.getX();
		trail[2 + 2 * slot] = player.getZ();
		trail[0] = (slot + 1) % TRAIL_TICKS;
	}

	/** III closes an open container once; it can be opened again. The client closes its own inventory screen. */
	@SubscribeEvent
	public static void onAdded(MobEffectEvent.Added event) {
		if (event.getEffectInstance().getEffect() != EFFECT.get() || !(event.getEntity() instanceof ServerPlayer player)) return;
		ShockedMoves.allow(player);
		MobEffectInstance old = event.getOldEffectInstance();
		boolean wasThree = old != null && old.getAmplifier() + 1 >= ShockRules.USE;
		if (!wasThree && event.getEffectInstance().getAmplifier() + 1 >= ShockRules.USE
				&& player.containerMenu != player.inventoryMenu) {
			player.closeContainer();
		}
	}

	@SubscribeEvent
	public static void onAttack(LivingAttackEvent event) {
		if (event.getEntity().level.isClientSide) return;
		if (DamageTags.is(event.getSource(), ELECTRIC) && (fullFaraday(event.getEntity()) || immune(event.getEntity()))) {
			event.setCanceled(true);
		}
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public static void onHurt(LivingHurtEvent event) {
		LivingEntity entity = event.getEntity();
		if (entity.level.isClientSide || event.getAmount() <= 0) return;
		DamageSource source = event.getSource();
		// a fall or the like right after any electric hit is blamed on it (R107)
		if (DamageTags.is(source, ELECTRIC)) ShockDeaths.mark(entity);
		CommonConfig.ShockedConfig config = CommonConfig.SHOCKED;
		switch (source.getMsgId()) {
			case "lightningBolt" -> shock(entity, 3, config.lightningSeconds.get() * 20);
			// Create: Power Grid wires carry no tier: the damage is the current through the body, 1.33 at 500 V
			case "electrocution", "live_wire_cutting" ->
					shock(entity, ShockRules.powerGridLevel(event.getAmount()), config.wireSeconds.get() * 20);
			default -> {
				if (!immersive) return;
				int wire = IeShocks.wireLevel(source);
				if (wire > 0) shock(entity, wire, config.wireSeconds.get() * 20);
				else if (IeShocks.electroShot(source)) shock(entity, 2, config.revolverSeconds.get() * 20);
			}
		}
	}
}
