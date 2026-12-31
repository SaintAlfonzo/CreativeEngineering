package com.SaintAlfonzo.creativecompat;

import java.util.List;
import java.util.Map;

import com.SaintAlfonzo.creativecompat.compat.jei.ModShortcuts;
import net.minecraftforge.common.ForgeConfigSpec;

/**
 * Creative Compat's COMMON config, {@code config/creativecompat-common.toml}. No carry-over from older files
 * (publish_readiness.md PR-CP-17), apart from the [jei] page switches ({@link JeiPageKeys}). The sections of the parts
 * that moved to Creative Atmosphere ([fleet_footed], [item_physics], [boat_friction], [shrapnel],
 * [surface], [melting], [debug] and their [mixins] keys; row creative-split #1) are copied into
 * creativeatmosphere-common.toml by that jar's MovedKeys; Forge then drops them from this file.
 */
public final class CompatConfig {

	public static final ForgeConfigSpec SPEC;
	public static final Moss MOSS;
	public static final VineShearing VINE_SHEARING;
	public static final MonsterBox MONSTER_BOX;
	public static final TrashSlot TRASH_SLOT;
	public static final Cats CATS;
	public static final Pets PETS;
	public static final Share SHARE;
	public static final Afk AFK;
	public static final Golems GOLEMS;
	public static final Chickens CHICKENS;
	public static final Crows CROWS;
	public static final WaterSplash WATER_SPLASH;
	public static final Jars JARS;
	public static final Paintings PAINTINGS;
	public static final VeinUndo VEIN_UNDO;
	public static final Jei JEI;
	public static final GuiTitle GUI_TITLE;
	public static final Toasts TOASTS;
	public static final Screens SCREENS;
	public static final Tooltips TOOLTIPS;
	public static final Coaster COASTER;
	public static final Wthit WTHIT;
	public static final ImmersivePortals IMMERSIVE_PORTALS;
	public static final PortalGun PORTAL_GUN;
	public static final Corpses CORPSES;
	public static final EndDeath END_DEATH;
	public static final Waystones WAYSTONES;
	public static final Claims CLAIMS;
	public static final Icicles ICICLES;
	public static final DistantHorizons DISTANT_HORIZONS;
	public static final Fog FOG;
	public static final Names NAMES;
	public static final Mobs MOBS;
	public static final OffhandMap OFFHAND_MAP;
	public static final Mixins MIXINS;

	static {
		ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
		MOSS = new Moss(builder);
		VINE_SHEARING = new VineShearing(builder);
		MONSTER_BOX = new MonsterBox(builder);
		TRASH_SLOT = new TrashSlot(builder);
		CATS = new Cats(builder);
		PETS = new Pets(builder);
		// plan_pet_overhaul.md PET-59
		SHARE = new Share(builder);
		// the AFK test (misc-gameplay #11, D113)
		AFK = new Afk(builder);
		// golem farm cooldown (plan_small_fixes_1116.md R2)
		GOLEMS = new Golems(builder);
		// plan_scratchpad_1214.md R56, R34
		CHICKENS = new Chickens(builder);
		CROWS = new Crows(builder);
		WATER_SPLASH = new WaterSplash(builder);
		// dusts in Supplementaries jars (compat/JarMixing, items/jars #2)
		JARS = new Jars(builder);
		PAINTINGS = new Paintings(builder);
		VEIN_UNDO = new VeinUndo(builder);
		// from creativecommon-common.toml
		JEI = new Jei(builder);
		GUI_TITLE = new GuiTitle(builder);
		TOASTS = new Toasts(builder);
		SCREENS = new Screens(builder);
		TOOLTIPS = new Tooltips(builder);
		COASTER = new Coaster(builder);
		WTHIT = new Wthit(builder);
		// Immersive Portals and the Portal Gun (feature_writeup/plan_portal_changes.md)
		IMMERSIVE_PORTALS = new ImmersivePortals(builder);
		PORTAL_GUN = new PortalGun(builder);
		// Corpse mod decay (feature_writeup/plan_corpses.md 3.1, rulings 1 to 4, 18 to 20, 23)
		CORPSES = new Corpses(builder);
		// misc-gameplay #5
		END_DEATH = new EndDeath(builder);
		WAYSTONES = new Waystones(builder);
		CLAIMS = new Claims(builder);
		// one icicle item for both icicles (plan_cold_sweat.md 2.8, FB-5)
		ICICLES = new Icicles(builder);
		// feature_writeup/perf.md 21
		DISTANT_HORIZONS = new DistantHorizons(builder);
		FOG = new Fog(builder);
		NAMES = new Names(builder);
		MOBS = new Mobs(builder);
		OFFHAND_MAP = new OffhandMap(builder);
		// enable keys of the vanilla-changing mixins (compat/MixinSwitches; publish_readiness.md PR-CP-04)
		MIXINS = new Mixins(builder);
		SPEC = builder.build();
	}

	private CompatConfig() {}

	/** Vanilla mobs ({@code mobs.SquidSize}). */
	public static final class Mobs {
		public final ForgeConfigSpec.DoubleValue squidScale;

		private Mobs(ForgeConfigSpec.Builder b) {
			b.comment("Vanilla mobs.").push("mobs");
			squidScale = b.comment(
					"Size of squid and glow squid, model and hitbox (1 = vanilla's 0.8 blocks). Same value on server and clients.",
					"A squid takes a new value when it is loaded again."
			).defineInRange("squidScale", 0.75, 0.25, 2.0);
			b.pop(); // mobs
		}
	}

	/** A map in the offhand ({@code mixin.OffhandMapMixin}). */
	public static final class OffhandMap {
		public final ForgeConfigSpec.BooleanValue steady;

		private OffhandMap(ForgeConfigSpec.Builder b) {
			b.comment("A map held in the offhand (client only).").push("offhand_map");
			steady = b.comment("It keeps still while you walk, turn, jump or take damage, and stays up while you row a boat.")
					.define("steady", true);
			b.pop(); // offhand_map
		}
	}

	/** Names of vanilla mobs ({@code client.SlimeNames}). */
	public static final class Names {
		public final ForgeConfigSpec.EnumValue<Slimes> slimes;

		/** CUBES: Slime Cube and Magma Cube. SLIMES: Slime and Magma Slime. */
		public enum Slimes { CUBES, SLIMES }

		private Names(ForgeConfigSpec.Builder b) {
			b.comment("Display names (client only).").push("names");
			slimes = b.comment(
					"CUBES: \"Slime Cube\" and \"Magma Cube\". SLIMES: \"Slime\" and \"Magma Slime\". Their spawn eggs, subtitles and",
					"Quark's Bucket of Slime follow. Press F3+T or restart after changing it."
			).defineEnum("slimes", Slimes.CUBES);
			b.pop(); // names
		}
	}

	/** Fog of the Nether and fog colors per biome ({@code fog.BiomeFog}). */
	public static final class Fog {
		public final ForgeConfigSpec.BooleanValue nether;
		public final ForgeConfigSpec.IntValue netherStart;
		public final ForgeConfigSpec.ConfigValue<List<? extends String>> netherStartBiomes;
		public final ForgeConfigSpec.IntValue netherEnd;
		public final ForgeConfigSpec.ConfigValue<List<? extends String>> colors;
		public final ForgeConfigSpec.IntValue endFarTerrain;

		private Fog(ForgeConfigSpec.Builder b) {
			b.comment("Fog (client only). What a Nether portal shows has its own distances, [immersive_portals.fog.nether].").push("fog");
			nether = b.comment(
					"Fog in the Nether at the distances below, with Distant Horizons too, which draws no distant terrain there.",
					"Off: the game's own fog. Takes effect at once."
			).define("nether", true);
			netherStart = b.comment(
					"Blocks from you where the Nether's fog starts (96 = 6 chunks). From there it thickens up to netherEnd. With a short",
					"render distance it starts at three quarters of the way there at the latest."
			).defineInRange("netherStart", 96, 0, 1024);
			netherStartBiomes = b.comment(
					"The same for single biomes, \"biome=blocks\" (64 = 4 chunks); it changes smoothly where two biomes meet."
			).defineListAllowEmpty(List.of("netherStartBiomes"), () -> List.of(
					"minecraft:basalt_deltas=64", "minecraft:soul_sand_valley=64"),
					com.SaintAlfonzo.creativecompat.fog.FogRules::isDistance);
			netherEnd = b.comment(
					"Blocks from you where it hides everything (128 = 8 chunks), or the render distance where that is nearer.",
					"0: always at the render distance."
			).defineInRange("netherEnd", 128, 0, 1024);
			colors = b.comment(
					"Fog color per biome, \"biome=RRGGBB\", in any dimension and through Immersive Portals. A biome not listed keeps",
					"its own. Empty: every biome keeps its own. Takes effect at once."
			).defineListAllowEmpty(List.of("colors"), () -> List.of(
					"minecraft:nether_wastes=5A0C08", "minecraft:basalt_deltas=000000", "minecraft:crimson_forest=C9552F",
					"minecraft:warped_forest=0C4F54", "minecraft:soul_sand_valley=4B3826"),
					com.SaintAlfonzo.creativecompat.fog.FogRules::isColor);
			endFarTerrain = b.comment(
					"Distant Horizons: chunks of distant terrain drawn in the End, instead of the player's own distance. Fog in",
					"the End's color closes at that edge. 0: Distant Horizons' own settings. Read when you enter the End."
			).defineInRange("endFarTerrain", 96, 0, 512);
			b.pop(); // fog
		}
	}

	/** Distant Horizons on a dedicated server ({@code compat.DhServerGeneration}, {@code compat.DhStoredTerrain}). */
	public static final class DistantHorizons {
		public final ForgeConfigSpec.BooleanValue serverGeneration;
		public final ForgeConfigSpec.ConfigValue<List<? extends String>> sendStoredTerrain;

		private DistantHorizons(ForgeConfigSpec.Builder b) {
			b.comment("Distant Horizons.").push("distant_horizons");
			serverGeneration = b.comment(
					"Dedicated servers only: may Distant Horizons generate distant terrain nobody has visited? False turns its",
					"generatorPlan off on the server and for the players on it; DistantHorizons.toml keeps its value, which",
					"singleplayer uses. Set true before /dh pregen. Read at server start."
			).define("serverGeneration", true);
			sendStoredTerrain = b.comment(
					"Dedicated servers only, while serverGeneration is false: dimensions whose stored distant terrain is sent to",
					"players, from /dh pregen or from players who were there. \"dimension=chunks\": up to that far from 0, 0;",
					"\"dimension\" alone: within the bounds of DistantHorizons.toml. Nothing is generated: what is not stored stays",
					"empty. A dimension not listed sends nothing. Read at server start."
			).defineListAllowEmpty(List.of("sendStoredTerrain"), () -> List.of("minecraft:the_end=96"),
					com.SaintAlfonzo.creativecompat.compat.StoredTerrainRules::isArea);
			b.pop();
		}
	}

	/**
	 * Immersive Weathering's and Frostbitten Backport's icicles from one item (FB-5, row {@code temperature #31}):
	 * {@code mixin.IwIciclePlaceMixin} and the WTHIT names in {@code compat.WthitIcicles}.
	 */
	public static final class Icicles {
		public final ForgeConfigSpec.DoubleValue sharedItemThinChance;
		public final ForgeConfigSpec.BooleanValue wthitNames;
		public final ForgeConfigSpec.DoubleValue weaponDamage;
		public final ForgeConfigSpec.IntValue weaponUses;
		public final ForgeConfigSpec.IntValue thickBaseMinLength;
		public final ForgeConfigSpec.DoubleValue thickBaseShare;

		private Icicles(ForgeConfigSpec.Builder b) {
			b.comment(
					"Immersive Weathering's icicle item places Immersive Weathering's thick icicle or Minecraft 26.4's thin",
					"one (Frostbitten Backport). A segment added to a column keeps that column's type."
			).push("icicles");
			sharedItemThinChance = b.comment("Chance a new icicle column is the thin (26.4) type. 0: always thick (Immersive Weathering's).")
					.defineInRange("sharedItemThinChance", 0.5, 0.0, 1.0);
			wthitNames = b.comment(
					"WTHIT: an icicle column of 1 or 2 is named 'Icicle'; from 3 on 'Thin Icicle' (26.4) or 'Thick Icicle'",
					"(Immersive Weathering)."
			).define("wthitNames", true);
			weaponDamage = b.comment("The icicle is a weapon (plan_cold_sweat.md 11.5): attack damage added in the main hand.")
					.defineInRange("weaponDamage", 2.5, 0.0, 20.0);
			weaponUses = b.comment("Hits an icicle takes before it breaks off the stack (a Frostbitten never wears it). 0: not damageable.",
					"Needs a restart.").defineInRange("weaponUses", 8, 0, 1000);
			thickBaseMinLength = b.comment("A thick icicle column shows the attached base (Frostbitten Backport's frosty collar at its",
					"support) only at this length and longer (the thin icicle's baseMinLength is 4).").defineInRange("thickBaseMinLength", 4, 1, 16);
			thickBaseShare = b.comment("Share of long enough thick icicle columns that show the base, picked by the column's first segment",
					"(plan_cold_sweat.md 11.6: 1/3).").defineInRange("thickBaseShare", 0.3333, 0.0, 1.0);
			b.pop(); // icicles
		}
	}

	/** Deaths in the End before the first dragon kill ({@code death.EndDeath}, misc-gameplay #5). Server side; read live. */
	public static final class EndDeath {
		public final ForgeConfigSpec.BooleanValue keepInventory;
		public final ForgeConfigSpec.BooleanValue message;

		private EndDeath(ForgeConfigSpec.Builder b) {
			b.comment("Dying in the End before the first Ender Dragon of the world is killed (server side).").push("end_death");
			keepInventory = b.comment("The player keeps the inventory, everything worn and the experience, as with the gamerule",
					"keepInventory, and respawns where they normally would.").define("keepInventory", true);
			message = b.comment("A line above the hotbar tells the player after such a respawn.").define("message", true);
			b.pop(); // end_death
		}
	}

	/** Waystones: breaking ({@code compat.WaystoneBreaking}) and the list ({@code mixin/WaystoneListHeightMixin}). Read live. */
	public static final class Waystones {
		public final ForgeConfigSpec.BooleanValue rightToolOnly;
		public final ForgeConfigSpec.DoubleValue listHeight;

		private Waystones(ForgeConfigSpec.Builder b) {
			b.comment("Waystones.").push("waystones");
			rightToolOnly = b.comment(
					"Waystones and sharestones do not break under a tool that would not drop them, so the waystone is not lost.",
					"Which tool does is up to the block tags (the pack: a diamond or netherite pickaxe). Creative mode is free",
					"of it. Same value on server and clients."
			).define("rightToolOnly", true);
			listHeight = b.comment(
					"Client only: the share of the screen's height the list of waystones may fill (Waystones: 0.6). A page never",
					"has fewer than 4."
			).defineInRange("listHeight", 0.85, 0.4, 1.0);
			b.pop(); // waystones
		}
	}

	/** FTB Chunks' claims on Xaero's World Map ({@code claims.FtbClaims}). Client side; read live. */
	public static final class Claims {
		public final ForgeConfigSpec.BooleanValue onXaerosMap;

		private Claims(ForgeConfigSpec.Builder b) {
			b.comment("Claimed chunks of FTB Chunks (client only; the server ignores this section).").push("claims");
			onXaerosMap = b.comment(
					"Xaero's World Map and minimap show claimed chunks in their team's color, and a right-click on the world map,",
					"or a drag with the right button, claims and unclaims them. Reopen the world after a change."
			).define("onXaerosMap", true);
			b.pop(); // claims
		}
	}

	/** Biome-tinted moss block and moss carpet ({@code block.MossTint}). Client side only. */
	public static final class Moss {
		public final ForgeConfigSpec.BooleanValue biomeTint;
		public final ForgeConfigSpec.DoubleValue tintStrength;
		public final ForgeConfigSpec.BooleanValue vineGrassColor;

		private Moss(ForgeConfigSpec.Builder b) {
			b.comment("Moss block, moss carpet and vine color (client only; the server ignores this section).").push("moss");

			biomeTint = b.comment(
					"On: moss block and moss carpet take the biome's grass color, like grass blocks.",
					"Off: vanilla's fixed green moss. Read when models load: press F3+T or restart after changing it."
			).define("biomeTint", true);

			tintStrength = b.comment(
					"How far moss follows the grass color. 1.0 = shifts as much as grass does from Lush Caves",
					"grass (where moss keeps its vanilla green); 0.0 = vanilla green everywhere. Chunks pick up",
					"a change when they re-render (F3+A)."
			).defineInRange("tintStrength", 1.0, 0.0, 1.0);

			vineGrassColor = b.comment(
					"On: vines take the biome's grass color, like moss. Off: vanilla's foliage color, like leaves. Chunks pick up",
					"a change when they re-render (F3+A)."
			).define("vineGrassColor", true);

			b.pop(); // moss
		}
	}

	/**
	 * Shears stop vines growing ({@code block.VineShearing}, {@code mixin/VineBlockShearMixin},
	 * {@code block.VineShearingClient}). The sheared state itself is always registered.
	 */
	public static final class VineShearing {
		public final ForgeConfigSpec.BooleanValue enabled;
		public final ForgeConfigSpec.BooleanValue cutBelow;
		public final ForgeConfigSpec.BooleanValue trimmedLook;

		private VineShearing(ForgeConfigSpec.Builder b) {
			b.comment(
					"Shears on a modded vine (Floral Enchantment's flower vines, Botania's solid vine) stop it growing,",
					"as Quark's Shear Vines does for the vanilla vine. Shears on the tip of a weeping, twisting or cave",
					"vine or kelp stop it growing longer (1.20's behavior)."
			).push("vine_shearing");

			enabled = b.comment("Shears stop vines growing. Off: shears do nothing to vines (vines already sheared stay so).")
					.define("enabled", true);
			cutBelow = b.comment("Shearing a modded vine also removes the same vine hanging below it, as Quark does.")
					.define("cutBelow", true);
			trimmedLook = b.comment(
					"Client: a sheared modded vine is drawn with its bottom trimmed, like Quark's cut vine. Read when",
					"models load: press F3+T or restart after changing it."
			).define("trimmedLook", true);

			b.pop(); // vine_shearing
		}
	}

	/** Quark monster boxes as vaults ({@code mobs.MonsterBoxVault}, feature_writeup/mob_block_tweaks.md section 2.9). */
	public static final class MonsterBox {
		public final ForgeConfigSpec.BooleanValue vaultMode;
		public final ForgeConfigSpec.IntValue cooldownTicks;
		public final ForgeConfigSpec.ConfigValue<String> rewardTable;
		public final ForgeConfigSpec.BooleanValue rewardSingleCount;
		public final ForgeConfigSpec.IntValue leashRange;
		public final ForgeConfigSpec.IntValue checkIntervalTicks;

		private MonsterBox(ForgeConfigSpec.Builder b) {
			b.comment("Quark monster boxes (server side).").push("monster_box");

			vaultMode = b.comment(
					"true: a box stays after it spawns its wave, ejects one reward when the wave is gone, then waits",
					"cooldownTicks before it can trigger again; it only breaks while sneaking, and Create drills skip it.",
					"false: Quark's own box (breaks itself after spawning)."
			).define("vaultMode", true);
			cooldownTicks = b.comment("Game ticks between the reward and the box re-arming (72000 = 1 hour).")
					.defineInRange("cooldownTicks", 72000, 20, Integer.MAX_VALUE);
			rewardTable = b.comment("Loot table rolled once for the reward; one stack of the result is ejected.")
					.define("rewardTable", "creativecompat:misc/monster_box_reward");
			rewardSingleCount = b.comment("true: the ejected stack is cut to 1 item; false: the stack as the table rolled it.")
					.define("rewardSingleCount", false);
			leashRange = b.comment("A wave mob farther than this many blocks from its box counts as gone.")
					.defineInRange("leashRange", 24, 4, 256);
			checkIntervalTicks = b.comment("Ticks between checks of an active box's wave.")
					.defineInRange("checkIntervalTicks", 20, 1, 200);

			b.pop(); // monster_box
		}
	}

	/**
	 * Which screens show TrashSlot's trash slot by default, read on the client by
	 * {@code compat.TrashSlotCompat}. TrashSlot itself only turns the slot on for the player
	 * inventory, crafting table and chests; everything else starts hidden until the player presses
	 * the toggle key. A screen listed here is switched on once per client (the first time it opens
	 * after being listed), so a player's later toggle still sticks.
	 */
	public static final class TrashSlot {
		/** Vanilla workstations, both inventories, chests and Sophisticated Backpacks. */
		public static final List<String> DEFAULT_SCREENS = List.of(
				"net.minecraft.client.gui.screens.inventory.InventoryScreen",
				"net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen",
				"net.minecraft.client.gui.screens.inventory.ContainerScreen",
				"net.minecraft.client.gui.screens.inventory.CraftingScreen",
				"net.minecraft.client.gui.screens.inventory.FurnaceScreen",
				"net.minecraft.client.gui.screens.inventory.BlastFurnaceScreen",
				"net.minecraft.client.gui.screens.inventory.SmokerScreen",
				"net.minecraft.client.gui.screens.inventory.AnvilScreen",
				"net.minecraft.client.gui.screens.inventory.SmithingScreen",
				"net.minecraft.client.gui.screens.inventory.GrindstoneScreen",
				"net.minecraft.client.gui.screens.inventory.StonecutterScreen",
				"net.minecraft.client.gui.screens.inventory.LoomScreen",
				"net.minecraft.client.gui.screens.inventory.CartographyTableScreen",
				"net.minecraft.client.gui.screens.inventory.EnchantmentScreen",
				"net.minecraft.client.gui.screens.inventory.BrewingStandScreen",
				"net.p3pp3rf1y.sophisticatedbackpacks.client.gui.BackpackScreen"
		);

		/**
		 * Starting spots that differ from TrashSlot's (under the panel's bottom-right corner).
		 * Creative: right edge, bottom, because the bottom-right spot is the Survival Inventory tab.
		 * Backpacks: anchored to the bottom-right corner itself, so the spot follows the panel at
		 * every backpack size.
		 */
		public static final List<String> DEFAULT_POSITIONS = List.of(
				"net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen|1.0|1.0|0|-28",
				"net.p3pp3rf1y.sophisticatedbackpacks.client.gui.BackpackScreen|1.0|1.0|-28|0"
		);

		public final ForgeConfigSpec.ConfigValue<List<? extends String>> enabledScreens;
		public final ForgeConfigSpec.BooleanValue allContainers;
		public final ForgeConfigSpec.ConfigValue<List<? extends String>> excludedScreens;
		public final ForgeConfigSpec.ConfigValue<List<? extends String>> positions;
		public final ForgeConfigSpec.BooleanValue splitBackpacksByTier;

		private TrashSlot(ForgeConfigSpec.Builder b) {
			b.comment(
					"TrashSlot defaults (client side). Screens are full Java class names; F3 can't show them,",
					"but TrashSlotSaveState.json in the game folder lists every screen opened so far."
			).push("trash_slot");

			enabledScreens = b.comment(
					"Screens that show the trash slot by default. Each one is switched on once per client, the",
					"first time it opens after being added here; pressing the toggle key afterwards still sticks."
			).defineList("enabledScreens", DEFAULT_SCREENS, o -> o instanceof String);

			allContainers = b.comment(
					"true: every other container screen (modded machines, storage, ...) also shows it by default,",
					"except the ones in excludedScreens. false: only enabledScreens do."
			).define("allContainers", false);

			excludedScreens = b.comment("Never switched on by allContainers.")
					.defineList("excludedScreens", List.of(
							"net.p3pp3rf1y.sophisticatedbackpacks.client.gui.BackpackSettingsScreen"
					), o -> o instanceof String);

			positions = b.comment(
					"Starting position for a screen the player hasn't opened yet: 'class|anchorX|anchorY|x|y'.",
					"The anchor is a fraction of the panel (0.5 = center, 1.0 = right/bottom edge) and x/y are",
					"pixels from it to the slot's top-left; the slot is 28x28. Screens not listed start under the",
					"panel's bottom-right corner. Dragging the slot in game overrides this."
			).defineList("positions", DEFAULT_POSITIONS, o -> o instanceof String);

			splitBackpacksByTier = b.comment(
					"true: each Sophisticated Backpacks tier (leather, copper, iron, gold, diamond, netherite)",
					"remembers its own trash slot position and on/off state. false: all backpacks share one."
			).define("splitBackpacksByTier", true);

			b.pop(); // trash_slot
		}
	}

	/**
	 * Pet cats with Domestication Innovation's Feather on a Stick ({@code cats.CatFeather}, feature_writeup/cozy_cats.md
	 * section 10). Server side; read live.
	 */
	public static final class Cats {
		public final ForgeConfigSpec.DoubleValue whiskerWanderDays;
		public final ForgeConfigSpec.DoubleValue whiskerFeatherChance;
		public final ForgeConfigSpec.BooleanValue featherHooksMobs;
		public final ForgeConfigSpec.BooleanValue hookHostile;
		public final ForgeConfigSpec.BooleanValue hookNeutralAndPassive;
		public final ForgeConfigSpec.BooleanValue hookPlayers;
		public final ForgeConfigSpec.IntValue buffSeconds;
		public final ForgeConfigSpec.IntValue buffLevel;
		public final ForgeConfigSpec.DoubleValue sleepShare;
		public final ForgeConfigSpec.IntValue itemPlaySeconds;

		private Cats(ForgeConfigSpec.Builder b) {
			b.comment("Pet cats and the Feather on a Stick (server side).").push("cats");

			sleepShare = b.comment(
					"Share of its idle time a tamed cat spends asleep, day or night (0: cats do not nap on their own).",
					"Cozy's Improved Cats cats with a home nap in their bed for this share."
			).defineInRange("sleepShare", 0.5, 0.0, 0.95);

			itemPlaySeconds = b.comment(
					"Seconds between two plays of a tamed cat with an item on the ground, on average (0: never). It knocks the",
					"item about or carries it 5 to 10 blocks. Only items of the tag creativecompat:cat_toys (wool, string, glass",
					"bottles, earth, sticks and twigs, saplings, flowers; add more there), never food, a thrown Yarn Ball, an item",
					"younger than 10 seconds or one of the tag creativecompat:cat_ignored, and only while the gamerule",
					"mobGriefing is on."
			).defineInRange("itemPlaySeconds", 180, 0, 86400);

			whiskerWanderDays = b.comment(
					"Days a tamed cat wanders on average before it drops a Cat Whisker (0: none from wandering). The same cat",
					"drops at most one a day."
			).defineInRange("whiskerWanderDays", 3.0, 0.0, 1000.0);
			whiskerFeatherChance = b.comment(
					"Chance of a Cat Whisker each time a cat plays with its owner's Feather on a Stick (one roll per cast)."
			).defineInRange("whiskerFeatherChance", 0.2, 0.0, 1.0);

			featherHooksMobs = b.comment(
					"true: a cast Feather on a Stick sticks to a mob it hits, like a fishing hook (reeling in lets go, no",
					"pull), and the caster's tamed cats nearby attack the hooked mob while it stays hooked. Sitting cats and",
					"Cozy's Improved Cats cats in Stay mode do not join. false: the feather passes through mobs (Domestication",
					"Innovation's own behavior)."
			).define("featherHooksMobs", true);
			hookHostile = b.comment("Hostile mobs (monsters that are not neutral) can be hooked.")
					.define("hookHostile", true);
			hookNeutralAndPassive = b.comment(
					"Peaceful and neutral mobs (animals, villagers, iron golems, wolves, endermen, zombified piglins, ...) can",
					"be hooked. The caster's own pets never can."
			).define("hookNeutralAndPassive", false);
			hookPlayers = b.comment(
					"Players other than the caster can be hooked, and the caster's cats attack them. Independent of the",
					"server's pvp setting."
			).define("hookPlayers", false);
			buffSeconds = b.comment(
					"A cat that lands an attack on a mob hooked by its owner's feather gets Strength, Resistance and",
					"Regeneration for this many seconds (0: no effects)."
			).defineInRange("buffSeconds", 10, 0, 600);
			buffLevel = b.comment("Level of those three effects (3 = III).")
					.defineInRange("buffLevel", 3, 1, 10);

			b.pop(); // cats
		}
	}

	/** The guard mode of pets ({@code pets.PetGuard}). Both sides read {@code guard}; the rest is server side. Read live. */
	public static final class Pets {
		public final ForgeConfigSpec.BooleanValue guard;
		public final ForgeConfigSpec.IntValue guardRadius;
		public final ForgeConfigSpec.IntValue guardLeash;
		public final ForgeConfigSpec.IntValue guardPostRange;
		public final ForgeConfigSpec.IntValue guardOwnerRange;
		public final ForgeConfigSpec.IntValue guardAloneRange;

		private Pets(ForgeConfigSpec.Builder b) {
			b.comment("Guard mode of pets that have slept in a pet bed. Cozy's Improved Cats cats have their own.").push("pets");
			guard = b.comment(
					"A click on a wandering pet makes it guard its bed. Pets of the entity type tag creativecompat:guard_pets",
					"attack hostile mobs there, all others mark them; both tell their owner. Same value on server and clients."
			).define("guard", true);
			guardRadius = b.comment("Blocks around its bed in which a guarding pet looks for hostile mobs and walks.")
					.defineInRange("guardRadius", 10, 4, 32);
			guardLeash = b.comment("Blocks from its bed at which a guarding pet lets a hostile mob go.")
					.defineInRange("guardLeash", 16, 4, 48);
			guardPostRange = b.comment("Blocks up to which a pet goes to its bed to guard; farther away it guards where it stands.")
					.defineInRange("guardPostRange", 32, 0, 128);
			guardOwnerRange = b.comment(
					"Blocks from the pet or its bed within which its owner must be for it to guard, Cozy's cats too. Farther",
					"away (or offline) it leaves its area alone until the owner is back. 0: guards without its owner."
			).defineInRange("guardOwnerRange", 32, 0, 256);
			guardAloneRange = b.comment("With its owner away, a pet that fights still attacks a hostile mob this close to itself, in blocks.")
					.defineInRange("guardAloneRange", 3, 0, 16);
			b.pop(); // pets
		}
	}

	/** Sharing an item or a mob in chat ({@code share.ShareChat}). Read live. */
	public static final class Share {
		public final ForgeConfigSpec.IntValue cooldownSeconds;
		public final ForgeConfigSpec.IntValue mobRange;

		private Share(ForgeConfigSpec.Builder b) {
			b.comment("The key that shares the item under the mouse, or the mob looked at, in chat (Shift + T by default).").push("share");
			cooldownSeconds = b.comment("Seconds between two shares of one player, items and mobs together (server side).")
					.defineInRange("cooldownSeconds", 5, 0, 3600);
			mobRange = b.comment("Blocks up to which a mob in view can be shared (both sides: the client picks, the server checks).")
					.defineInRange("mobRange", 16, 1, 64);
			b.pop(); // share
		}
	}

	/** The AFK test ({@code afk.AfkTests}, row misc-gameplay #11, D113). Server side; read every second. */
	public static final class Afk {
		public final ForgeConfigSpec.IntValue idleMinutes;
		public final ForgeConfigSpec.IntValue ignoreSeconds;
		public final ForgeConfigSpec.IntValue maxFailures;
		public final ForgeConfigSpec.BooleanValue unloadChunks;

		private Afk(ForgeConfigSpec.Builder b) {
			b.comment("The AFK test: a player idle this long gets a small item test. While it is open mobs leave them alone;",
					"ignored, the player is AFK: counted as asleep while somebody really sleeps, no experience orbs, no fishing catch.",
					"Creative and spectator players are not tested.").push("afk");
			idleMinutes = b.comment("Minutes without moving, looking or acting before the test. 0 = never.")
					.defineInRange("idleMinutes", 10, 0, 1440);
			ignoreSeconds = b.comment("Seconds the test may stay unanswered before the player counts as AFK.")
					.defineInRange("ignoreSeconds", 60, 5, 3600);
			maxFailures = b.comment("Wrong answers after which the player is let through.")
					.defineInRange("maxFailures", 5, 1, 100);
			unloadChunks = b.comment("While the test is open the chunks around the player unload (other players' and forced",
					"chunks stay); the player's own chunk stays loaded.").define("unloadChunks", true);
			b.pop(); // afk
		}
	}

	/**
	 * Golem farm cooldown ({@code mobs.GolemCooldown}, mixin {@code VillagerGolemCooldownMixin}; R2, plan_small_fixes_1116.md).
	 * Server side; read on each golem death and each villager summon check.
	 */
	public static final class Golems {
		public final ForgeConfigSpec.BooleanValue enabled;
		public final ForgeConfigSpec.IntValue deaths;
		public final ForgeConfigSpec.IntValue window;
		public final ForgeConfigSpec.IntValue cooldown;

		private Golems(ForgeConfigSpec.Builder b) {
			b.comment("Iron golem farm cooldown (server side). A village is its meeting point (bell) within 64 blocks.").push("golems");

			enabled = b.comment("When a village loses villager-summoned iron golems this fast, its villagers stop summoning for a while.",
					"Player-built golems neither count nor are affected.").define("enabled", true);
			deaths = b.comment("Golem deaths in one village that start the cooldown.").defineInRange("deaths", 5, 1, 1000);
			window = b.comment("Those deaths must fall within this many ticks (12000 = 10 minutes).").defineInRange("window", 12000, 1, 10_000_000);
			cooldown = b.comment("Ticks the village summons no golems (24000 = 20 minutes).").defineInRange("cooldown", 24000, 1, 10_000_000);

			b.pop(); // golems
		}

		public static boolean on() {
			return SPEC.isLoaded() && GOLEMS.enabled.get();
		}
	}

	/** Feathers of a killed chicken ({@code mobs.ChickenFeathers}; mob-and-block-tweaks #12). Server side. */
	public static final class Chickens {
		public final ForgeConfigSpec.BooleanValue featherBurst;
		public final ForgeConfigSpec.IntValue feathersMin;
		public final ForgeConfigSpec.IntValue feathersMax;

		private Chickens(ForgeConfigSpec.Builder b) {
			b.comment("Feathers of a killed grown chicken (server side).").push("chickens");
			featherBurst = b.comment("The feathers pop out one by one in separate directions with a soft poof. Off: the normal drop.")
					.define("featherBurst", true);
			feathersMin = b.comment("Fewest feathers.").defineInRange("feathersMin", 2, 0, 64);
			feathersMax = b.comment("Most feathers, before Looting (each level adds up to one).").defineInRange("feathersMax", 4, 0, 64);
			b.pop(); // chickens
		}

		public static boolean on() {
			return SPEC.isLoaded() && CHICKENS.featherBurst.get();
		}
	}

	/** Crows that rest on wires ({@code mobs.CrowWires}; new-blocks #3). Server side. */
	public static final class Crows {
		public final ForgeConfigSpec.BooleanValue wires;
		public final ForgeConfigSpec.IntValue wireInterval;
		public final ForgeConfigSpec.DoubleValue maxSlope;
		public final ForgeConfigSpec.DoubleValue chargedChance;

		private Crows(ForgeConfigSpec.Builder b) {
			b.comment("Alex's Mobs crows on Immersive Engineering wires, ropes and cables (server side).").push("crows");
			wires = b.comment("Crows fly to a wire near them and rest on it. Wires never shock a crow.").define("wires", true);
			wireInterval = b.comment("A free crow looks for a wire once in this many ticks on average.")
					.defineInRange("wireInterval", 600, 20, 72000);
			maxSlope = b.comment("Steepest wire a crow sits on: height over distance (0.6 is about 31 degrees).")
					.defineInRange("maxSlope", 0.6, 0.0, 10.0);
			chargedChance = b.comment("Share of the crows that show a made-up energy bar in WTHIT while they sit on a wire. 0 = none.",
					"No energy leaves the wire.").defineInRange("chargedChance", 0.05, 0.0, 1.0);
			b.pop(); // crows
		}
	}

	/** Splashes that Effective makes on flowing water ({@code client.FlowingSplash}; interface #38). Client side. */
	public static final class WaterSplash {
		public final ForgeConfigSpec.DoubleValue speed;

		private WaterSplash(ForgeConfigSpec.Builder b) {
			b.comment("Splash particles on flowing water (client side, needs Effective). Their number is Effective's own",
					"\"splash abundance\".").push("waterSplash");
			speed = b.comment("Their speed, as a part of the normal one. 1 = unchanged.").defineInRange("speed", 1.0 / 3.0, 0.0, 1.0);
			b.pop(); // waterSplash
		}
	}

	/** Dusts in Supplementaries jars ({@code compat.JarMixing}, feature_writeup/mixed_jars.md). */
	public static final class Jars {
		public final ForgeConfigSpec.IntValue dustsPerLayer;
		public final ForgeConfigSpec.IntValue glow;

		private Jars(ForgeConfigSpec.Builder b) {
			b.comment("Dusts in Supplementaries jars (client and server; read live).").push("jars");
			dustsPerLayer = b.comment(
					"Dusts (item tag creativecompat:jar_dusts) per layer of a jar. A jar has as many layers as",
					"Supplementaries' jar capacity (12), so 3 = 36 dusts in a full jar."
			).defineInRange("dustsPerLayer", 3, 1, 5);
			glow = b.comment(
					"Light level of a placed jar with a glowing item in it (item tag creativecompat:jar_glowing: redstone,",
					"glowstone, gunpowder). 0 = none. A placed jar takes a new value the next time its contents change."
			).defineInRange("glow", 4, 0, 15);
			b.pop(); // jars
		}
	}

	/**
	 * Immersive Paintings' Datapacks page entries for modded paintings, built from the installed jars
	 * ({@code paintings/PaintingPack}, feature_writeup/immersive_paintings.md). Read on each data load (world start,
	 * /reload); a changed list is rebuilt then.
	 */
	public static final class Paintings {
		public final ForgeConfigSpec.BooleanValue enabled;
		public final ForgeConfigSpec.ConfigValue<List<? extends String>> extraSources;

		private Paintings(ForgeConfigSpec.Builder b) {
			b.comment(
					"Immersive Paintings: every modded painting variant is offered on its Datapacks page, built from the",
					"art in the installed mod jars when the world's data loads (server side). Vanilla paintings come from",
					"the pack's own datapack, not from here."
			).push("paintings");

			enabled = b.comment("Build the modded paintings set.").define("enabled", true);
			extraSources = b.comment(
					"More places to read painting art from (assets/<mod>/textures/painting/<id>.png and the en_us lang),",
					"after the installed mods; a later entry wins for the same painting. Paths are relative to the game",
					"folder (or absolute). Each entry is a jar or zip (a painting mod, a resource pack that retextures",
					"paintings), a folder with assets/ in it, or a folder of jars and zips.",
					"Example: [\"resourcepacks/My Paintings.zip\", \"painting_jars\"]"
			).defineListAllowEmpty(List.of("extraSources"), List::of, o -> o instanceof String);

			b.pop(); // paintings
		}

		/** On, or true before the config loads. */
		public static boolean enabled() {
			return !SPEC.isLoaded() || PAINTINGS.enabled.get();
		}

		/** The extra sources, or none before the config loads. */
		public static List<String> extraSources() {
			if (!SPEC.isLoaded()) return List.of();
			return PAINTINGS.extraSources.get().stream().map(String::valueOf).toList();
		}
	}

	/** Rules on Ore Excavation's {@code /undo_excavation} ([[excavation.VeinUndo]]). */
	public static final class VeinUndo {
		public final ForgeConfigSpec.IntValue cooldownSeconds;
		public final ForgeConfigSpec.BooleanValue denyBlockEntities;

		private VeinUndo(ForgeConfigSpec.Builder b) {
			b.comment(
					"Ore Excavation's /undo_excavation. An undo is refused when the vein mine broke a block in",
					"#creativecompat:vein_undo_denied (ores, storage blocks, budding blocks, spawners, ancient",
					"debris; filled by KubeJS). Server side."
			).push("vein_undo");

			cooldownSeconds = b.comment("Seconds a player waits after a successful undo before the next one. 0 = none.")
					.defineInRange("cooldownSeconds", 5, 0, 3600);

			denyBlockEntities = b.comment(
					"Also refuse when the vein mine broke a block with a block entity (chests, furnaces...).",
					"A restored chest keeps its unrolled loot table, so mine-and-undo would reroll structure loot."
			).define("denyBlockEntities", true);

			b.pop();
		}
	}

	/**
	 * Dials for {@code compat.jei.CraftableFirstRecipeLayoutList}, a backport of JEI 19's
	 * "Show craftable recipes first" sorting to JEI 11.8.1 (port notes:
	 * feature_writeup/jei_craftable_first_port.md), and for {@code compat.jei.PackIngredientOrder}, the pack's
	 * order of the ingredient list (feature_writeup/jei_ordering.md). Client-side only; a server ignores it.
	 */
	public static final class Jei {
		public final ForgeConfigSpec.BooleanValue craftableFirst;
		public final ForgeConfigSpec.BooleanValue packOrder;
		public final ForgeConfigSpec.BooleanValue orderReport;
		public final ForgeConfigSpec.ConfigValue<List<? extends String>> pagesOff;
		public final ForgeConfigSpec.EnumValue<FluidScale> fluidAmountScale;
		public final ForgeConfigSpec.BooleanValue searchCache;
		public final ForgeConfigSpec.ConfigValue<List<? extends String>> modShortcuts;
		public final ForgeConfigSpec.IntValue effectTextHeight;
		public final ForgeConfigSpec.ConfigValue<List<? extends String>> collapsedEffects;

		/** How JEI tanks turn a fluid amount into a fill height ({@code mixin.JeiFluidTankScaleMixin}). */
		public enum FluidScale { LOG, SQRT, LINEAR }

		private Jei(ForgeConfigSpec.Builder b) {
			b.comment("JEI recipe screen tweaks (client side).").push("jei");

			craftableFirst = b.comment(
					"When the recipe screen is opened over a screen that can take recipe transfers (crafting table,",
					"inventory, modded crafting GUIs), list the recipes whose + button is enabled first. The rest follow,",
					"most-complete first (the share of inputs you already have). Other screens keep JEI's own order.",
					"Takes effect the next time a recipe lookup opens."
			).define("craftableFirst", true);

			packOrder = b.comment(
					"Order JEI's ingredient list by the pack's definition (kubejs/startup_scripts/jei/order.js) and its",
					"creativecompat:jei/... tags: by section, items with their fluids and multiblocks, then each section's own",
					"order. An ingredient no section names goes to its mod's section; one without that keeps JEI's own order",
					"([sorting] in config/jei/jei-client.ini) after the placed ones. Off: JEI's own order only.",
					"Takes effect the next time JEI starts (rejoin or /reload). Default off (JEI's order); the pack sets true."
			).define("packOrder", false);

			orderReport = b.comment(
					"Write kubejs/exported/jei_order.json at every JEI start: every item, fluid, effect and multiblock with",
					"its place in the pack order and whether JEI shows it (shown / hidden by the pack / hidden by a mod /",
					"hidden in JEI's edit mode / never in JEI), plus problems in the definition. Render it with",
					"python3 tools/jei_order_report.py. Off by default: it takes a moment and a few MB."
			).define("orderReport", false);

			pagesOff = b.comment(
					"Grouped recipe pages to leave off. A mod that gathers a kind of recipe on a page of its own",
					"(seasoning crafts, can crafts, potion buckets, tipped arrows) gives the page an id and asks this list",
					"first; a page listed here is not added and its recipes stay on the pages their mods put them on.",
					"Ids in this pack: seasoning, cans, potion_buckets, tipped_arrows. Empty: every page is shown.",
					"Takes effect the next time JEI starts (rejoin or /reload)."
			).defineListAllowEmpty(List.of("pagesOff"), List::of, o -> o instanceof String s && s.matches("[a-z0-9_]+"));

			fluidAmountScale = b.comment(
					"How full a fluid looks in JEI tanks (every mod's recipe pages and the pack's own) for its amount.",
					"LOG: small amounts stay visible and 250, 1000 and 8000 mB look different. SQRT: a milder curve.",
					"LINEAR: JEI's own (fill = amount / tank size, so small amounts are a sliver).",
					"Takes effect at once."
			).defineEnum("fluidAmountScale", FluidScale.LOG);

			searchCache = b.comment(
					"Keep JEI's tooltip search text (#) and colors (^) in config/creativecompat/jei_search_cache.gz, so a join",
					"does not ask every item again. Made again after a change to mods, resource packs, scripts, configs, the",
					"language or the tooltip setting; the texts are also checked a few per tick after each join. Tooltips on",
					"screen are never taken from it. false deletes the file at the next JEI start."
			).define("searchCache", true);

			modShortcuts = b.comment(
					"Short words for the mod search: \"word=entry, entry\" makes @word show the items of every entry. An entry is a",
					"mod id or mod:item, with * for any text, or @word for another line's entries. A shortcut replaces the search",
					"for a mod with that word in its name. Takes effect the next time JEI starts (rejoin or /reload)."
			).defineListAllowEmpty(List.of("modShortcuts"), () -> List.of(
					"mca=mca",
					"create=create, create_*, createaddition, createappliedkinetics, createdeco, createframed, creategbd, creategoggles, "
							+ "copycats, railways, powergrid, vintageimprovements, design_decor, bellsandwhistles, interiors, extendedgears, "
							+ "sliceanddice, compressedcreativity, cccbridge, littlecontraptions, nocubescreateexp",
					"ie=immersiveengineering, immersivepetroleum, immersiveposts, more_immersive_wires, controlengineering, "
							+ "engineersdecor, tmted",
					"pc=pneumaticcraft, compressedcreativity",
					"storage=storagedrawers, sophisticatedbackpacks, enderstorage, ae2, fulleng, prettypipes, ppfluids, trashcans, "
							+ "create_vibrant_vaults, storagedelight, brickhopper, minecraft:*chest, minecraft:barrel, minecraft:*hopper, "
							+ "minecraft:*shulker_box, minecraft:*chest_minecart, minecraft:hopper_minecart, quark:*chest, quark:crate, "
							+ "supplementaries:sack, supplementaries:safe, everythingcopper:*hopper, farmersdelight:*cabinet, "
							+ "create:item_vault, immersiveengineering:*crate",
					"redstone=projectred_*, gates, computercraft, advancedperipherals, minecraft:redstone*, minecraft:repeater, "
							+ "minecraft:comparator, minecraft:*piston, minecraft:observer, minecraft:dispenser, minecraft:dropper, "
							+ "minecraft:*hopper, minecraft:lever, minecraft:daylight_detector, minecraft:target, minecraft:tripwire_hook, "
							+ "minecraft:note_block, minecraft:*_button, minecraft:*_pressure_plate, minecraft:sculk_sensor, "
							+ "quark:redstone_randomizer, quark:ender_watcher, supplementaries:cog_block, create:*redstone*",
					"engineering=@create, @ie, @pc, creativeengineering, creativeoxidation, projectred_*, gates, computercraft, "
							+ "advancedperipherals, ae2, fulleng, prettypipes, ppfluids, littlelogistics"),
					ModShortcuts::isLine);

			effectTextHeight = b.comment(
					"Just Enough Effect Descriptions: pixels for the text and the item slots on an effect's page (the mod: 90).",
					"The page grows by the same amount; a longer text still goes on to the next page.",
					"Takes effect the next time JEI starts (rejoin or /reload)."
			).defineInRange("effectTextHeight", 135, 90, 240);

			collapsedEffects = b.comment(
					"Effects whose page shows one slot that cycles through everything that gives the effect, not up to 14 slots.",
					"Takes effect the next time JEI starts (rejoin or /reload)."
			).defineListAllowEmpty(List.of("collapsedEffects"), () -> List.of("hostiledelight:dioxide", "hostiledelight:collapsing"),
					o -> o instanceof String s && s.contains(":"));

			b.pop(); // jei
		}

		/** False when {@code pagesOff} lists this grouped recipe page id. */
		public boolean pageOn(String id) {
			return !pagesOff.get().contains(id);
		}
	}

	/**
	 * Dials for {@code compat.guititle.TitlePlaques}: stretches a GUI resource pack's title plaque
	 * (Engineers GUIs) to fit long container titles. Client-side only; a server ignores it.
	 */
	public static final class GuiTitle {
		public final ForgeConfigSpec.BooleanValue stretchPlaque;
		public final ForgeConfigSpec.BooleanValue logOverflow;

		private GuiTitle(ForgeConfigSpec.Builder b) {
			b.comment("Container title plaques from GUI resource packs (client side).").push("gui_title");

			stretchPlaque = b.comment(
					"When a container title is wider than the plaque the resource pack painted behind it, stretch the",
					"plaque to fit. Titles wider than the whole GUI are cut short with \"...\". Only screens that draw",
					"their title the vanilla way (chests, barrels, shulker boxes, hoppers, horses, dispensers, furnaces)."
			).define("stretchPlaque", true);

			logOverflow = b.comment(
					"Record every title that needed a stretch in kubejs/exported/gui_title_overflow.json",
					"(screen class, texture, title and widths; kept across sessions). A developer report: off by default."
			).define("logOverflow", false);

			b.pop(); // gui_title
		}
	}

	/**
	 * Dials for {@code mixin/ToastFilterMixin}: drops whole families of toasts before they reach the
	 * toast queue. Client-side only; a server ignores it. Covers every player, unlike Rubidium Extra's
	 * own toggles (config/sodium-extra-options.json is a player file the deploy doesn't ship).
	 */
	public static final class Toasts {
		public final ForgeConfigSpec.BooleanValue tutorial;
		public final ForgeConfigSpec.BooleanValue advancement;

		private Toasts(ForgeConfigSpec.Builder b) {
			b.comment("Pop-up toasts in the top-right corner (client side).").push("toasts");

			tutorial = b.comment(
					"Show tutorial toasts: vanilla's (move, find a tree, punch, craft planks, open inventory,",
					"social interactions, bundles), Exposure's camera/lightroom hints and Fairy Lights' Clippy",
					"balloons. Takes effect for the next toast. Default on (vanilla); the pack sets false."
			).define("tutorial", true);

			advancement = b.comment(
					"Show advancement toasts (vanilla's \"Advancement Made!\" and Patchouli's book-unlocked toast).",
					"Only matters while [advancements] enabled is on. Default on (vanilla); the pack sets false."
			).define("advancement", true);

			b.pop(); // toasts
		}
	}

	/** Screen look (client side): {@code mixin/ScreenBackgroundDimMixin}. */
	public static final class Screens {
		public final ForgeConfigSpec.BooleanValue dimWorldBehindScreens;
		public final ForgeConfigSpec.BooleanValue hideLightmansButtons;
		public final ForgeConfigSpec.BooleanValue curiosCosmeticButtons;
		public final ForgeConfigSpec.BooleanValue backpackArrows;

		private Screens(ForgeConfigSpec.Builder b) {
			b.comment("Screen look (client side).").push("screens");

			dimWorldBehindScreens = b.comment(
					"On: vanilla's dark overlay over the world behind the inventory and other container screens.",
					"Off: the world stays undimmed. Menus outside a world (title screen) are unchanged.",
					"Takes effect the next time a screen draws."
			).define("dimWorldBehindScreens", true);
			hideLightmansButtons = b.comment(
					"Take Lightman's Currency's Team Manager and notification buttons off the survival and creative",
					"inventory. The Team Manager opens with its key (Alt+T); notifications are still written to the chat."
			).define("hideLightmansButtons", true);
			curiosCosmeticButtons = b.comment(
					"The Curios screen has a Cosmetic Armor button and the Cosmetic Armor screen a Curios button."
			).define("curiosCosmeticButtons", true);
			backpackArrows = b.comment(
					"Arrows beside the hotbar of an open Sophisticated Backpacks backpack step through the carried ones."
			).define("backpackArrows", true);

			b.pop(); // screens
		}
	}

	/**
	 * Item tooltip dials (client side; a server ignores them): {@code mixin/ScreenTooltipTopMixin} and
	 * {@code compat/CuriosSlotTooltip} (feature_writeup/tooltips.md 3).
	 */
	public static final class Tooltips {
		public final ForgeConfigSpec.BooleanValue keepTopOnScreen;
		public final ForgeConfigSpec.BooleanValue smeltsItems;

		private Tooltips(ForgeConfigSpec.Builder b) {
			b.comment("Item tooltips (client side).").push("tooltips");

			keepTopOnScreen = b.comment(
					"A tooltip taller than the screen starts at the top and runs off the bottom (vanilla keeps the",
					"bottom on screen and cuts off the name). Takes effect on the next frame."
			).define("keepTopOnScreen", true);

			smeltsItems = b.comment("\"Smelts 8 items\" on everything a furnace burns. Takes effect at once.").define("smeltsItems", true);

			b.pop(); // tooltips
		}
	}

	/**
	 * Brewin' and Chewin' coaster (the port) extras: {@code compat.WthitCoaster}. Which items go on a coaster is the
	 * port's own {@code [coaster] taggedItemsOnly} in brewinandchewin-common.toml; feature_writeup/alcohol.md 12.
	 */
	public static final class Coaster {
		public final ForgeConfigSpec.BooleanValue wthit;

		private Coaster(ForgeConfigSpec.Builder b) {
			b.comment("Brewin' and Chewin' coasters (client side).").push("coaster");

			wthit = b.comment(
					"WTHIT lines on a coaster: 'Coaster: 3 / 4' ('(put away)' once the coaster itself was taken",
					"back) and one line per item on it, in the order they went on."
			).define("wthit", true);

			b.pop(); // coaster
		}
	}

	/**
	 * The pack's WTHIT lines that have no feature section of their own (client side, display only):
	 * {@code compat.WthitBlockModelIcon}, {@code compat.WthitHolderContents}, {@code compat.WthitHive},
	 * {@code compat.WthitStateLines}, {@code compat.WthitCampfire}, {@code compat.WthitSheetmetalTank},
	 * {@code compat.WthitKitchenStation}, {@code compat.WthitSheared}, {@code compat.WthitSilkTouch},
	 * {@code compat.WthitCropSeasons}, {@code compat.WthitOperatorBlocks}. Every change to WTHIT's overlay has a switch here.
	 * feature_writeup/wthit_lines.md. Each is also a WTHIT plugin toggle (config/waila/plugin_toggle.json5).
	 */
	public static final class Wthit {
		public final ForgeConfigSpec.ConfigValue<List<? extends String>> goggleLines;
		public final ForgeConfigSpec.ConfigValue<List<? extends String>> goggleBars;
		public final ForgeConfigSpec.ConfigValue<List<? extends String>> goggleMods;
		public final ForgeConfigSpec.BooleanValue iconBlockModel;
		public final ForgeConfigSpec.BooleanValue iconForgePick;
		public final ForgeConfigSpec.BooleanValue iconSubstitutes;
		public final ForgeConfigSpec.ConfigValue<List<? extends String>> iconExclude;
		public final ForgeConfigSpec.ConfigValue<List<? extends String>> iconItems;
		public final ForgeConfigSpec.BooleanValue holderContents;
		public final ForgeConfigSpec.BooleanValue potContents;
		public final ForgeConfigSpec.BooleanValue holderPotionEffects;
		public final ForgeConfigSpec.BooleanValue holderSingleName;
		public final ForgeConfigSpec.BooleanValue hiveBees;
		public final ForgeConfigSpec.BooleanValue hiveBeesOnTop;
		public final ForgeConfigSpec.BooleanValue hiveHoneyMax;
		public final ForgeConfigSpec.BooleanValue stateLines;
		public final Map<String, ForgeConfigSpec.BooleanValue> stateLine = new java.util.LinkedHashMap<>();
		public final ForgeConfigSpec.BooleanValue campfireBurn;
		public final ForgeConfigSpec.BooleanValue campfireRain;
		public final ForgeConfigSpec.BooleanValue sheetmetalTank;
		public final ForgeConfigSpec.BooleanValue kitchenStation;
		public final ForgeConfigSpec.BooleanValue remainderBuffer;
		public final ForgeConfigSpec.BooleanValue sheared;
		public final ForgeConfigSpec.BooleanValue silkTouch;
		public final ForgeConfigSpec.BooleanValue silkTouchShowFalse;
		public final ForgeConfigSpec.BooleanValue operatorBlocks;
		public final ForgeConfigSpec.ConfigValue<List<? extends String>> operatorBlockList;
		public final ForgeConfigSpec.IntValue operatorBlockLevel;

		private Wthit(ForgeConfigSpec.Builder b) {
			b.comment("WTHIT look-at overlay lines (client side). See feature_writeup/wthit_lines.md.").push("wthit");

			goggleLines = b.comment(
					"WTHIT plugins whose lines on blocks show only while you wear goggles (Create's, or anything Create counts as",
					"goggles). config/waila/plugin_toggle.json5 names every plugin. Empty = none."
			).defineListAllowEmpty(List.of("goggleLines"), () -> List.of("creativeengineering:electrified", "creativecompat:kitchen_station"),
					com.SaintAlfonzo.creativecompat.compat.GoggleRules::isId);
			goggleBars = b.comment(
					"WTHIT's own bars that need goggles on the blocks of goggleMods: energy, fluid, progress, item. Empty = none."
			).defineListAllowEmpty(List.of("goggleBars"), () -> List.of("energy", "progress"),
					o -> List.of("energy", "fluid", "progress", "item").contains(o));
			goggleMods = b.comment(
					"The engineering mods, for goggleBars: mod ids, with * for any text."
			).defineListAllowEmpty(List.of("goggleMods"), () -> List.of(
					"create", "create_*", "createaddition", "createappliedkinetics", "creategbd", "sliceanddice", "compressedcreativity",
					"cccbridge", "railways", "powergrid", "vintageimprovements", "creativeengineering", "creativeoxidation",
					"immersiveengineering", "immersivepetroleum", "immersiveposts", "more_immersive_wires", "controlengineering",
					"engineersdecor", "tmted", "pneumaticcraft", "projectred_*", "computercraft", "advancedperipherals", "ae2", "fulleng",
					"appbot", "appliedcooking", "prettypipes", "ppfluids", "littlelogistics"),
					o -> o instanceof String);

			iconBlockModel = b.comment(
					"Block model icons: a block with no item (or whose item draws as the purple/black missing model)",
					"shows its own block model in WTHIT's icon slot. Off = WTHIT's empty icon, Display Delight included."
			).define("iconBlockModel", true);

			iconForgePick = b.comment(
					"Block model icons: before drawing the model, ask Forge's hit-aware pick block (what middle-click",
					"gives), so a block holding several things shows the part looked at (Supplementaries' skull pile)."
			).define("iconForgePick", true);

			iconSubstitutes = b.comment("Block model icons: use the iconItems list below.").define("iconSubstitutes", true);

			iconExclude = b.comment(
					"Block model icons: when the looked-at block has no item, or its item draws as the purple/black",
					"missing model, WTHIT's icon slot shows the block's own model instead. Blocks listed here keep",
					"WTHIT's normal icon. Entries: a namespace ('create') or a block id ('create:belt').",
					"/cdevdumpicons + tools/wthit_icon_audit.py list every block the icon applies to."
			).defineListAllowEmpty(List.of("iconExclude"), () -> List.of(), o -> o instanceof String s && !s.isBlank());

			iconItems = b.comment(
					"Block model icons: an item to show for a block that has none and draws no model of its own",
					"(block-entity rendered). Entries 'block=item'. D&D's powered flywheel is Create's flywheel."
			).defineListAllowEmpty(List.of("iconItems"), () -> List.of("create_dd:powered_flywheel=create:flywheel"),
					o -> o instanceof String s && s.contains("="));

			holderContents = b.comment(
					"Supplementaries jars, goblets and cages: 'Contents: Honey (6 / 12)' (fluid in bottles, with the",
					"jar's capacity; a goblet just 'Water'), 'Contents: Cookie (5 / 12)', or the mob inside."
			).define("holderContents", true);

			potContents = b.comment(
					"Flower pots, flower boxes and planter boxes: 'Contains: Poppy' (every plant inside, a box's plants",
					"in slot order, '2 Poppy' for a double); a Twigs silt pot 'Rooted Dirt: Yes / No'. A Beautify hanging",
					"pot standing on the ground is named 'Rich Pot'."
			).define("potContents", true);

			holderPotionEffects = b.comment(
					"Under a potion in a jar or goblet, one line per effect with its strength and length, as the",
					"potion's own tooltip shows them ('Instant Health II', 'Regeneration (0:45)')."
			).define("holderPotionEffects", true);

			holderSingleName = b.comment(
					"A one-bottle holder (goblet) shows just the fluid ('Contents: Water'). Off = 'Water (1 / 1)'."
			).define("holderSingleName", true);

			hiveBees = b.comment(
					"Beehives and bee nests: 'Bees: 2 / 3'. The count comes from the server (WTHIT and the pack's",
					"mod on both sides); without it the line is left out."
			).define("hiveBees", true);

			hiveBeesOnTop = b.comment(
					"The Bees line takes the place of WTHIT's occupant-names line ('2 Bee') and sits above Honey Level.",
					"Off = WTHIT's names line stays and Bees goes at the end."
			).define("hiveBeesOnTop", true);

			hiveHoneyMax = b.comment(
					"Beehives and bee nests: WTHIT's 'Honey Level: 3' becomes 'Honey Level: 3 / 5'. Still follows",
					"WTHIT's own 'Show Beehive Honey Level' option."
			).define("hiveHoneyMax", true);

			stateLines = b.comment(
					"Numbers kept in block state: 'Servings: 3 / 4' (feasts), 'Slices: 5 / 7' (cakes, pies), 'Eggs' and",
					"'Hatching' (nests, turtle eggs), 'Level' (cauldrons WTHIT has no fluid bar for), anchor charges,",
					"sea pickles. Rules in assets/creativecompat/state_lines.json (override from kubejs/assets)."
			).define("stateLines", true);
			b.comment("One switch per state line (a label added by an overriding state_lines.json is always on).").push("state_lines");
			for (String[] line : new String[][] {
					{"servings", "'Servings: 3 / 4' (feasts, Rustic Delight pancakes)"},
					{"slices", "'Slices: 5 / 7' (cakes, pies, Brewin' cheese wheels and pizza)"},
					{"eggs", "'Eggs: 3 / 6' (nests, turtle eggs)"},
					{"hatch", "'Hatching: 1 / 2' (turtle, crocodile, terrapin eggs)"},
					{"level", "'Level: 2 / 3' (cauldrons)"},
					{"charges", "'Charges: 2 / 4' (respawn anchor)"},
					{"pickles", "'Pickles: 3 / 4' (sea pickles)"}}) {
				stateLine.put(line[0], b.comment(line[1]).define(line[0], true));
			}
			b.pop(); // state_lines

			campfireBurn = b.comment(
					"Lit campfires: Unlit Campfire's burn line ('Burns forever' / 'Burn time: 42s'). Server data."
			).define("campfireBurn", true);

			campfireRain = b.comment(
					"Lit plain campfires: the pack's rain rule ('Rain: Puts it out', 'Going out in 6s', 'Safe (fuel",
					"block below)'). Server data."
			).define("campfireRain", true);

			sheetmetalTank = b.comment(
					"IE sheetmetal tanks: the tank's fluid bar on every part, not only the two fluid ports. Server side."
			).define("sheetmetalTank", true);

			kitchenStation = b.comment(
					"Applied Cooking's ME Kitchen Station: online / offline and the security terminal it is tied to."
			).define("kitchenStation", true);

			remainderBuffer = b.comment(
					"FD cooking pot, Farmer's Respite kettle and oven: 'Holding: 3 Glass Bottle, 1 Bucket' for the two",
					"leftover slots, and 'Waiting: leftover slots full' while a craft waits for room ([cooking] stallWhenFull)."
			).define("remainderBuffer", true);

			sheared = b.comment(
					"Grass-like blocks cut with shears (fertile=false: grass, mycelium, lush grass, grass slabs):",
					"'Sheared, prevents spreading and converting to dirt'. Sheared vines ([vine_shearing]) and Vinery's",
					"sterilized jungle grape vine: 'Sheared, stops growing'. Weeping, twisting and cave vine and kelp",
					"tips and Immersive Weathering ivy at their last age: 'Stopped growing'."
			).define("sheared", true);

			silkTouch = b.comment(
					"'Silk Touch Required' line: True (green) when nothing drops without Silk Touch, Drops Differently",
					"(yellow) when something else drops (block tags creativecommon:wthit/needs_silk_touch and",
					"wthit/silk_touch_differs, from tools/gen_silk_touch_blocks.py). Hidden while the main-hand tool has Silk Touch."
			).define("silkTouch", true);
			silkTouchShowFalse = b.comment(
					"Also show 'Silk Touch Required: False' (red) on every other block. Off by default."
			).define("silkTouchShowFalse", false);

			// cropSeasons, cropOutOfSeason: creativeatmosphere-common.toml [wthit] (Creative Atmosphere)

			operatorBlocks = b.comment(
					"WTHIT's blacklist hides barriers, structure voids and light blocks from everyone. With this on, players",
					"with operatorBlockLevel see the blocks in operatorBlockList; everyone else still sees through them."
			).define("operatorBlocks", true);

			operatorBlockList = b.comment("Blocks shown to operators only (block ids).")
					.defineListAllowEmpty(List.of("operatorBlockList"),
							() -> List.of("minecraft:barrier", "minecraft:structure_void", "minecraft:light"),
							o -> o instanceof String s && !s.isBlank());

			operatorBlockLevel = b.comment(
					"Permission level that sees them: 2 = operators who can use /give and command blocks (also single",
					"player with cheats on), 4 = server owners only, 0 = every player."
			).defineInRange("operatorBlockLevel", 2, 0, 4);

			b.pop(); // wthit
		}
	}

	/**
	 * Immersive Portals rendering (client side; feature_writeup/plan_portal_changes.md 2 and 4). Mirror limits are read
	 * by mixin/IPPortalRenderLimitsMixin through portals/PortalLimits, the fog by mixin/IPPortalFogMixin through
	 * portals/PortalFog. Read every frame.
	 */
	public static final class ImmersivePortals {
		public final ForgeConfigSpec.IntValue mirrorRenderDistance;
		public final ForgeConfigSpec.IntValue mirrorMaxBounces;
		public final ForgeConfigSpec.IntValue mirrorViewDistance;
		public final ForgeConfigSpec.IntValue portalGunViewDistance;
		public final ForgeConfigSpec.IntValue netherViewDistance;
		public final ForgeConfigSpec.BooleanValue netherPortalView;
		public final Fog nether;
		public final Fog portalGun;
		public final Fog mirror;

		private ImmersivePortals(ForgeConfigSpec.Builder b) {
			b.comment("Immersive Portals rendering (client side).").push("immersive_portals");

			mirrorRenderDistance = b.comment(
					"Mirrors farther than this many blocks from the camera are not rendered through and show their",
					"glass. 0 = no limit."
			).defineInRange("mirrorRenderDistance", 12, 0, 512);
			mirrorMaxBounces = b.comment(
					"Reflections drawn inside reflections when every portal in the chain is a mirror. Immersive",
					"Portals' own maxPortalLayer still caps every portal (and stays the cap for gun portals)."
			).defineInRange("mirrorMaxBounces", 4, 1, 16);
			mirrorViewDistance = b.comment(
					"Blocks of world drawn inside a mirror, rounded up to whole chunks (a hard cut; the mirror fog",
					"below fades it instead). 0 = the normal render distance."
			).defineInRange("mirrorViewDistance", 32, 0, 512);
			portalGunViewDistance = b.comment(
					"Blocks of world drawn through a Portal Gun portal, rounded up to whole chunks (a hard cut; the",
					"portalGun fog below fades it). 0 = the normal render distance."
			).defineInRange("portalGunViewDistance", 32, 0, 512);
			netherViewDistance = b.comment(
					"Blocks of world drawn through a Nether portal, rounded up to whole chunks (a hard cut; the nether",
					"fog below fades it). Immersive Portals loads the far side to its indirectLoadingRadiusCap (2 chunks",
					"in this pack). 0 = the normal render distance."
			).defineInRange("netherViewDistance", 32, 0, 512);
			netherPortalView = b.comment(
					"Nether portals show the world on the other side. false = a closed purple portal with the End",
					"portal's stars behind the sheet: nothing is drawn through it, clicks do not reach through, and",
					"the server loads less of the far side for this player. Walking through stays seamless. For",
					"slower computers; Portal Gun portals and mirrors are not affected."
			).define("netherPortalView", true);

			b.comment(
					"Fog drawn while looking through a portal, per portal type. Distances are blocks past the portal",
					"plane: clear up to start, full fog at end. enabled = false keeps the normal fog. Keep nether.end at",
					"netherViewDistance, portalGun.end at portalGunViewDistance and mirror.end at mirrorViewDistance,",
					"where the world seen through stops."
			).push("fog");
			nether = new Fog(b, "nether", "Nether portals.", true, 8, 32);
			portalGun = new Fog(b, "portalGun", "Portal Gun portals.", true, 16, 32);
			mirror = new Fog(b, "mirror", "Mirrors.", true, 16, 32);
			b.pop(); // fog

			b.pop(); // immersive_portals
		}

		public static final class Fog {
			public final ForgeConfigSpec.BooleanValue enabled;
			public final ForgeConfigSpec.IntValue start;
			public final ForgeConfigSpec.IntValue end;

			private Fog(ForgeConfigSpec.Builder b, String name, String what, boolean on, int start, int end) {
				b.comment(what).push(name);
				enabled = b.define("enabled", on);
				this.start = b.comment("Blocks past the portal plane where the fog starts.").defineInRange("start", start, 0, 1024);
				this.end = b.comment("Blocks past the portal plane where the fog is full (kept above start).")
						.defineInRange("end", end, 1, 1024);
				b.pop();
			}
		}
	}

	/**
	 * Portal Gun portals (feature_writeup/plan_portal_changes.md 3 and 3.1). opaquePortals is client side
	 * (mixin/IPPortalRenderLimitsMixin, mixin/PortalGunRendererOpaqueMixin); despawn is server side
	 * (portalgun/PortalGunDissolve).
	 */
	public static final class PortalGun {
		public final ForgeConfigSpec.BooleanValue opaquePortals;
		public final ForgeConfigSpec.IntValue despawnDistance;
		public final ForgeConfigSpec.IntValue heartbeatSeconds;

		private PortalGun(ForgeConfigSpec.Builder b) {
			b.comment("Portal Gun portals.").push("portalgun");

			opaquePortals = b.comment(
					"Client side. Gun portals are not rendered through: each shows a flat disc in its color. Walking",
					"through still works."
			).define("opaquePortals", false);
			despawnDistance = b.comment(
					"Server side. A gun portal dissolves when its owner is farther than this many blocks from it",
					"(checked every heartbeat). Portals also dissolve when the owner logs out or changes dimension.",
					"0 = no distance limit."
			).defineInRange("despawnDistance", 128, 0, 100000);
			heartbeatSeconds = b.comment(
					"Server side. Seconds between a gun portal's distance checks."
			).defineInRange("heartbeatSeconds", 10, 1, 600);

			b.pop(); // portalgun
		}
	}

	/**
	 * Corpse mod decay ({@code corpse.CorpseDecay}, mixin {@code CorpseDecayMixin}; feature_writeup/plan_corpses.md 3.1).
	 * Replaces the Corpse mod's loaded-tick clock ({@code [corpse] skeleton_time} and {@code [corpse.despawn] time} in
	 * corpse-server.toml are ignored while {@code enabled} is on; {@code force_time} still applies, on world time).
	 * Server side; read on each corpse check (once a second).
	 */
	public static final class Corpses {
		public final ForgeConfigSpec.BooleanValue enabled;
		public final ForgeConfigSpec.IntValue skeletonTime;
		public final ForgeConfigSpec.IntValue emptySkeletonTime;
		public final ForgeConfigSpec.IntValue emptyDespawnTime;
		public final ForgeConfigSpec.IntValue hitsPerStage;
		public final ForgeConfigSpec.IntValue netherSkeletonTime;
		public final ForgeConfigSpec.IntValue netherWitherTime;
		public final ForgeConfigSpec.IntValue netherEmptySkeletonTime;
		public final ForgeConfigSpec.IntValue netherEmptyWitherTime;
		public final ForgeConfigSpec.ConfigValue<List<? extends String>> netherDimensions;
		public final ForgeConfigSpec.ConfigValue<List<? extends String>> noDecayDimensions;
		public final ForgeConfigSpec.BooleanValue followContents;
		public final ForgeConfigSpec.BooleanValue skeletonsSink;
		public final ForgeConfigSpec.DoubleValue sinkSpeed;
		public final ForgeConfigSpec.BooleanValue sectionedScreen;
		public final ForgeConfigSpec.IntValue curioCap;
		public final ForgeConfigSpec.IntValue frozenRiseTime;
		public final ForgeConfigSpec.BooleanValue debugCurios;

		private Corpses(ForgeConfigSpec.Builder b) {
			b.comment("Corpse mod decay on world time (server side). Times are in ticks (20 = 1 second, 24000 = 1 in-game day)",
					"and count while the corpse's chunk is unloaded too (caught up when it loads).").push("corpses");

			enabled = b.comment("Use these rules instead of the Corpse mod's own skeleton_time and despawn time.").define("enabled", true);
			skeletonTime = b.comment("A corpse that still holds items turns into a skeleton this long after death (168000 = 7 days).")
					.defineInRange("skeletonTime", 168000, 0, Integer.MAX_VALUE);
			emptySkeletonTime = b.comment("An emptied corpse turns into a skeleton this long after it became empty (600 = 30 s).")
					.defineInRange("emptySkeletonTime", 600, 0, Integer.MAX_VALUE);
			emptyDespawnTime = b.comment("An emptied corpse is removed this long after it became empty, in every dimension (6000 = 5 min).",
					"Putting items back in resets it.").defineInRange("emptyDespawnTime", 6000, 0, Integer.MAX_VALUE);
			hitsPerStage = b.comment("Hits by a player that turn an empty corpse into a skeleton, and as many again that break the skeleton.",
					"It never drops anything. 0 = corpses cannot be hit.").defineInRange("hitsPerStage", 2, 0, 100);
			netherSkeletonTime = b.comment("Nether: a corpse that still holds items turns into a skeleton this long after death (24000 = 1 day).")
					.defineInRange("netherSkeletonTime", 24000, 0, Integer.MAX_VALUE);
			netherWitherTime = b.comment("Nether: it turns into a wither skeleton this long after it became a skeleton (24000 = 1 day).",
					"It never despawns while it holds items.").defineInRange("netherWitherTime", 24000, 0, Integer.MAX_VALUE);
			netherEmptySkeletonTime = b.comment("Nether: an emptied corpse turns into a skeleton this long after it became empty (300 = 15 s).")
					.defineInRange("netherEmptySkeletonTime", 300, 0, Integer.MAX_VALUE);
			netherEmptyWitherTime = b.comment("Nether: an emptied skeleton withers this long after it became a skeleton (600 = 30 s).")
					.defineInRange("netherEmptyWitherTime", 600, 0, Integer.MAX_VALUE);
			netherDimensions = b.comment("Dimensions that use the Nether rules.")
					.defineList("netherDimensions", List.of("minecraft:the_nether"), o -> o instanceof String);
			noDecayDimensions = b.comment("Dimensions where corpses never turn into skeletons (they keep the player model until removed).")
					.defineList("noDecayDimensions", List.of("minecraft:the_end"), o -> o instanceof String);
			followContents = b.comment("The corpse and its skeleton show only the armor and held items still inside it.")
					.define("followContents", true);
			skeletonsSink = b.comment("Skeleton corpses (player, ancient and remains) sink in water and lava instead of floating up.",
					"Corpses that still show the player model keep the Corpse mod's floating.").define("skeletonsSink", true);
			sinkSpeed = b.comment("Top sinking speed of a skeleton corpse in water or lava, in blocks per tick (0.1 = 2 blocks a second).")
					.defineInRange("sinkSpeed", 0.1, 0.01, 2.0);
			sectionedScreen = b.comment("The corpse screen shows cosmetic armor in 4 slots on its top row and curios in a panel left of the",
					"window, each item where it was worn, instead of on the Additional Items pages.").define("sectionedScreen", true);
			curioCap = b.comment("Curio slots on the corpse screen (columns of 12). Curios past this count stay on the Additional Items pages.",
					"Synced to clients through the corpse, so only the server's value counts.").defineInRange("curioCap", 24, 0, 48);
			frozenRiseTime = b.comment("Frozen corpses (snow drifts): ticks after one is fully looted before it rises as a stray or a",
					"Frostbitten (1200 = 1 minute). Putting an item back resets it. Applies whether or not enabled is on.")
					.defineInRange("frozenRiseTime", 1200, 0, Integer.MAX_VALUE);
			debugCurios = b.comment("Log every curio at death, in the corpse and when it is put back on, to trace a lost or doubled item.")
					.define("debugCurios", false);

			b.pop(); // corpses
		}

		public static boolean on() {
			return SPEC.isLoaded() && CORPSES.enabled.get();
		}
	}

	/**
	 * {@code [mixins]}: one enable key per mixin that changes vanilla with no mod to gate it ({@code compat.MixinSwitches}).
	 * Declared here so Forge writes them; the mixin plugin reads the file itself at start, so a change needs a restart.
	 */
	public static final class Mixins {
		public final Map<String, ForgeConfigSpec.BooleanValue> enabled = new java.util.LinkedHashMap<>();

		private Mixins(ForgeConfigSpec.Builder b) {
			b.comment("Changes to vanilla that need no other mod, one switch each (all on by default).",
					"Read at game start: restart the game after changing one.").push("mixins");
			com.SaintAlfonzo.creativecompat.compat.MixinSwitches.MIXINS.forEach((mixin, comment) ->
					enabled.put(mixin, b.comment(comment).define(com.SaintAlfonzo.creativecompat.compat.MixinSwitches.key(mixin), true)));
			b.pop(); // mixins
		}
	}
}
