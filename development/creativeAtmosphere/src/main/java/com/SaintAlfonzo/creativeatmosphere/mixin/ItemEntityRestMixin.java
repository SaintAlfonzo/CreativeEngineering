// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.mixin;

import com.SaintAlfonzo.creativeatmosphere.itemphysic.ItemRest;
import com.SaintAlfonzo.creativeatmosphere.itemphysic.LootPiles;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Dropped items remember their last checks ({@link ItemRest}); the stuck check in {@code ItemEntity.tick} (m_8119_), a
 * {@code noCollision} (m_45756_) every tick, goes through {@link LootPiles#noCollision}. SRG names, remap = false.
 */
@Mixin(value = ItemEntity.class, remap = false)
public abstract class ItemEntityRestMixin implements ItemRest.Holder {

	@Unique
	private ItemRest creativeatmosphere$rest;

	@Override
	public ItemRest creativeatmosphere$rest() {
		if (creativeatmosphere$rest == null) creativeatmosphere$rest = new ItemRest();
		return creativeatmosphere$rest;
	}

	@Redirect(method = "m_8119_", remap = false, at = @At(value = "INVOKE", remap = false,
			target = "Lnet/minecraft/world/level/Level;m_45756_(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/AABB;)Z"))
	private boolean creativeatmosphere$stuckCheck(Level level, Entity item, AABB box) {
		return LootPiles.noCollision(level, item, box);
	}
}
