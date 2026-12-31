// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.food;

import com.SaintAlfonzo.creativecommon.effect.EffectRules;
import com.mojang.datafixers.util.Pair;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * The effects of every food as potion lines under its name (hostile-delight #10), vanilla's and other mods' too. Farmer's
 * Delight, its addons, the cans and the drinks draw their own lines; an effect that has one already is left out. Effects
 * that are not in the food properties, such as a suspicious stew's, stay unnamed.
 */
public final class FoodEffectTooltip {

	/** What may follow an effect's name in its own line: the level, the time, a chance. */
	private static final Pattern REST = Pattern.compile("(?: [IVXLC]+| \\d+)?(?: \\(\\d+(?::\\d\\d)+\\))?(?: (?:\\(|with )[^%]*%.*)?");

	private FoodEffectTooltip() {}

	/** After the lines of the foods' own mods (NORMAL), before the parts of compound effects (Creative Compat, LOWEST). */
	@SubscribeEvent(priority = EventPriority.LOW)
	public static void onTooltip(ItemTooltipEvent event) {
		ItemStack stack = event.getItemStack();
		if (!stack.isEdible()) return;
		FoodProperties food = stack.getFoodProperties(event.getEntity());
		if (food == null || food.getEffects().isEmpty()) return;
		List<Component> tooltip = event.getToolTip();
		List<Component> lines = new ArrayList<>();
		for (Pair<MobEffectInstance, Float> pair : food.getEffects()) {
			MobEffectInstance given = pair.getFirst();
			if (given == null || pair.getSecond() <= 0 || EffectRules.isRemoved(given.getEffect())) continue;
			MobEffectInstance applied = EffectRules.remap(given);
			if (!drawn(tooltip, given.getEffect()) && !drawn(tooltip, applied.getEffect())) {
				lines.add(CanServingsTooltip.line(applied, pair.getSecond()));
			}
		}
		tooltip.addAll(Math.min(1, tooltip.size()), lines);
	}

	/** Whether a line below the name is this effect's own. */
	static boolean drawn(List<Component> tooltip, MobEffect effect) {
		String key = effect.getDescriptionId();
		String name = effect.getDisplayName().getString();
		for (int i = 1; i < tooltip.size(); i++) {
			if (isLineOf(tooltip.get(i), key, name)) return true;
		}
		return false;
	}

	/**
	 * Whether the line is about the effect: its name alone or in the wrappers for level, time and chance, or the same as
	 * plain text (Vinery's drinks). A sentence or a flavor's line that only mentions the effect is not.
	 */
	static boolean isLineOf(Component line, String key, String name) {
		if (line.getSiblings().isEmpty() && line.getContents() instanceof TranslatableContents t) {
			if (t.getKey().equals(key)) return true;
			if (t.getArgs().length > 0 && t.getArgs()[0] instanceof Component inner
					&& (t.getKey().startsWith("potion.with") || t.getKey().endsWith("chance"))) {
				return isLineOf(inner, key, name);
			}
		}
		String text = line.getString().strip();
		return !name.isEmpty() && text.startsWith(name) && REST.matcher(text.substring(name.length())).matches();
	}
}
