// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeloot.treasure;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.ChunkPos;

/** Which treasure a map may lead to, and the saved file (tools/test_treasure_maps.sh). */
public class TreasureTest {
	static int bad, all;

	static void check(String name, Object got, Object want) {
		all++;
		if (java.util.Objects.equals(got, want)) return;
		bad++;
		System.out.println("FAIL " + name + ": got " + got + ", want " + want);
	}

	public static void main(String[] args) throws Exception {
		UUID me = UUID.randomUUID(), other = UUID.randomUUID();
		for (int[] c : new int[][] {{0, 0}, {-1, 5}, {900, -2400}, {-7, -7}}) {
			long key = TreasureBook.key(c[0], c[1]);
			check("key as ChunkPos", key, ChunkPos.asLong(c[0], c[1]));
			check("key x", TreasureBook.x(key), c[0]);
			check("key z", TreasureBook.z(key), c[1]);
		}
		TreasureRecords records = new TreasureRecords();
		TreasureBook book = records.book;
		long mine = ChunkPos.asLong(1, 0), others = ChunkPos.asLong(-10, 0), far = ChunkPos.asLong(100, 0), both = ChunkPos.asLong(2, 0),
				outside = ChunkPos.asLong(157, 0), hopper = ChunkPos.asLong(0, 120), mapped = ChunkPos.asLong(3, 3);
		check("first opening is new", book.open(mine, me), true);
		check("second isn't", book.open(mine, me), false);
		book.open(others, other);
		book.open(far, other);
		book.open(both, other);
		book.open(both, me);
		book.open(outside, other);
		book.open(hopper, TreasureBook.NOBODY);
		book.map(me, mapped);
		check("opened by me is barred", book.barred(me, mine), true);
		check("opened by both is barred", book.barred(me, both), true);
		check("opened by others isn't", book.barred(me, others), false);
		check("mapped is barred", book.barred(me, mapped), true);
		check("mapped is free for others", book.barred(other, mapped), false);
		check("the first search passes over all opened and mapped ones", book.passedOver(me), Set.of(mine, others, far, both, outside, hopper, mapped));
		check("and for the other player not mine", book.passedOver(other).contains(mapped), false);
		check("nearest opened by others", book.nearestOpenedByOthers(me, 0, 0, 2500), others);
		check("from the east", book.nearestOpenedByOthers(me, 1500, 0, 2500), far);
		book.map(me, others);
		check("the next once mapped", book.nearestOpenedByOthers(me, 0, 0, 2500), far);
		book.map(me, far);
		check("then the hopper's", book.nearestOpenedByOthers(me, 0, 0, 2500), hopper);
		book.open(hopper, me);
		check("none left in reach (the last is 2,521.02 blocks away)", book.nearestOpenedByOthers(me, 0, 0, 2500), null);
		check("a larger reach", book.nearestOpenedByOthers(me, 0, 0, 2522), outside);

		UUID third = UUID.randomUUID();
		TreasureBook maps = new TreasureBook();
		maps.map(third, ChunkPos.asLong(10, 0));
		check("an own map in reach", maps.passedOwnMap(third, 0, 0, 500), true);
		check("not in reach", maps.passedOwnMap(third, 0, 0, 100), false);
		check("nor another player's", maps.passedOwnMap(me, 0, 0, 500), false);
		maps.open(ChunkPos.asLong(10, 0), other);
		check("nor one that was opened since: the live fallback finds it", maps.passedOwnMap(third, 0, 0, 500), false);

		String over = "minecraft:overworld";
		SearchedArea first = new SearchedArea(over, 0, 0, 2372, null), own = new SearchedArea(over, 10, 0, 2372, me);
		check("holds its edge", first.holds(2372, 0), true);
		check("and no more", first.holds(2373, 0), false);
		check("counts for all", first.countsFor(over, other), true);
		check("only in its dimension", first.countsFor("minecraft:the_nether", other), false);
		check("one with an own map only for that player", List.of(own.countsFor(over, me), own.countsFor(over, other)), List.of(true, false));
		List<SearchedArea> areas = SearchedArea.with(List.of(), first);
		check("the same place twice is one area", SearchedArea.with(areas, first), areas);
		check("a smaller one inside adds nothing", SearchedArea.with(areas, new SearchedArea(over, 100, 0, 2000, me)), areas);
		SearchedArea wide = new SearchedArea(over, 0, 0, 4872, null);
		check("a larger one replaces it", SearchedArea.with(areas, wide), List.of(wide));
		SearchedArea wideOwn = new SearchedArea(over, 0, 0, 4872, me);
		check("but not one that counts for one player only", SearchedArea.with(areas, wideOwn), List.of(first, wideOwn));
		for (int i = 1; i <= 40; i++) areas = SearchedArea.with(areas, new SearchedArea(over, i * 1000, 0, 2372, i % 2 == 0 ? me : null));
		check("at most so many", areas.size(), SearchedArea.MOST);
		check("the newest stay", areas.get(areas.size() - 1).x(), 40000);
		CompoundTag search = new CompoundTag();
		check("a new map has none", UnreadMap.searched(search), List.of());
		search.put("searched", UnreadMap.save(areas));
		check("areas in the map's tag", UnreadMap.searched(search), areas);

		check("no limit outside a map's search", SearchLimit.current(), null);
		SearchLimit limit = SearchLimit.open(new BlockPos(100, 64, 0), 5000, List.of(new SearchedArea(over, 100, 0, 1000, null)), 0);
		check("a start searched before", limit.wants(new BlockPos(1100, 0, 0)), false);
		check("one beyond it", limit.wants(new BlockPos(1102, 0, 0)), true);
		check("a start just outside, whose part may reach in", limit.wants(new BlockPos(5228, 0, 0)), true);
		check("one too far", limit.wants(new BlockPos(5229, 0, 0)), false);
		check("found within 5,000", limit.reaches(new BlockPos(5100, 200, 0)), true);
		check("found beyond", limit.reaches(new BlockPos(5101, 64, 0)), false);
		check("not cut short", limit.wasCut(), false);
		SearchLimit.cutShort();
		check("cut short: nothing more, and not remembered", List.of(limit.wants(new BlockPos(1102, 0, 0)), limit.wasCut()), List.of(false, true));
		SearchLimit.close();
		SearchLimit.cutShort();
		SearchLimit late = SearchLimit.open(new BlockPos(0, 0, 0), 5000, List.of(), 1);
		Thread.sleep(2);
		check("its own time limit cuts it too", List.of(late.wants(new BlockPos(1, 0, 0)), late.wasCut()), List.of(false, true));
		SearchLimit.close();

		Method load = TreasureRecords.class.getDeclaredMethod("load", CompoundTag.class);
		load.setAccessible(true);
		TreasureRecords again = (TreasureRecords) load.invoke(null, records.save(new CompoundTag()));
		check("saved openings", again.book.opened(), book.opened());
		check("saved maps", again.book.mapped(), book.mapped());
		CompoundTag damaged = records.save(new CompoundTag());
		damaged.getList("mapped", 10).getCompound(0).remove("player");
		TreasureRecords rest = (TreasureRecords) load.invoke(null, damaged);
		check("a damaged file keeps the openings", rest.book.opened(), book.opened());
		System.out.println(bad == 0 ? "ALL " + all + " OK" : bad + " FAILED");
	}
}
