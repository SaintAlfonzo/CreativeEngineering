// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import com.SaintAlfonzo.creativecommon.effect.GearEffects;

import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/** The item an arrow or thrown trident gives back (AbstractArrow.getPickupItem, protected), for {@link GearEffects#hitItem}. */
@Mixin(value = AbstractArrow.class, remap = false)
public abstract class AbstractArrowPickupMixin implements GearEffects.Thrown {

	@Shadow(remap = false)
	protected abstract ItemStack m_7941_();

	@Override
	public ItemStack creativecommon$thrownItem() {
		return m_7941_();
	}
}
