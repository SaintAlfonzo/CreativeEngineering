// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Objects;

import net.minecraft.core.Holder;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

/** Counting, and what the tests of tools/test_compat_rules.sh need from inside the game's classes. */
public final class Checks {

	private static int checks;
	private static int failed;

	private Checks() {}

	public static void eq(String what, Object got, Object want) {
		checks++;
		if (Objects.equals(got, want)) return;
		failed++;
		System.out.println("FAIL " + what + ": got " + got + ", want " + want);
	}

	static void end() {
		System.out.println(failed == 0 ? "ALL " + checks + " OK" : failed + " FAILED of " + checks);
	}

	/** An object without its constructor run. */
	@SuppressWarnings("unchecked")
	public static <T> T bare(Class<T> type) throws ReflectiveOperationException {
		Field f = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
		f.setAccessible(true);
		return (T) ((sun.misc.Unsafe) f.get(null)).allocateInstance(type);
	}

	@SuppressWarnings("deprecation")
	public static void tags(Block block, List<TagKey<Block>> tags) throws ReflectiveOperationException {
		Method bind = Holder.Reference.class.getDeclaredMethod("bindTags", java.util.Collection.class);
		bind.setAccessible(true);
		bind.invoke(block.builtInRegistryHolder(), tags);
	}
}
