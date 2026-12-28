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
 * food the next meal takes with the diversity it would add now. The meal picks with the same {@link LunchboxOrder#next},
 * and the client has the food from {@link LunchboxSync}.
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
		tooltip.add(at++, line(LunchboxOrder.of(stack).key()));
		Component next = nextLine(stack, event.getEntity());
		if (next != null) tooltip.add(at, next);
	}

	private static Component line(String key, Object... args) {
		return Component.translatable(key, args).withStyle(ChatFormatting.GRAY);
	}

	private static Component nextLine(ItemStack box, Player player) {
		ItemStackHandler food = FoodContainerItem.getInventory(box);
		if (food == null || player == null || LunchboxOrder.after(food, -1) < 0) return null;
		// a dead client player has no food list (FoodList.get would throw)
		if (!player.getCapability(SOLSweetPotatoAPI.foodCapability).isPresent()) return null;
		FoodList eaten = FoodList.get(player);
		int slot = LunchboxOrder.next(box, food, stack -> eaten.simulateFoodAdd(stack.getItem()));
		if (slot < 0) return null;
		ItemStack next = food.getStackInSlot(slot);
		return line("creativedelight.lunchbox.next", next.getHoverName(), signed(eaten.simulateFoodAdd(next.getItem())));
	}

	private static String signed(double change) {
		String text = String.format(Locale.ROOT, "%+.2f", change);
		return text.equals("-0.00") ? "+0.00" : text;
	}
}
