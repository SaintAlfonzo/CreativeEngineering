package com.SaintAlfonzo.creativedelight;

import com.mojang.logging.LogUtils;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.loading.FMLPaths;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Creative Delight's config, {@code config/creativedelight-common.toml} (creative_delight.md 8.1):
 * <ul>
 * <li>{@code [members]}: one switch per nested member, default on; off makes CD's scripts skip that member's rows
 * ({@code global.CD.on(id)}), the member's own data stays. The base members ({@link #BASE_MEMBERS}, Farmer's
 * Delight) get no switch: every other member needs them, so they are always on.</li>
 * <li>{@code [compartments]}: one switch per optional Java compartment folded into CD's own jar (plan_cb_publish.md 3b,
 * M8): {@code cookingforblockheads} and {@code incubation}, default on. Read raw at construction and by the mixin plugin
 * ({@code compat.Compartments}), so a change needs a restart. Off: as if the mod were absent (no blocks, mixins, packs or
 * script rows). {@code [cookingforblockheads]} and {@code [incubation]} hold their settings (were
 * blockheads_additions-common.toml and incubation_additions-common.toml, carried over once).</li>
 * <li>{@code [qol]}: one switch per QoL feature of section 8 ({@link #QOL}), default on; scripts read it through
 * {@code global.CD.qol(id)}, Java through {@link #qol}.</li>
 * <li>{@code [worldgen]}: one switch per worldgen system CD owns ({@link #WORLDGEN}, creative_delight.md 24), default on;
 * scripts read it through {@code global.CD.worldgen(id)}, Java through {@link #worldgen}.</li>
 * <li>{@code [display]}, {@code [vintage]}, {@code [salt]}: the settings of the Display Delight and Vintage Delight ports and of Salt, one section per
 * member (plan_creative_delight.md R3, B1). Defined here, read by the member through its shared
 * {@code CdSettings} by path; the ports' old files are read once ({@link #MEMBER_FILES}) and renamed.</li>
 * </ul>
 * The {@code integrations} and {@code swappers} sections of 8.1 are added with the first feature that uses them.
 *
 * Scripts read it through {@code global.CD} (kubejs_startup/creativedelight/cd_core.js). COMMON configs load after
 * mod construction, so a startup script must read it inside an event callback, not at top level; before the file
 * is loaded every switch reads as its default.
 */
public final class CDConfig {

	/** Mod ids of the nested members, from creativedelight_members.txt (generated from bundle_members). */
	public static final List<String> MEMBERS = readMembers();

	/** Members every other member depends on: no switch, always on while loaded. */
	public static final List<String> BASE_MEMBERS = List.of("farmersdelight");

	/** QoL switch ids (creative_delight.md 8). QoL-3 ({@code foodTypes}) gets its key when it moves. */
	public static final String REMAINDER_BUFFER = "remainderBuffer";
	public static final String PLACEABLE_TOOLTIPS = "placeableTooltips";
	public static final String FOOD_TYPE_TOOLTIP = "foodTypeTooltip";
	public static final String COMPOST = "compost";
	public static final String MANUAL_ONLY_ROUTES = "manualOnlyRoutes";
	public static final String WTHIT_CROP_LINE = "wthitCropLine";
	public static final String JEI_INFO_PAGES = "jeiInfoPages";
	public static final String COOKWARE_PICKUP = "cookwarePickup";
	public static final String COOKWARE_KEEP_CONTENTS = "cookwareKeepContents";

	/** Worldgen switch ids (creative_delight.md 24). */
	public static final String WILD_CROPS = "wildCrops";

	/** This config's file, and Creative Common's old file, the source of the sections carried over (see MOVED_SECTIONS). */
	public static final String FILE = "creativedelight-common.toml";
	public static final String OLD_FILE = "creativeengineering-common.toml";

	/**
	 * Sections carried over from creativeengineering-common.toml (creative_delight.md 34) on the first boot,
	 * and checked for the leftover WARN. {@code perf} carries only {@code troughMissCooldownTicks}: Forge drops the other old keys
	 * when it corrects this file.
	 */
	public static final List<String> MOVED_SECTIONS = List.of("crop_growth", "dandelion_maturing", "crop_drops", "stem_fruit",
			"canning", "cooking", "perf");

	/**
	 * Carried from {@link #COMPAT_FILE} first, then from {@link #OLD_FILE} for a pack that skipped 1.2.00 (where Compat
	 * first held it).
	 */
	public static final String COMPAT_FILE = "creativecompat-common.toml";
	public static final List<String> COMPAT_SECTIONS = List.of("campfire");

	/**
	 * Sections that moved here from Creative Common in the wave 2 carve (plan_wave2_publish.md W2-8): carried once from
	 * {@link #COMMON_FILE} (carry when this file is new, merge when it exists); Creative Common drops them from its own
	 * file when Forge corrects it.
	 */
	public static final String COMMON_FILE = "creativecommon-common.toml";
	public static final List<String> COMMON_SECTIONS = List.of("bees", "brain_freeze");

	public static final ForgeConfigSpec SPEC;
	public static final CropGrowth CROP_GROWTH;
	public static final CropDrops CROP_DROPS;
	public static final StemFruit STEM_FRUIT;
	public static final DandelionMaturing DANDELION_MATURING;
	public static final Cooking COOKING;
	public static final Canning CANNING;
	public static final Perf PERF;
	public static final Food FOOD;
	public static final Campfire CAMPFIRE;
	public static final Lamp LAMP;
	/** {@code [worldgen] wildCropCanopyProofHeightmap} (crops.CanopyProofHeightmap, plan_post_scratch_1115 E2). */
	public static final ForgeConfigSpec.BooleanValue WILD_CROP_CANOPY_PROOF;
	public static final Cfb CFB;
	public static final Bees BEES;
	public static final BrainFreezeConfig BRAIN_FREEZE;
	public static final CowMilkConfig COW_MILK;
	public static final ShippingBin SHIPPING_BIN;
	public static final RabbitTrap RABBIT_TRAP;
	public static final FruitTreeGrowth FRUIT_TREES;
	public static final Incubation INCUBATION;
	private static final Map<String, ForgeConfigSpec.BooleanValue> MEMBER_SWITCHES = new LinkedHashMap<>();
	private static final Map<String, ForgeConfigSpec.BooleanValue> QOL = new LinkedHashMap<>();
	private static final Map<String, ForgeConfigSpec.BooleanValue> FATS = new LinkedHashMap<>();
	public static final String FAT_BLUBBER = "blubber";
	public static final String FAT_WHALE_OIL = "whaleOil";
	public static final String FAT_ANIMAL_FAT_OIL = "animalFatOil";
	public static final String FAT_SEED_OIL = "seedOil";
	public static final String FAT_FISH_OIL = "fishOil";
	private static final Map<String, ForgeConfigSpec.BooleanValue> WORLDGEN = new LinkedHashMap<>();

	static {
		ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
		b.comment("One switch per Creative Delight member. Off: Creative Delight's scripts skip that member's recipe,",
				"tag and loot rows (the member's own data is untouched). Server scripts re-read it on /reload.").push("members");
		for (String id : MEMBERS) {
			if (BASE_MEMBERS.contains(id)) continue;
			MEMBER_SWITCHES.put(id, b.define(id, true));
		}
		b.pop();

		b.comment("One switch per optional Creative Delight compartment (Java, assets and data folded into this jar).",
				"Each works only with its mod installed; off = as if that mod were absent: no blocks, no changes to it,",
				"no recipes or loot. Read at startup: restart to apply. Old saves keep the blocks only while it is on.").push("compartments");
		b.comment("Cooking for Blockheads additions: wood spice racks, tool racks and fruit baskets, kitchen corner storage,",
				"oven fuel and smoking, the full-height fridge, counter-top placement. Needs Cooking for Blockheads and Balm.")
				.define(com.SaintAlfonzo.creativedelight.compat.Compartments.CFB, true);
		b.comment("Incubation additions: emu nests (Alex's Mobs), duck and goose nests and egg crates (Untitled Duck Mod),",
				"the goose golden egg (with Vintage Delight). Needs Incubation.")
				.define(com.SaintAlfonzo.creativedelight.compat.Compartments.INCUBATION, true);
		b.pop();

		b.comment("One switch per Creative Delight QoL feature (feature_writeup/creative_delight.md 8). Off: that feature",
				"is skipped entirely. Startup and Java parts need a restart, server scripts re-read on /reload, client",
				"scripts on F3+T.").push("qol");
		qolSwitch(b, REMAINDER_BUFFER, "QoL-1: ingredient leftovers (bottles, bowls, buckets) stay in the Farmer's Delight cooking",
				"pot and the Farmer's Respite kettle (two take-only slots). Off: they are thrown out as in the original mods.",
				"The stall and recycle dials are [cooking] below; the oven is its own block there.");
		qolSwitch(b, PLACEABLE_TOOLTIPS, "QoL-2: the 'Placeable' / 'Placeable on plate' tooltip lines, in place of the mods' own.");
		qolSwitch(b, FOOD_TYPE_TOOLTIP, "The food type line on foods: 'Feast', 'Sweets', 'Fruit' and so on.");
		qolSwitch(b, COMPOST, "QoL-4: Creative Delight's composter chances for member foods. Off: those foods fall to the pack's",
				"compost rules.");
		qolSwitch(b, MANUAL_ONLY_ROUTES, "QoL-5: grid meals on cooked food re-made as manual-only crafts, heatless routes for pot",
				"meals, tortilla wraps (Veggies, Vintage and Fungi Delight). Off: the mods' own recipes stay.");
		qolSwitch(b, WTHIT_CROP_LINE, "QoL-6: the WTHIT 'Growth' line for plants WTHIT doesn't cover (only with WTHIT).",
				"Dials: [crop_growth] below.");
		qolSwitch(b, JEI_INFO_PAGES, "QoL-6: JEI information pages for member mechanics (only with JEI).");
		qolSwitch(b, COOKWARE_PICKUP, "QoL-7: sneak right-click with an empty hand picks up a cooking pot, copper pot, kettle or",
				"skillet (#creativedelight:cookware_pickup) into the hand, as if broken; sneak left-click toggles the handle.",
				"Off: sneak right-click toggles the handle as in the original mods.");
		qolSwitch(b, COOKWARE_KEEP_CONTENTS, "QoL-8: a cooking pot, copper pot or kettle broken by a player (or picked up, QoL-7) keeps",
				"its ingredients, meal and output in the item, restored when placed; the leftover slots drop. Off: everything but",
				"the meal drops, as in the original mods (QoL-7 pickup then empties the station into the inventory).");
		b.pop();

		b.comment("Fats and oils (TODO dishes/ingredients #10, plan_food_batch_1119.md wave D): one switch per part. Scripts",
				"read them on /reload. Off: that part's recipes, drops and tags are not added (the items stay registered).").push("fats");
		FATS.put(FAT_BLUBBER, b.comment("Blubber: dropped by the Alex's Mobs cachalot whale, cut into animal fat, soap fat.")
				.define(FAT_BLUBBER, true));
		FATS.put(FAT_WHALE_OIL, b.comment("Whale oil: boiled from blubber in a cauldron over heat, its fluid a lubricant, soap fat.")
				.define(FAT_WHALE_OIL, true));
		FATS.put(FAT_ANIMAL_FAT_OIL, b.comment("Animal fat cooks into cooking oil (in place of Delightful's animal oil bottle).")
				.define(FAT_ANIMAL_FAT_OIL, true));
		FATS.put(FAT_SEED_OIL, b.comment("Any standard seed (#forge:seeds) makes cooking oil; seed oil fluid fills cooking oil bottles.")
				.define(FAT_SEED_OIL, true));
		FATS.put(FAT_FISH_OIL, b.comment("Alex's Mobs fish oil counts as cooking oil; any raw fish cooks down to fish oil.")
				.define(FAT_FISH_OIL, true));
		b.pop();

		b.comment("One switch per Creative Delight worldgen system (feature_writeup/creative_delight.md 24). Rejoin the world",
				"to apply; only chunks generated afterwards change.").push("worldgen");
		WORLDGEN.put(WILD_CROPS, b.comment("Which biomes each wild crop and fruit tree spawns in (_worldgen/wild_crops.json).",
				"Off: every crop as its mod ships it.").define(WILD_CROPS, true));
		WILD_CROP_CANOPY_PROOF = b.comment("Wild crop patches in #creativedelight:canopy_proof (placed features) that look for the",
				"surface with MOTION_BLOCKING look with MOTION_BLOCKING_NO_LEAVES instead, so a patch under a forest or jungle",
				"canopy lands on the ground, not on the leaves (plan_post_scratch_1115 C4, E2). Rejoin the world to apply;",
				"only chunks generated afterwards change.").define("wildCropCanopyProofHeightmap", false);
		b.pop();
		defineMemberSettings(b);
		// Sections carried over from creativeengineering-common.toml (creative_delight.md 34), with its keys, comments
		// and defaults, in its order; ConfigRename carries the player's values over on the first boot.
		CROP_GROWTH = new CropGrowth(b);
		DANDELION_MATURING = new DandelionMaturing(b);
		CROP_DROPS = new CropDrops(b);
		STEM_FRUIT = new StemFruit(b);
		CANNING = new Canning(b);
		COOKING = new Cooking(b);
		PERF = new Perf(b);
		FOOD = new Food(b);
		CAMPFIRE = new Campfire(b);
		LAMP = new Lamp(b);
		CFB = new Cfb(b);
		INCUBATION = new Incubation(b);
		// [bees]: from creativecommon-common.toml (wave 2 carve, COMMON_SECTIONS)
		BEES = new Bees(b);
		// [brain_freeze]: from creativecommon-common.toml (COMMON_SECTIONS)
		BRAIN_FREEZE = new BrainFreezeConfig(b);
		COW_MILK = new CowMilkConfig(b);
		SHIPPING_BIN = new ShippingBin(b);
		RABBIT_TRAP = new RabbitTrap(b);
		FRUIT_TREES = new FruitTreeGrowth(b);
		SPEC = b.build();
		com.SaintAlfonzo.creativedelight.compat.SaltConfigBridge.bind(SPEC);
	}

	private CDConfig() {}

	/** Lines of creativeengineering-common.toml that hold the carried-over sections or the key. */
	private static final Pattern OLD_KEY = Pattern.compile(
			"^\\s*(\\[(?:crop_growth|dandelion_maturing|crop_drops|stem_fruit|canning|cooking)(?:\\.[a-z_.]+)?\\]|troughMissCooldownTicks\\s*=)",
			Pattern.MULTILINE);

	/**
	 * When no carry-over ran (this file already had the sections, or Creative Common's file had none), Forge drops the old
	 * sections from Creative Common's file on its next correction, so an edited value left there is lost: say which ones were
	 * still there. Runs at construction, before Forge loads and corrects the COMMON configs.
	 */
	public static void warnOldKeys() {
		Path old = FMLPaths.CONFIGDIR.get().resolve(OLD_FILE);
		if (!Files.isRegularFile(old)) return;
		String text;
		try {
			text = Files.readString(old, StandardCharsets.UTF_8);
		} catch (IOException e) {
			return;
		}
		List<String> found = new ArrayList<>();
		Matcher m = OLD_KEY.matcher(text);
		while (m.find()) found.add(m.group(1).trim());
		if (found.isEmpty()) return;
		LogUtils.getLogger().warn("[creativedelight] config/{} still has entries that moved to config/{}: {}. "
				+ "Creative Delight reads only its own file; copy any edited value over (Creative Common drops these from its file).",
				OLD_FILE, FILE, found);
	}

	/**
	 * Old config files of members whose settings are keys here (plan_creative_delight.md A6): file -> {old path -> new path},
	 * a new path starting with {@code !} takes the old value inverted (the "Disable..." keys became positive switches).
	 * Read once by {@code compat.MemberConfigMove} at construction, then the old file is renamed to {@code <file>.moved}.
	 */
	public static final Map<String, Map<String, String>> MEMBER_FILES = Map.of(
			"displaydelight-common.toml", Map.of(
					"Features.Display-Message", "display.placeMessage",
					"Features.Disable-Vanila-Food-Placement", "!display.vanillaFoodPlacement",
					"Features.Disable-Eating-Animation-Fix", "!display.eatingAnimationFix",
					"Features.SilkTouchDropFoodBlock", "display.silkTouchDropsFoodBlock",
					"Features.DisableCreativeTabItems", "!display.creativeTabItems",
					"Features.DisablePlaceAllInteratction", "!display.placeAll",
					"Features.DisableTakeAllInteratction", "!display.takeAll",
					"Features.DisableHidePlateInteratction", "!display.axeHidesPlates",
					"Features.DisablePutPlateInteratction", "!display.platesPutBack"),
			// The two compartments folded in at M8 (plan_cb_publish.md 3b): their member files, every key.
			"blockheads_additions-common.toml", Map.of(
					"kitchen.cuttingBoardOffsetX", "cookingforblockheads.cuttingBoardOffsetX",
					"kitchen.cuttingBoardOffsetY", "cookingforblockheads.cuttingBoardOffsetY",
					"kitchen.cuttingBoardOffsetZ", "cookingforblockheads.cuttingBoardOffsetZ",
					"kitchen.plateOffsetX", "cookingforblockheads.plateOffsetX",
					"kitchen.plateOffsetY", "cookingforblockheads.plateOffsetY",
					"kitchen.plateOffsetZ", "cookingforblockheads.plateOffsetZ"),
			"incubation_additions-common.toml", Map.of(
					"goose.goldenEggChance", "incubation.goldenEggChance"),
			"vintagedelight-common.toml", Map.of(
					"worldgen.magicVineConvertsDirtToLushGrass", "vintage.worldgen.magicVineConvertsDirtToLushGrass",
					"pickling_jar.remainderBuffer", "vintage.pickling_jar.remainderBuffer",
					"pickling_jar.stallWhenFull", "vintage.pickling_jar.stallWhenFull"),
			// Salt's COMMON file (salt.md 6 S10): every key, same section and name under [salt] (compat.SaltConfigBridge).
			"salt-common.toml", under("salt",
					"Salting.SaltingNutrition", "Salting.SaltingSaturationModifier", "Salting.SaltingFoodValues",
					"Dissolving.SaltDissolvingEnabled", "Dissolving.SaltDissolvingChance",
					"Dissolving.SaltDissolvesIntoSourceBlocks", "Dissolving.SaltDissolvingInRain",
					"Dissolving.SaltDissolvingInRainChance",
					"Melting.SaltItemMeltingEnabled", "Melting.SaltBlockMeltingEnabled", "Melting.SaltBlockMeltingChance",
					"Melting.SaltMeltingPlaceWater",
					"Evaporation.EvaporationEnabled", "Evaporation.EvaporationChance",
					"GrowingSaltClusters.SaltClusterGrowingEnabled", "GrowingSaltClusters.SaltClusterGrowingChance",
					"RockSalt.RockSaltSize", "RockSalt.RockSaltClusterChance",
					"VillagerTrades.ButcherSaltTradesEnabled"));

	/** {old path -> section.old path} for a file moved whole into one section. */
	private static Map<String, String> under(String section, String... paths) {
		Map<String, String> m = new java.util.LinkedHashMap<>();
		for (String p : paths) m.put(p, section + "." + p);
		return java.util.Collections.unmodifiableMap(m);
	}

	/** The member sections (R3): keys the ports read by path (their CdSettings); names must match those reads. */
	private static void defineMemberSettings(ForgeConfigSpec.Builder b) {
		b.comment("Display Delight (Creative Delight): placing food on the floor and on plates. Was displaydelight-common.toml",
				"(its [Features] values are carried over once). Changes apply at once.").push("display");
		b.comment("A chat message when a food cannot be placed.").define("placeMessage", true);
		b.comment("Mushroom stew, rabbit stew and beetroot soup can be placed. Off if that clashes with another mod.")
				.define("vanillaFoodPlacement", true);
		b.comment("Skip the eating animation while plating some foods. Off if foods can't be eaten or plated.")
				.define("eatingAnimationFix", true);
		b.comment("A placed food broken with Silk Touch drops the food block item.").define("silkTouchDropsFoodBlock", true);
		b.comment("Display Delight's items in its creative tab (and so in JEI's list).").define("creativeTabItems", true);
		b.comment("Shift right-click places all held items at once.").define("placeAll", true);
		b.comment("Shift right-click takes all items at once.").define("takeAll", true);
		b.comment("Right-click with an axe hides a food's plate.").define("axeHidesPlates", true);
		b.comment("Right-click with a plate puts a hidden plate back.").define("platesPutBack", true);
		b.pop();

		b.comment("Vintage Delight (Creative Delight). Was vintagedelight-common.toml (its values are carried over once).")
				.push("vintage");
		b.push("worldgen");
		b.comment("Magic vine trees turn nearby dirt-like blocks into lush grass while they generate.")
				.define("magicVineConvertsDirtToLushGrass", true);
		b.pop();
		b.push("pickling_jar");
		b.comment("Keep ingredient leftovers (glass bottles, bowls, buckets) in the Pickling Jar's leftover slot instead of",
				"throwing them out.").define("remainderBuffer", true);
		b.comment("With remainderBuffer on, the jar waits instead of pickling when a batch's leftovers would not fit.",
				"Off pickles anyway and throws what does not fit.").define("stallWhenFull", true);
		b.comment("Ticks a leftover the jar throws out (remainderBuffer off, or the slot full) waits before it leaves the jar.",
				"0 throws it on the same tick as the batch.").defineInRange("overflowEjectDelayTicks", 20, 0, 1200);
		b.pop();
		b.pop();

		// [salt]: Salt's own keys, defined by the Salt member's Configuration (salt.md 6 S10).
		com.SaintAlfonzo.creativedelight.compat.SaltConfigBridge.define(b);
	}

	private static void qolSwitch(ForgeConfigSpec.Builder b, String id, String... comment) {
		QOL.put(id, b.comment(comment).define(id, true));
	}

	/** True if QoL switch {@code id} is on (or the config is not loaded yet); false for an unknown id. */
	public static boolean qol(String id) {
		ForgeConfigSpec.BooleanValue v = QOL.get(id);
		if (v == null) return false;
		return !SPEC.isLoaded() || v.get();
	}

	/** True if fats switch {@code id} is on (or the config is not loaded yet); false for an unknown id. */
	public static boolean fats(String id) {
		ForgeConfigSpec.BooleanValue v = FATS.get(id);
		if (v == null) return false;
		return !SPEC.isLoaded() || v.get();
	}

	/** True if worldgen switch {@code id} is on (or the config is not loaded yet); false for an unknown id. */
	public static boolean worldgen(String id) {
		ForgeConfigSpec.BooleanValue v = WORLDGEN.get(id);
		if (v == null) return false;
		return !SPEC.isLoaded() || v.get();
	}

	/** True if {@code id} names one of the optional compartments ({@code cookingforblockheads}, {@code incubation}). */
	public static boolean isCompartment(String id) {
		return com.SaintAlfonzo.creativedelight.compat.Compartments.isCompartment(id);
	}

	/** True if compartment {@code id} is active: its mods are loaded and its switch was on at startup. */
	public static boolean compartment(String id) {
		return com.SaintAlfonzo.creativedelight.compat.Compartments.on(id);
	}

	/** True if {@code modId} is one of the nested members. */
	public static boolean isMember(String modId) {
		return MEMBERS.contains(modId);
	}

	/** True if {@code modId} is a member and its switch is on (or the config is not loaded yet, or it is a base member). */
	public static boolean member(String modId) {
		if (BASE_MEMBERS.contains(modId)) return MEMBERS.contains(modId);
		ForgeConfigSpec.BooleanValue v = MEMBER_SWITCHES.get(modId);
		if (v == null) return false;
		return !SPEC.isLoaded() || v.get();
	}

	/**
	 * True if {@code modId} is usable, as {@code global.CD.on} answers it: a compartment asks its switch, a nested
	 * member asks {@link #member}, any other mod asks the mod list.
	 */
	public static boolean on(String modId) {
		if (isCompartment(modId)) return compartment(modId);
		if (!net.minecraftforge.fml.ModList.get().isLoaded(modId)) return false;
		return !isMember(modId) || member(modId);
	}

	public static List<String> members() {
		return MEMBERS;
	}

	private static List<String> readMembers() {
		List<String> ids = new ArrayList<>();
		try (InputStream in = CDConfig.class.getResourceAsStream("/creativedelight_members.txt")) {
			if (in == null) return List.of();
			BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
			for (String line; (line = r.readLine()) != null; ) {
				line = line.trim();
				if (!line.isEmpty() && !line.startsWith("#")) ids.add(line);
			}
		} catch (IOException e) {
			throw new IllegalStateException("creativedelight_members.txt unreadable", e);
		}
		return Collections.unmodifiableList(ids);
	}

	/**
	 * Dials for Creative Delight's {@code compat.wthit.WthitCropGrowth} (client-side, display only): the "Growth" line WTHIT
	 * leaves off bushes, vines, hemp, tobacco and fruit-tree leaves.
	 */
	public static final class CropGrowth {
		public final ForgeConfigSpec.BooleanValue fallback;
		public final ForgeConfigSpec.BooleanValue showHarvestable;

		private CropGrowth(ForgeConfigSpec.Builder b) {
			b.comment(
					"WTHIT shows 'Growth: 60%' / 'Growth: Mature' only for CropBlock subclasses plus a few vanilla",
					"plants. This adds the same line, with the same wording and the same 'Crop progress' toggle in",
					"WTHIT's own config, to every other growing plant. The blocks and their stages are in",
					"assets/creativedelight/crop_growth.json (override it from kubejs/assets/creativedelight/).",
					"Client-side only; reads the block state the client already has. The line is Creative Delight's:",
					"its on/off switch is creativedelight-common.toml [qol] wthitCropLine."
			).push("crop_growth");

			fallback = b.comment(
					"true: a bush-type plant (BushBlock, not a sapling) with an integer 'age' that no rule in",
					"crop_growth.json lists still gets a line, fully grown at its top age. Catches plants from",
					"mods added later. false: only the plants in the file."
			).define("fallback", true);

			showHarvestable = b.comment(
					"true: plants that can be picked before they are fully grown (salmonberries from stage 3,",
					"grapes from stage 2) read 'Growth: 75% (Harvestable)' until they finish. false: the",
					"percentage only."
			).define("showHarvestable", true);

			b.pop(); // crop_growth
		}
	}

	/**
	 * Crop harvest table values read by Creative Delight's {@code rusticdelight/crop_drops.js} and
	 * {@code creativedelight/soil_yield.js} (server side); feature_writeup/crops.md 3. A change needs /reload.
	 */
	public static final class CropDrops {
		public final ForgeConfigSpec.BooleanValue bellPeppers;
		public final ForgeConfigSpec.IntValue redWeight;
		public final ForgeConfigSpec.IntValue greenWeight;
		public final ForgeConfigSpec.IntValue yellowWeight;
		public final ForgeConfigSpec.DoubleValue redBonusChance;
		public final ForgeConfigSpec.DoubleValue greenBonusChance;
		public final ForgeConfigSpec.DoubleValue yellowBonusChance;
		public final ForgeConfigSpec.DoubleValue cranberryWaterYield;
		public final SoilYield SOIL_YIELD;

		private CropDrops(ForgeConfigSpec.Builder b) {
			b.comment(
					"Pack changes to crop harvest drops (server side, applied on /reload)."
			).push("crop_drops");

			b.comment(
					"Rustic Delight bell peppers. A ripe plant drops one pepper picked by weight, then each",
					"color has its own bonus chance for one extra. Each color's share of the picked pepper is",
					"weight / (sum of weights). Per harvest, color X averages",
					"  weightX / (sum of weights) + bonusChanceX",
					"Defaults (1:1:1, 0.15 each) give 0.483 of every color. The mod ships 6:1:1 with no red",
					"bonus (red about 58% of peppers). A weight of 0 takes the color out of the main roll."
			).push("bell_peppers");

			bellPeppers = b.comment("true: use the values below. false: the mod's own table, untouched.")
					.define("enabled", true);

			redWeight = b.comment("Weight of red in the main roll.")
					.defineInRange("redWeight", 1, 0, 100);
			greenWeight = b.comment("Weight of green in the main roll.")
					.defineInRange("greenWeight", 1, 0, 100);
			yellowWeight = b.comment("Weight of yellow in the main roll.")
					.defineInRange("yellowWeight", 1, 0, 100);

			redBonusChance = b.comment("Chance [0-1] of one extra red pepper (0.15 = 15%).")
					.defineInRange("redBonusChance", 0.15, 0.0, 1.0);
			greenBonusChance = b.comment("Chance [0-1] of one extra green pepper.")
					.defineInRange("greenBonusChance", 0.15, 0.0, 1.0);
			yellowBonusChance = b.comment("Chance [0-1] of one extra yellow pepper.")
					.defineInRange("yellowBonusChance", 0.15, 0.0, 1.0);

			b.pop(); // bell_peppers
			cranberryWaterYield = b.comment(
					"Fruits Delight cranberries planted under water: the berries picked from a bush above water are",
					"multiplied by this. 1 = the same as a bush on land."
			).defineInRange("cranberryWaterYield", 2.0, 1.0, 8.0);
			SOIL_YIELD = new SoilYield(b);
			b.pop(); // crop_drops
		}

		public double cranberryWaterYield() { return SPEC.isLoaded() ? cranberryWaterYield.get() : 2.0; }
	}

	/**
	 * Extra produce from crops grown on better soil (CD {@code creativedelight/soil_yield.js}, applied on /reload).
	 * Each soil adds a pool of bonus x the crop's average produce to a ripe crop's harvest; each crop has its own switch
	 * (all on by default). Ender Crop is out (it only grows on tilled End Stone).
	 * feature_writeup/crop_yields.md.
	 */
	public static final class SoilYield {
		/** Crop keys of soil_yield.js's crops() and soil_yield.json, overworld then nether. */
		public static final String[] CROPS = {
				"wheat", "carrots", "potatoes", "beetroots", "cabbages", "onions", "tomatoes", "rice",
				"bell_peppers", "coffee", "cotton", "tobacco", "flax", "hemp", "corn", "cave_carrots",
				"broccoli", "cauliflower", "garlic", "sweet_potato", "turnip", "zucchini", "cucumber", "oats",
				"peanuts", "adzuki",
				// nether (wave 2): Rich Soul Soil and Fertile Soul Soil (Nulch)
				"nether_wart", "ghost_pepper", "propelplant", "crimson_fungus_colony", "warped_fungus_colony"
		};
		/** Bush keys (wave 2): picked bushes, own pick and break. */
		public static final String[] BUSHES = {
				"strawberry", "blueberry", "cranberry", "lemon", "sweet_berry", "salmonberry"
		};

		public final ForgeConfigSpec.DoubleValue farmlandBonus;
		public final ForgeConfigSpec.DoubleValue richFarmlandBonus;
		public final ForgeConfigSpec.DoubleValue fertileSoilBonus;
		public final ForgeConfigSpec.DoubleValue richSoilBonus;
		public final ForgeConfigSpec.DoubleValue richSoulSoilBonus;
		public final ForgeConfigSpec.DoubleValue fertileSoulSoilBonus;
		public final Map<String, ForgeConfigSpec.BooleanValue> crop = new java.util.LinkedHashMap<>();
		public final Map<String, ForgeConfigSpec.BooleanValue> bush = new java.util.LinkedHashMap<>();

		private SoilYield(ForgeConfigSpec.Builder b) {
			b.comment(
					"Extra produce on better soil. A ripe crop whose block below is the soil gets one extra pool sized",
					"to 'bonus' x the crop's average produce (seeds are not included): 0.33 = about a third more.",
					"A crop that drops one item gets a 'bonus' chance of one more; a crop with a variable count gets",
					"its average raised by the same share (the average rounded to the nearest 0.5). The crop's own drops",
					"are unchanged. 0 = nothing for that soil. Own right-click picks (tomato vines, cucumber, bushes)",
					"and fungus colony shearing get the same extra. Fortune never changes a crop's yield.",
					"Each crop is switched on in [crop_drops.soil_yield.crops], each bush in [crop_drops.soil_yield.bushes].",
					"feature_writeup/crop_yields.md lists every crop's drops."
			).push("soil_yield");

			farmlandBonus = b.comment("Vanilla farmland: share of extra produce.").defineInRange("farmlandBonus", 0.0, 0.0, 4.0);
			richFarmlandBonus = b.comment("Rich Soil Farmland: share of extra produce.").defineInRange("richFarmlandBonus", 0.33, 0.0, 4.0);
			fertileSoilBonus = b.comment("Fertile Soil (Immersive Weathering mulch): share of extra produce.").defineInRange("fertileSoilBonus", 0.66, 0.0, 4.0);
			richSoilBonus = b.comment("Untilled Rich Soil (rice, adzuki and bushes grow on it): share of extra produce. Equal to Rich Soil Farmland on purpose.").defineInRange("richSoilBonus", 0.33, 0.0, 4.0);
			richSoulSoilBonus = b.comment("Rich Soul Soil (nether crops): share of extra produce.").defineInRange("richSoulSoilBonus", 0.33, 0.0, 4.0);
			fertileSoulSoilBonus = b.comment("Fertile Soul Soil (Immersive Weathering nulch, nether crops): share of extra produce.").defineInRange("fertileSoulSoilBonus", 0.66, 0.0, 4.0);

			b.comment("true: the crop gets the soil pools above. false: its drops are the same on every soil.").push("crops");
			for (String key : CROPS) {
				crop.put(key, b.define(key, true));
			}
			b.pop(); // crops
			b.comment("true: the bush gets the soil extra on its own pick and on breaking it. false: the same on every soil.").push("bushes");
			for (String key : BUSHES) {
				bush.put(key, b.define(key, true));
			}
			b.pop(2); // bushes, soil_yield
		}

		/** The crop's or bush's switch, or null for a key the config does not have. */
		public Boolean cropOn(String key) {
			ForgeConfigSpec.BooleanValue v = crop.get(key);
			if (v == null) v = bush.get(key);
			return v == null ? null : v.get();
		}

		/** A soil's bonus by its key name (soil_yield.json 'soils'); 0 for an unknown name. */
		public double bonus(String name) {
			return switch (name) {
				case "farmlandBonus" -> farmlandBonus.get();
				case "richFarmlandBonus" -> richFarmlandBonus.get();
				case "fertileSoilBonus" -> fertileSoilBonus.get();
				case "richSoilBonus" -> richSoilBonus.get();
				case "richSoulSoilBonus" -> richSoulSoilBonus.get();
				case "fertileSoulSoilBonus" -> fertileSoulSoilBonus.get();
				default -> 0.0;
			};
		}
	}

	/**
	 * Extra fruit on melon, pumpkin and other stems ({@code crops.StemExtraFruit},
	 * {@code mixin/AttachedStemExtraFruitMixin}); feature_writeup/crops.md 2.10. Read on every random tick.
	 */
	public static final class StemFruit {
		public final ForgeConfigSpec.BooleanValue enabled;
		public final ForgeConfigSpec.IntValue maxFruits;
		public final ForgeConfigSpec.IntValue secondFruitMinutes;
		public final ForgeConfigSpec.IntValue thirdFruitMinutes;
		public final ForgeConfigSpec.IntValue fourthFruitMinutes;
		public final ForgeConfigSpec.BooleanValue fertileSoilBoost;

		private StemFruit(ForgeConfigSpec.Builder b) {
			b.comment(
					"A stem that has grown its fruit (melon, pumpkin, hamimelon) can grow more on its other free",
					"sides, one at a time. Each extra fruit uses vanilla's stem growth roll (light, soil and",
					"hydration count the same) and also waits a minimum time since the stem's last fruit. The",
					"wait counts from the first random tick after a fruit grows. When the fruit the stem faces is",
					"taken, the stem turns to another of its fruits instead of back into a plain stem. Server side."
			).push("stem_fruit");

			enabled = b.comment("Master on/off switch. Off = vanilla (one fruit per stem).")
					.define("enabled", true);
			maxFruits = b.comment("Most fruits next to one stem (1 = vanilla, 4 = every side).")
					.defineInRange("maxFruits", 4, 1, 4);
			secondFruitMinutes = b.comment("Minimum game minutes (1200 ticks) after the first fruit before a 2nd can grow.")
					.defineInRange("secondFruitMinutes", 10, 0, 1440);
			thirdFruitMinutes = b.comment("Minimum game minutes after the 2nd fruit before a 3rd can grow.")
					.defineInRange("thirdFruitMinutes", 20, 0, 1440);
			fourthFruitMinutes = b.comment("Minimum game minutes after the 3rd fruit before a 4th can grow.")
					.defineInRange("fourthFruitMinutes", 40, 0, 1440);
			fertileSoilBoost = b.comment(
					"true: a stem on soaked Fertile Soil gets Immersive Weathering's extra random ticks",
					"(mulch_growth_random_ticks, 10 per soil tick). false: no extra ticks; Fertile Soil still counts",
					"as moist farmland for the stem's own growth roll. Melon, pumpkin and cantaloupe stems alike."
			).define("fertileSoilBoost", false);

			b.pop(); // stem_fruit
		}
	}

	/**
	 * A plain Dandelion planted on Rich Soil, Rich Soil Farmland or Fertile Soil turns into a Mature Dandelion
	 * (Veggies Delight) on the soil's random ticks ({@code crops.DandelionMaturing}). Each value is "on average one
	 * conversion per N random ticks of the soil block"; a block gets roughly one random tick a minute at the default
	 * randomTickSpeed, so 10 is about ten minutes. 0 turns that soil off.
	 */
	public static final class DandelionMaturing {
		public final ForgeConfigSpec.IntValue richSoilTicks;
		public final ForgeConfigSpec.IntValue fertileSoilTicks;

		private DandelionMaturing(ForgeConfigSpec.Builder b) {
			b.comment(
					"Plain Dandelions mature into Mature Dandelions when planted on Rich Soil / Rich Soil Farmland",
					"or Fertile Soil. Values are the average number of soil random ticks per conversion",
					"(about one random tick a minute per block at the default randomTickSpeed). 0 = off for that soil.",
					"Takes effect immediately."
			).push("dandelion_maturing");

			richSoilTicks = b.comment("Rich Soil and Rich Soil Farmland (Farmer's Delight).")
					.defineInRange("richSoilTicks", 10, 0, 100000);
			fertileSoilTicks = b.comment("Fertile Soil (Immersive Weathering's mulch block).")
					.defineInRange("fertileSoilTicks", 5, 0, 100000);

			b.pop(); // dandelion_maturing
		}
	}

	/**
	 * Remainder buffer on FD-style stations (cooking pot, Farmer's Respite kettle, oven): ingredient leftovers stay
	 * in the station. {@code cooking.RemainderBuffer}; feature_writeup/remainder_buffer.md. The pot and kettle hooks
	 * are Creative Delight's (QoL-1, switch {@code [qol] remainderBuffer}); {@code remainderBuffer} here is the oven's,
	 * the other dials are shared.
	 */
	public static final class Cooking {
		public final ForgeConfigSpec.BooleanValue remainderBuffer;
		public final ForgeConfigSpec.BooleanValue stallWhenFull;
		public final ForgeConfigSpec.BooleanValue ovenIngredientCounts;
		public final ForgeConfigSpec.BooleanValue ovenSmoking;
		public final ForgeConfigSpec.IntValue recycleShowTicks;
		public final ForgeConfigSpec.IntValue kettleBrewTicks;

		private Cooking(ForgeConfigSpec.Builder b) {
			b.comment(
					"Leftover containers from ingredients (glass bottles, bowls, buckets) on the FD cooking pot, the",
					"Farmer's Respite kettle and the oven. A leftover the waiting meal is served in goes to the",
					"container slot; the rest goes to two leftover slots right of the output, which hoppers and",
					"funnels on the output faces can empty."
			).push("cooking");

			remainderBuffer = b.comment("Oven only. Off = its leftovers are thrown out of the front. The pot and kettle",
					"switch is creativedelight-common.toml [qol] remainderBuffer.")
					.define("remainderBuffer", true);

			stallWhenFull = b.comment(
					"On = a station whose leftover slots can't take a craft's leftovers waits (like a full output).",
					"Off = it crafts anyway and throws what doesn't fit."
			).define("stallWhenFull", true);

			ovenIngredientCounts = b.comment(
					"On = an oven recipe ingredient with a count takes that many from one slot (3 wheat from a wheat",
					"stack), so oven copies of 9-item crafting recipes cost the same as the craft. Off = every",
					"ingredient takes one item from its own slot, and recipes that don't fit the 6 slots drop some of",
					"their repeated items (feature_writeup/oven.md 2.6). Recipes are built at /reload."
			).define("ovenIngredientCounts", false);

			ovenSmoking = b.comment("The oven also cooks the foods a smoker does, one at a time, alone and with no bakeware in it.").define("ovenSmoking", true);

			recycleShowTicks = b.comment(
					"Ticks a leftover recycled into the container slot (a bowl-food ingredient's bowl, a milk bottle's",
					"bottle) stays visible there before the meal is plated with it, so the step can be seen.",
					"0 = plate at once. Containers a player or hopper puts in plate at once either way."
			).defineInRange("recycleShowTicks", 10, 0, 100);

			kettleBrewTicks = b.comment(
					"Ticks one Farmer's Respite Kettle brew takes (20 = 1 s) for every recipe that names no time of its",
					"own (all of the pack's Kettle recipes). Read when recipes load: /reload to apply."
			).defineInRange("kettleBrewTicks", 600, 1, 72000);

			b.pop(); // cooking
		}
	}

	/**
	 * Dials for multi-serving cans ({@code food.CanServings}). How many servings a can holds is
	 * NOT here: it comes from the {@code #creativedelight:cans/servings/<n>} item tags, set in
	 * KubeJS from the {@code kubejs_startup/<mod>/can_servings.js} member scripts (tools/gen_can_types.py).
	 */
	public static final class Canning {
		public final ForgeConfigSpec.BooleanValue enabled;
		public final ForgeConfigSpec.DoubleValue emptyCanChance;
		public final ForgeConfigSpec.DoubleValue crushedCanChance;
		public final ForgeConfigSpec.ConfigValue<String> emptyCanItem;
		public final ForgeConfigSpec.ConfigValue<String> crushedCanItem;

		private Canning(ForgeConfigSpec.Builder b) {
			b.comment(
					"Cans in #creativedelight:cans/servings/<n> hold n servings. Eating or crafting with",
					"one takes a serving; the servings left show as a durability bar and a tooltip line. The",
					"last serving leaves an empty can, a crushed can or nothing, rolled with the chances below."
			).push("canning");

			enabled = b.comment("Off = every can behaves like the Canned Goods original (one serving, always an empty can).")
					.define("enabled", true);

			emptyCanChance = b.comment("Chance [0-1] that an emptied can comes back as an empty can.")
					.defineInRange("emptyCanChance", 0.7, 0.0, 1.0);

			crushedCanChance = b.comment(
					"Chance [0-1] that it comes back as a crushed can instead. Whatever is left after both",
					"chances gives nothing; if the two add up past 1, the crushed chance is cut to fit."
			).defineInRange("crushedCanChance", 0.25, 0.0, 1.0);

			emptyCanItem = b.comment("Item id handed back as the empty can.")
					.define("emptyCanItem", "canned_goods:empty_can");

			crushedCanItem = b.comment("Item id handed back as the crushed can.")
					.define("crushedCanItem", "canned_goods:crushed_empty_can");

			b.pop(); // canning
		}
	}

	/**
	 * The Quark feeding trough throttle, the one {@code [perf]} key that is Creative Delight's (it was in patcherMod's
	 * {@code [perf]}; same name and comment). Read live.
	 */
	public static final class Perf {
		public final ForgeConfigSpec.IntValue troughMissCooldownTicks;

		private Perf(ForgeConfigSpec.Builder b) {
			b.comment("Performance throttles for other mods' per-tick work. See feature_writeup/perf.md section 7.")
					.push("perf");

			troughMissCooldownTicks = b.comment(
					"Quark feeding trough: after an animal's trough search finds nothing, it does not search again for",
					"this many ticks (600 = 30 s). Each search is a point-of-interest scan plus a ray cast, and a",
					"hungry animal with no trough nearby repeated it every few ticks. Cost: a trough placed or",
					"refilled next to an animal is noticed up to this long late. 0 = off (Quark's own behavior)."
			).defineInRange("troughMissCooldownTicks", 600, 0, 72000);

			b.pop(); // perf
		}
	}

	/**
	 * The pack flavor cap ({@code food.Flavors}, feature_writeup/seasonings.md 2): how many flavors one food may carry,
	 * whether station flavors ({@code grilled}, put on by the Barbeque's Delight Grill) count, and the extra slots
	 * Grilled gives. Salt's {@code Salted} counts as one. Read live.
	 */
	public static final class Food {
		private final ForgeConfigSpec.IntValue maxFlavors;
		private final ForgeConfigSpec.BooleanValue grilledCountsTowardMax;
		private final ForgeConfigSpec.IntValue grilledFlavorSlots;
		private final ForgeConfigSpec.ConfigValue<String> seasonedOverlay;

		private Food(ForgeConfigSpec.Builder b) {
			b.comment("Pack flavors: seasonings and sauces put on food (feature_writeup/food.md 3.12; renamed from",
					"seasonings, food/seasoning #25).").push("food");

			maxFlavors = b.comment(
					"Most flavors one food may carry, salt included. A flavor craft that would go past it does not match.",
					"Food that already carries more keeps them. Which pairs may share a food is still each flavor's",
					"combines list."
			).defineInRange("maxFlavors", 1, 1, 16);

			grilledCountsTowardMax = b.comment(
					"On = Grilled (put on by the Barbeque's Delight Grill) counts toward maxFlavors, and the Grill",
					"does not add it to a food that is already full. Off = it never counts."
			).define("grilledCountsTowardMax", false);

			grilledFlavorSlots = b.comment(
					"Flavor slots Grilled adds: a grilled food may carry this many flavors past maxFlavors, so 3 with the",
					"defaults, salt included."
			).defineInRange("grilledFlavorSlots", 2, 0, 16);

			seasonedOverlay = b.comment(
					"Client-side, display only: a seasoned food's icon shows one seasoning overlay, the one of the",
					"\"first\" or the \"last\" applied flavor (Salt's salting counts). Food seasoned before this",
					"setting existed shows every overlay, as before (seasoning #36)."
			).defineInList("seasonedOverlay", "last", java.util.Arrays.asList("first", "last")); // Arrays.asList: Forge tests contains(null) on a missing key, List.of throws

			b.pop(); // food
		}

		public int maxFlavors() {
			return SPEC.isLoaded() ? maxFlavors.get() : 1;
		}

		public boolean grilledCountsTowardMax() {
			return SPEC.isLoaded() && grilledCountsTowardMax.get();
		}

		public int grilledFlavorSlots() {
			return SPEC.isLoaded() ? grilledFlavorSlots.get() : 2;
		}

		/** True when the seasoned overlay shows the first applied flavor; false (default) the last. */
		public boolean overlayFirst() {
			return SPEC.isLoaded() && "first".equals(seasonedOverlay.get());
		}
	}

	/**
	 * The Whale Oil Lamp's oil tank ({@code fats.WhaleOilLampBlockEntity}, dairy-fats-and-batter #3, owner values
	 * ruling F3). Read live.
	 */
	public static final class Lamp {
		private final ForgeConfigSpec.IntValue tankMb;
		private final ForgeConfigSpec.IntValue burnTicks;
		private final ForgeConfigSpec.IntValue burnMb;
		private final ForgeConfigSpec.IntValue bottleMb;
		private final ForgeConfigSpec.IntValue bucketMb;

		private Lamp(ForgeConfigSpec.Builder b) {
			b.comment("Whale Oil Lamp: an oil tank, full when crafted, burned while lit; out when empty, refilled with whale",
					"oil. The lamp keeps its oil when broken (feature_writeup/food.md 3.22).").push("whale_oil_lamp");
			tankMb = b.comment("Tank size in mB. A crafted lamp starts full.").defineInRange("tankMb", 1000, 1, 1000000);
			burnTicks = b.comment("Ticks between oil uses while lit (24 ticks = 1.2 s).").defineInRange("burnTicks", 24, 1, 72000);
			burnMb = b.comment("mB used every burnTicks while lit.").defineInRange("burnMb", 1, 1, 1000000);
			bottleMb = b.comment("mB one Whale Oil bottle adds (the empty bottle comes back).").defineInRange("bottleMb", 250, 1, 1000000);
			bucketMb = b.comment("Most mB one use of a fluid container (a bucket or tank item holding whale oil) adds.")
					.defineInRange("bucketMb", 1000, 1, 1000000);
			b.pop();
		}

		public int tankMb() { return SPEC.isLoaded() ? tankMb.get() : 1000; }
		public int burnTicks() { return SPEC.isLoaded() ? burnTicks.get() : 24; }
		public int burnMb() { return SPEC.isLoaded() ? burnMb.get() : 1; }
		public int bottleMb() { return SPEC.isLoaded() ? bottleMb.get() : 250; }
		public int bucketMb() { return SPEC.isLoaded() ? bucketMb.get() : 1000; }
	}

	/**
	 * Rain puts out campfires ({@code campfire.CampfireRain}, {@code mixin/minecraft/CampfireRainMixin}) and the
	 * Comfortable Campfires port ({@code campfire.CampfireComfort}). Unlit Campfire still places them unlit but burns them
	 * forever with its own rain check off. Read every tick.
	 */
	public static final class Campfire {
		public final ForgeConfigSpec.BooleanValue rainDouses;
		public final ForgeConfigSpec.IntValue rainOutTicks;
		public final ForgeConfigSpec.BooleanValue comfort;
		public final ForgeConfigSpec.BooleanValue useComfort;
		public final ForgeConfigSpec.IntValue comfortDistance;
		public final ForgeConfigSpec.IntValue comfortSeconds;
		public final ForgeConfigSpec.IntValue comfortEveryTicks;
		public final ForgeConfigSpec.BooleanValue torchLights;
		public final ForgeConfigSpec.BooleanValue torchConsumed;
		public final ForgeConfigSpec.BooleanValue torchRainRefuses;
		public final ForgeConfigSpec.BooleanValue soulflameRule;
		public final ForgeConfigSpec.BooleanValue unlitTooltip;
		public final ForgeConfigSpec.BooleanValue endUnlightable;

		private Campfire(ForgeConfigSpec.Builder b) {
			b.comment(
					"A lit campfire in #creativecommon:campfire/rain_douses (the plain campfire; not soul or",
					"Tinted campfires) goes out in open rain, unless it sits on a block in",
					"#creativecommon:campfire/rain_proof_fuel (coal and charcoal blocks). Otherwise campfires",
					"burn forever. Server side."
			).push("campfire");

			rainDouses = b.comment("Master on/off switch. Off = rain never puts a campfire out.")
					.define("rainDouses", true);

			rainOutTicks = b.comment(
					"Ticks of unbroken rain before the campfire goes out (160 = 8 s, Unlit Campfire's default).",
					"Leaving the rain or being on a fuel block resets the count."
			).defineInRange("rainOutTicks", 160, 1, 72000);

			comfort = b.comment(
					"Comfortable Campfires port (campfire.CampfireComfort): players near a lit campfire get Farmer's",
					"Delight's Comfort, refreshed while under 3 s are left."
			).define("comfort", true);
			useComfort = b.comment("Comfort when Farmer's Delight is present; false (or no Farmer's Delight) = Regeneration, as the mod.")
					.define("useComfort", true);
			comfortDistance = b.comment("Blocks around (and above) the campfire that count as near (the mod's 3).")
					.defineInRange("comfortDistance", 3, 1, 16);
			comfortSeconds = b.comment("Seconds of Comfort per application (the mod's 5).")
					.defineInRange("comfortSeconds", 5, 1, 600);
			comfortEveryTicks = b.comment(
					"A campfire looks for players once per this many ticks (the mod checked every tick; campfires are",
					"spread over the period). 1 = every tick."
			).defineInRange("comfortEveryTicks", 20, 1, 200);

			// plan_post_scratch_1115 G3, G7.8, G7.13, G7.14 (campfire.CampfireTorch, campfire.CampfireTooltip).
			torchLights = b.comment(
					"A torch used on an unlit campfire lights it (campfire.CampfireTorch). Flint and steel is unchanged."
			).define("torchLights", true);
			torchConsumed = b.comment("Lighting a campfire with a torch uses the torch up (not in creative mode).")
					.define("torchConsumed", true);
			torchRainRefuses = b.comment(
					"A torch does not light a campfire that rain would put out (rainDouses, open rain, not on a",
					"rain_proof_fuel block): the extinguish sound plays and no torch is used."
			).define("torchRainRefuses", true);
			soulflameRule = b.comment(
					"Soul torches light only soul campfires and plain torches only the other campfires. Off: any torch",
					"lights any campfire."
			).define("soulflameRule", true);
			unlitTooltip = b.comment(
					"Tooltip on campfires that Unlit Campfire places unlit: \"Requires a spark or flame to light\"",
					"(\"soulflame\" on soul campfires), plus a torch line while torchLights is on. Shown only while Unlit",
					"Campfire is loaded. Read on the client from its own copy of this file."
			).define("unlitTooltip", true);
			// plan_post_scratch_1115 G11 (campfire.CampfireEnd).
			endUnlightable = b.comment(
					"Campfires cannot burn in the End (campfire.CampfireEnd): torch, flint and steel and fire charge",
					"clicks are refused with the extinguish sound and nothing used, and a campfire lit any other way",
					"(placed lit, dispenser, burning projectile, commands, other mods) goes out on its next tick.",
					"Soul campfires are exempt."
			).define("endUnlightable", true);

			b.pop(); // campfire
		}
	}

	/**
	 * {@code [cookingforblockheads]}: the counter-top offsets of
	 * {@code compat.cookingforblockheads.kitchen.CounterToppers} (same keys and defaults, TODO cooking/kitchen #8, #20).
	 * Defined whether or not the compartment is on.
	 */
	public static final class Cfb {
		public final ForgeConfigSpec.DoubleValue cuttingBoardOffsetX;
		public final ForgeConfigSpec.DoubleValue cuttingBoardOffsetY;
		public final ForgeConfigSpec.DoubleValue cuttingBoardOffsetZ;
		public final ForgeConfigSpec.DoubleValue plateOffsetX;
		public final ForgeConfigSpec.DoubleValue plateOffsetY;
		public final ForgeConfigSpec.DoubleValue plateOffsetZ;

		private Cfb(ForgeConfigSpec.Builder b) {
			b.comment(
					"Cooking for Blockheads compartment ([compartments] cookingforblockheads).",
					"Small blocks on a Cooking for Blockheads counter or corner (#creativedelight:counter_supports):",
					"Farmer's Delight's cutting board, Display Delight's plates and plated foods, Brewin' and Chewin's",
					"coaster (#creativedelight:counter_toppers). The counter's worktop is 1 px lower than a full",
					"block, so they and what lies on them are drawn shifted by these offsets, in pixels (1/16 block):",
					"cuttingBoardOffset* for the board, plateOffset* for the plates and the coaster. X and Z are as",
					"seen on a counter facing north (door to the north, back edge to the south: +X = east, +Z = toward",
					"the back) and turn with the counter. Visual only; F3+A redraws."
			).push("cookingforblockheads");
			cuttingBoardOffsetX = b.comment("Sideways shift.").defineInRange("cuttingBoardOffsetX", 0.0, -8.0, 8.0);
			cuttingBoardOffsetY = b.comment("Height shift; -1 puts the board on the worktop.")
					.defineInRange("cuttingBoardOffsetY", -1.0, -8.0, 8.0);
			cuttingBoardOffsetZ = b.comment("Shift toward the counter's back (negative = toward the door).")
					.defineInRange("cuttingBoardOffsetZ", 0.0, -8.0, 8.0);
			plateOffsetX = b.comment("Plates and coasters: sideways shift.").defineInRange("plateOffsetX", 0.0, -8.0, 8.0);
			plateOffsetY = b.comment("Plates and coasters: height shift; -1 puts them on the worktop.")
					.defineInRange("plateOffsetY", -1.0, -8.0, 8.0);
			plateOffsetZ = b.comment("Plates and coasters: shift toward the counter's back (negative = toward the door).")
					.defineInRange("plateOffsetZ", 0.0, -8.0, 8.0);
			b.pop();
		}
	}

	/** {@code [incubation]}: the Incubation compartment's settings (were incubation_additions-common.toml {@code [goose]}). */
	public static final class Incubation {
		public final ForgeConfigSpec.IntValue goldenEggChance;

		private Incubation(ForgeConfigSpec.Builder b) {
			b.comment("Incubation compartment ([compartments] incubation).").push("incubation");
			goldenEggChance = b.comment("Untitled Duck Mod geese: chance, as 1 in N, that a goose lays a Golden Egg (Vintage Delight)",
							"instead of its next goose egg. Rolled once per egg, before the goose looks for a nest; a golden egg",
							"is always dropped on the ground near the goose, never laid in a nest. 0 = never.",
							"Does nothing without Untitled Duck Mod and Vintage Delight.")
					.defineInRange("goldenEggChance", 1000, 0, 1_000_000);
			b.pop();
		}
	}

	/**
	 * Brain freeze ({@code food/BrainFreeze}, TODO sweets #9, feature_writeup/smoothies.md section 3): every cold food
	 * ({@code #creativedelight:brain_freeze}) eaten within {@code windowSeconds} of the one before rolls; the n-th roll in
	 * a row hits at n x {@code chanceStep}. A hit gives the Brain Freeze effect for the n-th entry of {@code lengths}
	 * (the last entry from then on) and resets the count. Read live.
	 */
	public static final class CowMilkConfig {
		public final ForgeConfigSpec.BooleanValue enabled;
		public final ForgeConfigSpec.IntValue capacity;
		public final ForgeConfigSpec.IntValue perSecond;

		private CowMilkConfig(ForgeConfigSpec.Builder b) {
			b.comment("Milk in a cow (stew in a mooshroom or moobloom): milking takes 1000 mB with a bucket and 250 mB with a",
					"bottle or jar, and works only while the cow holds that much; it fills again over time, loaded or not.").push("cow_milk");
			enabled = b.comment("Off: a cow gives milk without limit.").define("enabled", true);
			capacity = b.comment("The most a cow holds, in mB.").defineInRange("capacity", 1500, 1000, 100000);
			perSecond = b.comment("mB a cow makes in a second (4: a bucket in 250 s).").defineInRange("perSecond", 4, 1, 100000);
			b.pop();
		}
	}

	public static final class BrainFreezeConfig {
		public final ForgeConfigSpec.BooleanValue enabled;
		public final ForgeConfigSpec.IntValue windowSeconds;
		public final ForgeConfigSpec.DoubleValue chanceStep;
		public final ForgeConfigSpec.ConfigValue<List<? extends Integer>> lengths;

		private BrainFreezeConfig(ForgeConfigSpec.Builder b) {
			b.comment(
					"Brain freeze: cold foods (item tag creativedelight:brain_freeze: smoothies, ice cream, popsicles,",
					"shaved ice, cold milkshakes, ice cubes) eaten close together can freeze the player: the powdered",
					"snow overlay and freeze damage while the Brain Freeze effect lasts, and a blue line above the hotbar."
			).push("brain_freeze");

			enabled = b.comment("Roll for brain freeze at all.").define("enabled", true);

			windowSeconds = b.comment(
					"A cold food eaten within this many seconds of the previous cold food rolls; a longer gap starts",
					"the count again."
			).defineInRange("windowSeconds", 60, 1, 3600);

			chanceStep = b.comment(
					"Chance of the first roll in a row; each further roll in the window adds this much again",
					"(0.2: 20%, 40%, 60%, 80%, 100%)."
			).defineInRange("chanceStep", 0.2, 0.0, 1.0);

			lengths = b.comment(
					"Brain freeze length in seconds by the number of rolls up to and including the hit: the first",
					"entry for a hit on the first roll, the second for the second roll, and so on; the last entry",
					"covers every later roll. A hit resets the count."
			).defineList("lengths", List.of(5, 8, 11, 14, 20), o -> o instanceof Integer n && n > 0 && n <= 3600);

			b.pop(); // brain_freeze
		}
	}

	/** {@code mixin/minecraft/BeehiveHoneycombMixin}: honeycomb from shearing a full hive or nest (farming_crops A9). */
	public static final class Bees {
		public final ForgeConfigSpec.IntValue honeycombMultiplier;

		private Bees(ForgeConfigSpec.Builder b) {
			b.comment("Bees.").push("bees");
			honeycombMultiplier = b.comment(
					"Multiplies the honeycomb a full hive or nest drops when sheared (by hand or by a dispenser).",
					"Vanilla drops 3, so 2 gives 6. 1 = vanilla (default). Read live."
			).defineInRange("honeycombMultiplier", 1, 1, 16);
			b.pop(); // bees
		}
	}

	/**
	 * {@code [shipping_bin]}: the Shipping Bin port (farm/shippingbin/, feature_writeup/farming_for_blockheads.md 5.1 D5 to
	 * D9). Read live.
	 */
	public static final class ShippingBin {
		public static final List<String> MODES = List.of("walk_in_out", "walk_out", "at_bin");
		private final ForgeConfigSpec.IntValue capacity;
		private final ForgeConfigSpec.ConfigValue<String> courierMode;
		private final ForgeConfigSpec.IntValue courierWalkDistance;
		private final ForgeConfigSpec.IntValue courierSpawnSearchRadius;
		private final ForgeConfigSpec.IntValue courierWalkTimeoutTicks;
		private final ForgeConfigSpec.ConfigValue<List<? extends String>> courierNames;

		private ShippingBin(ForgeConfigSpec.Builder b) {
			b.comment("Shipping Bin: crops in, emeralds out once a full load is in; a balloon (open sky) or a courier (under a",
					"roof) carries each load away.").push("shipping_bin");
			capacity = b.comment("Points in one load. A sale pays one payout roll per full load and takes only the items that",
					"cover it; the rest stays in the bin, a small overshoot is kept as credit for the next sale.")
					.defineInRange("capacity", 128, 1, 1_000_000);
			courierMode = b.comment("How the courier comes for a load sold under a roof:",
					"walk_in_out: arrives on foot from a Courier Spawn Point or from courierWalkDistance away, takes the crate,",
					"walks back out, drinks an invisibility potion and is gone.",
					"walk_out: appears beside the bin, takes the crate and walks away.",
					"at_bin: appears beside the bin, takes the crate and drinks on the spot.")
					.define("courierMode", "walk_in_out", v -> v instanceof String s && MODES.contains(s));
			courierWalkDistance = b.comment("Blocks between the bin and the point the courier walks from and to when no Courier Spawn",
					"Point is in range. With no walkable path there, the courier acts as in at_bin.")
					.defineInRange("courierWalkDistance", 16, 1, 64);
			courierSpawnSearchRadius = b.comment("Blocks around the bin searched for the nearest Courier Spawn Point (horizontal and",
					"vertical). 0 = spawn points are off.")
					.defineInRange("courierSpawnSearchRadius", 96, 0, 256);
			courierWalkTimeoutTicks = b.comment("Game ticks a courier may walk. One that has not reached the bin by then teleports",
					"to it; one that has not reached its exit by then drinks and leaves where it stands.")
					.defineInRange("courierWalkTimeoutTicks", 1200, 20, 72000);
			courierNames = b.comment("Names a courier gets, one picked at random. Empty: no name.")
					.defineListAllowEmpty(List.of("courierNames"), () -> List.of("Abel", "Bettina", "Cosmo", "Dora", "Emeric",
							"Flora", "Gus", "Hester", "Ivo", "Juniper", "Kasimir", "Lotte", "Milo", "Nell", "Otto", "Pippa"),
							v -> v instanceof String);
			b.pop();
		}

		public int capacity() { return SPEC.isLoaded() ? capacity.get() : 128; }
		public String courierMode() { return SPEC.isLoaded() ? courierMode.get() : "walk_in_out"; }
		public int courierWalkDistance() { return SPEC.isLoaded() ? courierWalkDistance.get() : 16; }
		public int courierSpawnSearchRadius() { return SPEC.isLoaded() ? courierSpawnSearchRadius.get() : 96; }
		public int courierWalkTimeoutTicks() { return SPEC.isLoaded() ? courierWalkTimeoutTicks.get() : 1200; }
		public List<? extends String> courierNames() { return SPEC.isLoaded() ? courierNames.get() : List.of(); }
	}

	/** [rabbit_trap]: the rabbit trap port (farm/rabbittrap/, farming_for_blockheads.md 2.3, rulings D7, D12). */
	public static final class RabbitTrap {
		private final ForgeConfigSpec.IntValue passiveSpacing;
		private final ForgeConfigSpec.IntValue fullChanceTicks;

		private RabbitTrap(ForgeConfigSpec.Builder b) {
			b.comment("Rabbit trap: lures small animals while a player is near; left alone, catches an animal of its biome.")
					.push("rabbit_trap");
			passiveSpacing = b.comment("Blocks between traps that share unattended catches: while a trap holds an unattended",
					"catch, no other trap within this distance makes one. Lured catches are not limited. 0 = no limit.")
					.defineInRange("rabbitTrapPassiveSpacing", 8, 0, 64);
			fullChanceTicks = b.comment("Game ticks a trap must be left alone to reach the highest unattended catch chance (95 %).",
					"The chance grows evenly up to it, rolled every 1200 ticks and once when the trap's chunk loads again.")
					.defineInRange("rabbitTrapFullChanceTicks", 24000, 1200, 1_200_000);
			b.pop();
		}

		public int passiveSpacing() { return SPEC.isLoaded() ? passiveSpacing.get() : 8; }
		public int fullChanceTicks() { return SPEC.isLoaded() ? fullChanceTicks.get() : 24000; }
	}

	/** {@code [fruit_tree_growth]}: fruit trees that keep growing ({@code trees.FruitTreeGrowth}, vinery.md). */
	public static final class FruitTreeGrowth {
		private final Map<String, ForgeConfigSpec.BooleanValue> trees = new LinkedHashMap<>();
		public final ForgeConfigSpec.IntValue daysPerBranch;
		public final ForgeConfigSpec.IntValue largestSize;
		public final ForgeConfigSpec.DoubleValue saplingDropFactor;

		private FruitTreeGrowth(ForgeConfigSpec.Builder b) {
			b.comment("Standing fruit trees, wild and planted, keep growing: now and then one branch of 2 or 3 logs with leaves",
					"from the end of a log, while their chunk is loaded. A branch only takes air, grass and the tree's own leaves.")
					.push("fruit_tree_growth");
			daysPerBranch = b.comment("Game days between two branches of one tree.").defineInRange("daysPerBranch", 7, 1, 365);
			largestSize = b.comment("A tree with this many logs grows no more branches. 0 = no limit.")
					.defineInRange("largestSize", 0, 0, 4096);
			saplingDropFactor = b.comment("Sapling drops from the leaves of the trees switched on below, as a part of the usual chance",
					"(0.25 = 75 % fewer, 1 = unchanged).").defineInRange("saplingDropFactor", 0.25, 0.0, 1.0);
			b.comment("Which trees keep growing. Read when the world starts. apple and cherry are Vinery's, the rest Fruits Delight's.")
					.push("trees");
			for (String key : com.SaintAlfonzo.creativedelight.trees.FruitTrees.keys()) trees.put(key, b.define(key, false));
			b.pop(2);
		}

		public boolean on(String tree) {
			ForgeConfigSpec.BooleanValue v = trees.get(tree);
			return v != null && v.get();
		}
	}
}
