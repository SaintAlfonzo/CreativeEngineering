package com.SaintAlfonzo.creativecommon;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;


import net.minecraftforge.common.ForgeConfigSpec;

/**
 * Central Forge-native config spec for {@code creativecommon}, backing
 * {@code config/creativecommon-common.toml}. Unlike the KubeJS {@code global.config}
 * JSON framework, values defined here show up in Create's in-game Configs screen
 * (reachable from the pause menu), are editable live, and hot-reload without a restart.
 *
 * <p>Registered once, in {@link CreativeCommon}'s constructor - registration must
 * happen during mod construction, since Forge loads every mod's COMMON/CLIENT config
 * immediately after construction finishes for every mod (any later, e.g. from
 * {@code FMLCommonSetupEvent}, is silently too late and the file is never read).
 */
public final class CommonConfig {

	private CommonConfig() {}

	/**
	 * The toml tables of this file, carried over from creativeengineering-common.toml on the first boot after the swap.
	 * {@code wandering_trader} is no longer read here (Creative Loot, wave 2 carve); it stays in the list so a pack that
	 * skipped every version since still brings it along, and Creative Loot carries it on from this file.
	 */
	public static final List<String> SECTIONS = List.of("changelog", "damage_tags", "perf", "wandering_trader", "advancements", "mod_names");

	/** Sections taken over from a dependent jar's file (plan_cb_polish.md 2); that jar carries them over. */
	public static final List<String> EFFECT_SECTIONS = List.of("effects", "magic_resistance");

	public static final ForgeConfigSpec COMMON_SPEC;
	public static final Changelog CHANGELOG;
	public static final DamageTagConfig DAMAGE_TAGS;
	public static final Perf PERF;
	public static final Advancements ADVANCEMENTS;
	public static final RecipeBook RECIPE_BOOK;
	public static final CreativeMenu CREATIVE_MENU;
	public static final ModNames MOD_NAMES;
	public static final Effects EFFECTS;
	public static final MagicResistance MAGIC_RESISTANCE;
	public static final Tooltips TOOLTIPS;
	public static final Privacy PRIVACY;
	public static final PlayerSettings PLAYER_SETTINGS;
	public static final Logging LOGGING;
	public static final ShockedConfig SHOCKED;
	public static final LavaConfig LAVA;
	public static final PhantomConfig PHANTOMS;
	public static final ChatTipsConfig CHAT_TIPS;
	public static final ChunkSaveConfig CHUNK_SAVE;

	static {
		ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
		// [forgiving_void], [leaf_decay], [raids], [worldgen], [named_mobs] and the [perf] mob cap keys:
		// creativeworldgen-common.toml (Creative Worldgen) [botania]: creativemagic-common.toml (Creative Magic)
		// [shrapnel], [surface], [vein_undo]: creativeengineering-common.toml (Creative Engineering)
		CHANGELOG = new Changelog(builder);
		// [loading_tips]: creativecommon-client.toml (CommonClientConfig, per client)
		DAMAGE_TAGS = new DamageTagConfig(builder);
		// [armor_overflow]: creativeequipment-common.toml; [jei], [gui_title], [toasts], [tooltips], [coaster],
		// [wthit]: creativecompat-common.toml (interface carve) [leaf_piles], [moss], [vine_shearing], [campfire],
		// [monster_box], [trash_slot]: creativecompat-common.toml (Creative Compat)
		PERF = new Perf(builder);
		// [seasons], [crop_seasons], [time]: creativeatmosphere-common.toml (Creative Atmosphere)
		// [wandering_trader]: creativeloot-common.toml (Creative Loot); [bees]: creativedelight-common.toml (Creative
		// Delight). Wave 2 carve (plan_wave2_publish.md W2-2, W2-8); each carries the player's values over once.
		ADVANCEMENTS = new Advancements(builder);
		// [recipe_book]: recipe unlocks switch (publish_readiness.md PR-CC-02)
		RECIPE_BOOK = new RecipeBook(builder);
		CREATIVE_MENU = new CreativeMenu(builder);
		MOD_NAMES = new ModNames(builder);
		// [effects], [magic_resistance]: taken over from a dependent jar (plan_cb_polish.md 2), which carries the
		// player's values over (EFFECT_SECTIONS)
		EFFECTS = new Effects(builder);
		MAGIC_RESISTANCE = new MagicResistance(builder);
		// [melting]: creativecompat-common.toml (Creative Compat, wave 2 carve; Compat carries the values over)
		// [tooltips] paletteDemo: the color palette test item (plan_rules_fixes.md section 9, V-45)
		TOOLTIPS = new Tooltips(builder);
		// [privacy]: unsigned chat on a dedicated server (feature_writeup/privacy.md 4.2)
		PRIVACY = new Privacy(builder);
		PLAYER_SETTINGS = new PlayerSettings(builder);
		// [logging]: known warnings to a file of their own (logack/LogAcknowledger, feature_writeup/log_warnings.md 11)
		LOGGING = new Logging(builder);
		// [shocked]: the Shocked effect and its sources (effect/Shocked, TODO effects #29 to #31)
		SHOCKED = new ShockedConfig(builder);
		// [lava]: movement in lava, Lava Swimmer (effect/LavaMovement, TODO items/item-physics #7)
		LAVA = new LavaConfig(builder);
		// [phantoms]: time without sleep, targets, Phantom Bane (effect/PhantomFear, TODO mob-and-block-tweaks #14)
		PHANTOMS = new PhantomConfig(builder);
		// [chat_tips]: a loading screen tip in chat now and then (loadingtips/ChatTips, TODO ui/loadingtips #2)
		CHAT_TIPS = new ChatTipsConfig(builder);
		// [chunk_save]: chunk data handed to the save thread is a copy (mixin/ChunkStorageSaveCopyMixin,
		// mixin/IOWorkerPendingCopyMixin, TODO server-stability #3)
		CHUNK_SAVE = new ChunkSaveConfig(builder);
		// [dragon_gear], [air_brake], [stepstool], [crafting], [armor_enchantability], [shields], [bonemeal_charm],
		// [bottled_air], [backpackSkins]: creativeequipment-common.toml (Creative Equipment)
		COMMON_SPEC = builder.build();
	}

	/**
	 * Throttles for third-party mod code that the server profile (feature_writeup/perf.md section 7) found
	 * hot. Each one is a mixin in {@code mixin/} that skips or spaces out work the mod does every tick;
	 * the comments say what is traded away. Read live, no rejoin needed.
	 */
	public static final class Perf {
		public final ForgeConfigSpec.BooleanValue gravityLimitDimensions;
		public final ForgeConfigSpec.ConfigValue<java.util.List<? extends String>> gravityDimensions;
		public final ForgeConfigSpec.IntValue mountEffectIntervalTicks;
		public final ForgeConfigSpec.BooleanValue idleRandomTicks;
		public final ForgeConfigSpec.ConfigValue<java.util.List<? extends String>> idleRandomTickRules;

		private Perf(ForgeConfigSpec.Builder b) {
			b.comment("Performance throttles for other mods' per-tick work. See feature_writeup/perf.md section 7.")
					.push("perf");

			// troughMissCooldownTicks: creativedelight-common.toml [perf] (Creative Delight)

			// seasonsMeltIntervalTicks: creativeatmosphere-common.toml [perf] (Creative Atmosphere)

			// mobCapLevels, mobCapForceLevel, mobCapLevel1/2Chunks, mobCapHysteresisChunks, mobCapLevel1/2Monster,
			// mobCapScaledCategories, spawnChunksLevel1/2, spawnBandLevel1/2, spawnBandCategories:
			// creativeworldgen-common.toml [perf] (Creative Worldgen)

			gravityLimitDimensions = b.comment(
					"Create: Gravity runs its biome lookup and gravity-attribute update for every living entity in",
					"every dimension on every tick. On: only entities in the dimensions below run it (entities that",
					"still carry the low-gravity modifier from one run it once more to drop it). Off: the mod's own",
					"behavior."
			).define("gravityLimitDimensions", true);
			gravityDimensions = b.comment(
					"Dimensions Create: Gravity is allowed to run in. The pack's biome_configs lists only",
					"#minecraft:is_end, so the End is enough. Add a dimension here if you add a gravity biome",
					"outside the End."
			).defineList("gravityDimensions", java.util.List.of("minecraft:the_end"), o -> o instanceof String);

			mountEffectIntervalTicks = b.comment(
					"Ticks between passes that apply a worn horse armor's effects (dragon horse armor: Regeneration).",
					"The pass walks every entity in the level, which cost too much every tick. Effects last",
					"this long on top of [effects] armorEffectSeconds, so they stay on. A newly equipped armor",
					"starts working within one interval."
			).defineInRange("mountEffectIntervalTicks", 100, 1, 1200);

			// feature_writeup/random_tick_audit.md, perf/IdleRandomTicks
			idleRandomTicks = b.comment(
					"Block states that can no longer change on a random tick (full-grown colonies, waxed lanterns,",
					"Floral Enchantment flower bushes) stop asking for random ticks, so chunk sections holding only",
					"such blocks are skipped. Off: every block keeps its mod's own setting. Restart to apply."
			).define("idleRandomTicks", true);
			idleRandomTickRules = b.comment(
					"Which states stop. One line per rule: '<block id> [<property>=<value> | <property>!=<value> ...]",
					"[+wake_above]'. All conditions of a line must hold; several lines for one block are alternatives;",
					"no condition stops every state. 'max' / 'min' is the highest / lowest value of a number property.",
					"+wake_above: a stopped block runs its own random tick a few more times when a block is placed",
					"right above it (a grown tomato vine still climbs a rope placed later). Lines for blocks that are",
					"not installed are ignored. Restart to apply."
			).defineList("idleRandomTickRules", com.SaintAlfonzo.creativecommon.perf.IdleTickRules.defaults(),
					o -> o instanceof String);

			b.pop(); // perf
		}
	}


	// Season types ([seasons]), crop seasons ([crop_seasons]) and the [time] master: Creative Atmosphere's
	// CalendarConfig (creativeatmosphere-common.toml).

	/** Player changelog, "What's New" ({@code changelog/} package, feature_writeup/changelog.md). */
	public static final class Changelog {
		public final ForgeConfigSpec.BooleanValue enabled;
		public final ForgeConfigSpec.BooleanValue titleButton;
		public final ForgeConfigSpec.BooleanValue pauseButton;
		public final ForgeConfigSpec.BooleanValue modConfigsButton;
		public final ForgeConfigSpec.BooleanValue updatePopup;

		private Changelog(ForgeConfigSpec.Builder b) {
			b.comment("Player changelog, \"What's New\" (client side). The notes are the pack's",
					"assets/creativecommon/changelog/<version>.md files. Takes effect the next time a menu opens."
			).push("changelog");

			enabled = b.comment("Master switch: off removes the book buttons and the update popup.")
					.define("enabled", true);
			titleButton = b.comment("Book button on the title screen, right of Singleplayer.")
					.define("titleButton", true);
			pauseButton = b.comment("Book button on the pause menu, right of the Options row.")
					.define("pauseButton", true);
			modConfigsButton = b.comment("Wrench button on the pause menu, right of the Options row: Create's list of every mod's config.")
					.define("modConfigsButton", true);
			updatePopup = b.comment(
					"Speech bubble beside the book button while the newest version's notes are unread. Opening the",
					"changelog once acknowledges it (config/creativecommon/changelog_seen.txt)."
			).define("updatePopup", true);

			b.pop(); // changelog
		}
	}

	/** Debug knob for the damage-tag layer ({@code damage/} package). */
	public static final class DamageTagConfig {
		public final ForgeConfigSpec.BooleanValue logSeenSources;

		private DamageTagConfig(ForgeConfigSpec.Builder b) {
			b.comment(
					"Damage tags classify every hit (fire, magic, electric, ...) so shields - and later armor -",
					"can treat kinds of damage differently. Every tag is a data/creativecommon/damage_tags/",
					"<name>.json file, merged across datapacks and reloaded by /reload: most list message ids",
					"directly (fire.json, magic.json, ... - these mirror vanilla's own damage flags, but as a",
					"visible, editable file instead of a hidden check), and a couple are pure META tags that",
					"only #include other tags (elemental.json = fire+cold+electric+chemical; physical.json =",
					"melee+machinery+piercing+firearm+explosion+projectile). Shields read only these tags -",
					"never a raw damage flag - so reclassifying a source, or moving a whole kind of damage",
					"between shield columns, is always a data edit here, never Java."
			).push("damage_tags");

			logSeenSources = b.comment(
					"Discovery aid. When true, the first time each distinct damage source (message id + flags)",
					"hurts anything on the server it is logged once as '[damage-tags] seen msgId=...'.",
					"'tags=NONE' means no damage_tags file claims that source yet. Off by default.",
					"Live: takes effect immediately."
			).define("logSeenSources", false);

			b.pop(); // damage_tags
		}
	}

	/** {@code mixin/ServerAdvancementManagerMixin}: the pack has no advancements at all (owner). */
	public static final class Advancements {
		public final ForgeConfigSpec.BooleanValue enabled;

		private Advancements(ForgeConfigSpec.Builder b) {
			b.comment("Advancements (vanilla, every mod, every datapack).").push("advancements");
			enabled = b.comment(
					"false: none are loaded, so none show, toast or give rewards (the pack's setting). Default true (vanilla).",
					"Read when data loads: a change applies on the next /reload or world start."
			).define("enabled", true);
			b.pop();
		}
	}

	/** {@code mixin/NoRecipeUnlockMixin}: recipe unlocks off (the pack's setting, design rule DR-C14). */
	public static final class RecipeBook {
		public final ForgeConfigSpec.BooleanValue unlocks;

		private RecipeBook(ForgeConfigSpec.Builder b) {
			b.comment("Recipe book (server side).").push("recipe_book");
			unlocks = b.comment(
					"false: no recipe is ever unlocked (crafting, furnaces, the knowledge book, advancement rewards,",
					"/recipe give, other mods), so the recipe book gains no entry and no \"new recipe\" toast shows.",
					"Entries already in a save stay. Default true (vanilla). Read live."
			).define("unlocks", true);
			b.pop();
		}
	}

	/** Pack tooltips that Common's config switches; read by {@code kubejs/client_scripts/tooltips.js} through NCH.cfg. */
	public static final class Tooltips {
		public final ForgeConfigSpec.BooleanValue paletteDemo;

		private Tooltips(ForgeConfigSpec.Builder b) {
			b.comment("Item tooltips (client side).").push("tooltips");
			paletteDemo = b.comment(
					"true: White Wool and White Concrete show the color palette test tooltips (every tooltip role and",
					"text color). Default false. Read when the client scripts load: a change applies after a client restart."
			).define("paletteDemo", false);
			b.pop();
		}
	}

	/** {@code mixin/CreativeMenuDisableMixin}: creative players get the survival inventory (client side). */
	public static final class CreativeMenu {
		public final ForgeConfigSpec.BooleanValue disabled;
		public final ForgeConfigSpec.ConfigValue<java.util.List<? extends String>> orphanTabItems;

		private CreativeMenu(ForgeConfigSpec.Builder b) {
			b.comment("Creative inventory (client side).").push("creative_menu");
			disabled = b.comment(
					"true: creative players open the survival inventory (2x2 crafting grid) instead of the creative tabs,",
					"which skips the creative search cache build (a multi-second freeze on the first E press with many",
					"mods); JEI's cheat mode covers item browsing. Default false (vanilla); the pack sets true.",
					"Takes effect the next time the inventory opens."
			).define("disabled", false);
			orphanTabItems = b.comment(
					"Items that have no creative tab (so creative mode, its search and JEI never list them) but should be",
					"listed. Each goes into the tab most other items of its mod use (vanilla Food or Miscellaneous when the",
					"mod has none). Only items listed here change; an orphan left out stays hidden on purpose. The default",
					"is the Abnormals Delight compat foods that have pack recipes while their parent mods are absent.",
					"/dumpnotab lists every orphan with its recipe and loot sources. Takes effect on the next game start."
			).defineList("orphanTabItems", com.SaintAlfonzo.creativecommon.util.OrphanTabs.DEFAULTS, o -> o instanceof String);
			b.pop();
		}
	}

	/** Chat signing on a dedicated server ({@code mixin/DedicatedServerUnsignedChatMixin}) and other mods' outside
	 * lookups ({@code privacy/ModContacts}); feature_writeup/privacy.md 4.2. */
	public static final class Privacy {
		public final ForgeConfigSpec.BooleanValue acceptUnsignedChat;
		public final ForgeConfigSpec.BooleanValue blockModContacts;

		private Privacy(ForgeConfigSpec.Builder b) {
			b.comment("Chat signing (dedicated server) and outside lookups by other mods.").push("privacy");
			acceptUnsignedChat = b.comment(
					"true: the server lets players join without a chat signing key, whatever enforce-secure-profile says in",
					"server.properties. Needed for the pack's clients, which hold no key ([privacy] blockMojangReporting in",
					"creativecommon-client.toml). false: server.properties decides. Read at each login."
			).define("acceptUnsignedChat", true);
			blockModContacts = b.comment(
					"true: update checks, supporter lists and IP or weather lookups that other mods make by themselves are",
					"refused, as if offline. Nothing a player starts (music links, pastes) is blocked. Read at game start."
			).define("blockModContacts", true);
			b.pop(); // privacy
		}
	}

	/** {@code playersettings/PlayerSettings} (plan_update_pipeline.md R14, R15). */
	public static final class PlayerSettings {
		public final ForgeConfigSpec.BooleanValue enabled;

		private PlayerSettings(ForgeConfigSpec.Builder b) {
			b.comment("Players' own settings kept on the server.").push("player_settings");
			enabled = b.comment(
					"true: the server offers each player to keep their keybinds, options and own client configs in the world",
					"folder (creativecommon/player_settings), and gives them back after a pack update or a fresh install.",
					"Only players who say yes send anything; /playersettings forget deletes it. Read at each login."
			).define("enabled", true);
			b.pop(); // player_settings
		}
	}

	/** {@code logack/LogAcknowledger}; read from the file at game start ({@code util/EarlyConfig}). */
	public static final class Logging {
		public final ForgeConfigSpec.BooleanValue routeAcknowledged;

		private Logging(ForgeConfigSpec.Builder b) {
			b.comment("The game log.").push("logging");
			routeAcknowledged = b.comment(
					"true: warnings known to be harmless go to logs/acknowledged.log, ones being worked on to",
					"logs/in_progress.log, and latest.log keeps one note for each. false: everything stays in latest.log.",
					"Read at game start."
			).define("routeAcknowledged", true);
			b.pop(); // logging
		}
	}

	/** Mod display names ({@code util.ModDisplayNames}): what JEI, WTHIT and the Mods screen call a mod. */
	public static final class ModNames {
		public final ForgeConfigSpec.ConfigValue<List<? extends String>> overrides;

		private ModNames(ForgeConfigSpec.Builder b) {
			b.comment("Mod display names (client side: JEI's mod line and @ search, WTHIT, the Mods screen).").push("mod_names");

			overrides = b.comment(
					"\"modid=Name\" entries replacing the name from the mod's mods.toml. Applied at startup and when this",
					"file is saved; JEI and WTHIT keep the name they read first, so a change shows after a restart.",
					"Removing an entry gives the mod its own name back. The mod id stays the same (JEI @<modid> still works).",
					"Empty by default; a pack lists its own names here (the Creative Engineering pack's list moved to its",
					"config 2026-11-07, creative_engineering.md 7.1)."
			).defineList("overrides", List.of(
			), o -> o instanceof String str && str.indexOf('=') > 0);

			b.pop(); // mod_names
		}
	}

	/** Mob effect category overrides ({@code effect.EffectCategories}, {@code mixin/MobEffectCategoryMixin}; from Creative Brewing's file, plan_cb_polish.md 2). */
	public static final class Effects {
		public final ForgeConfigSpec.ConfigValue<List<? extends String>> categoryOverrides;
		public final ForgeConfigSpec.ConfigValue<List<? extends String>> forceHudIcon;
		public final ForgeConfigSpec.ConfigValue<List<? extends String>> forceHudIconItems;
		public final ForgeConfigSpec.ConfigValue<List<? extends String>> remap;
		public final ForgeConfigSpec.ConfigValue<List<? extends String>> removed;
		public final ForgeConfigSpec.ConfigValue<List<? extends String>> levelCaps;
		public final ForgeConfigSpec.IntValue armorEffectSeconds;
		public final ForgeConfigSpec.IntValue armorEffectRenewSeconds;
		public final ForgeConfigSpec.IntValue pipeTeaHasteSeconds;

		private Effects(ForgeConfigSpec.Builder b) {
			b.comment("Mob effects (client and server).").push("effects");
			categoryOverrides = b.comment(
					"Category overrides, \"namespace:effect=CATEGORY\" with CATEGORY one of BENEFICIAL, HARMFUL, NEUTRAL.",
					"The category colors the effect's name in potion, food and gear tooltips (HARMFUL red, the other",
					"two blue), and AppleSkin, Quark's saturation word and isBeneficial() go by it. Empty by default",
					"(feature_writeup/effects.md 2.4). Read live."
			).defineList("categoryOverrides", List.of(
			), o -> o instanceof String s && s.matches("[a-z0-9_.-]+:[a-z0-9_/.-]+=(BENEFICIAL|HARMFUL|NEUTRAL)"));
			forceHudIcon = b.comment(
					"Effects that always get their HUD icon (top right), even when the mod that gave them hid it",
					"(showIcon false, mostly to drop particles). The inventory list shows them either way. Armor, held",
					"tool and aura effects are left hidden on purpose (feature_writeup/effects.md 2.6). Client, read live."
			).defineList("forceHudIcon", List.of(
					"brewinandchewin:intoxication",
					"via_romana:travellers_fatigue",
					"monobank:thief"
			), o -> o instanceof String s && s.matches("[a-z0-9_.-]+:[a-z0-9_/.-]+"));
			forceHudIconItems = b.comment(
					"Items whose effects always get their HUD icon: every effect added while an entity finishes using",
					"one (eating, drinking, the item's own code). \"namespace\" for a whole mod or \"namespace:item\". Effect",
					"ids in forceHudIcon show from any source; this list only for these items, so the same effect from",
					"armor stays hidden. Server side, read live."
			).defineList("forceHudIconItems", List.of(
					"create:builders_tea",
					"canned_goods:canned_pufferfishs",
					"farmersrespite",
					"immersive_weathering"
			), o -> o instanceof String s && s.matches("[a-z0-9_.-]+(:[a-z0-9_/.-]+)?"));
			remap = b.comment(
					"Effects swapped for another wherever they are applied, \"from=to\". Same duration, level and",
					"visibility. Covers foods, potions, blocks, commands and mob code (LivingEntity#addEffect), and",
					"Fruits Delight's jam / jelly effect lines. Food tooltips are swapped by KubeJS",
					"(global.foodEffectSwaps). Empty by default. Server side, read live."
			).defineList("remap", List.of(
			), o -> o instanceof String s && s.matches("[a-z0-9_.-]+:[a-z0-9_/.-]+=[a-z0-9_.-]+:[a-z0-9_/.-]+"));
			removed = b.comment(
					"Effects that are never applied (LivingEntity#addEffect refuses them). Their brews are removed",
					"by KubeJS (the potion scripts). Server side, read live."
			).defineList("removed", List.of(
			), o -> o instanceof String s && s.matches("[a-z0-9_.-]+:[a-z0-9_/.-]+"));
			levelCaps = b.comment(
					"Highest level an effect can have, \"namespace:effect=LEVEL\" (1 = level I). A higher level from any",
					"source (food, drink, wine, potion, mob, command) is lowered to it when applied, and every tooltip",
					"and the effect list show the capped level. The defaults are the effects that do the same at every",
					"level (feature_writeup/effects.md 2.1, Leveled N). Client and server, read live."
			).defineList("levelCaps", List.of(
					"minecraft:nausea=1",
					"minecraft:fire_resistance=1",
					"minecraft:water_breathing=1",
					"minecraft:invisibility=1",
					"minecraft:blindness=1",
					"minecraft:night_vision=1",
					"minecraft:glowing=1",
					"minecraft:slow_falling=1",
					"minecraft:dolphins_grace=1",
					"minecraft:darkness=1",
					"alexsmobs:bug_pheromones=1",
					"alexsmobs:clinging=1",
					"alexsmobs:earthquake=1",
					"alexsmobs:fear=1",
					"alexsmobs:fleet_footed=1",
					"alexsmobs:lava_vision=1",
					"alexsmobs:oiled=1",
					"alexsmobs:poison_resistance=1",
					"alexsmobs:power_down=1",
					"alexsmobs:sunbird_blessing=1",
					"alexsmobs:sunbird_curse=1",
					"alexsmobs:tigers_blessing=1",
					"better_beacons:patrol_nullifier=1",
					"better_beacons:phantom_bane=1",
					"botania:allure=1",
					"botania:bloodthirst=1",
					"botania:clear=1",
					"botania:emptiness=1",
					"botania:feather_feet=1",
					"botania:soul_cross=1",
					"brewinandchewin:intoxication=1",
					"buzzier_bees:sunny=1",
					"create_confectionery:rest=1",
					"create_confectionery:stimulation=1",
					"createaddition:shocking=1",
					"endersdelight:phasing=1",
					"farmersdelight:comfort=1",
					"farmersdelight:nourishment=1",
					"fruitsdelight:alienating=1",
					"fruitsdelight:appetizing=1",
					"fruitsdelight:astringent=1",
					"fruitsdelight:brightening=1",
					"fruitsdelight:chorus=1",
					"fruitsdelight:digesting=1",
					"fruitsdelight:disgusted=1",
					"fruitsdelight:leaf_piercing=1",
					"fruitsdelight:rage_aura=1",
					"fruitsdelight:recovering=1",
					"fruitsdelight:refreshing=1",
					"fruitsdelight:shrinking=1",
					"fruitsdelight:sliding=1",
					"fruitsdelight:suspicious_smell=1",
					"fruitsdelight:sweetening=1",
					"fungidelight:weak_stomach=1",
					"hearthandharvest:clarity=1",
					"hearthandharvest:pinned=1",
					"hostiledelight:collapsing=1",
					"hostiledelight:dioxide=1",
					"immersiveengineering:concrete_feet=1",
					"immersiveengineering:slippery=1",
					"immersiveengineering:stunned=1",
					"immersivepetroleum:anti_fire=1",
					"neapolitan:agility=1",
					"neapolitan:harmony=1",
					"neapolitan:slipping=1",
					"neapolitan:vanilla_scent=1",
					"oceanic_delight:instant_breath=1",
					"untitledduckmod:intimidation=1",
					"via_romana:travellers_fatigue=1",
					"vinery:climbing_effect=1",
					"vinery:lava_walker=1",
					"vinery:party_effect=1",
					"vinery:teleport=1",
					"vinery:trippy=1",
					"vinery:water_walker=1",
					"xaerominimap:no_cave_maps=1",
					"xaerominimap:no_cave_maps_harmful=1",
					"xaerominimap:no_entity_radar=1",
					"xaerominimap:no_entity_radar_harmful=1",
					"xaerominimap:no_minimap=1",
					"xaerominimap:no_minimap_harmful=1",
					"xaerominimap:no_waypoints=1",
					"xaerominimap:no_waypoints_harmful=1",
					"xaeroworldmap:no_cave_maps=1",
					"xaeroworldmap:no_cave_maps_harmful=1",
					"xaeroworldmap:no_world_map=1",
					"xaeroworldmap:no_world_map_harmful=1"
			), o -> o instanceof String s && s.matches("[a-z0-9_.-]+:[a-z0-9_/.-]+=[1-9][0-9]*"));
			armorEffectSeconds = b.comment(
					"How long the effects of worn armor (armor pieces, full sets, horse armor) are given for, in seconds. They",
					"last up to this long after the armor comes off. Client and server, read live."
			).defineInRange("armorEffectSeconds", 40, 1, 600);
			armorEffectRenewSeconds = b.comment(
					"The effects of worn armor are given again when this many seconds are left (one second earlier, so the",
					"icon never blinks and Night Vision never flickers). Above armorEffectSeconds means every tick."
			).defineInRange("armorEffectRenewSeconds", 10, 0, 600);
			pipeTeaHasteSeconds = b.comment(
					"How long the Haste of Builder's Tea spilled from an open Create pipe lasts, in seconds (Create: 1).",
					"Read live."
			).defineInRange("pipeTeaHasteSeconds", 20, 1, 600);
			b.pop(); // effects
		}
	}

	/** Dials for {@code effect/MagicResistanceEffect}'s (from Creative Brewing's file, plan_cb_polish.md 2) damage-reduction curve. */
	public static final class MagicResistance {
		public final ForgeConfigSpec.DoubleValue reductionPerLevel;
		public final ForgeConfigSpec.ConfigValue<String> negatedEffectTicks;

		private MagicResistance(ForgeConfigSpec.Builder b) {
			b.comment(
					"Tuning for creativecommon:magic_resistance's damage reduction against",
					"the creativecommon:magic damage tag (the same tag the shields' MAGIC column",
					"reads: potions, poison, evoker fangs, thorns, sonic booms, curses, life drain) and",
					"against the periodic damage of the effects listed in negatedEffectTicks."
			).push("magic_resistance");

			reductionPerLevel = b.comment(
					"Damage reduction per effect amplifier level (amplifier 0 = level I), same",
					"shape as vanilla Resistance. Total reduction is capped at 1.0 (full immunity)",
					"regardless of amplifier."
			).defineInRange("reductionPerLevel", 0.2, 0.0, 1.0);

			negatedEffectTicks = b.comment(
					"Effects whose periodic damage Magic Resistance stops outright, comma-separated",
					"effect ids. A tick of one of these deals no damage while its level is at most the",
					"Magic Resistance level (Poison I against Magic Resistance I); a higher level takes",
					"the per-level cut instead. These are ticks no shield can block",
					"([shields].unblockableEffectTicks)."
			).define("negatedEffectTicks", "minecraft:poison, minecraft:wither");

			b.pop(); // magic_resistance
		}
	}

	/** The Shocked effect ({@code effect/Shocked}, TODO effects #29 to #31). Read live. */
	public static final class ShockedConfig {
		public final ForgeConfigSpec.IntValue lightningSeconds;
		public final ForgeConfigSpec.IntValue revolverSeconds;
		public final ForgeConfigSpec.IntValue wireSeconds;
		public final ForgeConfigSpec.DoubleValue contactPush;
		public final ForgeConfigSpec.BooleanValue useItemsWhenShocked;
		public final ForgeConfigSpec.ConfigValue<List<? extends Double>> usesPerSecond;
		public final ForgeConfigSpec.IntValue immunitySeconds;
		public final ForgeConfigSpec.ConfigValue<List<? extends Double>> wireHoldChance;
		public final ForgeConfigSpec.DoubleValue wireHoldThrowBase;
		public final ForgeConfigSpec.IntValue wireHoldMaxSeconds;
		public final ForgeConfigSpec.DoubleValue wireHoldThrowMax;

		private ShockedConfig(ForgeConfigSpec.Builder b) {
			b.comment("Shocked: how long each source lasts, the push of a shocked mob or player, random item use.").push("shocked");

			lightningSeconds = b.comment("Seconds of Shocked III from a lightning strike.").defineInRange("lightningSeconds", 5, 0, 600);
			revolverSeconds = b.comment("Seconds of Shocked II from a revolver with Amplifier Electron Tubes.").defineInRange("revolverSeconds", 3, 0, 600);
			wireSeconds = b.comment("Seconds of Shocked from a live wire (the level follows the wire).").defineInRange("wireSeconds", 2, 0, 600);
			contactPush = b.comment("Push when something touches a shocked mob or player.").defineInRange("contactPush", 0.2, 0.0, 4.0);
			useItemsWhenShocked = b.comment(
					"Shocked players use and attack at random with the items in both hands. Never breaks or places a",
					"block; while a container or inventory is open it only closes it."
			).define("useItemsWhenShocked", false);
			usesPerSecond = b.comment("Average random uses per second at Shocked I, II and III.")
					.defineList("usesPerSecond", List.of(0.5, 1.0, 2.0), o -> o instanceof Number n && n.doubleValue() >= 0 && n.doubleValue() <= 20);
			immunitySeconds = b.comment("Seconds of immunity to electricity after a live wire hold reaches its largest throw: no Shocked, no electric",
						"damage, no push, no hold. Shocked ends when it starts.")
					.defineInRange("immunitySeconds", 3, 0, 600);
			wireHoldChance = b.comment(
					"Chance per contact that a live wire holds a mob or player in place, on the ground or in the air, for LV, MV and",
					"HV wires. Swinging an item that is not creativeengineering:insulated at a live electrified row or pylon has the",
					"same chance. Faraday boots stop it at LV, boots and leggings up to MV, the full set at HV."
			).defineList("wireHoldChance", List.of(0.1, 0.25, 0.5), o -> o instanceof Number n && n.doubleValue() >= 0 && n.doubleValue() <= 1);
			wireHoldThrowBase = b.comment("Throw back from the wire when a hold is broken at once (a jump, or switching items below Shocked II).").defineInRange("wireHoldThrowBase", 0.4, 0.0, 4.0);
			wireHoldMaxSeconds = b.comment("Seconds of holding until the throw reaches wireHoldThrowMax; a hold not broken by then throws",
					"at the largest throw and gives the immunity.").defineInRange("wireHoldMaxSeconds", 4, 1, 600);
			wireHoldThrowMax = b.comment("Largest throw.").defineInRange("wireHoldThrowMax", 2.0, 0.0, 8.0);

			b.pop(); // shocked
		}
	}

	/**
	 * Movement in lava ({@code effect/LavaMovement}, TODO items/item-physics #7; item_physics.md 9.6.1 R24 to R26,
	 * plan_item_physics_2.md P10). Speeds are a fraction of the top swimming speed in water. Read live; client and
	 * server should agree (a player moves on the client).
	 */
	public static final class LavaConfig {
		public final ForgeConfigSpec.DoubleValue lavaSpeed;
		public final ForgeConfigSpec.DoubleValue lavaSwimmerSpeed;
		public final ForgeConfigSpec.DoubleValue fireImmuneSpeed;
		public final ForgeConfigSpec.DoubleValue lavaWalkerMaxWidth;

		private LavaConfig(ForgeConfigSpec.Builder b) {
			b.comment("Movement in lava. Speeds are a fraction of the top swimming speed in water (1.0 = as in water).").push("lava");

			lavaSpeed = b.comment(
					"Top speed in lava of a living entity that is not fire immune and has no Lava Swimmer. Vanilla: 0.4.",
					"Up and down movement stays vanilla."
			).defineInRange("lavaSpeed", 0.25, 0.0, 1.0);
			lavaSwimmerSpeed = b.comment(
					"Top speed in lava with Lava Swimmer (Alex's Mobs' Lava Vision). Moves like water, up and down",
					"included (jump to rise, sneak to sink)."
			).defineInRange("lavaSwimmerSpeed", 1.0, 0.0, 2.0);
			fireImmuneSpeed = b.comment("Top speed in lava of fire-immune mobs (zombified piglins, ghasts, large magma cubes), which move like in water.")
					.defineInRange("fireImmuneSpeed", 1.0, 0.0, 2.0);
			lavaWalkerMaxWidth = b.comment(
					"Mobs in the entity type tag creativecommon:lava_walkers stand on lava as a surface; magma cubes only",
					"when at most this wide (a small one is 0.52 wide, a medium one 1.04)."
			).defineInRange("lavaWalkerMaxWidth", 0.6, 0.0, 8.0);

			b.pop(); // lava
		}
	}

	/** Phantoms ({@code effect/PhantomFear}, TODO mob-and-block-tweaks #14). Server side, read live. */
	public static final class PhantomConfig {
		public final ForgeConfigSpec.IntValue sleeplessNights;
		public final ForgeConfigSpec.BooleanValue onlySleepless;
		public final ForgeConfigSpec.DoubleValue baneFleeRange;
		public final ForgeConfigSpec.IntValue baneDespawnSeconds;

		private PhantomConfig(ForgeConfigSpec.Builder b) {
			b.comment("Phantoms: when they come, whom they attack, what Phantom Bane does to them (server side, read live).").push("phantoms");

			sleeplessNights = b.comment(
					"Nights in a row a player has to go without sleep before phantoms come for them, however long a night is.",
					"A night counts at sunrise when the player is online and has not slept in it. Any sleep starts again at 0."
			).defineInRange("sleeplessNights", 5, 0, 1000);
			onlySleepless = b.comment(
					"true: phantoms attack only players who have gone that many nights without sleep. false: anyone in reach, as in",
					"vanilla."
			).define("onlySleepless", true);
			baneFleeRange = b.comment(
					"Phantoms this close (blocks) to a player with Phantom Bane fly away. 0 = they do not."
			).defineInRange("baneFleeRange", 16.0, 0.0, 128.0);
			baneDespawnSeconds = b.comment(
					"A phantom scared by Phantom Bane is gone after this many seconds, without drops. Named phantoms only",
					"fly away. 0 = none despawns."
			).defineInRange("baneDespawnSeconds", 10, 0, 600);

			b.pop(); // phantoms
		}
	}

	/** Tips in chat ({@code loadingtips/ChatTips}, TODO ui/loadingtips #2). Server side, read live. */
	public static final class ChatTipsConfig {
		public final ForgeConfigSpec.BooleanValue enabled;
		public final ForgeConfigSpec.IntValue minutes;

		private ChatTipsConfig(ForgeConfigSpec.Builder b) {
			b.comment("Tips in chat: the pack's own loading screen tips, one at a time (server side, read live).").push("chat_tips");
			enabled = b.comment(
					"true: each player gets a tip in chat now and then. A player turns their own off with",
					"/playersettings tips off. false: nobody gets any."
			).define("enabled", true);
			minutes = b.comment("Minutes of a player's own play time between two tips.").defineInRange("minutes", 20, 1, 1440);
			b.pop(); // chat_tips
		}
	}

	/**
	 * Chunk saves that fail with a ConcurrentModificationException and leave a cut-off chunk in the region file
	 * (server-stability #3). Vanilla 1.19.2 hands a chunk that is still waiting to be written back to a reload as the
	 * same tag object ({@code IOWorker.loadAsync}); the reload's data fixing adds and removes {@code __context} on it
	 * on a worker thread while the save thread writes it. Later versions copy it; these switches do the same.
	 */
	public static final class ChunkSaveConfig {
		public final ForgeConfigSpec.BooleanValue copyPendingOnLoad;
		public final ForgeConfigSpec.BooleanValue copyOnSave;

		private ChunkSaveConfig(ForgeConfigSpec.Builder b) {
			b.comment("Chunk saving: protects chunk data on its way to the region file.").push("chunk_save");
			copyPendingOnLoad = b.comment(
					"true: a chunk that is loaded again while its save is still queued gets a copy of the queued data,",
					"so the load cannot change the data being written (the cause of \"Failed to store chunk\" with a",
					"ConcurrentModificationException during pregeneration). Default true. Read live."
			).define("copyPendingOnLoad", true);
			copyOnSave = b.comment(
					"true: the save thread gets its own copy of each chunk's data, so code that changes the data after the",
					"save started cannot break the write. Costs one copy per chunk save. Default true. Read live."
			).define("copyOnSave", true);
			b.pop();
		}
	}
}
