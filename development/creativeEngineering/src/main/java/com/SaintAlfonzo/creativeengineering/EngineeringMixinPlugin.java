package com.SaintAlfonzo.creativeengineering;

import com.SaintAlfonzo.creativeengineering.shared.GatedMixinPlugin;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Mixin config plugin for creativeengineering.mixins.json: the table form of the shared {@link GatedMixinPlugin}
 * (development/shared/mixinplugin). A mixin in {@link #NEEDS_MOD} applies only when its mod is loaded (each one targets
 * a class of that mod, or serves only that mod). The rest target vanilla and always apply. The mixins use SRG names
 * with remap = false and creativeengineering$ member prefixes.
 */
public class EngineeringMixinPlugin extends GatedMixinPlugin {

	private static final List<String> IE = List.of("immersiveengineering");
	private static final List<String> POSTS = List.of("immersiveposts");
	private static final List<String> CREATE = List.of("create");
	private static final List<String> DREAMS = List.of("create_dd");
	private static final List<String> PNEUMATIC = List.of("pneumaticcraft");
	private static final List<String> JEI = List.of("jei");

	private static final Map<String, List<String>> NEEDS_MOD = Map.ofEntries(
			// IE tag utils (arc recycling springs), concrete set time, the sawmill blade routing (sawmill/)
			Map.entry("IETagUtilsMixin", IE),
			// Electrified rows (electrified/)
			Map.entry("ServerLevelBlockChangeMixin", IE),
			Map.entry("ServerPlayerGameModeRowUseMixin", IE),
			Map.entry("EnergyConnectorOffsetMixin", IE),
			Map.entry("IEConcreteSetTimeMixin", IE),
			Map.entry("SawmillRecipeMixin", IE),
			Map.entry("SawmillRecipeSerializerMixin", IE),
			Map.entry("SawmillProcessMixin", IE),
			// Immersive Posts materials (compat/ImmersivePostsMaterials); the TagLoader mixin serves only that mod
			Map.entry("ImmersivePostsRegistrationMixin", POSTS),
			Map.entry("ImmersivePostsValidItemMixin", POSTS),
			Map.entry("TagLoaderImmersivePostsMixin", POSTS),
			// Exclusive results on Create processing recipes (fan/)
			Map.entry("ProcessingRecipeMixin", CREATE),
			Map.entry("ProcessingRecipeSerializerMixin", CREATE),
			// Result pools (fan/ResultPools, plan_flesh_recipes.md 5.3): crushing and milling output cap, crusher inventory
			Map.entry("CrushingOutputCapMixin", CREATE),
			Map.entry("ProcessingInventoryMixin", CREATE),
			// Sequenced assembly keeps gear NBT, Builder's Tea pipe
			// Haste icon, IE fluid inputs by id with subset NBT match, drink fluid effect lines in JEI
			Map.entry("SequencedAssemblyRecipeMixin", CREATE),
			Map.entry("CreateTeaPipeIconMixin", CREATE),
			// Pneumatic armor keeps gear NBT
			Map.entry("PressurizableArmorMixin", PNEUMATIC),
			Map.entry("FluidTagInputMixin", IE),
			// Sawdust in the coke oven's container slot
			Map.entry("CokeOvenSawdustMixin", IE),
			Map.entry("CokeOvenMenuMixin", IE),
			Map.entry("JeiFluidHelperTooltipMixin", JEI),
			// Dreams and Desires drill and saw
			Map.entry("ExcavationDrillItemMixin", DREAMS),
			Map.entry("DeforesterSawItemMixin", DREAMS));

	/**
	 * Tested version ranges (Maven syntax), from the version the pack runs to the next minor release; outside one, that
	 * mod's mixins are skipped with one warning instead of crashing (GatedMixinPlugin). The same bounds as Common's and
	 * Compat's tables.
	 */
	private static final Map<String, String> MOD_RANGE = Map.ofEntries(
			Map.entry("create", "[0.5.1.i,0.5.2)"),
			Map.entry("immersiveengineering", "[1.19.2-9.2.4-170,1.19.2-9.3)"),
			Map.entry("computercraft", "[1.101.4,1.102)"),
			Map.entry("jei", "[11.8.1.1034,11.9)"),
			Map.entry("xaeroworldmap", "[1.40.11,1.41)"),
			Map.entry("ftbchunks", "[1902.4.7-build.420,1902.5)"));

	public EngineeringMixinPlugin() {
		super("[creativeengineering]", NEEDS_MOD, MOD_RANGE);
	}

	/** Mixins on Create's JEI categories: they need Create and JEI both, where the table gate is any of its mods. */
	private static final Set<String> NEEDS_CREATE_AND_JEI = Set.of("JeiCrushingPoolsMixin", "JeiMillingPoolsMixin");

	/** Package of the mixins on Create's ComputerCraft code (create6/cc): they need Create and CC: Tweaked both. */
	private static final String COMPUTERS = ".mixin.cc.";

	/** Package of the train map's mixins (create6/trainmap): they need Create, and the two on a map mod also that mod. */
	private static final String TRAIN_MAP = ".mixin.trainmap.";

	@Override
	public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
		if (mixinClassName.contains(COMPUTERS)) return modOn("create") && modOn("computercraft");
		if (mixinClassName.contains(TRAIN_MAP)) {
			return modOn("create") && switch (mixinClassName.substring(mixinClassName.lastIndexOf('.') + 1)) {
				case "GuiMapMixin" -> modOn("xaeroworldmap");
				case "RegionMapPanelMixin" -> modOn("ftbchunks");
				default -> true;
			};
		}
		if (NEEDS_CREATE_AND_JEI.contains(mixinClassName.substring(mixinClassName.lastIndexOf('.') + 1)))
			return modOn("create") && modOn("jei");
		return super.shouldApplyMixin(targetClassName, mixinClassName);
	}
}
