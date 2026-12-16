// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.mixin;

import com.SaintAlfonzo.creativeatmosphere.itemphysic.ItemWeight;
import com.SaintAlfonzo.creativeatmosphere.itemphysic.WeightRules;
import com.SaintAlfonzo.creativecompat.compat.HookFaults;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import team.creative.itemphysic.client.ItemPhysicClient;

/**
 * Very light items rock and turn over while they fall (row {@code item-physics #29}): ItemPhysic spins an airborne item
 * by adding to its pitch each frame ({@code setXRot}, {@code m_146926_}); a drifting item gets
 * {@link WeightRules#tilt} instead.
 */
@Mixin(value = ItemPhysicClient.class, remap = false)
public abstract class ItemPhysicDriftMixin {

	@Redirect(method = "render", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/item/ItemEntity;m_146926_(F)V", remap = false), remap = false)
	private static void creativeatmosphere$rock(ItemEntity item, float pitch) {
		try {
			if (ItemWeight.drifting(item)) {
				pitch = (float) WeightRules.tilt(item.getId(), item.tickCount + Minecraft.getInstance().getFrameTime());
			}
		} catch (Throwable t) {
			HookFaults.once("ItemPhysicDriftMixin", t);
		}
		item.setXRot(pitch);
	}
}
