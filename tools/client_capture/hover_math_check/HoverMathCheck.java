package com.SaintAlfonzo.cdevcapture;

/**
 * Plain javac harness for the capture driver's hover math (cdevcapture HoverMath): run.sh compiles HoverMath.java from
 * the Creative Devtools capture member with this file and prints PASS / FAIL per case. No Minecraft classes needed.
 */
public final class HoverMathCheck {
	private static int fails = 0;

	private static void check(String name, boolean ok, String detail) {
		System.out.println((ok ? "PASS " : "FAIL ") + name + ": " + detail);
		if (!ok) fails++;
	}

	private static String s(double[] p) {
		return p == null ? "null" : p[0] + "," + p[1];
	}

	public static void main(String[] args) {
		// survival inventory (176 x 166) on a 427 x 240 GUI (1280 x 720 at scale 3): left 125, top 37, column at x 303
		double[] p = HoverMath.effectIcon(125, 37, 176, 427, 2, 0);
		check("first effect icon", p != null && p[0] == 319 && p[1] == 53, s(p));
		p = HoverMath.effectIcon(125, 37, 176, 427, 2, 1);
		check("second effect one step lower", p != null && p[0] == 319 && p[1] == 86, s(p));
		check("wide column at 124 px", !HoverMath.effectCompact(125, 176, 427), "space 124");
		check("compact column under 120 px", HoverMath.effectCompact(150, 176, 427), "space 99");
		check("6 effects step 26", HoverMath.effectStep(6) == 26, "" + HoverMath.effectStep(6));
		check("5 effects step 33", HoverMath.effectStep(5) == 33, "" + HoverMath.effectStep(5));
		check("index out of range", HoverMath.effectIcon(125, 37, 176, 427, 2, 2) == null, "null");
		check("no effects", HoverMath.effectIcon(125, 37, 176, 427, 0, 0) == null, "null");
		check("no room for the column", HoverMath.effectIcon(200, 37, 176, 400, 1, 0) == null, "space 22");
		// creative inventory (195 wide) on a 480 GUI: left 142, column at 339
		p = HoverMath.effectIcon(142, 50, 195, 480, 1, 0);
		check("creative inventory icon", p != null && p[0] == 355 && p[1] == 66, s(p));
		p = HoverMath.anchor("gui", 125, 37, 176, 427, 240, 10, 20);
		check("anchor gui", p != null && p[0] == 135 && p[1] == 57, s(p));
		p = HoverMath.anchor("gui_right", 125, 37, 176, 427, 240, 18, 16);
		check("anchor gui_right", p != null && p[0] == 319 && p[1] == 53, s(p));
		p = HoverMath.anchor("center", 0, 0, 0, 427, 240, -5, 5);
		check("anchor center", p != null && p[0] == 208.5 && p[1] == 125, s(p));
		p = HoverMath.anchor("screen", 0, 0, 0, 427, 240, 3, 4);
		check("anchor screen = absolute", p != null && p[0] == 3 && p[1] == 4, s(p));
		check("unknown anchor", HoverMath.anchor("left", 0, 0, 0, 427, 240, 0, 0) == null, "null");
		System.out.println(fails == 0 ? "hover math: all passed" : "hover math: " + fails + " failed");
		System.exit(fails == 0 ? 0 : 1);
	}
}
