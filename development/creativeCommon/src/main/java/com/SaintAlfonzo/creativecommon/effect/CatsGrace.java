// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.effect;

import java.util.Map;
import java.util.WeakHashMap;

import com.SaintAlfonzo.creativecommon.CreativeCommon;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerContainerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/**
 * Cat's Grace ({@code mobs/tweaks #16}; rulings PET-41, PET-55, PET-57 in plan_pet_overhaul.md): Speed II, Jump Boost II,
 * Fleet-Footed and Feather Feet as held parts ({@link HeldEffectParts}), plus Invisibility once its holder has stood
 * still for {@link #STILL_TICKS}. That ends on the first movement, an attack, an item or block use or an opened
 * container; looking around does not count. The Invisibility is a hidden instance, so one from a potion or beacon is
 * told apart and left alone.
 */
public final class CatsGrace extends MobEffect {

	/** Standing still for this long makes the holder invisible (PET-57: 3 s). */
	static final int STILL_TICKS = 60;

	private static final DeferredRegister<MobEffect> EFFECTS =
			DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.MOB_EFFECTS, CreativeCommon.MODID);
	public static final RegistryObject<MobEffect> EFFECT = EFFECTS.register("cats_grace", CatsGrace::new);

	private static final class Stance {
		Vec3 at = Vec3.ZERO;
		int still;
	}

	/** Server thread only. */
	private static final Map<LivingEntity, Stance> STANCES = new WeakHashMap<>();

	private CatsGrace() {
		super(MobEffectCategory.BENEFICIAL, 0xE39A4A);
	}

	public static void register(net.minecraftforge.eventbus.api.IEventBus modBus) {
		EFFECTS.register(modBus);
	}

	@SubscribeEvent
	public static void onTick(LivingEvent.LivingTickEvent event) {
		LivingEntity entity = event.getEntity();
		if (entity.level.isClientSide) return;
		MobEffectInstance grace = entity.getEffect(EFFECT.get());
		if (grace == null) return;
		Stance stance = STANCES.computeIfAbsent(entity, e -> new Stance());
		Vec3 at = entity.position();
		if (at.distanceToSqr(stance.at) > 1.0E-6) {
			stance.at = at;
			stir(entity);
			return;
		}
		if (++stance.still < STILL_TICKS || entity.hasEffect(MobEffects.INVISIBILITY)) return;
		entity.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, grace.getDuration(), 0, false, false, false));
	}

	/** The holder did something: visible again, and the wait starts over. */
	private static void stir(Entity entity) {
		if (!(entity instanceof LivingEntity living) || living.level.isClientSide || !living.hasEffect(EFFECT.get())) return;
		STANCES.computeIfAbsent(living, e -> new Stance()).still = 0;
		reveal(living);
	}

	private static void reveal(LivingEntity entity) {
		MobEffectInstance held = entity.getEffect(MobEffects.INVISIBILITY);
		if (held != null && !held.isVisible() && !held.showIcon()) entity.removeEffect(MobEffects.INVISIBILITY);
	}

	/** Runs out or is cured: the hidden Invisibility goes too. */
	@SubscribeEvent
	public static void onRemove(MobEffectEvent.Remove event) {
		if (event.getEffect() == EFFECT.get() && !event.getEntity().level.isClientSide) {
			STANCES.remove(event.getEntity());
			HeldEffectParts.dropLater(event.getEntity(), EFFECT.get(), MobEffects.INVISIBILITY);
		}
	}

	@SubscribeEvent
	public static void onAttackEntity(AttackEntityEvent event) {
		stir(event.getEntity());
	}

	/** Mobs' melee hits and everyone's projectiles. */
	@SubscribeEvent(priority = EventPriority.LOWEST)
	public static void onAttack(LivingAttackEvent event) {
		Entity attacker = event.getSource().getEntity();
		if (attacker != null && attacker != event.getEntity()) stir(attacker);
	}

	@SubscribeEvent
	public static void onUse(LivingEntityUseItemEvent.Start event) {
		stir(event.getEntity());
	}

	@SubscribeEvent
	public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
		stir(event.getEntity());
	}

	@SubscribeEvent
	public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
		stir(event.getEntity());
	}

	@SubscribeEvent
	public static void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
		stir(event.getEntity());
	}

	@SubscribeEvent
	public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
		stir(event.getEntity());
	}

	@SubscribeEvent
	public static void onOpen(PlayerContainerEvent.Open event) {
		stir(event.getEntity());
	}
}
