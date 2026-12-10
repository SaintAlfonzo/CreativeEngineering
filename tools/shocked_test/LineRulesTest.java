// SPDX-License-Identifier: GPL-3.0-only
import static com.SaintAlfonzo.creativecommon.effect.LineRules.*;

import java.util.ArrayList;
import java.util.List;

/** Offline checks of Creative Common's effect/LineRules (player lines touching live power, electrified-blocks #8). */
public class LineRulesTest {
	static int failures;

	static void check(String what, Object want, Object got) {
		if (!java.util.Objects.equals(want, got)) {
			failures++;
			System.out.println("FAIL " + what + ": want " + want + ", got " + got);
		}
	}

	static void near(String what, double want, double got) {
		if (Math.abs(want - got) > 1e-6) {
			failures++;
			System.out.println("FAIL " + what + ": want " + want + ", got " + got);
		}
	}

	static List<String> walkList(double ax, double ay, double az, double bx, double by, double bz, int max) {
		List<String> out = new ArrayList<>();
		walk(ax, ay, az, bx, by, bz, max, (x, y, z) -> {
			out.add(x + "," + y + "," + z);
			return false;
		});
		return out;
	}

	public static void main(String[] args) {
		// effects by line and tier (R98, R101, R103, R105)
		check("rod LV holds", Effect.HOLD, effect(Kind.ROD, 1));
		check("rod MV breaks", Effect.BREAK, effect(Kind.ROD, 2));
		check("rod HV breaks", Effect.BREAK, effect(Kind.ROD, 3));
		check("bolt LV holds", Effect.HOLD, effect(Kind.BOLT, 1));
		check("lasso in flight as a rod", Effect.BREAK, effect(Kind.LASSO, 3));
		check("grapple cut at LV", Effect.CUT, effect(Kind.GRAPPLE, 1));
		check("grapple cut at HV", Effect.CUT, effect(Kind.GRAPPLE, 3));
		check("lead LV burns out", Effect.BURN_OUT, effect(Kind.LEAD, 1));
		check("lead MV destroyed", Effect.DESTROY, effect(Kind.LEAD, 2));
		check("tied lasso LV burns out", Effect.BURN_OUT, effect(Kind.TIED_LASSO, 1));
		check("tied lasso HV destroyed", Effect.DESTROY, effect(Kind.TIED_LASSO, 3));
		check("MV shock to the holder", 2, holderLevel(Effect.BREAK, 3));
		check("destroyed lead: MV shock to the holder", 2, holderLevel(Effect.DESTROY, 3));
		check("destroyed lead: slight shock to the mob", 1, heldLevel(Effect.DESTROY));
		check("burnt lead: slight both ends", true, holderSlight(Effect.BURN_OUT) && heldLevel(Effect.BURN_OUT) == 1);
		check("rod break: no mob shock", 0, heldLevel(Effect.BREAK));
		check("burnt lead drops", true, dropsItem(Effect.BURN_OUT));
		check("destroyed lead does not drop", false, dropsItem(Effect.DESTROY));
		check("hold does not break at once", false, breaksAtOnce(Effect.HOLD));
		// damage (R114): the source's own scaled damage, none for a slight shock, never negative
		near("zap deals the source's damage", 6.5, damage(holderSlight(Effect.HOLD), 6.5F));
		near("MV shock deals the source's damage", 40, damage(holderSlight(Effect.BREAK), 40F));
		near("grapple cut deals the source's damage", 2, damage(holderSlight(Effect.CUT), 2F));
		near("burnt lead: no damage", 0, damage(holderSlight(Effect.BURN_OUT), 16F));
		near("empty source: no damage", 0, damage(false, 0F));
		near("never negative", 0, damage(false, -3F));
		check("destroyed lead: holder not slight", false, holderSlight(Effect.DESTROY));
		// hold ends (R98): jump or full hold break with durability, a switch without, a dead wire frees the line
		check("freed breaks", true, releaseBreaks(Release.FREED) && releaseCosts(Release.FREED));
		check("maxed breaks", true, releaseBreaks(Release.MAXED) && releaseCosts(Release.MAXED));
		check("switch breaks free of cost", true, releaseBreaks(Release.SWITCHED) && !releaseCosts(Release.SWITCHED));
		check("dead wire frees", false, releaseBreaks(Release.DEAD));
		// durability: 20 % of the full durability, rounded up
		check("rod 64 uses", 13, durabilityCost(64));
		check("crossbow 465 uses", 93, durabilityCost(465));
		check("feather 160 uses", 32, durabilityCost(160));
		check("no durability", 0, durabilityCost(0));
		// checks every 4 ticks, staggered by id
		int due = 0;
		for (long t = 0; t < 40; t++) if (due(t, 7)) due++;
		check("every 4 ticks", 10, due);
		check("staggered", false, due(0, 1) && due(0, 2));
		check("negative id", true, due(3, -3));
		check("zap at 1 s", true, zapDue(20));
		check("no zap at 0", false, zapDue(0));
		check("no zap at 10", false, zapDue(10));
		// section ids as SectionPos.asLong
		check("section origin", 0L, section(0, 0, 0));
		check("section same", section(1, 2, 3), section(15, 15, 15));
		check("section next x", false, section(15, 0, 0) == section(16, 0, 0));
		check("section negative", section(-1, -1, -1), section(-16, -16, -16));
		long sec = section(-17, 70, 33);
		check("section unpack x", -2L, sec >> 42);
		check("section unpack y", 4L, sec << 44 >> 44);
		check("section unpack z", 2L, sec << 22 >> 42);
		// voxel walk
		check("one cell", List.of("0,0,0"), walkList(0.2, 0.2, 0.2, 0.8, 0.9, 0.3, 50));
		check("along x", List.of("0,0,0", "1,0,0", "2,0,0", "3,0,0"), walkList(0.5, 0.5, 0.5, 3.5, 0.5, 0.5, 50));
		check("backwards", List.of("3,0,0", "2,0,0", "1,0,0", "0,0,0"), walkList(3.5, 0.5, 0.5, 0.5, 0.5, 0.5, 50));
		check("negative coords", List.of("-1,0,0", "-2,0,0"), walkList(-0.5, 0.5, 0.5, -1.5, 0.5, 0.5, 50));
		List<String> diag = walkList(0.5, 0.5, 0.5, 2.5, 2.5, 0.5, 50);
		check("diagonal starts", "0,0,0", diag.get(0));
		check("diagonal ends", "2,2,0", diag.get(diag.size() - 1));
		check("diagonal cells", 5, diag.size());
		check("max cells", 3, walkList(0.5, 0.5, 0.5, 20.5, 0.5, 0.5, 3).size());
		List<String> longLine = walkList(0.3, 64.7, 0.1, 30.2, 60.1, 12.9, 200);
		check("long line ends at its end", "30,60,12", longLine.get(longLine.size() - 1));
		boolean connected = true;
		for (int i = 1; i < longLine.size(); i++) {
			String[] p = longLine.get(i - 1).split(","), q = longLine.get(i).split(",");
			int d = 0;
			for (int k = 0; k < 3; k++) d += Math.abs(Integer.parseInt(p[k]) - Integer.parseInt(q[k]));
			if (d != 1) connected = false;
		}
		check("cells share faces", true, connected);
		// segment distances
		double[] crossing = closest(new double[] {0, 0, 0}, new double[] {2, 0, 0}, new double[] {1, -1, 0.1}, new double[] {1, 1, 0.1});
		near("crossing distance", 0.01, crossing[0]);
		near("crossing s", 0.5, crossing[1]);
		near("crossing t", 0.5, crossing[2]);
		double[] parallel = closest(new double[] {0, 0, 0}, new double[] {1, 0, 0}, new double[] {0, 1, 0}, new double[] {1, 1, 0});
		near("parallel distance", 1, parallel[0]);
		double[] apart = closest(new double[] {0, 0, 0}, new double[] {1, 0, 0}, new double[] {3, 0, 0}, new double[] {4, 0, 0});
		near("end to end", 4, apart[0]);
		near("end to end s", 1, apart[1]);
		near("end to end t", 0, apart[2]);
		double[] point = closest(new double[] {0, 0, 0}, new double[] {0, 0, 0}, new double[] {-1, 2, 0}, new double[] {1, 2, 0});
		near("point to segment", 4, point[0]);
		// segment entering a box
		double[] a = {0, 0.5, 0.5}, b = {4, 0.5, 0.5};
		near("enters at 1/4", 0.25, entry(a, b, 1, 0, 0, 2, 1, 1));
		near("starts inside", 0, entry(a, b, -1, 0, 0, 2, 1, 1));
		near("misses", -1, entry(a, b, 1, 2, 0, 2, 3, 1));
		near("beyond its end", -1, entry(a, b, 5, 0, 0, 6, 1, 1));
		// clamp to reach
		double[] c = clamp(0, 0, 0, 10, 0, 0, 4);
		near("clamped", 4, c[0]);
		near("short stays", 2, clamp(0, 0, 0, 2, 0, 0, 4)[0]);
		if (failures > 0) {
			System.out.println(failures + " failure(s)");
			System.exit(1);
		}
		System.out.println("LineRules: all checks passed");
	}
}
