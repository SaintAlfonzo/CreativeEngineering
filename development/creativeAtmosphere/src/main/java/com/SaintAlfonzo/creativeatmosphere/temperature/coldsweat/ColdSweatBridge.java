// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature.coldsweat;

import com.SaintAlfonzo.creativeatmosphere.CreativeAtmosphere;
import com.SaintAlfonzo.creativeatmosphere.AtmosphereConfig;
import com.SaintAlfonzo.creativeatmosphere.temperature.BodyTemperature;
import com.SaintAlfonzo.creativeatmosphere.temperature.Clothing;
import com.SaintAlfonzo.creativeatmosphere.temperature.ClothingRules;
import com.SaintAlfonzo.creativeatmosphere.temperature.FoodTemp;
import com.SaintAlfonzo.creativeatmosphere.temperature.TempParams;
import com.SaintAlfonzo.creativeatmosphere.temperature.WorldTemperature;
import com.momosoftworks.coldsweat.api.event.common.insulation.InsulationTickEvent;
import com.momosoftworks.coldsweat.api.event.common.temperautre.TempModifierEvent;
import com.momosoftworks.coldsweat.api.event.core.init.DefaultTempModifiersEvent;
import com.momosoftworks.coldsweat.api.event.core.registry.TempModifierRegisterEvent;
import com.momosoftworks.coldsweat.api.temperature.modifier.FoodTempModifier;
import com.momosoftworks.coldsweat.api.temperature.modifier.TempModifier;
import com.momosoftworks.coldsweat.api.temperature.modifier.WaterskinTempModifier;
import com.momosoftworks.coldsweat.api.util.Temperature;
import com.momosoftworks.coldsweat.api.util.placement.Matcher;
import com.momosoftworks.coldsweat.api.util.placement.Placement;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;

/**
 * The pack's world temperature in Cold Sweat (plan_cold_sweat.md 3, row temperature #2). Loaded only when Cold Sweat
 * is (CreativeAtmosphere checks ModList first). Registers {@link PackWorldModifier} by id and puts it first on every
 * player's WORLD trait; mobs keep Cold Sweat's own (all off) until phase 6. Holds players' Cold Sweat body
 * temperature at 0 (phase 3). Phase 4: its insulation feeds the clothing table, and its waterskins and foods move the
 * pack's body temperature instead of its own.
 */
public final class ColdSweatBridge {

	private ColdSweatBridge() {}

	public static final ResourceLocation WORLD_ID = new ResourceLocation(CreativeAtmosphere.MOD_ID, "world");

	public static void register() {
		MinecraftForge.EVENT_BUS.addListener(ColdSweatBridge::onRegister);
		MinecraftForge.EVENT_BUS.addListener(ColdSweatBridge::onDefaults);
		MinecraftForge.EVENT_BUS.addListener(ColdSweatBridge::onPlayerTick);
		MinecraftForge.EVENT_BUS.addListener(ColdSweatBridge::onInsulationTick);
		com.SaintAlfonzo.creativeatmosphere.temperature.Rooms.machine = ColdSweatBridge::roomHeat;
		MinecraftForge.EVENT_BUS.addListener(HearthFuelTooltip::onTooltip);
		MinecraftForge.EVENT_BUS.addListener(Supercooled::onTooltip);
		// smokestacks placed or broken after the first tick (CS-173, rows temperature #41, #58)
		MinecraftForge.EVENT_BUS.addListener(SmokestackRecheck::onNeighborNotify);
		MinecraftForge.EVENT_BUS.addListener(NoChameleon::onJoin);
		WaterskinBridge.register();
		MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, true, ColdSweatBridge::onModifierAdd);
	}

	private static final double[] IDLE = {};

	/**
	 * A Hearth, Boiler or Icebox as a heater of its room (row temperature #136, D6): with hot fuel where it is under
	 * comfortable outside, with cold fuel above it, off on a redstone signal; the worth and the limits of the effect it
	 * gives elsewhere (Warmth to warm's hot edge, Frigidness to chilly's cold edge), whole in the volume Cold Sweat gives
	 * the machine (CA-30).
	 */
	private static double[] roomHeat(net.minecraft.world.level.block.entity.BlockEntity be, double outside, TempParams p) {
		if (!(be instanceof com.momosoftworks.coldsweat.common.blockentity.HearthBlockEntity hearth)) return null;
		if (be.getLevel() == null || be.getLevel().hasNeighborSignal(be.getBlockPos())) return IDLE;
		double worth = p.thermalLevels * p.levelPoints;
		com.SaintAlfonzo.creativeatmosphere.temperature.HeatParams h = com.SaintAlfonzo.creativeatmosphere.temperature.BlockHeat.heat();
		double air = be instanceof com.momosoftworks.coldsweat.common.blockentity.BoilerBlockEntity ? h.boilerAir
				: be instanceof com.momosoftworks.coldsweat.common.blockentity.IceboxBlockEntity ? h.iceboxAir : h.hearthAir;
		if (outside < p.edges[2] && hearth.getHotFuel() > 0) return new double[] {worth, p.edges[4] - 0.01, air};
		if (outside > p.edges[3] && hearth.getColdFuel() > 0) return new double[] {-worth, p.edges[1], air};
		return IDLE;
	}

	/**
	 * Phase 4 (row temperature #8), narrowed by row temperature #55: only Cold Sweat's insulating curios still count, as
	 * points for the clothing table. Sewn insulation is the pack's kinds (temperature/sewing/), and the built-in points
	 * of Cold Sweat's insulating armor are dropped (CS-114); its armor-point protection is not counted (EX-11).
	 */
	private static void onInsulationTick(InsulationTickEvent event) {
		Player player = event.getPlayer();
		Clothing.setInsulation(player.getUUID(), event.getProperty("cold_curios"), event.getProperty("heat_curios"));
	}

	/**
	 * Phase 4 (rows temperature #18, #19): Cold Sweat's waterskins and foods change its own body temperature, which the
	 * bridge holds at 0 for players, so they would do nothing. Their modifiers are turned into the pack's: a waterskin
	 * (drunk or poured over the head) moves the pack's body temperature by its total, in points
	 * ({@code coldSweatBodyPoints}); a timed food becomes Warmed or Chilled for its duration, an instant one moves the
	 * body. A waterskin's food entry is skipped (the waterskin itself is counted once). Hearth, Boiler and Icebox need
	 * nothing here: Clothing reads their Warmth and Frigidness effects.
	 */
	private static void onModifierAdd(TempModifierEvent.Add event) {
		if (!(event.getEntity() instanceof Player player) || player.level.isClientSide) return;
		if (!AtmosphereConfig.TEMPERATURE.effects.coldSweatVisuals.get()) return;
		Temperature.Trait trait = event.getTrait();
		TempModifier mod = event.getModifier();
		if (mod instanceof WaterskinTempModifier && trait == Temperature.Trait.CORE) {
			// phase 5 (row temperature #10): the drink or pour is the pack's, from the skin's water (WaterskinBridge)
			event.setCanceled(true);
		} else if (mod instanceof FoodTempModifier && (trait == Temperature.Trait.CORE || trait == Temperature.Trait.BASE)) {
			event.setCanceled(true);
			String item = mod.getNBT().getString("item");
			if ("cold_sweat:filled_waterskin".equals(item)) return;
			double units = mod.getNBT().getDouble("temperature");
			int duration = mod.getNBT().getInt("duration");
			if (units == 0) return;
			if ("cold_sweat:soul_sprout".equals(item)) {
				// row temperature #102 (CS-137): no Chilled; the body moves toward warm's middle by the sprout's size,
				// from either side, never past it, spread over soulSproutSeconds (CS-195)
				TempParams p = WorldTemperature.params();
				BodyTemperature.addSoulSprout(player, Math.abs(ClothingRules.fromColdSweatBody(units, p)), p);
				return;
			}
			if (duration > 0) {
				FoodTemp.apply(player, units > 0, duration);
			} else {
				TempParams p = WorldTemperature.params();
				BodyTemperature.set(player, BodyTemperature.get(player) + ClothingRules.fromColdSweatBody(units, p));
			}
		}
	}

	/**
	 * Phase 3 (CS-58): the pack's body temperature drives what players feel, so Cold Sweat's own body temperature is
	 * held at 0 (no Cold Sweat damage, slowdowns or sleep refusals from it); its visuals read the pack's value through
	 * ColdSweatVisuals. Once a second, server side.
	 */
	private static void onPlayerTick(TickEvent.PlayerTickEvent event) {
		if (event.phase != TickEvent.Phase.END || event.player.level.isClientSide || event.player.tickCount % 20 != 7) return;
		if (!AtmosphereConfig.TEMPERATURE.effects.coldSweatVisuals.get()) return;
		if (Temperature.get(event.player, Temperature.Trait.CORE) != 0) Temperature.set(event.player, Temperature.Trait.CORE, 0);
	}

	private static void onRegister(TempModifierRegisterEvent event) {
		event.register(WORLD_ID, PackWorldModifier::new);
	}

	private static void onDefaults(DefaultTempModifiersEvent event) {
		if (!(event.getEntity() instanceof Player)) return;
		if (!AtmosphereConfig.TEMPERATURE.enabled.get() || !AtmosphereConfig.TEMPERATURE.coldSweatWorld.get()) return;
		event.addModifier(Temperature.Trait.WORLD, new PackWorldModifier().tickRate(10),
				Placement.FIRST.noDuplicates(Matcher.SAME_CLASS));
	}
}
