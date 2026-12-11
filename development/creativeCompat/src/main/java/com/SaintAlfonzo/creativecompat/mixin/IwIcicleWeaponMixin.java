// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.CompatConfig;
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import java.util.UUID;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/**
 * The pack icicle is a weapon (CS-82, CS-89, row {@code temperature #85}; plan_cold_sweat.md 11.5): Immersive
 * Weathering's icicle item gets +2.5 attack damage in the main hand (attack speed -2.0, the sharp icicle's, CS-149) and
 * 8 durability; one used up breaks a single icicle off the stack. A hit by a Frostbitten never wears it. It still places
 * icicles (the item stays a block item). Values: {@code [icicles] weaponDamage}, {@code weaponUses}.
 * Methods merged into {@code IcicleItem}: Forge's {@code isDamageable}, {@code getMaxDamage}, {@code getAttributeModifiers}
 * by name; vanilla's hurtEnemy by its SRG name {@code m_7579_} (no refmap).
 */
@Mixin(targets = "com.ordana.immersive_weathering.items.IcicleItem", remap = false)
public abstract class IwIcicleWeaponMixin {

	@Unique private static final UUID creativecompat$DAMAGE = UUID.fromString("CB3F55D3-645C-4F38-A497-9C13A33DB5CF");
	@Unique private static final UUID creativecompat$SPEED = UUID.fromString("FA233E1C-4180-4865-B01B-BCCE9785ACA3");
	@Unique private static final ResourceLocation creativecompat$FROSTBITTEN = new ResourceLocation("frostbittenbackport", "frostbitten");
	@Unique private static Multimap<Attribute, AttributeModifier> creativecompat$modifiers;
	@Unique private static double creativecompat$builtFor = Double.NaN;

	public boolean isDamageable(ItemStack stack) {
		return creativecompat$uses() > 0;
	}

	public int getMaxDamage(ItemStack stack) {
		return creativecompat$uses();
	}

	public Multimap<Attribute, AttributeModifier> getAttributeModifiers(EquipmentSlot slot, ItemStack stack) {
		if (slot != EquipmentSlot.MAINHAND) return ImmutableMultimap.of();
		double damage = CompatConfig.SPEC.isLoaded() ? CompatConfig.ICICLES.weaponDamage.get() : 2.5;
		if (creativecompat$modifiers == null || damage != creativecompat$builtFor) {
			creativecompat$builtFor = damage;
			creativecompat$modifiers = ImmutableMultimap.<Attribute, AttributeModifier>builder()
					.put(Attributes.ATTACK_DAMAGE, new AttributeModifier(creativecompat$DAMAGE, "Weapon modifier", damage, AttributeModifier.Operation.ADDITION))
					.put(Attributes.ATTACK_SPEED, new AttributeModifier(creativecompat$SPEED, "Weapon modifier", -2.0, AttributeModifier.Operation.ADDITION))
					.build();
		}
		return creativecompat$modifiers;
	}

	/** Item.hurtEnemy (SRG m_7579_): one use per hit, none for a Frostbitten. */
	public boolean m_7579_(ItemStack stack, LivingEntity target, LivingEntity attacker) {
		if (!creativecompat$FROSTBITTEN.equals(ForgeRegistries.ENTITY_TYPES.getKey(attacker.getType()))) {
			stack.hurtAndBreak(1, attacker, e -> e.broadcastBreakEvent(EquipmentSlot.MAINHAND));
		}
		return true;
	}

	@Unique
	private static int creativecompat$uses() {
		return CompatConfig.SPEC.isLoaded() ? CompatConfig.ICICLES.weaponUses.get() : 8;
	}
}
