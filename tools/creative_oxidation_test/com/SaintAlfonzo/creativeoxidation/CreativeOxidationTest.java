// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeoxidation;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;

/**
 * Headless checks of Creative Oxidation (plan_creative_oxidation.md P1, P2, P6): the 38 target ids, the staged art, the B1 decision that
 * StateDefinitionBuilderMixin asks (properties only while Registrate builds a target id; vanilla iron bars and doors,
 * built outside Registrate, and create:andesite_casing get none), the B2 random tick decisions, the aging chances, the
 * item NBT round trip and the creativeoxidation:staged matching rule (R10).
 *
 * The mixins themselves are not applied in a plain JVM, so the state definition check runs the decision with the real
 * owners (vanilla blocks after Bootstrap) in the same begin/take/end order the two mixins use; the live check is
 * SQ-OXD-07.
 */
public class CreativeOxidationTest {
	static int fails = 0, checks = 0;

	static void check(boolean ok, String what) {
		checks++;
		if (!ok) fails++;
		System.out.println((ok ? "ok   " : "FAIL ") + what);
	}

	/** Registrate builds {@code id} (null: the block is not built through Registrate) whose constructor makes {@code owner}'s state definition. */
	static boolean build(String id, Object owner) {
		if (id == null) return OxidationTargets.takeForStateDefinition(owner instanceof net.minecraft.world.level.block.Block);
		OxidationTargets.beginBuild(id);
		try {
			return OxidationTargets.takeForStateDefinition(owner instanceof net.minecraft.world.level.block.Block);
		} finally {
			OxidationTargets.endBuild();
		}
	}

	public static void main(String[] args) throws Exception {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();

		// target list (plan 2.1 + 2.2)
		List<String> ids = OxidationTargets.ORDERED_BLOCK_IDS;
		check(ids.size() == 38, "38 target ids (" + ids.size() + ")");
		check(new HashSet<>(ids).size() == ids.size(), "no duplicate target id");
		check(ids.stream().filter(i -> i.startsWith("create:")).count() == 18, "18 Create ids");
		check(ids.stream().filter(i -> i.startsWith("createdeco:")).count() == 13, "13 Create Deco ids");
		check(ids.stream().filter(i -> i.startsWith("design_decor:")).count() == 6, "6 Design n' Decor ids (boiler, bolt, catwalk, floodlight with 2.2b art since R27; the rest without fitting upstream art left out)");
		check(ids.contains("creativeoxidation:copper_cauldron"), "the copper cauldron (blocks/new #16)");
		String tag = java.nio.file.Files.readString(java.nio.file.Path.of(
				"development/creativeEngineering/members/creativeoxidation/src/main/resources/data/creativeoxidation/tags/blocks/oxidizable_blocks.json"));
		check(ids.stream().allMatch(i -> tag.contains("\"" + i + "\"")) && tag.split("\"(create|createdeco|design_decor|creativeoxidation):").length - 1 == ids.size(),
				"oxidizable_blocks tag lists exactly the target ids");
		check(!OxidationTargets.isTarget("create:copper_table_cloth") && !OxidationTargets.isTarget("dndecor:copper_boiler"),
				"absent upstream ids dropped");

		// P6 art: every manifest sprite has its three staged copies; every staged partial model is present
		String res = "development/creativeEngineering/members/creativeoxidation/src/main/resources/assets/creativeoxidation/";
		List<String> manifest = java.nio.file.Files.readAllLines(java.nio.file.Path.of(res + "oxidizable_textures.txt")).stream()
				.map(String::trim).filter(l -> !l.isEmpty() && !l.startsWith("#")).toList();
		List<String> missingArt = new java.util.ArrayList<>();
		for (String entry : manifest) {
			String ns = entry.substring(0, entry.indexOf(':'));
			String path = entry.substring(entry.indexOf(':') + 1);
			String root = path.substring(0, path.indexOf('/'));
			String rest = path.substring(path.indexOf('/') + 1);
			for (String stage : List.of("exposed", "weathered", "oxidized")) {
				String file = res + "textures/" + root + "/" + stage + "/" + (ns.equals("create") ? "" : "compat/" + ns + "/") + rest + ".png";
				if (!java.nio.file.Files.exists(java.nio.file.Path.of(file))) missingArt.add(file);
			}
		}
		check(manifest.size() == 77 && missingArt.isEmpty(), "77 manifest sprites, each with 3 staged PNGs (missing " + missingArt + ")");
		long partials = 0;
		for (String stage : List.of("exposed", "weathered", "oxidized")) {
			for (String part : List.of("steam_engine/gauge", "steam_engine/gauge_dial", "portable_fluid_interface/block_top",
					"portable_fluid_interface/block_middle", "portable_fluid_interface/block_middle_powered", "fluid_valve/pointer")) {
				if (java.nio.file.Files.exists(java.nio.file.Path.of(res + "models/block/" + stage + "/" + part + ".json"))) partials++;
			}
		}
		check(partials == 18, "18 staged partial models (" + partials + ")");

		// B1: properties only while Registrate builds a target id
		check(!build(null, Blocks.IRON_BARS), "vanilla IronBarsBlock (not built by Registrate): no properties");
		check(!build(null, Blocks.OAK_DOOR), "vanilla DoorBlock: no properties");
		check(!build(null, Blocks.GLASS_PANE), "vanilla glass pane: no properties");
		check(!build("create:andesite_casing", Blocks.IRON_BARS), "create:andesite_casing (a CasingBlock, not a target): no properties");
		check(!build("create:framed_glass_pane", Blocks.GLASS_PANE), "create:framed_glass_pane: no properties");
		check(!build("everythingcopper:copper_door", Blocks.OAK_DOOR), "another mod's door: no properties");
		check(build("create:fluid_pipe", Blocks.IRON_BARS), "create:fluid_pipe: properties");
		check(build("createdeco:copper_bars", Blocks.IRON_BARS), "createdeco:copper_bars: properties");
		check(build("create:copper_door", Blocks.OAK_DOOR), "create:copper_door: properties");
		check(build("design_decor:copper_light", Blocks.IRON_BARS), "design_decor:copper_light: properties");
		check(build("design_decor:copper_catwalk", Blocks.IRON_BARS), "design_decor:copper_catwalk (R27): properties");
		check(!build("design_decor:copper_boiler_large", Blocks.IRON_BARS), "design_decor:copper_boiler_large (no 2.2b counterpart, R44): no properties");
		check(!build("design_decor:copper_screw", Blocks.IRON_BARS), "design_decor:copper_screw (no fitting art): no properties");

		OxidationTargets.beginBuild("create:fluid_pipe");
		check(!OxidationTargets.takeForStateDefinition(((Object) Fluids.WATER) instanceof net.minecraft.world.level.block.Block),
				"a non-block owner inside the window: no properties");
		check(OxidationTargets.takeForStateDefinition(true), "the block after it still gets them");
		check(!OxidationTargets.takeForStateDefinition(true), "a second block in the same factory call: none (id used up)");
		OxidationTargets.endBuild();
		check(!build(null, Blocks.IRON_BARS), "nothing pending after the factory returns");

		OxidationTargets.beginBuild("create:spout");
		AtomicReference<Boolean> other = new AtomicReference<>();
		Thread t = new Thread(() -> other.set(OxidationTargets.takeForStateDefinition(true)));
		t.start();
		t.join();
		check(Boolean.FALSE.equals(other.get()), "pending id is per thread");
		OxidationTargets.endBuild();

		// B2: random ticks
		check(OxidationRules.isAging(true, false, OxidationStage.UNAFFECTED), "unaffected unwaxed target ages");
		check(!OxidationRules.isAging(true, true, OxidationStage.EXPOSED), "waxed does not age");
		check(!OxidationRules.isAging(true, false, OxidationStage.OXIDIZED), "oxidized does not age");
		check(!OxidationRules.isAging(false, false, OxidationStage.EXPOSED), "not in the tag: does not age");
		check(Boolean.TRUE.equals(OxidationRules.forceRandomTicking(true)), "aging state: isRandomlyTicking forced true");
		check(OxidationRules.forceRandomTicking(false) == null, "other states fall through to the block (B2)");
		check(OxidationRules.runOwnRandomTick(true, false), "a block that ticks by itself keeps its own randomTick");
		check(!OxidationRules.runOwnRandomTick(false, false), "a block that ticks only to age: own randomTick (tick()) skipped");
		check(!OxidationRules.runOwnRandomTick(true, true), "state just aged: own randomTick skipped");

		// copper cauldron (blocks/new #16, R69)
		int[] capacity = {3, 3, 2, 1};
		boolean fits = true;
		for (OxidationStage stage : OxidationStage.values()) {
			fits &= OxidationRules.cauldronCapacity(stage, false) == capacity[stage.ordinal()] && OxidationRules.cauldronCapacity(stage, true) == 3
					&& OxidationRules.cauldronLeakChance(stage, true) == 0 && (OxidationRules.cauldronLeakChance(stage, false) > 0) == (capacity[stage.ordinal()] < 3);
		}
		check(fits, "cauldron holds 3, 3, 2, 1 levels, waxed 3; only unwaxed weathered and oxidized ones leak");
		check(Math.abs(OxidationRules.cauldronLeakChance(OxidationStage.WEATHERED, false) - 0.2276) < 0.0005
				&& Math.abs(OxidationRules.cauldronLeakChance(OxidationStage.OXIDIZED, false) - 0.5689) < 0.0005, "leak chance per random tick 0.228 and 0.569");
		((net.minecraft.core.MappedRegistry<?>) (Object) net.minecraft.core.Registry.BLOCK).unfreeze();
		var cauldron = new com.SaintAlfonzo.creativeoxidation.cauldron.CopperCauldronBlock(
				net.minecraft.world.level.block.state.BlockBehaviour.Properties.of(net.minecraft.world.level.material.Material.METAL));
		var water = com.SaintAlfonzo.creativeoxidation.cauldron.CopperCauldronBlock.Content.WATER;
		var lava = com.SaintAlfonzo.creativeoxidation.cauldron.CopperCauldronBlock.Content.LAVA;
		var level = com.SaintAlfonzo.creativeoxidation.cauldron.CopperCauldronBlock.LEVEL;
		var old = cauldron.defaultBlockState().setValue(OxidationProperties.STAGE, OxidationStage.OXIDIZED).setValue(OxidationProperties.WAXED, false);
		check(cauldron.with(old, water, 3).getValue(level) == 1 && cauldron.with(old, lava, 3).getValue(level) == 3, "oxidized: a water bucket leaves 1 level, lava 3");
		check(cauldron.takes(old, water) && !cauldron.takes(cauldron.with(old, water, 1), water) && !cauldron.takes(cauldron.with(old, lava, 3), water),
				"takes water empty, not at its capacity nor over lava");
		check(cauldron.isRandomlyTicking(cauldron.with(old, water, 1)) && !cauldron.isRandomlyTicking(old) && !cauldron.isRandomlyTicking(cauldron.with(old, lava, 3)),
				"random ticks only with water to lose");

		// sprays (mod-integration #226)
		var wax = com.SaintAlfonzo.creativeoxidation.spray.Treatment.WAX;
		var age = com.SaintAlfonzo.creativeoxidation.spray.Treatment.OXIDIZE;
		check(wax.nextPaths("tall_ec_exposed_copper_door").equals(List.of("tall_ec_waxed_exposed_copper_door"))
				&& wax.nextPaths("chipped_copper_anvil").equals(List.of("waxed_chipped_copper_anvil")) && wax.nextPaths("waxed_copper_door").isEmpty(),
				"coating: names of the waxed block");
		check(age.nextPaths("tall_ec_weathered_copper_door").equals(List.of("tall_ec_oxidized_copper_door"))
				&& age.nextPaths("chipped_copper_anvil").contains("chipped_exposed_copper_anvil") && age.nextPaths("copper_fence").contains("exposed_copper_fence")
				&& age.nextPaths("oxidized_copper_fence").isEmpty() && age.nextPaths("waxed_copper_fence").isEmpty(), "oxidizer: names of the next stage");
		check(wax.treatItem(new ItemStack(Items.COPPER_BLOCK)).is(Items.WAXED_COPPER_BLOCK) && age.treatItem(new ItemStack(Items.COPPER_BLOCK)).is(Items.EXPOSED_COPPER)
				&& age.treatItem(new ItemStack(Items.OXIDIZED_COPPER)).isEmpty() && age.treatItem(new ItemStack(Items.WAXED_COPPER_BLOCK)).isEmpty()
				&& wax.treatItem(new ItemStack(Items.IRON_BLOCK)).isEmpty(), "sprays on vanilla copper items");
		check(wax.applies(Blocks.CUT_COPPER_STAIRS.defaultBlockState()) && age.applies(Blocks.WEATHERED_COPPER.defaultBlockState())
				&& !age.applies(Blocks.OXIDIZED_COPPER.defaultBlockState()) && !wax.applies(Blocks.WAXED_COPPER_BLOCK.defaultBlockState())
				&& !age.applies(Blocks.COPPER_ORE.defaultBlockState()) && !wax.applies(Blocks.COPPER_ORE.defaultBlockState()), "sprays: which blocks they change");

		// chances
		check(OxidationRules.attemptChance(0.0) == 0.0, "speedFactor 0: no attempts");
		check(Math.abs(OxidationRules.attemptChance(1.0) - 0.05688889) < 1e-7, "speedFactor 1: vanilla 0.0569");
		check(Math.abs(OxidationRules.attemptChance(2.0) - (1 - 0.94311111 * 0.94311111)) < 1e-9, "speedFactor 2: two vanilla tries");
		check(OxidationRules.attemptChance(100.0) > 0.99, "speedFactor 100: near certain");
		check(OxidationRules.stepChance(OxidationStage.UNAFFECTED, 0, 0) == 0.75F, "alone, unaffected: 0.75");
		check(OxidationRules.stepChance(OxidationStage.EXPOSED, 0, 0) == 1.0F, "alone, exposed: 1");
		check(Math.abs(OxidationRules.stepChance(OxidationStage.EXPOSED, 3, 0) - 1F / 16F) < 1e-6, "3 same-age neighbors: (1/4)^2");

		// stages
		check(OxidationStage.UNAFFECTED.next() == OxidationStage.EXPOSED && OxidationStage.OXIDIZED.next() == OxidationStage.OXIDIZED, "next");
		check(OxidationStage.UNAFFECTED.previous() == OxidationStage.UNAFFECTED && OxidationStage.OXIDIZED.previous() == OxidationStage.WEATHERED, "previous");
		check(OxidationStage.byName("bogus") == null && OxidationStage.fromSerializedName("bogus") == OxidationStage.UNAFFECTED, "unknown stage name");

		// item NBT
		ItemStack plain = new ItemStack(Items.IRON_BARS);
		ItemStack weatheredWaxed = OxidationItemData.staged(plain, OxidationStage.WEATHERED, true);
		check(plain.getTag() == null, "staged() leaves the base stack alone");
		check(OxidationItemData.read(weatheredWaxed).equals(Optional.of(new OxidationItemData.StoredState(OxidationStage.WEATHERED, true))), "round trip weathered waxed");
		check(!weatheredWaxed.hasCustomHoverName(), "no stored custom name (R3)");
		ItemStack back = weatheredWaxed.copy();
		OxidationItemData.write(back, OxidationStage.UNAFFECTED, false);
		check(back.getTag() == null && ItemStack.isSameItemSameTags(back, plain), "back to plain: no empty tag, stacks with a fresh item");
		check(OxidationItemData.read(OxidationItemData.staged(plain, OxidationStage.UNAFFECTED, true)).isPresent(), "waxed unaffected is a variant");
		check("item.creativeoxidation.variant.waxed.weathered".equals(OxidationItemData.variantKey(new OxidationItemData.StoredState(OxidationStage.WEATHERED, true))), "variant lang key");

		// R10 staged ingredient
		StagedIngredient unaffected = new StagedIngredient(Items.IRON_BARS, OxidationStage.UNAFFECTED, false);
		StagedIngredient exposed = new StagedIngredient(Items.IRON_BARS, OxidationStage.EXPOSED, false);
		ItemStack exposedStack = OxidationItemData.staged(plain, OxidationStage.EXPOSED, false);
		check(unaffected.test(plain), "unaffected ingredient takes a plain item");
		check(!unaffected.test(exposedStack), "unaffected ingredient refuses a staged item");
		check(!unaffected.test(OxidationItemData.staged(plain, OxidationStage.UNAFFECTED, true)), "unaffected ingredient refuses waxed");
		check(exposed.test(exposedStack) && !exposed.test(plain), "exposed ingredient takes exposed only");
		check(!exposed.test(OxidationItemData.staged(plain, OxidationStage.EXPOSED, true)), "exposed ingredient refuses waxed exposed");
		check(!exposed.test(OxidationItemData.staged(new ItemStack(Items.OAK_DOOR), OxidationStage.EXPOSED, false)), "other item refused");
		check(!exposed.isSimple(), "not a simple ingredient (NBT matters)");
		check(exposed.getItems().length == 1 && OxidationItemData.read(exposed.getItems()[0]).isPresent(), "display stack carries the stage");
		StagedIngredient parsed = StagedIngredient.Serializer.INSTANCE.parse(exposed.toJson().getAsJsonObject());
		check(parsed.item() == Items.IRON_BARS && parsed.stage() == OxidationStage.EXPOSED && !parsed.waxed(), "JSON round trip");
		check(net.minecraft.world.item.crafting.Ingredient.of(Items.IRON_BARS).test(exposedStack), "a plain item ingredient still takes a staged item (R15)");

		// P3 drops (R51), display name
		OxidationItemData.StoredState waxedWeathered = new OxidationItemData.StoredState(OxidationStage.WEATHERED, true);
		check(OxidationItemData.kept(OxidationConfig.Keeps.NOTHING, waxedWeathered).isPlain(), "NOTHING: a plain item");
		check(OxidationItemData.kept(OxidationConfig.Keeps.STAGE, waxedWeathered).equals(new OxidationItemData.StoredState(OxidationStage.WEATHERED, false))
				&& OxidationItemData.kept(OxidationConfig.Keeps.STAGE, new OxidationItemData.StoredState(OxidationStage.UNAFFECTED, true)).isPlain(),
				"STAGE: the stage without wax; a waxed clean block drops the plain item");
		check(OxidationItemData.kept(OxidationConfig.Keeps.STAGE_AND_WAX, waxedWeathered).equals(waxedWeathered), "STAGE_AND_WAX: both");
		check(OxidationConfig.breakKeeps() == OxidationConfig.Keeps.STAGE && OxidationConfig.silkTouchKeeps() == OxidationConfig.Keeps.STAGE_AND_WAX
				&& OxidationConfig.waterAging() && OxidationConfig.jei() == OxidationConfig.JeiItems.UNWAXED && !OxidationConfig.creativeTab(),
				"defaults of R51");
		check(OxidationRules.agedLight(15, OxidationStage.UNAFFECTED) == 15 && OxidationRules.agedLight(15, OxidationStage.EXPOSED) == 12
				&& OxidationRules.agedLight(15, OxidationStage.WEATHERED) == 8 && OxidationRules.agedLight(15, OxidationStage.OXIDIZED) == 4,
				"aged lamp light 15 -> 15, 12, 8, 4 as the copper bulb (R22)");
		check(OxidationRules.agedLight(0, OxidationStage.OXIDIZED) == 0 && OxidationRules.agedLight(10, OxidationStage.WEATHERED) == 5,
				"aged lamp light: unlit stays 0, other levels scale by bulb step");
		check(OxidationTargets.isTarget("create:fluid_pipe") && !OxidationTargets.isTarget("create:andesite_casing"), "fluid pipe ages, andesite casing does not");
		check(OxidationTargets.ORDERED_BLOCK_IDS.stream().noneMatch(id -> id.contains("coin")), "coins and coinstacks do not age (R50)");
		net.minecraft.network.chat.Component base = net.minecraft.network.chat.Component.literal("Fluid Pipe");
		net.minecraft.network.chat.Component named = OxidationItemData.displayName(weatheredWaxed, base);
		check(named.getContents() instanceof net.minecraft.network.chat.contents.TranslatableContents tc
				&& "item.creativeoxidation.variant.waxed.weathered".equals(tc.getKey()) && tc.getArgs().length == 1 && tc.getArgs()[0] == base,
				"display name: Waxed Weathered %s around the item name");
		check(OxidationItemData.displayName(plain, base) == base, "plain item keeps its name");
		java.util.Map<String, String> lang = new com.google.gson.Gson().fromJson(java.nio.file.Files.readString(java.nio.file.Path.of(
				"development/creativeEngineering/members/creativeoxidation/src/main/resources/assets/creativeoxidation/lang/en_us.json")),
				new com.google.gson.reflect.TypeToken<java.util.Map<String, String>>() {}.getType());
		boolean allKeys = true;
		for (OxidationStage st : OxidationStage.values()) for (boolean w : new boolean[]{false, true}) {
			OxidationItemData.StoredState ss = new OxidationItemData.StoredState(st, w);
			if (!ss.isPlain() && !lang.containsKey(OxidationItemData.variantKey(ss))) allKeys = false;
		}
		check(allKeys, "every variant name key is in en_us.json");

		// P4 honeycomb, scrapers, soap
		check(OxidationRules.toolApplies(OxidationRules.Tool.HONEYCOMB, false, OxidationStage.OXIDIZED), "honeycomb waxes an unwaxed block");
		check(!OxidationRules.toolApplies(OxidationRules.Tool.HONEYCOMB, true, OxidationStage.EXPOSED), "honeycomb on a waxed block: no use");
		check(OxidationRules.toolApplies(OxidationRules.Tool.SCRAPER, true, OxidationStage.UNAFFECTED), "scraper takes wax off a waxed plain block");
		check(OxidationRules.toolApplies(OxidationRules.Tool.SCRAPER, false, OxidationStage.EXPOSED), "scraper scrapes an aged block");
		check(!OxidationRules.toolApplies(OxidationRules.Tool.SCRAPER, false, OxidationStage.UNAFFECTED), "scraper on a plain block: no use");
		check(OxidationRules.soapWashes(true, OxidationStage.OXIDIZED) && OxidationRules.soapWashes(false, OxidationStage.EXPOSED)
				&& OxidationRules.soapWashes(true, OxidationStage.UNAFFECTED), "soap washes waxed or aged");
		check(!OxidationRules.soapWashes(false, OxidationStage.UNAFFECTED), "soap on a plain block: no use");

		// P8: JEI world rows (state changes) and subtypes
		java.util.List<OxidationRules.Transition> tr = OxidationRules.transitions();
		java.util.Map<OxidationRules.Change, Integer> perChange = new java.util.EnumMap<>(OxidationRules.Change.class);
		for (OxidationRules.Transition x : tr) perChange.merge(x.change(), 1, Integer::sum);
		check(perChange.getOrDefault(OxidationRules.Change.HONEYCOMB, 0) == 4 && perChange.getOrDefault(OxidationRules.Change.SCRAPE, 0) == 7
				&& perChange.getOrDefault(OxidationRules.Change.LIGHTNING, 0) == 3 && perChange.getOrDefault(OxidationRules.Change.SOAP, 0) == 7,
				"JEI transitions: 4 honeycomb, 7 scrape, 3 lightning, 7 soap (" + perChange + ")");
		check(tr.stream().noneMatch(x -> x.fromStage() == x.toStage() && x.fromWaxed() == x.toWaxed()), "JEI transitions all change the state");
		check(tr.stream().filter(x -> x.change() == OxidationRules.Change.HONEYCOMB).allMatch(x -> !x.fromWaxed() && x.toWaxed() && x.fromStage() == x.toStage()),
				"honeycomb rows: same stage, waxed");
		check(tr.stream().filter(x -> x.change() == OxidationRules.Change.SCRAPE && x.fromWaxed()).allMatch(x -> !x.toWaxed() && x.fromStage() == x.toStage())
				&& tr.stream().filter(x -> x.change() == OxidationRules.Change.SCRAPE && !x.fromWaxed()).allMatch(x -> x.toStage() == x.fromStage().previous() && x.fromStage() != OxidationStage.UNAFFECTED),
				"scrape rows: wax off first, else one stage back");
		check(tr.stream().filter(x -> x.change() == OxidationRules.Change.LIGHTNING).allMatch(x -> !x.fromWaxed() && x.toStage() == OxidationStage.UNAFFECTED && !x.toWaxed()),
				"lightning rows: unwaxed aged -> unaffected");
		check(tr.stream().filter(x -> x.change() == OxidationRules.Change.SOAP).allMatch(x -> x.toStage() == OxidationStage.UNAFFECTED && !x.toWaxed()),
				"soap rows: -> plain");
		check(!OxidationRules.lightningCleans(true, OxidationStage.OXIDIZED) && !OxidationRules.lightningCleans(false, OxidationStage.UNAFFECTED)
				&& OxidationRules.lightningCleans(false, OxidationStage.WEATHERED), "lightning cleans unwaxed aged only");

		check(!OxidationJeiData.state(OxidationStage.UNAFFECTED, false).has("nbt"), "JEI data: plain state has no NBT");
		String snbt = OxidationJeiData.state(OxidationStage.WEATHERED, true).get("nbt").getAsString();
		check(snbt.contains("CreativeOxidationStage:\"weathered\"") && snbt.contains("CreativeOxidationWaxed:1b"), "JEI data: SNBT " + snbt);
		var interp = com.SaintAlfonzo.creativeoxidation.compat.jei.OxidationJEI.INTERPRETER;
		var ctxIng = mezz.jei.api.ingredients.subtypes.UidContext.Ingredient;
		check("".equals(interp.apply(plain, ctxIng)) && "waxed_weathered".equals(interp.apply(weatheredWaxed, ctxIng))
				&& "exposed".equals(interp.apply(exposedStack, ctxIng))
				&& "waxed_unaffected".equals(interp.apply(OxidationItemData.staged(plain, OxidationStage.UNAFFECTED, true), ctxIng)),
				"JEI subtype: none for plain, stage and wax for the 7 variants");

		// P8c: WTHIT line
		boolean wthitKeys = lang.containsKey("creativeoxidation.wthit.label");
		for (OxidationStage st : OxidationStage.values()) for (boolean w : new boolean[]{false, true}) {
			String key = com.SaintAlfonzo.creativeoxidation.compat.wthit.OxidationWthit.lineKey(new OxidationItemData.StoredState(st, w));
			if (st == OxidationStage.UNAFFECTED && !w ? key != null : !lang.containsKey(key)) wthitKeys = false;
		}
		check(wthitKeys, "WTHIT: no line on a plain block, every other state's text is in en_us.json");

		// P5 B3: quads with the same sprite, UVs and stage share one entry, and the cache stays bounded
		var cache = new com.SaintAlfonzo.creativeoxidation.client.QuadUvCache<String>(100);
		Object sprite = new Object(), otherSprite = new Object();
		int[] made = {0};
		for (int i = 0; i < 1000; i++) {
			cache.get(new com.SaintAlfonzo.creativeoxidation.client.QuadUvCache.Key(sprite, OxidationStage.EXPOSED, new int[]{1, 2, 3, 4, 5, 6, 7, 8}), () -> "v" + made[0]++);
		}
		check(made[0] == 1 && cache.size() == 1, "quad cache: 1000 rebuilt quads with equal UVs make one entry");
		cache.get(new com.SaintAlfonzo.creativeoxidation.client.QuadUvCache.Key(sprite, OxidationStage.OXIDIZED, new int[]{1, 2, 3, 4, 5, 6, 7, 8}), () -> "v" + made[0]++);
		cache.get(new com.SaintAlfonzo.creativeoxidation.client.QuadUvCache.Key(otherSprite, OxidationStage.EXPOSED, new int[]{1, 2, 3, 4, 5, 6, 7, 8}), () -> "v" + made[0]++);
		check(made[0] == 3, "quad cache: another stage or sprite is its own entry");
		int largest = 0;
		for (int i = 0; i < 5000; i++) {
			cache.get(new com.SaintAlfonzo.creativeoxidation.client.QuadUvCache.Key(sprite, OxidationStage.EXPOSED, new int[]{i, 0, 0, 0, 0, 0, 0, 0}), () -> "x");
			largest = Math.max(largest, cache.size());
		}
		check(largest <= 100, "quad cache: never over its limit (" + largest + ")");

		// P5 B4: a remembered stage is only restored at the same place
		var here = new net.minecraft.core.BlockPos(1, 2, 3);
		var pending = new ConversionStage.Pending(net.minecraft.world.level.Level.OVERWORLD, here, new OxidationItemData.StoredState(OxidationStage.WEATHERED, true));
		check(pending.matches(net.minecraft.world.level.Level.OVERWORLD, new net.minecraft.core.BlockPos(1, 2, 3))
				&& !pending.matches(net.minecraft.world.level.Level.NETHER, here)
				&& !pending.matches(net.minecraft.world.level.Level.OVERWORLD, here.above()), "pipe swap: stage restored only at the same block and dimension");

		System.out.println(fails == 0 ? "ALL " + checks + " OK" : fails + " FAILED of " + checks);
		System.exit(fails == 0 ? 0 : 1);
	}
}
