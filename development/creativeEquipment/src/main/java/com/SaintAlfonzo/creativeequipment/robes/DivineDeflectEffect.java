// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeequipment.robes;

import immersive_armors.armorEffects.ArmorEffect;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/**
 * The full Divine set deflects one hit per cooldown ({@link RobeNumbers.Set#deflectCooldownTicks}, temperature #92).
 * Takes the place of Immersive Armors' DivineArmorEffect, whose cooldown is a final field (1200 ticks); the same stack tag
 * ({@code last_divine}) and sound, so stacks already on cooldown carry over. The set is counted from the worn slots, not
 * from Immersive Armors' {@code set_bonus} tag, which only an inventory tick writes (mobs never had a charged set).
 */
public final class DivineDeflectEffect extends ArmorEffect {

	private static final String LAST = "last_divine";

	private final RobeNumbers.Set set;

	public DivineDeflectEffect(RobeNumbers.Set set) {
		this.set = set;
	}

	@Nullable
	private static Long last(ItemStack armor) {
		CompoundTag tag = armor.getTag();
		return tag != null && tag.contains(LAST) ? tag.getLong(LAST) : null;
	}

	@Override
	public float applyArmorToDamage(LivingEntity entity, DamageSource source, float amount, ItemStack armor) {
		if (!isPrimaryArmor(armor, entity)) return amount;
		long now = entity.level.getGameTime();
		int pieces = getSetCount(armor, entity);
		boolean ready = getMatchingEquippedArmor(entity, armor).anyMatch(a -> RobeNumbers.deflectReady(set, pieces, last(a), now));
		if (!ready) return amount;
		entity.level.playSound(null, entity.getX(), entity.getY(), entity.getZ(), SoundEvents.ANVIL_LAND, entity.getSoundSource(), 0.5F, 1.25F);
		getMatchingEquippedArmor(entity, armor).forEach(a -> a.getOrCreateTag().putLong(LAST, now));
		return 0F;
	}

	@Override
	public void appendTooltip(ItemStack stack, @Nullable Level world, List<Component> tooltip, TooltipFlag context) {
		super.appendTooltip(stack, world, tooltip, context);
		tooltip.add(Component.translatable("creativeequipment.armor_effect.divine_deflect", set.deflectCooldownTicks / 20)
				.withStyle(ChatFormatting.GRAY));
		int count = getSetCount(stack);
		if (count < RobeNumbers.FULL_SET) {
			tooltip.add(Component.translatable("immersive_armors.incomplete", count, RobeNumbers.FULL_SET));
		} else if (world != null && RobeNumbers.deflectReady(set, count, last(stack), world.getGameTime())) {
			tooltip.add(Component.translatable("armorEffect.charged").withStyle(ChatFormatting.AQUA));
		}
	}
}
