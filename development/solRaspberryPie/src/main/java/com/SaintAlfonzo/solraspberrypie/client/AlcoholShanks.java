// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.solraspberrypie.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.datafixers.util.Pair;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Set;

/**
 * Alcohol with hunger shows Brewin' and Chewin's yellow intoxication shanks in its tooltip, the art of its food bar under
 * Intoxication (tooltips #42; its own textures, not copies). A food is alcoholic when it gives Intoxication or Tipsy, the
 * test Creative Brewing's "Intoxicating Drink" word uses, so without Brewin' nothing is.
 */
public final class AlcoholShanks {
	private static final Set<String> EFFECTS = Set.of("brewinandchewin:intoxication", "brewinandchewin:tipsy");
	private static final String DIR = "textures/gui/sprites/hud/food_";

	/** What an AppleSkin shank icon (its column in vanilla's icons.png, plain or rotten row) is drawn as. */
	public enum Part {
		EMPTY, HALF, FULL, NONE;

		private final ResourceLocation texture = new ResourceLocation("brewinandchewin",
				DIR + name().toLowerCase(java.util.Locale.ROOT) + "_intoxication.png");

		/** Shanks at 52 and 61, 88 and 97 rotten; the faded ones behind them at 70, 79, 106 and 115; else an outline. */
		public static Part of(int u) {
			return switch (u) {
				case 52, 88 -> FULL;
				case 61, 97 -> HALF;
				case 70, 79, 106, 115 -> NONE;
				default -> EMPTY;
			};
		}
	}

	public static boolean isAlcohol(ItemStack stack) {
		FoodProperties food = stack.getFoodProperties(null);
		if (food == null) return false;
		for (Pair<MobEffectInstance, Float> effect : food.getEffects()) {
			if (effect.getFirst() == null) continue;
			ResourceLocation id = ForgeRegistries.MOB_EFFECTS.getKey(effect.getFirst().getEffect());
			if (id != null && EFFECTS.contains(id.toString())) return true;
		}
		return false;
	}

	public static void draw(PoseStack pose, int x, int y, int z, int u) {
		Part part = Part.of(u);
		if (part == Part.NONE) return;
		RenderSystem.setShaderTexture(0, part.texture);
		GuiComponent.blit(pose, x, y, z, 0.0F, 0.0F, 9, 9, 9, 9);
	}

	private AlcoholShanks() {}
}
