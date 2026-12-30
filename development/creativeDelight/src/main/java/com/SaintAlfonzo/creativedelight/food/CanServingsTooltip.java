package com.SaintAlfonzo.creativedelight.food;

import com.SaintAlfonzo.creativecommon.effect.EffectRules;
import com.mojang.datafixers.util.Pair;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.StringUtil;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * "Servings: 3 / 4" under the name of every can that holds more than one ({@link CanServings}), then what one serving
 * gives: the can's food effects as potion lines and its acts ({@link CanActs}). JEI shows the same lines.
 */
public final class CanServingsTooltip {

	private CanServingsTooltip() {}

	@SubscribeEvent
	public static void onTooltip(ItemTooltipEvent event) {
		ItemStack stack = event.getItemStack();
		int max = CanServings.maxServings(stack);
		if (max <= 0) return;
		List<Component> lines = new ArrayList<>();
		if (max > 1) {
			lines.add(Component.translatable("creativeengineering.can.servings",
					CanServings.servingsLeft(stack), max).withStyle(ChatFormatting.GRAY));
		}
		FoodProperties food = stack.getFoodProperties(event.getEntity());
		if (food != null) {
			for (Pair<MobEffectInstance, Float> effect : food.getEffects()) {
				if (effect.getFirst() != null && !EffectRules.isRemoved(effect.getFirst().getEffect())) {
					lines.add(line(EffectRules.remap(effect.getFirst()), effect.getSecond()));
				}
			}
		}
		lines.addAll(CanActs.lines(stack.getItem()));
		event.getToolTip().addAll(Math.min(1, event.getToolTip().size()), lines);
	}

	/** "Poison II (0:05)" in the effect's color, with the chance when it is not certain. */
	static Component line(MobEffectInstance effect, float chance) {
		MutableComponent line = Component.translatable(effect.getDescriptionId());
		if (effect.getAmplifier() > 0) {
			line = Component.translatable("potion.withAmplifier", line, Component.translatable("potion.potency." + effect.getAmplifier()));
		}
		if (!effect.getEffect().isInstantenous()) {
			line = Component.translatable("potion.withDuration", line, StringUtil.formatTickDuration(effect.getDuration()));
		}
		int percent = Math.round(chance * 100);
		if (percent < 100) line = Component.translatable("tooltip.creativedelight.can.chance", line, percent);
		return line.withStyle(effect.getEffect().getCategory().getTooltipFormatting());
	}
}
