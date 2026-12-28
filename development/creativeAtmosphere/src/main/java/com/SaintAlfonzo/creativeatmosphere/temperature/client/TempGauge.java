// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature.client;

import com.SaintAlfonzo.creativeatmosphere.AtmosphereConfig;
import com.SaintAlfonzo.creativeatmosphere.temperature.TempClientConfig;
import com.SaintAlfonzo.creativeatmosphere.temperature.TempClientState;
import com.SaintAlfonzo.creativeatmosphere.temperature.TempScale;
import com.SaintAlfonzo.creativeatmosphere.temperature.WorldTemperature;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * The Thermometer widget (plan_cold_sweat.md 11.1, row temperature #69): Cold Sweat's own surroundings gauge, drawn by
 * the pack in Cold Sweat's default place (right of the hotbar, left of it for left-handed players) while a Thermometer is
 * in a Curios slot, any hotbar slot or the offhand. Cold Sweat's own gauge stays off (config/coldsweat/client.toml). The
 * border has 3 steps per side ({@link TempScale#gaugeFrame}); the number is in the player's gauge unit and mode
 * ({@link TempClientConfig#GAUGE_UNIT}, {@link TempClientConfig#GAUGE_MODE}). The art is Cold Sweat's
 * world_temp_gauge.png, read from the Cold Sweat jar at runtime (nothing copied); without Cold Sweat nothing is drawn.
 */
public final class TempGauge {

	private TempGauge() {}

	private static final ResourceLocation GAUGE = new ResourceLocation("cold_sweat", "textures/gui/overlay/world_temp_gauge.png");
	private static final int W = 25, H = 16, TEX_H = 144;
	/** Cold Sweat's readout colors: warm, cold, comfortable. */
	private static final int HOT_COLOR = 0xFF803D, COLD_COLOR = 0x4098FC, NEUTRAL_COLOR = 0xAFAFAF;

	public static void registerOverlay(RegisterGuiOverlaysEvent event) {
		event.registerAboveAll("thermometer_gauge", TempGauge::render);
	}

	private static void render(ForgeGui gui, PoseStack pose, float partial, int width, int height) {
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer player = mc.player;
		if (mc.options.hideGui || player == null || player.isSpectator() || !player.isCreative() && !gui.shouldDrawSurvivalElements()) return;
		if (!TempClientConfig.GAUGE.get() || !TempClientState.known || !ModList.get().isLoaded("cold_sweat")) return;
		if (!carried(player)) return;
		TempScale.Level level = TempClientState.worldLevel();
		int x = (player.getMainArm() == HumanoidArm.LEFT ? width / 2 - 118 : width / 2 + 93);
		int y = height - 19;
		RenderSystem.enableBlend();
		RenderSystem.setShaderColor(1, 1, 1, 1);
		RenderSystem.setShaderTexture(0, GAUGE);
		GuiComponent.blit(pose, x, y, 0, TempScale.gaugeFrame(level) * H, W, H, W, TEX_H);
		RenderSystem.disableBlend();
		String text = number();
		int color = level.steps() > 0 ? HOT_COLOR : level.steps() < 0 ? COLD_COLOR : NEUTRAL_COLOR;
		mc.font.draw(pose, text, x + 13 - mc.font.width(text) / 2f, y + 4, color);
	}

	/** The surroundings' number in the gauge's unit and mode. */
	public static String number() {
		return number(TempClientState.world);
	}

	/** A temperature (0 to 100) in the gauge's unit and mode (the wall Thermometer, row temperature #168). */
	public static String number(double world) {
		boolean distance = TempClientConfig.GAUGE_MODE.get() == TempClientConfig.GaugeMode.DISTANCE;
		int n = TempScale.gaugeNumber(world, TempClientConfig.GAUGE_UNIT.get().unit, distance, WorldTemperature.params());
		return (distance && n > 0 ? "+" : "") + n;
	}

	private static String itemId;
	private static Item item;

	/** A Thermometer in the hotbar, the offhand or a Curios slot (11.1); the item is the server config's thermometerItem. */
	static boolean carried(LocalPlayer player) {
		String id = AtmosphereConfig.TEMPERATURE.effects.thermometerItem.get();
		if (!id.equals(itemId)) {
			ResourceLocation rl = ResourceLocation.tryParse(id);
			Item found = rl == null ? null : ForgeRegistries.ITEMS.getValue(rl);
			item = found == Items.AIR ? null : found;
			itemId = id;
		}
		Item thermometer = item;
		if (thermometer == null) return false;
		for (int i = 0; i < 9; i++) {
			if (player.getInventory().getItem(i).is(thermometer)) return true;
		}
		ItemStack off = player.getOffhandItem();
		if (off.is(thermometer)) return true;
		return ModList.get().isLoaded("curios") && Curios.worn(player, thermometer);
	}

	private static final class Curios {
		static boolean worn(LocalPlayer player, Item item) {
			return top.theillusivec4.curios.api.CuriosApi.getCuriosHelper().findFirstCurio(player, item).isPresent();
		}
	}
}
