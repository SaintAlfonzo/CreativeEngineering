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
import net.minecraftforge.event.entity.living.LivingAttackEvent;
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
 * Common API: {@link #shock}, {@link #push}, {@link #fullFaraday}.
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

	/** Gives Shocked at {@code level} for {@code ticks}. The full Faraday set refuses it ({@link #onApplicable}). */
	public static boolean shock(LivingEntity entity, int level, int ticks) {
		return level > 0 && ticks > 0 && entity.addEffect(new MobEffectInstance(EFFECT.get(), ticks, level - 1));
	}

	/**
	 * Pushes {@code entity} horizontally, away from ({@code fromX}, {@code fromZ}) and back the way it came. A player's
	 * movement is not known on the server, so their look direction stands in for it.
	 */
	public static void push(LivingEntity entity, double fromX, double fromZ, double strength) {
		Vec3 approach = entity instanceof Player ? entity.getLookAngle() : entity.getDeltaMovement();
		double[] d = ShockRules.pushDirection(entity.getX() - fromX, entity.getZ() - fromZ, approach.x, approach.z);
		Vec3 old = entity.getDeltaMovement();
		entity.setDeltaMovement(d[0] * strength, old.y, d[1] * strength);
		entity.hurtMarked = true;
		if (entity instanceof ServerPlayer player) ShockedMoves.allow(player);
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
		if (event.getEffectInstance().getEffect() == EFFECT.get() && fullFaraday(event.getEntity())) {
			event.setResult(Event.Result.DENY);
		}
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
		if (DamageTags.is(event.getSource(), ELECTRIC) && fullFaraday(event.getEntity())) event.setCanceled(true);
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public static void onHurt(LivingHurtEvent event) {
		LivingEntity entity = event.getEntity();
		if (entity.level.isClientSide || event.getAmount() <= 0) return;
		DamageSource source = event.getSource();
		CommonConfig.ShockedConfig config = CommonConfig.SHOCKED;
		switch (source.getMsgId()) {
			case "lightningBolt" -> shock(entity, 3, config.lightningSeconds.get() * 20);
			// Create: Power Grid wires carry no tier: the damage is the current through the body, 1.33 at 500 V
			case "electrocution", "live_wire_cutting" ->
					shock(entity, event.getAmount() < 1.33F ? 2 : 3, config.wireSeconds.get() * 20);
			default -> {
				if (!immersive) return;
				int wire = IeShocks.wireLevel(source);
				if (wire > 0) shock(entity, wire, config.wireSeconds.get() * 20);
				else if (IeShocks.electroShot(source)) shock(entity, 2, config.revolverSeconds.get() * 20);
			}
		}
	}
}
