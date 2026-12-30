// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.solraspberrypie.client;

import com.SaintAlfonzo.solraspberrypie.compat.PackRemoved;
import com.cazsius.solcarrot.SOLCarrotConfig;
import com.cazsius.solcarrot.api.SOLCarrotAPI;
import com.cazsius.solcarrot.tracking.FoodInstance;
import com.cazsius.solcarrot.tracking.FoodList;
import com.cazsius.solcarrot.tracking.ProgressInfo;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;

import java.util.List;
import java.util.stream.Collectors;

/**
 * The "foods tasted" number the Food Dictionary shows (food-tuning #91): the eaten foods Carrot counts, without the ones the
 * pack removed, so it matches the eaten pages. Carrot's own number ({@link ProgressInfo}) still decides milestones and
 * hearts. Touched only from the solcarrot mixins.
 */
public final class TastedCount {
	public static int shown(ProgressInfo info) {
		Player player = Minecraft.getInstance().player;
		FoodList list = player == null ? null : player.getCapability(SOLCarrotAPI.foodCapability)
				.filter(FoodList.class::isInstance).map(FoodList.class::cast).orElse(null);
		if (list == null) return info.foodsEaten;
		List<Item> counted = list.getEatenFoods().stream().map(FoodInstance::getItem).filter(SOLCarrotConfig::shouldCount)
				.collect(Collectors.toList());
		PackRemoved.leaveOut(counted);
		return counted.size();
	}

	private TastedCount() {}
}
