// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature;

import java.util.List;

import com.SaintAlfonzo.creativeatmosphere.AtmosphereConfig;
import com.SaintAlfonzo.creativeatmosphere.temperature.ClothingRules.Family;
import com.SaintAlfonzo.creativeatmosphere.temperature.InsulationKinds.Kind;
import com.SaintAlfonzo.creativeatmosphere.temperature.TempTooltips.Line;
import com.SaintAlfonzo.creativeatmosphere.temperature.TempTooltips.Style;
import com.SaintAlfonzo.creativeatmosphere.temperature.sewing.Sewing;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

/**
 * Temperature tooltips on the game side (row temperature #57, CS-117): armor family lines, the Felsic set line,
 * insulator items ("sewn into armor") and warm, cold and spicy food. The lines are {@link TempTooltips}'; the style is
 * the server's ({@link TempClientState#tooltipStyle}, the local config before a server sent one), the unit the
 * player's ({@link TempClientConfig#UNIT}). An insulated piece's line is added by {@link Sewing}.
 */
public final class TempTooltip {

	private TempTooltip() {}

	public static Style style() {
		Style s = TempClientState.tooltipStyle;
		if (s != null) return s;
		try {
			return Style.of(AtmosphereConfig.TEMPERATURE.tooltipStyle.get());
		} catch (IllegalStateException notLoaded) {
			return Style.EXACT;
		}
	}

	public static TempScale.Unit unit() {
		try {
			return TempClientConfig.UNIT.get();
		} catch (IllegalStateException | NullPointerException notLoaded) {
			return TempScale.Unit.PLUS_MINUS;
		}
	}

	public static MutableComponent component(Line line) {
		Object[] args = new Object[line.args().size()];
		for (int i = 0; i < args.length; i++) {
			TempScale.Level tone = line.tone(i);
			args[i] = tone == null ? line.args().get(i)
					: Component.literal(line.args().get(i)).withStyle(s -> s.withColor(TempColors.rgb(tone)));
		}
		return Component.translatable(line.key(), args);
	}

	/** Head 0, chest 1, legs 2, feet 3 for anything worn in an armor slot; -1 otherwise. */
	static int slot(ItemStack stack) {
		EquipmentSlot s = stack.getEquipmentSlot();
		if (s == null && stack.getItem() instanceof net.minecraft.world.item.ArmorItem a) s = a.getSlot();
		if (s == null) return -1;
		return switch (s) {
			case HEAD -> 0;
			case CHEST -> 1;
			case LEGS -> 2;
			case FEET -> 3;
			default -> -1;
		};
	}

	public static void onTooltip(ItemTooltipEvent event) {
		ItemStack stack = event.getItemStack();
		if (stack.isEmpty() || !WorldTemperature.enabled()) return;
		TempParams p;
		try {
			p = WorldTemperature.params();
		} catch (IllegalStateException notLoaded) {
			return;
		}
		Style style = style();
		TempScale.Unit unit = unit();
		List<Component> tip = event.getToolTip();
		int at = Math.min(1, tip.size());
		Family family = Clothing.familyOf(stack);
		for (Line l : TempTooltips.armor(family, slot(stack), Clothing.felsicPiece(stack), style, unit, p)) {
			tip.add(at++, component(l).withStyle(ChatFormatting.GRAY));
		}
		Kind kind = Sewing.kindOfInsulator(stack);
		if (kind != null) {
			tip.add(at++, Component.translatable(TempTooltips.PREFIX + "insulator",
					component(TempTooltips.insulation(kind, -1, style, unit, p))).withStyle(ChatFormatting.GRAY));
		}
		boolean warm = stack.is(FoodTemp.WARM), cold = stack.is(FoodTemp.COLD), spicy = stack.is(FoodTemp.SPICY);
		if (warm || cold || spicy) {
			// one food effect per item, spicy first (FoodTemp.onFinish)
			for (Line l : TempTooltips.food(warm && !spicy, cold && !spicy && !warm, spicy, style, unit, p)) {
				tip.add(at++, Component.translatable(TempTooltips.PREFIX + "eaten", component(l)).withStyle(ChatFormatting.GRAY));
			}
		}
		if (isSoulSprout(stack)) {
			tip.add(at, Component.translatable(TempTooltips.PREFIX + "eaten", component(TempTooltips.soulSprout(style, unit, p)))
					.withStyle(ChatFormatting.GRAY));
		}
	}

	private static final net.minecraft.resources.ResourceLocation SOUL_SPROUT =
			new net.minecraft.resources.ResourceLocation("cold_sweat", "soul_sprout");

	public static boolean isSoulSprout(ItemStack stack) {
		return SOUL_SPROUT.equals(net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(stack.getItem()));
	}
}
