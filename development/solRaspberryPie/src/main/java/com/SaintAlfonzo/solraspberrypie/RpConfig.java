// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.solraspberrypie;

import net.minecraftforge.common.ForgeConfigSpec;

import java.util.List;

/** Server settings are per world (serverconfig/solraspberrypie-server.toml); the ladder is its own JSON file (3). */
public final class RpConfig {
	public static final Server SERVER;
	public static final ForgeConfigSpec SERVER_SPEC;
	public static final Client CLIENT;
	public static final ForgeConfigSpec CLIENT_SPEC;

	static {
		var s = new ForgeConfigSpec.Builder().configure(Server::new);
		SERVER = s.getLeft();
		SERVER_SPEC = s.getRight();
		var c = new ForgeConfigSpec.Builder().configure(Client::new);
		CLIENT = c.getLeft();
		CLIENT_SPEC = c.getRight();
	}

	public static final class Server {
		public final ForgeConfigSpec.IntValue respecFoods;
		public final ForgeConfigSpec.IntValue effectDuration;
		public final ForgeConfigSpec.IntValue refreshInterval;
		public final ForgeConfigSpec.BooleanValue pauseEndsOnRelog;
		public final ForgeConfigSpec.BooleanValue giveBooksOnFirstJoin;
		public final ForgeConfigSpec.BooleanValue uniqueFoodsToActivate;

		Server(ForgeConfigSpec.Builder b) {
			b.push("diet");
			uniqueFoodsToActivate = b.comment("If true, Apple Pie's minFoodsToActivate counts different foods eaten since the counter last reset",
							"(death, /solrp reset, /foodlist clear); a food eaten twice counts once. If false, every food eaten counts (Apple Pie's own rule).")
					.define("uniqueFoodsToActivate", true);
			respecFoods = b.comment("Foods aged out of the decay window (oldest first) when a slot is changed to a different effect.")
					.defineInRange("respecFoods", 5, 1, 256);
			effectDuration = b.comment("Duration in ticks of every diet effect instance (flat bonuses and slots).")
					.defineInRange("effectDuration", 800, 100, 72000);
			refreshInterval = b.comment("Every diet effect is re-added unconditionally this often, in ticks (staggered per player).",
							"A value not at least 20 ticks below effectDuration is used as effectDuration - 20 (one warning at server start).")
					.defineInRange("refreshInterval", 400, 20, 72000);
			pauseEndsOnRelog = b.comment("If true, /solrp pause ends when the player logs out; by default it persists across relog and restart.")
					.define("pauseEndsOnRelog", false);
			giveBooksOnFirstJoin = b.comment("Give a new player the Diet Log and the Liquid Diet Log on their first join.")
					.define("giveBooksOnFirstJoin", true);
			b.pop();
		}
	}

	public static final class Client {
		public final ForgeConfigSpec.BooleanValue widgetEnabled;
		public final ForgeConfigSpec.BooleanValue widgetLocked;
		public final ForgeConfigSpec.IntValue widgetX;
		public final ForgeConfigSpec.IntValue widgetY;
		public final ForgeConfigSpec.DoubleValue bookScale;
		public final ForgeConfigSpec.IntValue extraWidth;
		public final PageLayout diversityPage;
		public final PageLayout mealsPage;
		public final ForgeConfigSpec.ConfigValue<List<? extends String>> diversityIconFallback;
		public final ForgeConfigSpec.ConfigValue<List<? extends String>> customOrder;
		public final ForgeConfigSpec.BooleanValue saturationOwnLine;
		public final PageLayout ladderPage;
		public final PageLayout milestonesPage;
		public final ForgeConfigSpec.EnumValue<UneatenSort> uneatenSort;
		public final ForgeConfigSpec.EnumValue<EatenSort> eatenSort;
		public final ForgeConfigSpec.ConfigValue<List<? extends String>> unlockIcon;
		public final ForgeConfigSpec.ConfigValue<List<? extends String>> flatIcon;
		public final ForgeConfigSpec.ConfigValue<List<? extends String>> slotIcon;

		Client(ForgeConfigSpec.Builder b) {
			b.push("dietLog");
			bookScale = b.comment("Diet Log size: 1.4 draws the book at 140%. Shrinks to fit a small window, never below 100%",
							"(or below this value when it is under 1.0).")
					.defineInRange("bookScale", 1.4, 0.5, 3.0);
			extraWidth = b.comment("Diet Log background stretched sideways by this many pixels: the book's center column is repeated,",
							"the pages widen and the page buttons move out by half of it. 0 = Apple Pie's own width; 48 = about 25% wider.")
					.defineInRange("extraWidth", 48, 0, 400);
			diversityIconFallback = b.comment("Diet Log Overview: the icon left of the diversity value is the eaten food (Food Dictionary) closest",
							"in base diversity to the average of the meals in the diet window, never a drink. With nothing eaten it is one of",
							"these items (loaded ones only). Defaults are vanilla; a modpack sets its own list in this file.")
					.defineList("diversityIconFallback", List.of("minecraft:pumpkin_seeds", "minecraft:melon_seeds", "minecraft:wheat_seeds",
							"minecraft:beetroot_seeds", "minecraft:rotten_flesh", "minecraft:spider_eye"),
							o -> o instanceof String);
			b.comment("Position (x, y: book pixels added to the page's top left corner) and size (scale, relative to the book)",
					"of each Diet Log page's content.").push("pages");
			diversityPage = new PageLayout(b, "diversity", "Apple Pie's diversity page.", 0, 1.0);
			mealsPage = new PageLayout(b, "meals", "The last meals grid on the Overview page (x, y move it from its place above the diversity line).", 0, 0.85);
			ladderPage = new PageLayout(b, "ladder", "The Diet Ladder page (progress bar and key).", 10, 0.85);
			milestonesPage = new PageLayout(b, "milestones", "The Milestones pages.", 10, 0.85);
			b.pop();
			b.pop();
			b.push("foodDictionary");
			uneatenSort = b.comment("Food Dictionary (Spice of Life: Carrot Edition) order of the uneaten foods, also set by the sort button on",
							"those pages: MOD_NAME (mod, then name),",
							"NAME (A-Z), EASIEST (lowest base diversity first, then food), HARDEST (highest base diversity first, then food),",
							"HIGHEST_FOOD (hunger restored),",
							"HIGHEST_SATURATION (saturation points restored), HIGHEST_DIVERSITY (base diversity), CUSTOM (customOrder;",
							"only while customOrder is not empty). Foods that tie in an eatenSort order follow in this order.")
					.defineEnum("uneatenSort", UneatenSort.MOD_NAME);
			eatenSort = b.comment("Food Dictionary order of the eaten foods, also set by the sort button on those pages: NEWEST_UNLOCK,",
							"LATEST_EATEN (Apple Pie's meal memory), HIGHEST_FOOD, HIGHEST_SATURATION, HIGHEST_DIVERSITY, CUSTOM (as for",
							"uneatenSort; the button skips it while customOrder is empty).")
					.defineEnum("eatenSort", EatenSort.NEWEST_UNLOCK);
			customOrder = b.comment("The CUSTOM sort: item ids in the order wanted; foods not listed follow in the uneatenSort order",
							"(MOD_NAME when that is CUSTOM too). Empty = the CUSTOM sort is hidden.")
					.defineList("customOrder", List.of(), o -> o instanceof String);
			b.pop();
			b.push("icons");
			unlockIcon = b.comment("Diet Log icon for one-time unlocks: the first of these items that is loaded (any mod's item may be",
							"listed before the vanilla default). An item may carry NBT in braces, e.g. minecraft:potion{Potion:\"minecraft:awkward\"}.")
					.defineList("unlock", List.of("minecraft:potion{Potion:\"minecraft:awkward\"}"), o -> o instanceof String);
			flatIcon = b.comment("Diet Log icon for permanent buffs: the first of these items that is loaded.")
					.defineList("permanentBuff", List.of("minecraft:diamond"), o -> o instanceof String);
			slotIcon = b.comment("Diet Log icon for effect slots (the Diet Log never shows the chosen effect): the first of these items that is loaded.")
					.defineList("slot", List.of("minecraft:item_frame"), o -> o instanceof String);
			b.pop();
			b.push("tooltips");
			saturationOwnLine = b.comment("Food tooltips: AppleSkin's saturation icons on their own line under the shanks (AppleSkin's own layout).",
							"Off: on the shank row, after the shanks.")
					.define("saturationOwnLine", true);
			b.pop();
			// [effects] fleetFootedFov: Creative Compat's [fleet_footed] fov (plan_wave2_publish.md W2-3), which carries the value over
			b.push("widget");
			widgetEnabled = b.comment("Show the diet bonus bar on the survival inventory. When off, diet effects show like any other effect.")
					.define("enabled", true);
			widgetLocked = b.comment("Locked: the bar stays put and a click opens the diet bonus screen. Toggle in game with Shift+T.")
					.define("locked", true);
			widgetX = b.comment("Bar position relative to the inventory's left edge.").defineInRange("x", 178, -2000, 2000);
			widgetY = b.comment("Bar position relative to the inventory's top edge.").defineInRange("y", 0, -2000, 2000);
			b.pop();
		}
	}

	/** One Diet Log page type's content placement (plan_diet_books.md 1.4). */
	public static final class PageLayout {
		public final ForgeConfigSpec.IntValue x;
		public final ForgeConfigSpec.IntValue y;
		public final ForgeConfigSpec.DoubleValue scale;

		PageLayout(ForgeConfigSpec.Builder b, String name, String what, int defaultY, double defaultScale) {
			b.comment(what).push(name);
			x = b.defineInRange("x", 0, -200, 200);
			y = b.defineInRange("y", defaultY, -200, 200);
			scale = b.defineInRange("scale", defaultScale, 0.25, 2.0);
			b.pop();
		}
	}

	/** A config value not listed here resets to the default when the config loads. */
	public enum UneatenSort {
		MOD_NAME, NAME, EASIEST, HARDEST, HIGHEST_FOOD, HIGHEST_SATURATION, HIGHEST_DIVERSITY, CUSTOM;

		/** The next mode; CUSTOM only while it is configured. */
		public UneatenSort next(boolean customConfigured) {
			UneatenSort n = values()[(ordinal() + 1) % values().length];
			return n == CUSTOM && !customConfigured ? values()[0] : n;
		}
	}

	public enum EatenSort {
		NEWEST_UNLOCK, LATEST_EATEN, HIGHEST_FOOD, HIGHEST_SATURATION, HIGHEST_DIVERSITY, CUSTOM;

		/** The next mode; CUSTOM only while it is configured (plan_diet_books_r2.md A8). */
		public EatenSort next(boolean customConfigured) {
			EatenSort n = values()[(ordinal() + 1) % values().length];
			return n == CUSTOM && !customConfigured ? values()[0] : n;
		}
	}

	private RpConfig() {}
}
