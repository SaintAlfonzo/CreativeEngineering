package com.SaintAlfonzo.creativemagic;

import com.SaintAlfonzo.creativemagic.shared.GatedMixinPlugin;

import java.util.List;
import java.util.Map;

/**
 * Mixin config plugin for creativemagic.mixins.json: the table form of the shared {@link GatedMixinPlugin}
 * (development/shared/mixinplugin). A Magic mixin on a class of one mod applies only when that mod is loaded; the two Aptitude
 * mixins target vanilla and always apply.
 */
public class MagicMixinPlugin extends GatedMixinPlugin {

	private static final List<String> NEA = List.of("nock_enough_arrows");
	private static final List<String> BOTANIA = List.of("botania");
	private static final List<String> PNC = List.of("pneumaticcraft");
	private static final List<String> SOPHISTICATED = List.of("sophisticatedcore");

	private static final Map<String, List<String>> NEEDS_MOD = Map.ofEntries(
			// Nock Enough Arrows' Cycle, Stockpile and Recovery: not on tables, books or trades
			Map.entry("CycleEnchantmentMixin", NEA),
			Map.entry("StockpileEnchantmentMixin", NEA),
			Map.entry("RecoveryEnchantmentMixin", NEA),
			// Botania Trinket Case holds any item ([botania] trinketCaseAnyItem, compat/TrinketCaseRules)
			Map.entry("TrinketCaseInventoryMixin", BOTANIA),
			Map.entry("TrinketCaseSlotMixin", BOTANIA),
			Map.entry("TrinketCaseMenuMixin", BOTANIA),
			Map.entry("ItemBackedInventoryAccessor", BOTANIA),
			// Liquid XP bridge (fluid/FluidBridge)
			Map.entry("MemoryStickItemMixin", PNC),
			Map.entry("PneumaticCraftUtilsMixin", PNC),
			Map.entry("XPFluidManagerMixin", PNC),
			Map.entry("XpHelperMixin", SOPHISTICATED),
			Map.entry("XpPumpUpgradeWrapperMixin", SOPHISTICATED),
			// Immersive Portals: ordinary fire builds no portals, Dark Fire does (plan_portal_changes.md 1)
			Map.entry("IPFireGateMixin", List.of("imm_ptl_core")),
			// Lightning on a portal frame: Immersive Weathering's crying obsidian growth skipped (PortalFrameGuard)
			Map.entry("IWLightningPortalFrameMixin", List.of("immersive_weathering")));

	public MagicMixinPlugin() {
		super("[creativemagic]", NEEDS_MOD);
	}
}
