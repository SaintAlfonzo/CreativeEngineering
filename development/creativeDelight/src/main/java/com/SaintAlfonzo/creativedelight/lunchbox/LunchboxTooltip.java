package com.SaintAlfonzo.creativedelight.lunchbox;

import com.tarinoita.solsweetpotato.api.SOLSweetPotatoAPI;
import com.tarinoita.solsweetpotato.item.foodcontainer.FoodContainerItem;
import com.tarinoita.solsweetpotato.tracking.FoodList;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.items.ItemStackHandler;

import java.util.List;
import java.util.Locale;

/**
 * Under the name of every lunchbox: "Food slots: 9", its eating order ({@link LunchboxOrder}) and, with food in it, the
 * next food with the diversity it would add now (slot by slot, best), or the worst to best of all slots (random).
 */
public final class LunchboxTooltip {

	private LunchboxTooltip() {}

	@SubscribeEvent
	public static void onTooltip(ItemTooltipEvent event) {
		ItemStack stack = event.getItemStack();
		if (!Lunchboxes.isLunchbox(stack)) return;
		int slots = Lunchboxes.slots(stack);
		if (slots <= 0) return;
		List<Component> tooltip = event.getToolTip();
		int at = Math.min(1, tooltip.size());
		tooltip.add(at++, line("creativeengineering.lunchbox.slots", slots));
		LunchboxOrder order = LunchboxOrder.of(stack);
		tooltip.add(at++, line(order.key()));
		Component next = nextLine(stack, order, event.getEntity());
		if (next != null) tooltip.add(at, next);
	}

	private static Component line(String key, Object... args) {
		return Component.translatable(key, args).withStyle(ChatFormatting.GRAY);
	}

	private static Component nextLine(ItemStack box, LunchboxOrder order, Player player) {
		ItemStackHandler food = FoodContainerItem.getInventory(box);
		if (food == null || player == null || LunchboxOrder.after(food, -1) < 0) return null;
		// a dead client player has no food list (FoodList.get would throw)
		if (!player.getCapability(SOLSweetPotatoAPI.foodCapability).isPresent()) return null;
		FoodList eaten = FoodList.get(player);
		if (order == LunchboxOrder.RANDOM) {
			double worst = Double.MAX_VALUE, best = -Double.MAX_VALUE;
			for (int i = 0; i < food.getSlots(); i++) {
				ItemStack stack = food.getStackInSlot(i);
				if (stack.isEmpty() || !stack.isEdible()) continue;
				double change = eaten.simulateFoodAdd(stack.getItem());
				worst = Math.min(worst, change);
				best = Math.max(best, change);
			}
			return line("creativedelight.lunchbox.range", signed(worst), signed(best));
		}
		int slot = order == LunchboxOrder.BEST ? FoodContainerItem.getBestFoodSlot(food, player) : LunchboxOrder.nextInLoop(box, food);
		if (slot < 0) return null;
		ItemStack next = food.getStackInSlot(slot);
		return line("creativedelight.lunchbox.next", next.getHoverName(), signed(eaten.simulateFoodAdd(next.getItem())));
	}

	private static String signed(double change) {
		String text = String.format(Locale.ROOT, "%+.2f", change);
		return text.equals("-0.00") ? "+0.00" : text;
	}
}
