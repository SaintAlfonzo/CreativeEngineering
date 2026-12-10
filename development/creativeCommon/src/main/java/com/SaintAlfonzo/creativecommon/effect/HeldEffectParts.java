package com.SaintAlfonzo.creativecommon.effect;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Effects that hold other effects as real parts (listed in {@link CompoundEffects}): Botania's Emptiness holds Better
 * Beacons' Patrol Nullifier and Phantom Bane ({@code food-tuning #57}), Alex's Mobs' Fleet-Footed holds Botania's
 * Feather Feet, Toxin holds Slowness II, Weakness II and Nausea ({@code ocean-foods #2}). Adding the holder adds each part,
 * hidden, for the same time and at the part's own level, as Caffeinated does with Phantom Bane. A hidden part takes the
 * holder's curative items, so a cure the holder ignores (milk on Toxin) leaves its parts on too. When the holder is removed early (milk, a cure, the diet ladder taking it away), the hidden parts
 * it added go with it. Effects are looked up lazily by id; a missing mod's holder or part is skipped.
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
			MobEffect part = p.effect();
			// a visible copy from another source (beacon, ladder) that lasts at least as long stays as it is; adding a
			// hidden one over it would hide its icon (MobEffectInstance.update copies visibility)
			MobEffectInstance held = entity.getEffect(part);
			if (held != null && held.isVisible() && held.getDuration() >= added.getDuration()
					&& held.getAmplifier() >= p.amplifier()) continue;
			MobEffectInstance hidden = new MobEffectInstance(part, added.getDuration(), p.amplifier(), added.isAmbient(), false, false);
			hidden.setCurativeItems(new ArrayList<>(added.getCurativeItems()));
			entity.addEffect(hidden);
		}
	}

	@SubscribeEvent
	public static void onRemove(MobEffectEvent.Remove event) {
		lookUp();
		LivingEntity entity = event.getEntity();
		List<Part> parts = event.getEffect() == null ? null : PARTS.get(event.getEffect());
		if (parts == null || entity.level.isClientSide) return;
		for (Part p : parts) {
			MobEffect part = p.effect();
			MobEffectInstance held = entity.getEffect(part);
			// only the hidden copy the holder added; a visible copy from another source stays
			if (held != null && !held.isVisible() && !held.showIcon()) entity.removeEffect(part);
		}
	}
}
