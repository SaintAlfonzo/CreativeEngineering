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
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * A lunchbox feeds from the slot its order picks ({@link LunchboxOrder}), and what is left of an opened can stays in that slot.
 * {@code finishUsingItem}, SRG {@code m_5922_}.
 */
@Mixin(value = FoodContainerItem.class, remap = false)
public abstract class LunchboxOrderMixin {

	/** The slot of the meal under way; the client and the server thread share the item. */
	@Unique
	private static final ThreadLocal<Integer> CREATIVEDELIGHT$SLOT = new ThreadLocal<>();

	@Redirect(method = "m_5922_", at = @At(value = "INVOKE", target = "Lcom/tarinoita/solsweetpotato/item/foodcontainer/FoodContainerItem;getBestFoodSlot(Lnet/minecraftforge/items/ItemStackHandler;Lnet/minecraft/world/entity/player/Player;)I"),
			remap = false, require = 1)
	private int creativedelight$slot(ItemStackHandler food, Player player, ItemStack box, Level level, LivingEntity eater) {
		FoodList eaten = FoodList.get(player);
		int slot = LunchboxOrder.eatFrom(box, food, stack -> eaten.simulateFoodAdd(stack.getItem()));
		CREATIVEDELIGHT$SLOT.set(slot);
		return slot;
	}

	/**
	 * The mod hands a bowl or bottle to the player but drops a result that is itself food: the rest of the last can in a
	 * slot was lost. Asked for the result of the meal ({@code isEdible}, SRG {@code m_41614_}).
	 */
	@Redirect(method = "m_5922_", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;m_41614_()Z", ordinal = 1),
			remap = false, require = 1)
	private boolean creativedelight$keepOpened(ItemStack result, ItemStack box, Level level, LivingEntity eater) {
		Integer slot = CREATIVEDELIGHT$SLOT.get();
		CREATIVEDELIGHT$SLOT.remove();
		if (!result.isEdible()) return false;
		ItemStackHandler food = FoodContainerItem.getInventory(box);
		if (slot != null && slot >= 0 && food != null && food.getStackInSlot(slot).isEmpty()) food.setStackInSlot(slot, result);
		return true;
	}

	@Inject(method = "m_5922_", at = @At("RETURN"), remap = false, require = 1)
	private void creativedelight$afterMeal(ItemStack box, Level level, LivingEntity eater, CallbackInfoReturnable<ItemStack> cir) {
		if (!(eater instanceof Player)) return;
		LunchboxOrder.afterMeal(box, FoodContainerItem.getInventory(box), level.isClientSide, level.getRandom());
	}
}
