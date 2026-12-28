package com.SaintAlfonzo.creativeequipment.mixin;

import com.SaintAlfonzo.creativeequipment.gear.DragonSpecials;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * An arrow from the dragon crossbow, right before it enters the world (vanilla shootProjectile, {@code m_40894_}). Dragon
 * Loot scales it in its own mixin on getArrow and returns there, so nothing can follow it in that method.
 */
@Mixin(CrossbowItem.class)
public abstract class DragonCrossbowMixin {

	@ModifyVariable(method = "m_40894_", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/level/Level;m_7967_(Lnet/minecraft/world/entity/Entity;)Z"), ordinal = 0, remap = false)
	private static Projectile creativeequipment$dragonArrow(Projectile projectile, Level level, LivingEntity shooter,
			InteractionHand hand, ItemStack crossbow, ItemStack ammo, float pitch, boolean creative, float velocity,
			float inaccuracy, float angle) {
		if (projectile instanceof AbstractArrow arrow && DragonSpecials.is(crossbow.getItem(), "dragon_crossbow")) {
			DragonSpecials.scaleCrossbowArrow(arrow);
		}
		return projectile;
	}
}
