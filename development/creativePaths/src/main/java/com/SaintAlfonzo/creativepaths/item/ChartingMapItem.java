// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativepaths.item;

import com.SaintAlfonzo.creativepaths.CreativePaths;
import com.SaintAlfonzo.creativepaths.world.Charting;
import com.SaintAlfonzo.creativepaths.world.PathData;
import com.SaintAlfonzo.creativepaths.world.PathsServer;
import com.SaintAlfonzo.creativepaths.world.Signs;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * The Charting Map (design section 1 "Starting a path"). No charting screen: a right click starts a walk, the next one
 * finishes it, a sneaking right click cancels it. A right click on a sign while not charting adds the sign to the
 * nearest node, or opens the sign's editor when it is on a network already. Messages show above the hotbar.
 */
public final class ChartingMapItem extends Item {

	public ChartingMapItem(Properties properties) {
		super(properties);
	}

	public static boolean holding(Player player) {
		return player.getMainHandItem().getItem() instanceof ChartingMapItem || player.getOffhandItem().getItem() instanceof ChartingMapItem;
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		Level level = context.getLevel();
		BlockPos pos = context.getClickedPos();
		if (!Signs.isSign(level.getBlockState(pos))) return InteractionResult.PASS;
		if (!(context.getPlayer() instanceof ServerPlayer player) || !(level instanceof ServerLevel server)) return InteractionResult.SUCCESS;
		if (!PathsServer.active()) {
			say(player, "off");
			return InteractionResult.CONSUME;
		}
		if (Charting.charting(player)) {
			say(player, "chart." + (player.isShiftKeyDown() ? (Charting.cancel(player) ? "canceled" : "not_charting") : Charting.finish(player)));
			return InteractionResult.CONSUME;
		}
		if (PathData.get(server).signAt(pos) != null) PathsServer.openEdit(player, server, pos);
		else say(player, "sign." + PathsServer.addSign(player, server, pos));
		return InteractionResult.CONSUME;
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand hand) {
		ItemStack stack = p.getItemInHand(hand);
		if (!(p instanceof ServerPlayer player)) return InteractionResultHolder.success(stack);
		String result;
		if (!Charting.charting(player)) result = player.isShiftKeyDown() ? "not_charting" : Charting.start(player);
		else if (player.isShiftKeyDown()) result = Charting.cancel(player) ? "canceled" : "not_charting";
		else result = Charting.finish(player);
		say(player, "chart." + result);
		return InteractionResultHolder.consume(stack);
	}

	private static void say(ServerPlayer player, String key) {
		player.displayClientMessage(Component.translatable("message." + CreativePaths.MOD_ID + "." + key), true);
	}

	@Override
	public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> lines, TooltipFlag flag) {
		lines.add(Component.translatable("item.creativepaths.charting_map.tip1").withStyle(net.minecraft.ChatFormatting.GRAY));
		lines.add(Component.translatable("item.creativepaths.charting_map.tip2").withStyle(net.minecraft.ChatFormatting.GRAY));
	}
}
