// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.cats.CatCare;
import java.util.Set;
import java.util.stream.Stream;
import net.cozy.cozysimprovedcats.entity.behavior.CatInteractionController;
import net.cozy.cozysimprovedcats.entity.custom.ImprovedCatEntity;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Clicks on a Cozy cat ({@link CatCare}): the sneaking click that asks forgiveness takes every peace item, not only
 * wheat (the first {@code ItemStack.is}, {@code m_150930_}, of {@code interact}); a Totem of Undying rerolls a cat only
 * while sneaking (the fourth; D14); and a new cat's favorite food is one that exists in the pack.
 */
@Mixin(value = CatInteractionController.class, remap = false)
public abstract class CozyInteractionMixin {

	@Shadow(remap = false) @Final private ImprovedCatEntity cat;

	@Redirect(method = "interact", remap = false, at = @At(value = "INVOKE", ordinal = 0, remap = false,
			target = "Lnet/minecraft/world/item/ItemStack;m_150930_(Lnet/minecraft/world/item/Item;)Z"))
	private boolean creativecompat$peaceItem(ItemStack stack, Item wheat, Player player, InteractionHand hand) {
		return CatCare.asksPeace(this.cat, player, stack);
	}

	@Redirect(method = "interact", remap = false, at = @At(value = "INVOKE", ordinal = 3, remap = false,
			target = "Lnet/minecraft/world/item/ItemStack;m_150930_(Lnet/minecraft/world/item/Item;)Z"))
	private boolean creativecompat$totemSneaking(ItemStack stack, Item totem, Player player, InteractionHand hand) {
		return stack.is(totem) && player.isShiftKeyDown();
	}

	@Redirect(method = "assignFavoriteFood", remap = false,
			at = @At(value = "INVOKE", target = "Ljava/util/Set;stream()Ljava/util/stream/Stream;", remap = false))
	private Stream<Item> creativecompat$findableFood(Set<Item> foods) {
		return foods.stream().filter(CatCare::findable);
	}
}
