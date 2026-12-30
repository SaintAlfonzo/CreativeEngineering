// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.solraspberrypie.mixin.client;

import com.SaintAlfonzo.solraspberrypie.compat.PackRemoved;
import com.cazsius.solcarrot.client.FoodItems;
import com.cazsius.solcarrot.tracking.FoodList;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/**
 * The Food Dictionary counts and lists its foods from these two lists (each call returns a new one): foods the pack
 * removed are taken out, so the uneaten pages can be finished and "foods tasted" has the right total (food-tuning #91,
 * {@link PackRemoved}). A removed food the player ate long ago stays among the eaten ones. Gated on solcarrot (RpMixinPlugin).
 */
@Mixin(value = FoodItems.class, remap = false)
public abstract class CarrotFoodItemsMixin {
	@Inject(method = {"getAllFoods", "getAllFoodsIgnoringBlacklist"}, at = @At("RETURN"))
	private static void solrp$withoutRemoved(CallbackInfoReturnable<List<Item>> cir) {
		Player player = Minecraft.getInstance().player;
		FoodList eaten = player == null ? null : player.getCapability(com.cazsius.solcarrot.api.SOLCarrotAPI.foodCapability)
				.filter(FoodList.class::isInstance).map(FoodList.class::cast).orElse(null);
		PackRemoved.leaveOut(cir.getReturnValue(), food -> eaten != null && eaten.hasEaten(food));
	}
}
