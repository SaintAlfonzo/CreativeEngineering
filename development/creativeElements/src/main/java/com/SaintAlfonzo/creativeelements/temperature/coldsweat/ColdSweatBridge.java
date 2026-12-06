// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeelements.temperature.coldsweat;

import com.SaintAlfonzo.creativeelements.CreativeElements;
import com.SaintAlfonzo.creativeelements.ElementsConfig;
import com.momosoftworks.coldsweat.api.event.core.init.DefaultTempModifiersEvent;
import com.momosoftworks.coldsweat.api.event.core.registry.TempModifierRegisterEvent;
import com.momosoftworks.coldsweat.api.util.Temperature;
import com.momosoftworks.coldsweat.api.util.placement.Matcher;
import com.momosoftworks.coldsweat.api.util.placement.Placement;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;

/**
 * The pack's world temperature in Cold Sweat (plan_cold_sweat.md 3, row temperature #2). Loaded only when Cold Sweat
 * is (CreativeElements checks ModList first). Registers {@link PackWorldModifier} by id and puts it first on every
 * player's WORLD trait; mobs keep Cold Sweat's own (all off) until phase 6. Holds players' Cold Sweat body
 * temperature at 0 (phase 3).
 */
public final class ColdSweatBridge {

	private ColdSweatBridge() {}

	public static final ResourceLocation WORLD_ID = new ResourceLocation(CreativeElements.MOD_ID, "world");

	public static void register() {
		MinecraftForge.EVENT_BUS.addListener(ColdSweatBridge::onRegister);
		MinecraftForge.EVENT_BUS.addListener(ColdSweatBridge::onDefaults);
		MinecraftForge.EVENT_BUS.addListener(ColdSweatBridge::onPlayerTick);
	}

	/**
	 * Phase 3 (CS-58): the pack's body temperature drives what players feel, so Cold Sweat's own body temperature is
	 * held at 0 (no Cold Sweat damage, slowdowns or sleep refusals from it); its visuals read the pack's value through
	 * ColdSweatVisuals. Once a second, server side.
	 */
	private static void onPlayerTick(TickEvent.PlayerTickEvent event) {
		if (event.phase != TickEvent.Phase.END || event.player.level.isClientSide || event.player.tickCount % 20 != 7) return;
		if (!ElementsConfig.TEMPERATURE.effects.coldSweatVisuals.get()) return;
		if (Temperature.get(event.player, Temperature.Trait.CORE) != 0) Temperature.set(event.player, Temperature.Trait.CORE, 0);
	}

	private static void onRegister(TempModifierRegisterEvent event) {
		event.register(WORLD_ID, PackWorldModifier::new);
	}

	private static void onDefaults(DefaultTempModifiersEvent event) {
		if (!(event.getEntity() instanceof Player)) return;
		if (!ElementsConfig.TEMPERATURE.enabled.get() || !ElementsConfig.TEMPERATURE.coldSweatWorld.get()) return;
		event.addModifier(Temperature.Trait.WORLD, new PackWorldModifier().tickRate(10),
				Placement.FIRST.noDuplicates(Matcher.SAME_CLASS));
	}
}
