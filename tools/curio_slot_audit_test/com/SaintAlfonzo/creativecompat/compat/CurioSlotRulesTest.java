// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.compat;

import java.util.List;
import java.util.Map;

/** Offline checks of CurioSlotRules; run by tools/test_curio_slot_audit.sh. */
public final class CurioSlotRulesTest {
	private static int checks, fails;

	private static void check(boolean ok, String name) {
		checks++;
		if (!ok) fails++;
		System.out.println((ok ? "ok " : "FAIL ") + name);
	}

	private static CurioSlotRules.Slot slot(String id, int size, int priority, String icon, String... mods) {
		return new CurioSlotRules.Slot(id, size, priority, icon, List.of(mods));
	}

	private static CurioSlotRules.Request ask(String slot, int size, Integer priority, String icon) {
		return new CurioSlotRules.Request("pack", slot, size, priority, icon);
	}

	public static void main(String[] args) {
		Map<String, List<String>> eyes = Map.of("eyes", List.of("a:mask"));
		check(CurioSlotRules.audit(List.of(ask("eyes", 1, 45, "a:i")), Map.of("eyes", slot("eyes", 1, 45, "a:i", "pack")), eyes,
				List.of()).isEmpty(), "a slot built as asked for: nothing");
		check(CurioSlotRules.audit(List.of(ask("eyes", 1, null, null)), Map.of("eyes", slot("eyes", 1, 7, "b:j", "pack")), eyes,
				List.of()).isEmpty(), "no priority or icon asked for: any is right");
		List<String> merged = CurioSlotRules.audit(List.of(ask("eyes", 1, 45, "a:i")),
				Map.of("eyes", slot("eyes", 3, 20, "b:j", "pack", "other")), eyes, List.of());
		check(merged.equals(List.of("slot eyes of pack was changed: size 1 -> 3, priority 45 -> 20, icon a:i -> b:j; asked for by other pack")),
				"another mod's request won: size, priority, icon and both mods named");
		check(CurioSlotRules.audit(List.of(ask("eyes", 1, 45, "a:i")), Map.of(), Map.of(), List.of()).equals(
				List.of("slot eyes of pack does not exist (removed by a config or a mixin)")), "a removed slot");
		check(CurioSlotRules.audit(List.of(), Map.of("ring", slot("ring", 2, 160, "c:r", "z", "a")), Map.of(), List.of()).equals(
				List.of("slot ring fits no item; asked for by a z")), "an empty slot");
		check(CurioSlotRules.audit(List.of(), Map.of(), eyes, List.of()).equals(
				List.of("no slot eyes, but its tag has 1 item(s): a:mask")), "a tag with no slot");
		check(CurioSlotRules.audit(List.of(), Map.of(), Map.of("curio", List.of("a:hat")), List.of()).equals(
				List.of()), "the generic curio tag fits every slot");
		List<String> many = CurioSlotRules.audit(List.of(), Map.of(), Map.of(),
				List.of("m:9", "m:8", "m:7", "m:6", "m:5", "m:4", "m:3", "m:2", "m:1"));
		check(many.equals(List.of("curio items that fit no slot: 9 item(s): m:1 m:2 m:3 m:4 m:5 m:6 m:7 m:8 and 1 more")),
				"items without a slot: sorted, eight named, the rest counted");
		if (fails == 0) System.out.println("ALL " + checks + " OK");
		else System.out.println(fails + " FAILED of " + checks);
	}
}
