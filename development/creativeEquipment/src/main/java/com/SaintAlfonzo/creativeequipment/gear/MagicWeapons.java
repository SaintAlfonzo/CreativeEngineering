package com.SaintAlfonzo.creativeequipment.gear;

import com.SaintAlfonzo.creativeequipment.CreativeEquipment;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * Melee hits with an item of the tag {@code creativeequipment:magic_weapons} (the Dragon Tooth Knife) deal magic damage as
 * dragon breath does: armor does not reduce them, Magic Resistance and a shield's magic percentage do. The hit keeps its
 * attacker, so knockback, looting, death messages and on-hit effects stay.
 *
 * <p>The attack event is the first thing a hit does, before shields, armor and Resistance read the source, and vanilla
 * builds a new source for every melee hit, so setting the two flags on it changes nothing else.
 */
public final class MagicWeapons {

	public static final TagKey<Item> TAG =
			TagKey.create(Registry.ITEM_REGISTRY, new ResourceLocation(CreativeEquipment.NS, "magic_weapons"));

	private MagicWeapons() {}

	@SubscribeEvent(priority = EventPriority.HIGHEST)
	public static void onAttack(LivingAttackEvent event) {
		DamageSource source = event.getSource();
		if (isMelee(source) && ((LivingEntity) source.getEntity()).getMainHandItem().is(TAG)) {
			makeMagic(source);
		}
	}

	/** A plain hit of a player or mob: not thorns, a projectile or a spell cast by the holder. */
	static boolean isMelee(DamageSource source) {
		return source.getEntity() instanceof LivingEntity attacker && source.getDirectEntity() == attacker
				&& (source.getMsgId().equals("player") || source.getMsgId().equals("mob"))
				&& !source.isProjectile() && !source.isMagic() && !source.isExplosion();
	}

	static void makeMagic(DamageSource source) {
		source.setMagic().bypassArmor();
	}
}
