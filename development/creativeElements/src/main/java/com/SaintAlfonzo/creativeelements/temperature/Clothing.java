// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeelements.temperature;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import javax.annotation.Nullable;

import com.SaintAlfonzo.creativeelements.ElementsConfig;
import com.SaintAlfonzo.creativeelements.temperature.ClothingRules.Kind;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.tags.TagKey;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Clothing and heat sources on the game side (plan_cold_sweat.md 2.7, 2.13, EX-11, EX-13; rows temperature #8, #18):
 * what each armor slot holds as a {@link Kind} from the item tags of {@code [temperature.clothing]}, with Cosmetic Armor
 * Reworked's cosmetic slots counting where the real slot holds no temperature clothing; Cold Sweat insulation (fed by
 * its insulation tick through the bridge); Cold Sweat's Warmth and Frigidness effects (Hearth, Boiler, Icebox); the
 * full Felsic set's Fire Resistance. The rules are {@link ClothingRules}.
 */
public final class Clothing {

	private Clothing() {}

	private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

	private static volatile String tagSource;
	@Nullable private static volatile TagKey<Item> warm, cool, metal, hard, felsic, dragon;

	private static final ResourceLocation WARMTH = new ResourceLocation("cold_sweat", "warmth");
	private static final ResourceLocation FRIGIDNESS = new ResourceLocation("cold_sweat", "frigidness");

	/** Cold Sweat insulation per player: [cold, heat] points (ColdSweatBridge, once a second). */
	private static final Map<UUID, double[]> INSULATION = new ConcurrentHashMap<>();

	public static void setInsulation(UUID player, double cold, double heat) {
		if (cold <= 0 && heat <= 0) INSULATION.remove(player);
		else INSULATION.put(player, new double[] {cold, heat});
	}

	public static void forget(UUID player) {
		INSULATION.remove(player);
	}

	private static void refreshTags() {
		TempConfig cfg = ElementsConfig.TEMPERATURE;
		String source = cfg.warmClothingTag.get() + "|" + cfg.coolClothingTag.get() + "|" + cfg.metalTag.get() + "|"
				+ cfg.hardTag.get() + "|" + cfg.felsicTag.get() + "|" + cfg.dragonTag.get();
		if (source.equals(tagSource)) return;
		warm = itemTag(cfg.warmClothingTag.get());
		cool = itemTag(cfg.coolClothingTag.get());
		metal = itemTag(cfg.metalTag.get());
		hard = itemTag(cfg.hardTag.get());
		felsic = itemTag(cfg.felsicTag.get());
		dragon = itemTag(cfg.dragonTag.get());
		tagSource = source;
	}

	@Nullable
	static TagKey<Item> itemTag(String id) {
		if (id == null || id.isBlank()) return null;
		ResourceLocation rl = ResourceLocation.tryParse(id.startsWith("#") ? id.substring(1) : id);
		return rl == null ? null : TagKey.create(Registry.ITEM_REGISTRY, rl);
	}

	private static boolean is(ItemStack stack, @Nullable TagKey<Item> tag) {
		return tag != null && stack.is(tag);
	}

	/** The table kind of one stack (an untagged armor item is PLAIN, anything else NONE). */
	public static Kind kindOf(ItemStack stack) {
		if (stack.isEmpty()) return Kind.NONE;
		refreshTags();
		if (is(stack, dragon)) return Kind.DRAGON;
		if (is(stack, felsic)) return Kind.FELSIC;
		if (is(stack, hard)) return Kind.HARD;
		if (is(stack, metal)) return Kind.METAL;
		if (is(stack, warm)) return Kind.WARM;
		if (is(stack, cool)) return Kind.HARD;
		return stack.getItem() instanceof ArmorItem ? Kind.PLAIN : Kind.NONE;
	}

	/** Head, chest, legs, feet: the real slot, or the cosmetic slot when the real one holds no temperature clothing. */
	public static Kind[] worn(LivingEntity entity) {
		Kind[] out = new Kind[SLOTS.length];
		IItemHandler cosmetic = entity instanceof Player p ? cosmetic(p) : null;
		for (int i = 0; i < SLOTS.length; i++) {
			Kind k = kindOf(entity.getItemBySlot(SLOTS[i]));
			if ((k == Kind.NONE || k == Kind.PLAIN) && cosmetic != null) {
				Kind c = kindOf(cosmeticStack(cosmetic, SLOTS[i]));
				if (c != Kind.NONE && (k == Kind.NONE || c != Kind.PLAIN)) k = c;
			}
			out[i] = k;
		}
		return out;
	}

	/** Pieces for the drift speed (EX-11): untagged armor, warm clothing, cool clothing. */
	public static int[] pieceCounts(Kind[] worn) {
		int plain = 0, w = 0, c = 0;
		for (Kind k : worn) {
			if (k == Kind.PLAIN) plain++;
			else if (k == Kind.WARM) w++;
			else if (k.cool()) c++;
		}
		return new int[] {plain, w, c};
	}

	/** The temperature the body drifts to from the surroundings {@code world}: clothing, insulation, Hearth and the like. */
	public static double target(LivingEntity entity, double world) {
		TempParams p = WorldTemperature.params();
		double[] ins = INSULATION.getOrDefault(entity.getUUID(), new double[2]);
		boolean inFire = entity.isOnFire() || entity.isInLava();
		double t = ClothingRules.target(world, worn(entity), ins[0], ins[1], inFire, p);
		return ClothingRules.thermal(t, strength(entity, WARMTH), strength(entity, FRIGIDNESS), p);
	}

	private static int strength(LivingEntity entity, ResourceLocation id) {
		MobEffect effect = ForgeRegistries.MOB_EFFECTS.getValue(id);
		if (effect == null) return 0;
		MobEffectInstance inst = entity.getEffect(effect);
		return inst == null ? 0 : inst.getAmplifier() + 1;
	}

	/** A full Felsic set in the real armor slots (EX-13: heat immune, and Fire Resistance). */
	public static boolean fullFelsic(LivingEntity entity) {
		refreshTags();
		if (felsic == null) return false;
		for (EquipmentSlot s : SLOTS) if (!entity.getItemBySlot(s).is(felsic)) return false;
		return true;
	}

	/** Once a second (server): Fire Resistance while the full Felsic set is worn (EX-13). */
	static void second(LivingEntity entity) {
		if (!fullFelsic(entity)) return;
		MobEffectInstance fr = entity.getEffect(MobEffects.FIRE_RESISTANCE);
		if (fr == null || fr.getDuration() < 40) {
			entity.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 60, 0, true, false, true));
		}
	}

	// ── Cosmetic Armor Reworked, by reflection (no compile dependency) ──

	private static volatile boolean cosLooked;
	@Nullable private static volatile Method cosGet;

	@Nullable
	private static IItemHandler cosmetic(Player player) {
		if (player.level.isClientSide) return null;
		if (!cosLooked) {
			cosLooked = true;
			if (ModList.get().isLoaded("cosmeticarmorreworked")) {
				try {
					cosGet = Class.forName("lain.mods.cos.api.CosArmorAPI").getMethod("getCAStacks", UUID.class);
				} catch (ReflectiveOperationException | LinkageError e) {
					cosGet = null;
				}
			}
		}
		Method m = cosGet;
		if (m == null || player.level.isClientSide) return null;
		try {
			Object o = m.invoke(null, player.getUUID());
			return o instanceof IItemHandler h ? h : null;
		} catch (ReflectiveOperationException | RuntimeException e) {
			return null;
		}
	}

	/** Cosmetic Armor Reworked keeps its slots in armor inventory order: 0 feet, 1 legs, 2 chest, 3 head. */
	private static ItemStack cosmeticStack(IItemHandler h, EquipmentSlot slot) {
		int i = slot.getIndex();
		return i < h.getSlots() ? h.getStackInSlot(i) : ItemStack.EMPTY;
	}
}
