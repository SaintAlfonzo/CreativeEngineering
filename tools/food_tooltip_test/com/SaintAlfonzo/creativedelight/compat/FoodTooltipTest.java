// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.compat;

import com.SaintAlfonzo.solraspberrypie.client.AlcoholShanks.Part;
import com.SaintAlfonzo.solraspberrypie.compat.PackRemoved;
import com.cazsius.solcarrot.tracking.FoodInstance;
import com.cazsius.solcarrot.tracking.FoodList;
import dev.latvian.mods.rhino.Context;
import dev.latvian.mods.rhino.ScriptableObject;
import net.minecraft.SharedConstants;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** Alcohol shanks (tooltips #42), the can's servings row (ui/tooltips #2), removed foods (food-tuning #91). */
public final class FoodTooltipTest {
	private static int fails, checks;

	private static void check(boolean ok, String what) {
		checks++;
		if (!ok) {
			fails++;
			System.out.println("FAIL " + what);
		}
	}

	/** The Food Dictionary leaves removed foods out, eaten or not; the player's saved list and its count keep them (L43). */
	static void removedFoods() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		Set<String> removed = Set.of("minecraft:cookie", "minecraft:melon_slice");
		List<Item> foods = new ArrayList<>(List.of(Items.APPLE, Items.COOKIE, Items.BREAD, Items.MELON_SLICE));
		PackRemoved.leaveOut(foods, removed);
		check(foods.equals(List.of(Items.APPLE, Items.BREAD)), "removed foods left out, the order kept: " + foods);
		PackRemoved.leaveOut(foods, Set.of());
		check(foods.size() == 2, "no list: nothing left out");

		FoodList eaten = new FoodList();
		CompoundTag saved = new CompoundTag();
		ListTag ids = new ListTag();
		for (String id : List.of("minecraft:apple", "minecraft:cookie", "minecraft:melon_slice")) ids.add(StringTag.valueOf(id));
		saved.put("foodList", ids);
		eaten.deserializeNBT(saved);
		List<Item> shown = new ArrayList<>(eaten.getEatenFoods().stream().map(FoodInstance::getItem).toList());
		PackRemoved.leaveOut(shown, removed);
		check(shown.equals(List.of(Items.APPLE)), "eaten list: only the food still in play: " + shown);
		check(eaten.getEatenFoodCount() == 3 && eaten.hasEaten(Items.COOKIE) && eaten.serializeNBT().getList("foodList", 8).size() == 3,
				"the saved record keeps all three");
	}

	public static void main(String[] args) {
		// AppleSkin's icon columns: 16 + n * 9 outlines, 52/61 plain, 88/97 rotten, + 18 the faded ones
		check(Part.of(52) == Part.FULL && Part.of(88) == Part.FULL, "whole shank");
		check(Part.of(61) == Part.HALF && Part.of(97) == Part.HALF, "half shank");
		for (int u : new int[] {70, 79, 106, 115}) check(Part.of(u) == Part.NONE, "faded shank " + u);
		for (int u : new int[] {16, 25, 34, 43, 133}) check(Part.of(u) == Part.EMPTY, "outline " + u);

		check(CanShankRow.width(3, 0) == 27, "three shanks");
		check(CanShankRow.width(1, 10) == 9 + 2 + 8, "one shank with AppleSkin's count");
		check(CanShankRow.textAfter(12) == 11, "text width");

		Context cx = Context.enter();
		ScriptableObject scope = cx.initStandardObjects();
		Object list = cx.evaluateString(scope, "var l = ['a:b']; l.push('c:' + 'd', 'a:b'); l", "test", 1, null);
		check(PackRemoved.toIds(list).equals(Set.of("a:b", "c:d")), "a script's array: " + PackRemoved.toIds(list));
		check(PackRemoved.toIds(List.of("a:b")).equals(Set.of("a:b")), "a Java list");
		check(PackRemoved.toIds(null).isEmpty() && PackRemoved.toIds("a:b").isEmpty(), "no list");
		removedFoods();
		System.out.println(fails == 0 ? "ALL " + checks + " OK" : fails + " FAILED of " + checks);
	}
}
