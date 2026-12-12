// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeequipment.robes;

import immersive_armors.armorEffects.ArmorEffect;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/**
 * The robe and Divine set effects (temperature #92), one instance per set in its Immersive Armors material's effect list
 * ({@link RobeArmors#patch}): the magic cut (it replaces the robe's MagicProtectionArmorEffect), the cut of hits from
 * undead attackers, and the full set's Smite on the wearer's melee and projectile hits. Immersive Armors calls the
 * effect once per worn piece; the whole set is worked out at the first worn piece (the others pass the damage through),
 * so the mob cap of the magic cut holds for the set. Numbers: {@link RobeNumbers}.
 */
public final class RobeArmorEffect extends ArmorEffect {

	private final RobeNumbers.Set set;

	public RobeArmorEffect(RobeNumbers.Set set) {
		this.set = set;
	}

	@Override
	public float applyArmorToDamage(LivingEntity entity, DamageSource source, float amount, ItemStack armor) {
		if (!isPrimaryArmor(armor, entity)) return amount;
		int pieces = getSetCount(armor, entity);
		if (source.isMagic()) amount *= 1F - RobeNumbers.magicCut(set, pieces, !(entity instanceof Player));
		if (source.getEntity() instanceof LivingEntity attacker && attacker.getMobType() == MobType.UNDEAD)
			amount *= 1F - RobeNumbers.undeadCut(set, pieces);
		return amount;
	}

	/** Immersive Armors passes the target; the wearer is the attacker of the source. */
	@Override
	public float applyArmorToAttack(LivingEntity target, DamageSource source, float amount, ItemStack armor) {
		if (target.getMobType() != MobType.UNDEAD || !(source.getEntity() instanceof LivingEntity wearer)) return amount;
		if (!isPrimaryArmor(armor, wearer) || !meleeOrProjectile(source, wearer)) return amount;
		return amount + RobeNumbers.smiteBonus(set, getSetCount(armor, wearer));
	}

	/** A melee swing or a projectile the wearer fired; not magic, explosions, thorns or other indirect damage. */
	static boolean meleeOrProjectile(DamageSource source, Entity wearer) {
		if (source.isMagic() || source.isExplosion()) return false;
		if (source.isProjectile()) return true;
		String id = source.getMsgId();
		return source.getDirectEntity() == wearer && ("player".equals(id) || "mob".equals(id));
	}

	@Override
	public void appendTooltip(ItemStack stack, @Nullable Level world, List<Component> tooltip, TooltipFlag context) {
		super.appendTooltip(stack, world, tooltip, context);
		// Immersive Armors' own key, so the line reads as the robe's did ("20% Magic Resistance").
		tooltip.add(Component.translatable("armorEffect.magicResistance", RobeNumbers.percent(set.magicPerPiece))
				.withStyle(ChatFormatting.BLUE));
		tooltip.add(Component.translatable("creativeequipment.armor_effect.undead_resistance",
				RobeNumbers.percent(set.undeadPerPiece)).withStyle(ChatFormatting.BLUE));
		Component smite = Component.translatable("enchantment.minecraft.smite").append(" ")
				.append(Component.translatable("enchantment.level." + set.smiteLevels));
		tooltip.add(Component.translatable("creativeequipment.armor_effect.set_smite", smite).withStyle(ChatFormatting.GRAY));
	}
}
