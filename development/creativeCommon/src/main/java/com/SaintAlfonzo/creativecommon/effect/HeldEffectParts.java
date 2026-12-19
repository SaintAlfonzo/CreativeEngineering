package com.SaintAlfonzo.creativecommon.effect;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Effects that hold other effects as real parts (listed in {@link CompoundEffects}): Botania's Emptiness holds Better
 * Beacons' Patrol Nullifier and Phantom Bane ({@code food-tuning #57}), Alex's Mobs' Fleet-Footed holds Botania's
 * Feather Feet, Toxin holds Slowness II, Weakness II and Nausea ({@code ocean-foods #2}), Cat's Grace holds
 * Speed II, Jump Boost II, Fleet-Footed and Feather Feet ({@link CatsGrace}); Oiled holds Vinery's Water Walker and
 * Clinging holds Vinery's Climbing ({@code potions/potions #8}). Adding the holder adds each part,
 * hidden, for the same time and at the part's own level, as Caffeinated does with Phantom Bane. A hidden part takes the
 * holder's curative items, so a cure the holder ignores (milk on Toxin) leaves its parts on too. When the holder is removed early (milk, a cure, the diet ladder taking it away), the hidden parts
 * it added go with it at the end of that tick ({@link #dropLater}). Effects are looked up lazily by id; a missing mod's holder or part is skipped.
 */
public final class HeldEffectParts {

	/** One held part: an effect id and the amplifier it is added at. */
	private record PartId(ResourceLocation id, int amplifier) {
		static PartId of(String id) {
			return new PartId(new ResourceLocation(id), 0);
		}

		static PartId of(String id, int amplifier) {
			return new PartId(new ResourceLocation(id), amplifier);
		}
	}

	/** A looked-up part. */
	private record Part(MobEffect effect, int amplifier) {
	}

	private static final Map<ResourceLocation, List<PartId>> PART_IDS = new LinkedHashMap<>();

	static {
		PART_IDS.put(new ResourceLocation("botania", "emptiness"), List.of(
				PartId.of("better_beacons:patrol_nullifier"), PartId.of("better_beacons:phantom_bane")));
		PART_IDS.put(new ResourceLocation("alexsmobs", "fleet_footed"), List.of(PartId.of("botania:feather_feet")));
		PART_IDS.put(new ResourceLocation("creativecommon", "toxin"), List.of(
				PartId.of("minecraft:slowness", 1), PartId.of("minecraft:weakness", 1), PartId.of("minecraft:nausea")));
		PART_IDS.put(new ResourceLocation("creativecommon", "cats_grace"), List.of(
				PartId.of("minecraft:speed", 1), PartId.of("minecraft:jump_boost", 1),
				PartId.of("alexsmobs:fleet_footed"), PartId.of("botania:feather_feet")));
		// potions/potions #8: Oiled holds Water Walker, Clinging holds Climbing.
		PART_IDS.put(new ResourceLocation("alexsmobs", "oiled"), List.of(PartId.of("vinery:water_walker")));
		PART_IDS.put(new ResourceLocation("alexsmobs", "clinging"), List.of(PartId.of("vinery:climbing_effect")));
	}

	private static final Map<MobEffect, List<Part>> PARTS = new LinkedHashMap<>();
	private static boolean lookedUp;

	private HeldEffectParts() {}

	private static void lookUp() {
		if (lookedUp) return;
		PART_IDS.forEach((holder, ids) -> {
			MobEffect h = ForgeRegistries.MOB_EFFECTS.getValue(holder);
			List<Part> parts = ids.stream()
					.map(p -> new Part(ForgeRegistries.MOB_EFFECTS.getValue(p.id()), p.amplifier()))
					.filter(p -> p.effect() != null).toList();
			if (h != null && !parts.isEmpty()) PARTS.put(h, parts);
		});
		lookedUp = true;
	}

	@SubscribeEvent
	public static void onAdded(MobEffectEvent.Added event) {
		lookUp();
		MobEffectInstance added = event.getEffectInstance();
		LivingEntity entity = event.getEntity();
		List<Part> parts = PARTS.get(added.getEffect());
		if (parts == null || entity.level.isClientSide) return;
		for (Part p : parts) {
			addPart(entity, added, p.effect(), p.amplifier());
		}
	}

	/**
	 * Adds one hidden part of the just {@code added} holder, for the holder's time and with its curative items. Also
	 * called by Creative Delight for Caffeinated's Phantom Bane. Server side.
	 */
	public static void addPart(LivingEntity entity, MobEffectInstance added, MobEffect part, int amplifier) {
		// a visible copy from another source (beacon, ladder) that lasts at least as long stays as it is; adding a
		// hidden one over it would hide its icon (MobEffectInstance.update copies visibility)
		MobEffectInstance held = entity.getEffect(part);
		if (held != null && held.isVisible() && held.getDuration() >= added.getDuration()
				&& held.getAmplifier() >= amplifier) return;
		MobEffectInstance hidden = new MobEffectInstance(part, added.getDuration(), amplifier, added.isAmbient(), false, false);
		hidden.setCurativeItems(new ArrayList<>(added.getCurativeItems()));
		EffectRules.withoutItemIcon(() -> entity.addEffect(hidden));
	}

	@SubscribeEvent
	public static void onRemove(MobEffectEvent.Remove event) {
		lookUp();
		LivingEntity entity = event.getEntity();
		List<Part> parts = event.getEffect() == null ? null : PARTS.get(event.getEffect());
		if (parts == null || entity.level.isClientSide) return;
		for (Part p : parts) {
			dropLater(entity, event.getEffect(), p.effect());
		}
	}

	/** A hidden part whose holder was removed. */
	private record Drop(LivingEntity entity, MobEffect holder, MobEffect part) {
	}

	/** Server thread only. */
	private static final Deque<Drop> DROPS = new ArrayDeque<>();

	/**
	 * Takes the hidden {@code part} off at the end of this tick unless {@code holder} is back by then. Never at once: milk
	 * and {@code /effect clear} post the removal event while they walk the entity's effect map, and a second removal there
	 * crashes the server (ConcurrentModificationException).
	 */
	static void dropLater(LivingEntity entity, MobEffect holder, MobEffect part) {
		DROPS.add(new Drop(entity, holder, part));
	}

	@SubscribeEvent
	public static void onServerTick(TickEvent.ServerTickEvent event) {
		if (event.phase != TickEvent.Phase.END) return;
		// a dropped part may itself be a holder and queue its own parts
		for (Drop d = DROPS.poll(); d != null; d = DROPS.poll()) {
			if (d.entity().hasEffect(d.holder())) continue;
			MobEffectInstance held = d.entity().getEffect(d.part());
			// only the hidden copy the holder added; a visible copy from another source stays
			if (held != null && !held.isVisible() && !held.showIcon()) d.entity().removeEffect(d.part());
		}
	}
}
