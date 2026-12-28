// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.mixin;

import com.SaintAlfonzo.creativeatmosphere.itemphysic.ItemRest;
import com.SaintAlfonzo.creativeatmosphere.itemphysic.LootPiles;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Dropped items remember their last checks ({@link ItemRest}); the stuck check in {@code ItemEntity.tick} (m_8119_), a
 * {@code noCollision} (m_45756_) every tick, goes through {@link LootPiles#noCollision}. ItemEntity also gets its own
 * {@code updateInWaterStateAndDoFluidPushing} (vanilla runs Entity's twice per tick), which a dry resting item skips: what the
 * last run left (no fluid heights, not touching water) stays true. SRG names, remap = false.
 */
@Mixin(value = ItemEntity.class, remap = false)
public abstract class ItemEntityRestMixin extends Entity implements ItemRest.Holder {

	private ItemEntityRestMixin(EntityType<?> type, Level level) {
		super(type, level);
	}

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

	@Override
	protected boolean updateInWaterStateAndDoFluidPushing() {
		ItemEntity item = (ItemEntity) (Object) this;
		if (LootPiles.dry(item)) return false;
		boolean inFluid = super.updateInWaterStateAndDoFluidPushing();
		LootPiles.lookedForFluids(item, inFluid);
		return inFluid;
	}
}
