// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.voidair;

import com.simibubi.create.content.equipment.armor.BacktankUtil;
import com.simibubi.create.content.equipment.armor.DivingHelmetItem;
import java.util.List;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Create's diving gear in the void: any diving helmet (Create's two and the goggle helmets, which are the same item class)
 * and any backtank Create itself breathes from ({@code #create:pressurized_air_sources} and what mods add to
 * {@link BacktankUtil}). Loaded only with Create.
 */
public final class VoidAirGear {

	private VoidAirGear() {}

	/** Server: breathes for this tick; one unit of air each second, from the emptiest tank first, as under water. */
	static boolean breathe(Player player) {
		if (!DivingHelmetItem.isWornBy(player)) return false;
		List<ItemStack> tanks = BacktankUtil.getAllWithAir(player);
		if (tanks.isEmpty()) return false;
		// in lava Create's own handler takes the air
		if (player.level.getGameTime() % 20L == 0L && !player.isInLava()) BacktankUtil.consumeAir(player, tanks.get(0), 1.0F);
		return true;
	}

	/** Client: the air left in every worn tank, for Create's display. */
	public static int airLeft(Player player) {
		float air = 0.0F;
		for (ItemStack tank : BacktankUtil.getAllWithAir(player)) air += BacktankUtil.getAir(tank);
		return Math.round(air);
	}
}
