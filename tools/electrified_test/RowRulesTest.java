// SPDX-License-Identifier: GPL-3.0-only
import com.SaintAlfonzo.creativeengineering.electrified.RowRules;
import com.SaintAlfonzo.creativeengineering.electrified.RowRules.Flow;
import com.SaintAlfonzo.creativeengineering.electrified.RowRules.Part;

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

	static final byte C = RowRules.CONDUCT, S = RowRules.HINGE_START, F = RowRules.HINGE_FAR, D = RowRules.DOUBLE;

	/** Parts of a row as letters: L live, D dead, C cut; feeds as digits. */
	static String parts(boolean start, boolean far, byte... makeup) {
		Flow flow = RowRules.flow(makeup, start, far);
		StringBuilder b = new StringBuilder();
		for (int i = 0; i < makeup.length; i++) b.append(flow.part(i).name().charAt(0)).append(flow.feeds(i));
		return b.toString();
	}

	public static void main(String[] args) {
		eq(length(32, "copper", "copper", "copper"), 3);
		eq(length(2, "copper", "copper", "copper"), 2);
		eq(length(32, "copper", "copper", "iron", "copper"), 2);
		eq(length(32), 0);

		// closed rows as before: one powered end makes it live, both feed every block (R102 keeps closed blocks conducting)
		eq(parts(false, false, C, C, C), "D0D0D0");
		eq(parts(true, false, C, C, C), "L1L1L1");
		eq(parts(true, true, C, C, C), "L2L2L2");
		// an open door hinged on the start side: it and the start side take the start end; the far side is cut
		eq(parts(true, false, C, S, C), "L1L1C0");
		// ... unless its own end is powered: each side fed by its own end, one feed each
		eq(parts(true, true, C, S, C), "L1L1L1");
		eq(parts(false, true, C, S, C), "C0C0L1");
		// hinged on the far side: the door goes with the far side
		eq(parts(true, false, C, F, C), "L1C0C0");
		eq(parts(false, true, C, F, C), "C0L1L1");
		eq(parts(false, false, C, F, C), "D0D0D0");
		// two open doors facing apart: the middle is fed by neither end
		eq(parts(true, true, C, S, C, F, C), "L1L1C0L1L1");
		// facing each other: the middle joins both doors, still fed by neither end
		eq(parts(true, true, F, C, S), "C0C0C0");
		// an open door at an end, hinged away from it: that end feeds nothing
		eq(parts(true, false, F, C), "C0C0");
		eq(parts(true, false, S, C), "L1C0");
		// double hinged (an open fence gate): live only when both sides are
		eq(parts(true, false, C, D, C), "L1C0C0");
		eq(parts(true, true, C, D, C), "L1L2L1");
		eq(parts(true, true, D), "L2");
		eq(parts(true, false, D), "C0");
		eq(parts(false, false, C, D, C), "D0D0D0");
		// a gate next to an open door hinged away from it: that side is not joined
		eq(parts(true, true, C, S, D, C), "L1L1C0L1");
		eq(parts(true, true, C, F, D, C), "L1C0C0L1");
		Flow flow = RowRules.flow(new byte[] {C, S, C}, true, true);
		eq(flow.fromStart(0) && !flow.fromFar(0), true);
		eq(!flow.fromStart(2) && flow.fromFar(2), true);
		eq(flow.anyLive(), true);
		eq(RowRules.flow(new byte[] {C, C}, false, false).anyLive(), false);

		// hinge side from the closed and open outlines on the row axis (vanilla DoorBlock, TrapDoorBlock shapes, 1/16 units)
		double t = 3 / 16.0, u = 13 / 16.0;
		// door parallel to the row (closed panel spans it), open panel at the low side: hinged on the start side
		eq(RowRules.hinge(0, 1, 0, t), RowRules.HINGE_START);
		eq(RowRules.hinge(0, 1, u, 1), RowRules.HINGE_FAR);
		// door across the row (closed panel at one side), open panel spans it: the hinge is at the closed panel's side
		eq(RowRules.hinge(0, t, 0, 1), RowRules.HINGE_START);
		eq(RowRules.hinge(u, 1, 0, 1), RowRules.HINGE_FAR);
		// trapdoor hinged along the row, or a door seen on its height: the hinge runs the row, both sides stay joined
		eq(RowRules.hinge(0, 1, 0, 1), RowRules.CONDUCT);
		// trapdoor in a vertical row: closed at the bottom or top half, open spans the height
		eq(RowRules.hinge(0, t, 0, 1), RowRules.HINGE_START);
		eq(RowRules.hinge(u, 1, 0, 1), RowRules.HINGE_FAR);
		// outlines that do not meet: no hinge known, joins neither side
		eq(RowRules.hinge(0, t, u, 1), RowRules.DOUBLE);

		// R104: a gate facing along a horizontal row lies across it and stops it; facing across, it is part of it
		eq(RowRules.gateAcross(0, 0), true);
		eq(RowRules.gateAcross(2, 0), false);
		eq(RowRules.gateAcross(0, 2), false);
		eq(RowRules.gateAcross(2, 2), true);
		eq(RowRules.gateAcross(0, 1), true);

		eq(RowRules.topShocks(Part.LIVE, 1), false);
		eq(RowRules.topShocks(Part.LIVE, 2), true);
		eq(RowRules.topShocks(Part.CUT, 2), false);

		// damage scales with the energy held, up to the full value at the transfer rate (IE ShockingWire)
		eq(RowRules.damage(16, 2048, 2048), 16.0);
		eq(RowRules.damage(16, 1024, 2048), 8.0);
		eq(RowRules.damage(120, 100000, 32768), 120.0);
		eq(RowRules.damage(40, 0, 8192), 0.0);
		eq(RowRules.damage(40, 5, 0), 40.0);
		// push of a live side as Immersive Engineering's wires (R88): a tenth of the damage, up to 12
		eq(RowRules.push(16), 1.6);
		eq(RowRules.push(40), 4.0);
		eq(RowRules.push(120), 12.0);
		eq(RowRules.push(300), 12.0);
		eq(RowRules.push(-1), 0.0);
		// what a hand reaching a row block shocks (R97): mining any live part, a right-click on the top needs both ends
		eq(RowRules.handShocks(false, true, Part.LIVE, 1), true);
		eq(RowRules.handShocks(true, false, Part.LIVE, 1), true);
		eq(RowRules.handShocks(true, true, Part.LIVE, 1), false);
		eq(RowRules.handShocks(true, true, Part.LIVE, 2), true);
		eq(RowRules.handShocks(false, false, Part.DEAD, 0), false);
		eq(RowRules.handShocks(false, false, Part.CUT, 0), false);
		int below = -1;
		int[] want = {0, 1, 2, 3, 4, 5, 6, 7, 0, 1};
		for (int index : want) eq(below = RowRules.pylonIndex(below, 8), index);
		eq(RowRules.pylonIndex(0, 1), 0);
		below = -1;
		for (int n = 0; n < 64; n++) eq(below = RowRules.pylonIndex(below, 64), n);
		eq(RowRules.pylonIndex(below, 64), 0);
		System.out.println("ok: " + checks + " checks");
	}
}
