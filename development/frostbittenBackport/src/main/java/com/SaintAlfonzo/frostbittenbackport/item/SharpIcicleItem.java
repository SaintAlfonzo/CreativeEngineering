// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.frostbittenbackport.item;

import com.SaintAlfonzo.frostbittenbackport.FrostbittenRules;
import com.SaintAlfonzo.frostbittenbackport.entity.Frostbitten;
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * The sharp icicle a Frostbitten sometimes holds (not in 26.4):
 * hits like a stone or copper knife (+1.5 attack damage, -2.0 attack speed), 4 uses. A hit by a Frostbitten never
 * wears it; one dropped and used by a player breaks after 4 hits. Always registered: Frostbitten Backport has no
 * icicle selection of its own (CS-204); a pack that uses another icicle hides and swaps this one itself.
 */
public class SharpIcicleItem extends Item {
	private final Multimap<Attribute, AttributeModifier> modifiers;

	public SharpIcicleItem(Properties props) {
		super(props);
		modifiers = ImmutableMultimap.<Attribute, AttributeModifier>builder()
				.put(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_UUID, "Weapon modifier",
						FrostbittenRules.ICICLE_DAMAGE, AttributeModifier.Operation.ADDITION))
				.put(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_UUID, "Weapon modifier",
						FrostbittenRules.ICICLE_SPEED, AttributeModifier.Operation.ADDITION))
				.build();
	}

	@Override
	@SuppressWarnings("deprecation")
	public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot slot) {
		return slot == EquipmentSlot.MAINHAND ? modifiers : super.getDefaultAttributeModifiers(slot);
	}

	@Override
	public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
		if (!(attacker instanceof Frostbitten)) {
			stack.hurtAndBreak(1, attacker, e -> e.broadcastBreakEvent(EquipmentSlot.MAINHAND));
		}
		return true;
	}
}
