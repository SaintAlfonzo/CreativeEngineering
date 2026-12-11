// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeelements.temperature;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Insulation kinds (plan_cold_sweat.md section 9, CS-113 to CS-115, CS-132; families doc cold_sweat_clothing_families.md
 * 3c and 3d; row temperature #55): insulation on an armor piece is one kind, not points. Each kind has a side (heat,
 * cold, both, or immune for dragon scales) and a set bonus in levels; each insulated piece gives its slot share of
 * that bonus (25% each by default). Pure rules, no Minecraft classes: the game side is
 * {@link com.SaintAlfonzo.creativeelements.temperature.sewing.Sewing}.
 *
 * <p>Config line, {@code [temperature.clothing] insulationKinds}: {@code kind|side|setBonus|insulators|madeOf|returns}.
 * insulators and madeOf are space-separated item ids, {@code #tags} or {@code namespace:prefix*}; madeOf lists the
 * armor made of the kind, which cannot take it (CS-114); returns is the item unsewing gives back instead of the sewn
 * one (feathers: feather fluff, CS-113), blank for the sewn item itself.
 */
public final class InsulationKinds {

	private InsulationKinds() {}

	public enum Side {
		HEAT, COLD, BOTH, IMMUNE;

		public boolean cold() {
			return this == COLD || this == BOTH;
		}

		public boolean heat() {
			return this == HEAT || this == BOTH;
		}
	}

	public record Kind(String id, Side side, double levels, List<String> insulators, List<String> madeOf, String returns) {}

	/** Cost in insulator items: helmet, leggings, boots 2, chestplate 4 (slot index 1). */
	public static int cost(int slot) {
		return slot == 1 ? 4 : 2;
	}

	/** The shipped kinds (families doc 3d). */
	public static final List<String> DEFAULT_LINES = List.of(
			// special: both sides or every side (owner, 2026-12-09)
			"leather|both|0.5|minecraft:leather|minecraft:leather_helmet minecraft:leather_chestplate minecraft:leather_leggings minecraft:leather_boots|",
			"thermoweave|both|2.0|cold_sweat:chameleon_molt|cold_sweat:chameleon_*|",
			"manaweave|both|2.0|botania:manaweave_cloth|botania:manaweave_*|",
			"canvas|both|0.5|farmersdelight:canvas||",
			"hemp_fiber|both|0.5|immersiveengineering:hemp_fiber||",
			"dragon_scales|immune|0|dragonloot:dragon_scale|dragonloot:dragon_*|",
			// heat insulation, strongest first (owner, 2026-12-08 and 2026-12-09; CS-115)
			"plastic|heat|1.75|pneumaticcraft:plastic||",
			"hoglin_hide|heat|1.5|nethersdelight:hoglin_hide|cold_sweat:hoglin_*|",
			"silk|heat|1.5|wardrobe:silk||",
			"kangaroo_hide|heat|1.25|alexsmobs:kangaroo_hide||",
			"shed_snake_skin|heat|1.25|alexsmobs:shed_snake_skin||",
			"ocelot_skin|heat|1.0|wardrobe:ocelot_skin||",
			"phantom_membrane|heat|1.0|minecraft:phantom_membrane||",
			"cotton_boll|heat|1.0|rusticdelight:cotton_boll||",
			"rabbit_hide|heat|0.75|minecraft:rabbit_hide||",
			"clouds|heat|0.5|cloudstorage:cloud||",
			"dead_bush|heat|0.25|minecraft:dead_bush||",
			// cold insulation, weakest first
			"bark|cold|0.25|#immersive_weathering:bark creativecommon:bark farmersdelight:tree_bark||",
			"paper|cold|0.25|minecraft:paper||",
			"wool|cold|0.75|#minecraft:wool|wardrobe:wool_vest_chestplate|",
			"feathers|cold|0.75|#forge:feathers create_crush_everything:feather_fluff||create_crush_everything:feather_fluff",
			"fox_hide|cold|1.0|wardrobe:fox_hide|wardrobe:fox_hat_helmet|",
			"goat_fur|cold|1.25|cold_sweat:goat_fur|cold_sweat:goat_fur_*|",
			"snow_fox_hide|cold|1.25|wardrobe:snow_fox_hide|wardrobe:snow_fox_hat_helmet|",
			"bison_fur|cold|1.5|alexsmobs:bison_fur||",
			"bear_fur|cold|1.5|alexsmobs:bear_fur||",
			"ravager_hide|cold|1.75|quark:ravager_hide||",
			"rubber|cold|1.75|create_dd:rubber||");

	/** True for a line {@link #parse} accepts. */
	public static boolean valid(Object o) {
		return o instanceof String s && parseLine(s) != null;
	}

	/** Kinds by id, in config order; bad lines are skipped. */
	public static Map<String, Kind> parse(List<? extends String> lines) {
		Map<String, Kind> out = new LinkedHashMap<>();
		for (String line : lines) {
			Kind k = parseLine(line);
			if (k != null) out.put(k.id(), k);
		}
		return out;
	}

	static Kind parseLine(String line) {
		if (line == null) return null;
		String[] f = line.split("\\|", -1);
		if (f.length < 4 || f[0].isBlank()) return null;
		Side side;
		double levels;
		try {
			side = Side.valueOf(f[1].trim().toUpperCase(Locale.ROOT));
			levels = Double.parseDouble(f[2].trim());
		} catch (IllegalArgumentException e) {
			return null;
		}
		List<String> ins = words(f[3]);
		if (ins.isEmpty() || levels < 0) return null;
		return new Kind(f[0].trim(), side, levels, ins, f.length > 4 ? words(f[4]) : List.of(),
				f.length > 5 ? f[5].trim() : "");
	}

	private static List<String> words(String s) {
		List<String> out = new ArrayList<>();
		for (String w : s.trim().split("\\s+")) if (!w.isEmpty()) out.add(w);
		return Collections.unmodifiableList(out);
	}

	/** An item id against one matcher: an id, or {@code namespace:prefix*}; tags are the game side's. */
	public static boolean idMatches(String id, String matcher) {
		if (matcher.startsWith("#")) return false;
		if (matcher.endsWith("*")) return id.startsWith(matcher.substring(0, matcher.length() - 1));
		return id.equals(matcher);
	}

	/**
	 * The insulation of the worn pieces as [cold levels, heat levels, immune share]: each piece's kind gives its slot
	 * share of the set bonus to its side (both: to each side); dragon scales give their share to immune.
	 * {@code worn} holds a kind or null per slot (head, chest, legs, feet).
	 */
	public static double[] levels(Kind[] worn, double[] shares) {
		double cold = 0, heat = 0, immune = 0;
		for (int i = 0; i < worn.length && i < shares.length; i++) {
			Kind k = worn[i];
			if (k == null) continue;
			if (k.side() == Side.IMMUNE) immune += shares[i];
			if (k.side().cold()) cold += shares[i] * k.levels();
			if (k.side().heat()) heat += shares[i] * k.levels();
		}
		return new double[] {cold, heat, immune};
	}
}
