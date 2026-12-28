// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.mixin;

import com.SaintAlfonzo.creativecompat.compat.HookFaults;
import com.SaintAlfonzo.creativeatmosphere.temperature.MobTemperature;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.AbstractFish;
import net.minecraft.world.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * A fish bucket carries the fish's spawn water (row temperature #110, R18): TAIL of {@code saveToBucketTag}
 * ({@code m_6872_}) writes {@link MobTemperature#SPAWN_WATER_KEY} into the bucket, TAIL of {@code loadFromBucketTag}
 * ({@code m_142278_}) puts it back on the released fish, so a warm-ocean fish let out in a frozen-ocean tank reads the
 * colder water. Tropical fish call both through super. Server side.
 */
@Mixin(value = AbstractFish.class, remap = false)
public abstract class FishBucketWaterMixin {

	@Inject(method = "m_6872_", at = @At("TAIL"), remap = false)
	private void creativeatmosphere$saveSpawnWater(ItemStack stack, CallbackInfo ci) {
		try {
			CompoundTag data = ((Mob) (Object) this).getPersistentData();
			if (data.contains(MobTemperature.SPAWN_WATER_KEY, Tag.TAG_STRING)) {
				stack.getOrCreateTag().putString(MobTemperature.SPAWN_WATER_KEY, data.getString(MobTemperature.SPAWN_WATER_KEY));
			}
		} catch (Throwable t) {
			HookFaults.once("FishBucketWaterMixin", t);
		}
	}

	@Inject(method = "m_142278_", at = @At("TAIL"), remap = false)
	private void creativeatmosphere$loadSpawnWater(CompoundTag tag, CallbackInfo ci) {
		try {
			if (tag.contains(MobTemperature.SPAWN_WATER_KEY, Tag.TAG_STRING)) {
				((Mob) (Object) this).getPersistentData().putString(MobTemperature.SPAWN_WATER_KEY, tag.getString(MobTemperature.SPAWN_WATER_KEY));
			}
		} catch (Throwable t) {
			HookFaults.once("FishBucketWaterMixin", t);
		}
	}
}
