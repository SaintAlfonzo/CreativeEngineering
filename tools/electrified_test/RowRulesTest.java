// SPDX-License-Identifier: GPL-3.0-only
import com.SaintAlfonzo.creativeengineering.electrified.RowRules;
import com.SaintAlfonzo.creativeengineering.electrified.RowRules.Circuit;

/** Run by tools/test_electrified.sh. */
public class RowRulesTest {

	static int checks;

	static void eq(Object got, Object want) {
		checks++;
		if (!want.equals(got)) throw new AssertionError("check " + checks + ": got " + got + ", want " + want);
	}

	static int length(int max, String... metals) {
		return RowRules.length(i -> i < metals.length ? metals[i] : null, max);
	}

	public static void main(String[] args) {
		eq(length(32, "copper", "copper", "copper"), 3);
		eq(length(2, "copper", "copper", "copper"), 2);
		eq(length(32, "copper", "copper", "iron", "copper"), 2);
		eq(length(32), 0);

		eq(RowRules.circuit(true, 0), Circuit.DEAD);
		eq(RowRules.circuit(true, 1), Circuit.LIVE);
		eq(RowRules.circuit(false, 2), Circuit.BROKEN);
		eq(RowRules.topShocks(Circuit.LIVE, 1), false);
		eq(RowRules.topShocks(Circuit.LIVE, 2), true);
		eq(RowRules.topShocks(Circuit.BROKEN, 2), false);

		eq(RowRules.pylonLoss(0.5, 16), 0.25);
		eq(RowRules.pylonLoss(0.5, 8), 0.125);
		int below = -1;
		int[] want = {0, 1, 2, 3, 4, 5, 6, 7, 0, 1};
		for (int index : want) eq(below = RowRules.pylonIndex(below, 8), index);
		eq(RowRules.pylonIndex(0, 1), 0);
		System.out.println("ok: " + checks + " checks");
	}
}
