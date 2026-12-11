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
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.core.NonNullList;

/**
 * The sharp icicle a Frostbitten sometimes holds (pack addition to {@code temperature #20}, plan_cold_sweat.md 2.8):
 * hits like a stone or copper knife (+1.5 attack damage, -2.0 attack speed), 4 uses. A hit by a Frostbitten never
 * wears it; one dropped and used by a player breaks after 4 hits. When {@code icicleItem} names another item (a pack's
 * own icicle), a sharp icicle in a player's inventory becomes that item on its next inventory tick, count and data kept
 * (a {@code /give} or any other insert the pack's save swaps do not see; row {@code temperature #85}, CSW-97).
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

	@Override
	public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
		if (level.isClientSide || !(entity instanceof Player player)) return;
		Item into = Frostbitten.heldIcicle();
		if (into == this) return;
		CompoundTag saved = stack.save(new CompoundTag());
		saved.putString("id", net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(into).toString());
		ItemStack out = ItemStack.of(saved);
		if (out.isEmpty()) return;
		out.setCount(stack.getCount());
		// the slot index is per compartment (main, armor, offhand): find this exact stack
		for (NonNullList<ItemStack> part : java.util.List.of(player.getInventory().items, player.getInventory().armor,
				player.getInventory().offhand)) {
			for (int i = 0; i < part.size(); i++) {
				if (part.get(i) == stack) {
					part.set(i, out);
					return;
				}
			}
		}
	}
}
