// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature.client;

import com.SaintAlfonzo.creativeatmosphere.CreativeAtmosphere;
import com.SaintAlfonzo.creativeatmosphere.temperature.EffectRules;
import com.SaintAlfonzo.creativeatmosphere.temperature.FoodTemp;
import com.SaintAlfonzo.creativeatmosphere.temperature.TempEffects;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.gui.GuiComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;

/**
 * Burning hearts (rows temperature #26, #130; CA-16): vanilla's frozen hearts in lava colors, drawn while Spicy burns, while on
 * fire without Fire Resistance, and at the burning level. {@code mixin/FrozenHeartsMixin} picks the frozen heart type and
 * asks {@link #burning}; {@code mixin/BurningHeartsMixin} then draws these textures (full and half heart, 18 x 9) instead.
 * Poison and Wither hearts stay.
 */
public final class BurningHearts {

	private BurningHearts() {}

	private static final ResourceLocation NORMAL = new ResourceLocation(CreativeAtmosphere.MOD_ID, "textures/gui/hearts/burning.png");
	private static final ResourceLocation HARDCORE = new ResourceLocation(CreativeAtmosphere.MOD_ID, "textures/gui/hearts/burning_hardcore.png");

	/** The frozen hearts being drawn now are burning ones. */
	private static boolean now;

	/** Asked once per drawn heart bar. */
	public static boolean burning(Player player) {
		now = !player.hasEffect(MobEffects.POISON) && !player.hasEffect(MobEffects.WITHER)
				&& (FoodTemp.spicy(player) || player.isOnFire() && !player.hasEffect(MobEffects.FIRE_RESISTANCE)
				|| EffectRules.has(TempEffects.activeLevel(player), EffectRules.Feature.BURNING_HEARTS));
		return now;
	}

	/** One heart; false: not burning, vanilla draws it. {@code v} is vanilla's row in icons.png, 0 or 45 (hardcore). */
	public static boolean draw(PoseStack pose, int x, int y, int v, boolean half) {
		if (!now) return false;
		RenderSystem.setShaderTexture(0, v == 0 ? NORMAL : HARDCORE);
		GuiComponent.blit(pose, x, y, half ? 9 : 0, 0, 9, 9, 18, 9);
		RenderSystem.setShaderTexture(0, GuiComponent.GUI_ICONS_LOCATION);
		return true;
	}
}
