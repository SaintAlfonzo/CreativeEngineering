// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeequipment.compat;

import com.SaintAlfonzo.creativeequipment.mixin.ArmorBarRendererAccessor;
import com.mojang.datafixers.util.Pair;
import com.redlimerl.detailab.api.render.CustomArmorBar;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.Arrays;
import java.util.BitSet;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Armor points from potion effects (Frosty Armor and the like) get the frost icon on the armor bar (effects #26). Detail
 * Armor Bar lists the points of the attribute's base value first, then those of each modifier that is not worn armor, all
 * with its plain icon; the ones of an active effect's modifier are swapped here. Client, only with Detail Armor Bar.
 */
public final class EffectArmorPoints {

	private EffectArmorPoints() {}

	/** Detail Armor Bar's points, with the frost icon on those an effect gives. */
	public static List<Pair<ItemStack, CustomArmorBar>> of(Player player) {
		List<Pair<ItemStack, CustomArmorBar>> points = ArmorBarRendererAccessor.creativecommon$getArmorPoints(player);
		AttributeInstance armor = player.getAttribute(Attributes.ARMOR);
		if (armor == null || player.getActiveEffectsMap().isEmpty()) return points;
		Set<UUID> effects = new HashSet<>();
		for (MobEffectInstance instance : player.getActiveEffects()) {
			AttributeModifier modifier = instance.getEffect().getAttributeModifiers().get(Attributes.ARMOR);
			if (modifier != null) effects.add(modifier.getId());
		}
		if (effects.isEmpty()) return points;
		BitSet marked = marked(armor.getBaseValue(), armor.getModifiers(),
				Set.copyOf(Arrays.asList(ArmorBarRendererAccessor.creativeequipment$wornArmorModifiers())), effects);
		for (int i = marked.nextSetBit(0); i >= 0 && i < points.size(); i = marked.nextSetBit(i + 1)) {
			points.set(i, Pair.of(ItemStack.EMPTY, DetailArmorBarCompat.EFFECT_ARMOR));
		}
		return points;
	}

	/** Positions of the effects' points in Detail Armor Bar's list, counted as it counts them: a started point is a whole one. */
	static BitSet marked(double base, Collection<AttributeModifier> modifiers, Set<UUID> worn, Set<UUID> effects) {
		BitSet marked = new BitSet();
		int at = pointsOf(base);
		for (AttributeModifier modifier : modifiers) {
			if (worn.contains(modifier.getId())) continue;
			int points = pointsOf(modifier.getAmount());
			if (effects.contains(modifier.getId())) marked.set(at, at + points);
			at += points;
		}
		return marked;
	}

	private static int pointsOf(double amount) {
		return Math.max(0, (int) Math.ceil(amount));
	}
}
