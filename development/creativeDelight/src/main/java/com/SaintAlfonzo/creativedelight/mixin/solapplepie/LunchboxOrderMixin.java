// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.mixin.solapplepie;

import com.SaintAlfonzo.creativedelight.lunchbox.LunchboxOrder;
import com.tarinoita.solsweetpotato.item.foodcontainer.FoodContainerItem;
import com.tarinoita.solsweetpotato.tracking.FoodList;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.items.ItemStackHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A lunchbox feeds from the slot its order picks ({@link LunchboxOrder}). {@code finishUsingItem}, SRG {@code m_5922_}. */
@Mixin(value = FoodContainerItem.class, remap = false)
public abstract class LunchboxOrderMixin {

	@Redirect(method = "m_5922_", at = @At(value = "INVOKE", target = "Lcom/tarinoita/solsweetpotato/item/foodcontainer/FoodContainerItem;getBestFoodSlot(Lnet/minecraftforge/items/ItemStackHandler;Lnet/minecraft/world/entity/player/Player;)I"),
			remap = false, require = 1)
	private int creativedelight$slot(ItemStackHandler food, Player player, ItemStack box, Level level, LivingEntity eater) {
		FoodList eaten = FoodList.get(player);
		return LunchboxOrder.eatFrom(box, food, stack -> eaten.simulateFoodAdd(stack.getItem()));
	}

	@Inject(method = "m_5922_", at = @At("RETURN"), remap = false, require = 1)
	private void creativedelight$afterMeal(ItemStack box, Level level, LivingEntity eater, CallbackInfoReturnable<ItemStack> cir) {
		if (!(eater instanceof Player)) return;
		LunchboxOrder.afterMeal(box, FoodContainerItem.getInventory(box), level.isClientSide, level.getRandom());
	}
}
