// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeloot.treasure;

import java.lang.reflect.Method;
import java.util.Set;
import java.util.UUID;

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
