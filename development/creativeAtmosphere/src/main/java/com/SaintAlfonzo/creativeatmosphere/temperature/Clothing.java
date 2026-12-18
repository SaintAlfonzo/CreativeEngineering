// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import javax.annotation.Nullable;

import com.SaintAlfonzo.creativeatmosphere.AtmosphereConfig;
import com.SaintAlfonzo.creativeatmosphere.CreativeAtmosphere;
import com.SaintAlfonzo.creativeatmosphere.temperature.ClothingRules.Family;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ElytraItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.tags.TagKey;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Armor families on the game side (plan_cold_sweat.md section 9, CS-107, CS-61, CS-108; families doc
 * cold_sweat_clothing_families.md; rows temperature #54, #58, #70, #90, #50): what each armor slot holds as a
 * {@link Family} from the item tags {@code <familyTagPrefix><family>} of {@code [temperature.clothing]}, a Cosmetic
 * Armor Reworked slot overriding the real one; Cold Sweat insulation (fed by its insulation tick through the bridge);
 * the Hearth's Warmed and Chilled II (Hearth, Boiler, Icebox; Cold Sweat's Warmth and Frigidness until row temperature #102); the Felsic pieces' cold immunity. The rules
 * are {@link ClothingRules}.
 */
public final class Clothing {

	private Clothing() {}

	private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

	private static volatile String tagSource;
	private static volatile Map<Family, TagKey<Item>> familyTags = Map.of();
	@Nullable private static volatile TagKey<Item> felsic;

	/** Cold Sweat curio insulation per player: [cold, heat] points (ColdSweatBridge, once a second). */
	private static final Map<UUID, double[]> INSULATION = new ConcurrentHashMap<>();

	public static void setInsulation(UUID player, double cold, double heat) {
		if (cold <= 0 && heat <= 0) INSULATION.remove(player);
		else INSULATION.put(player, new double[] {cold, heat});
	}

	public static void forget(UUID player) {
		INSULATION.remove(player);
	}

	private static void refreshTags() {
		TempConfig cfg = AtmosphereConfig.TEMPERATURE;
		String prefix = cfg.familyTagPrefix.get();
		String source = prefix + "|" + cfg.felsicTag.get();
		if (source.equals(tagSource)) return;
		Map<Family, TagKey<Item>> m = new EnumMap<>(Family.class);
		for (Family f : Family.TAGGED) {
			TagKey<Item> tag = itemTag(prefix + f.path());
			if (tag != null) m.put(f, tag);
		}
		familyTags = m;
		felsic = itemTag(cfg.felsicTag.get());
		tagSource = source;
	}

	@Nullable
	static TagKey<Item> itemTag(String id) {
		if (id == null || id.isBlank()) return null;
		ResourceLocation rl = ResourceLocation.tryParse(id.startsWith("#") ? id.substring(1) : id);
		return rl == null ? null : TagKey.create(Registry.ITEM_REGISTRY, rl);
	}

	/** Worn in an armor slot: armor, elytra, and anything else a mob would wear on its head, chest, legs or feet. */
	public static boolean armorLike(ItemStack stack) {
		if (stack.isEmpty()) return false;
		if (stack.getItem() instanceof ArmorItem || stack.getItem() instanceof ElytraItem) return true;
		EquipmentSlot slot = stack.getEquipmentSlot();
		return slot != null && slot.getType() == EquipmentSlot.Type.ARMOR;
	}

	/** The family of one stack: its tagged family, PLAIN for untagged armor, NONE for anything else or empty. */
	public static Family familyOf(ItemStack stack) {
		if (stack.isEmpty()) return Family.NONE;
		refreshTags();
		Map<Family, TagKey<Item>> tags = familyTags;
		for (Family f : Family.TAGGED) {
			TagKey<Item> tag = tags.get(f);
			if (tag != null && stack.is(tag)) return f;
		}
		return armorLike(stack) ? Family.PLAIN : Family.NONE;
	}

	/**
	 * Head, chest, legs, feet: a filled cosmetic slot overrides the real slot's temperature values (CS-61). An MCA villager
	 * with clothing slots (VillagerOutfit, mob-and-block-tweaks #11) takes its temperature from the clothing slots only:
	 * its armor slots count nothing here and an empty clothing slot counts nothing (D156). Each slot
	 * counts one piece.
	 */
	public static Family[] worn(LivingEntity entity) {
		Family[] out = new Family[SLOTS.length];
		IItemHandler cosmetic = entity instanceof Player p ? cosmetic(p) : null;
		for (int i = 0; i < SLOTS.length; i++) {
			ItemStack c = cosmetic != null ? cosmeticStack(cosmetic, SLOTS[i]) : VillagerOutfit.over(entity, SLOTS[i]);
			out[i] = familyOf(counted(entity, SLOTS[i], c));
		}
		return out;
	}

	/**
	 * What counts for temperature in a slot: the cosmetic or clothing piece when filled, else the armor piece, except for
	 * a mob with clothing slots, whose armor never counts.
	 */
	private static ItemStack counted(LivingEntity entity, EquipmentSlot slot, ItemStack clothing) {
		return ClothingRules.counted(VillagerOutfit.slotted(entity), !clothing.isEmpty()) ? clothing : entity.getItemBySlot(slot);
	}

	/** Worn pieces and warming clothing pieces of them, for the drift speed (CS-52). */
	public static int[] pieceCounts(Family[] worn) {
		int pieces = 0, warm = 0;
		for (Family f : worn) {
			if (f.worn()) pieces++;
			if (f.warming()) warm++;
		}
		return new int[] {pieces, warm};
	}

	/** The temperature the body drifts to from the surroundings {@code world}: armor, insulation, Warmth and Frigidness. */
	public static double target(LivingEntity entity, double world) {
		TempParams p = WorldTemperature.params();
		double[] ins = insulation(entity, p);
		// Warmth and Frigidness are the Hearth's Warmed and Chilled II since row temperature #102
		return ClothingRules.target(world, worn(entity), felsicShare(entity, p), ins[0], ins[1], ins[2],
				FoodTemp.hearthWarmed(entity), FoodTemp.hearthChilled(entity),
				ClothingRules.stickyShare(Sticky.level(entity), Sticky.inFluid(entity), p), p);
	}

	/** The same steps one after the other, for the hover text (row temperature #135): armor, insulation, Hearth, sticky. */
	static void influences(Player player, double world) {
		TempParams p = WorldTemperature.params();
		double[] ins = insulation(player, p);
		ClothingRules.Family[] worn = worn(player);
		double felsic = felsicShare(player, p), sticky = ClothingRules.stickyShare(Sticky.level(player), Sticky.inFluid(player), p);
		boolean warmed = FoodTemp.hearthWarmed(player), chilled = FoodTemp.hearthChilled(player);
		double armor = ClothingRules.target(world, worn, felsic, 0, 0, 0, false, false, 0, p);
		double sewn = ClothingRules.target(world, worn, felsic, ins[0], ins[1], ins[2], false, false, 0, p);
		double hearth = ClothingRules.target(world, worn, felsic, ins[0], ins[1], ins[2], warmed, chilled, 0, p);
		double all = ClothingRules.target(world, worn, felsic, ins[0], ins[1], ins[2], warmed, chilled, sticky, p);
		Influences.set(player, Influences.Kind.ARMOR, armor - world);
		Influences.set(player, Influences.Kind.INSULATION, sewn - armor);
		Influences.set(player, Influences.Kind.HEARTH, hearth - sewn);
		Influences.set(player, Influences.Kind.STICKY, all - hearth);
		double body = BodyTemperature.get(player);
		Influences.set(player, Influences.Kind.FOOD, FoodTemp.offset(player, body));
		Influences.set(player, Influences.Kind.ACCLIMATION, -Acclimation.get(player));
	}

	/**
	 * [cold levels, heat levels, immune share] of the sewn insulation kinds on the worn pieces (row temperature #55; a
	 * filled cosmetic slot's piece counts, as for the families). Curios never count (CS-167).
	 */
	public static double[] insulation(LivingEntity entity, TempParams p) {
		IItemHandler cosmetic = entity instanceof Player pl ? cosmetic(pl) : null;
		InsulationKinds.Kind[] kinds = new InsulationKinds.Kind[SLOTS.length];
		for (int i = 0; i < SLOTS.length; i++) {
			ItemStack c = cosmetic != null ? cosmeticStack(cosmetic, SLOTS[i]) : VillagerOutfit.over(entity, SLOTS[i]);
			kinds[i] = com.SaintAlfonzo.creativeatmosphere.temperature.sewing.Sewing.insulation(counted(entity, SLOTS[i], c));
		}
		// Curios items never affect temperature (CS-167): Cold Sweat's curio insulation points are not added
		return InsulationKinds.levels(kinds, p.slotShares);
	}

	private static boolean has(LivingEntity entity, ResourceLocation id) {
		MobEffect effect = ForgeRegistries.MOB_EFFECTS.getValue(id);
		return effect != null && entity.hasEffect(effect);
	}

	/** One piece of the Felsic set (tooltips, row temperature #57). */
	public static boolean felsicPiece(ItemStack stack) {
		refreshTags();
		TagKey<Item> f = felsic;
		return f != null && !stack.isEmpty() && stack.is(f);
	}

	/**
	 * The share of a full set the Felsic pieces in the real armor slots make up (CS-135: per piece, row temperature
	 * #57; a full set never falls past chilly, row temperature #90).
	 */
	public static double felsicShare(LivingEntity entity, TempParams p) {
		refreshTags();
		if (felsic == null) return 0;
		double s = 0;
		for (int i = 0; i < SLOTS.length && i < p.slotShares.length; i++) {
			ItemStack piece = counted(entity, SLOTS[i], VillagerOutfit.over(entity, SLOTS[i]));
			if (piece.is(felsic)) s += p.slotShares[i];
		}
		return s;
	}

	/**
	 * Row temperature #50: once tags are loaded on a server, a warning listing every armor item that is in no family
	 * (untagged armor has no temperature effect), so new armor from mods is never silently plain.
	 */
	public static void warnUntagged() {
		refreshTags();
		List<String> untagged = new ArrayList<>();
		for (Item item : ForgeRegistries.ITEMS) {
			ItemStack stack = new ItemStack(item);
			if (!armorLike(stack)) continue;
			if (familyOf(stack) == Family.PLAIN) untagged.add(String.valueOf(ForgeRegistries.ITEMS.getKey(item)));
		}
		if (untagged.isEmpty()) {
			CreativeAtmosphere.LOGGER.info("[creativeatmosphere] [temperature] every armor item is in a temperature family");
		} else {
			Collections.sort(untagged);
			CreativeAtmosphere.LOGGER.warn("[creativeatmosphere] [temperature] {} armor items are in no temperature family (no temperature effect; tag them under {}): {}",
					untagged.size(), AtmosphereConfig.TEMPERATURE.familyTagPrefix.get(), String.join(", ", untagged));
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
