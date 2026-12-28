// SPDX-License-Identifier: GPL-3.0-only
import com.SaintAlfonzo.creativepaths.graph.ChartSession;
import com.SaintAlfonzo.creativepaths.graph.OldLink;
import com.SaintAlfonzo.creativepaths.graph.PathGraph;
import com.SaintAlfonzo.creativepaths.graph.SignRules;
import com.SaintAlfonzo.creativepaths.graph.TravelCheck;

import java.util.List;
import java.util.Set;

/**
 * Headless check of Creative Paths' pure parts (mod-integration #212): graph, old-link reader, charting walk, sign rules and
 * destination list, travel check order. Run by tools/test_paths.sh.
 */
public final class PathGraphTest {

	private static int ok, failed;

	private static void check(boolean cond, String what) {
		if (cond) ok++;
		else {
			failed++;
			System.out.println("FAIL " + what);
		}
	}

	public static void main(String[] args) {
		PathGraph g = new PathGraph();
		PathGraph.Node a = g.add(0, 64, 0), b = g.add(6, 64, 0), c = g.add(12, 64, 3), far = g.add(500, 70, -500);
		g.connect(a.id, b.id, PathGraph.EdgeKind.CHARTED);
		g.connect(b.id, c.id, PathGraph.EdgeKind.CHARTED);
		check(g.network(a.id).size() == 3, "network of three");
		check(!g.network(a.id).contains(far.id), "far node apart");
		g.connect(c.id, far.id, PathGraph.EdgeKind.OLD_LINK);
		check(g.network(a.id).contains(far.id), "old link joins networks");
		g.connect(c.id, far.id, PathGraph.EdgeKind.CHARTED);
		g.connect(c.id, far.id, PathGraph.EdgeKind.OLD_LINK);
		check(c.edges().get(far.id) == PathGraph.EdgeKind.CHARTED, "charted edge not replaced by an old link");
		check(g.nearest(5.5, 64, 0.5, 4) == b, "nearest b");
		check(g.nearest(250, 64, 0, 8) == null, "nothing near");
		check(g.nearest(-1, 64, -1, 4) == a, "nearest across chunk border");
		check(g.inChunk(0, 0).size() == 3 && g.inChunk(31, -32).size() == 1, "chunk index");
		g.remove(b.id);
		check(g.size() == 3 && !a.edges().containsKey(b.id) && g.network(a.id).size() == 1, "remove clears edges");
		check(g.inChunk(0, 0).size() == 2, "remove clears chunk index");
		check(PathGraph.nextNodeDue(a, 8.5, 64, 0.5) && !PathGraph.nextNodeDue(a, 4.5, 64, 0.5), "spacing");
		PathGraph h = new PathGraph();
		h.restore(41, 1, 2, 3);
		check(h.add(0, 0, 0).id == 42, "ids continue after restore");

		String data = OldLink.encode(new double[] {10.5, 64.0, -3.25}, new double[] {200.0, 70.0, 15.0}, "north");
		OldLink link = OldLink.parse(data, -64, 320);
		check(link != null && link.to()[0] == 200.0 && link.from()[2] == -3.25 && link.key().equals("north"), "link round trip");
		check(OldLink.parse("not base64 !!", -64, 320) == null, "bad base64");
		check(OldLink.parse(java.util.Base64.getEncoder().encodeToString("1%2%3%4%5".getBytes()), -64, 320) == null, "five numbers");
		check(OldLink.parse(java.util.Base64.getEncoder().encodeToString("1%2%3%4%x%6%k".getBytes()), -64, 320) == null, "not a number");
		check(OldLink.parse(OldLink.encode(new double[] {0, 400, 0}, new double[] {0, 64, 0}, ""), -64, 320) == null, "above world");
		check(OldLink.parse(OldLink.encode(new double[] {0, 64, 0}, new double[] {4e7, 64, 0}, ""), -64, 320) == null, "out of range");
		check(OldLink.parse(java.util.Base64.getEncoder().encodeToString("1%2%3%4%5%6".getBytes()), -64, 320) != null, "no key");
		check(OldLink.parse(java.util.Base64.getEncoder().encodeToString("1%2%3%4%NaN%6%k".getBytes()), -64, 320) == null, "NaN");
		chartTests();
		signTests();
		travelTests();
		System.out.println(failed == 0 ? "ALL " + ok + " OK" : failed + " FAILED");
	}

	private static final ChartSession.Rules RULES = new ChartSession.Rules(6, 0.6, 24, 16, 4096);

	/** A walk along x from 0 to {@code to}, one sample per block, at the given path quality. */
	private static ChartSession walk(int to, float quality) {
		ChartSession s = new ChartSession(-1, new ChartSession.Point(0, 64, 0), RULES);
		for (int x = 1; x <= to; x++) s.sample(new ChartSession.Point(x, 64, 0), quality);
		return s;
	}

	private static void chartTests() {
		// SQ-CPT-02's shape: 60 blocks of path between two signs, a node every 6 -> 10 nodes between them
		ChartSession s = walk(60, 1f);
		check(s.pending().size() == 10, "60 blocks at spacing 6 place 10 nodes (got " + s.pending().size() + ")");
		check(s.finish(new ChartSession.Point(61, 64, 0)) == ChartSession.Result.OK, "good walk ok");
		check(s.pending().size() == 9, "last node dropped when the end is closer than 4");
		int total = s.pending().size() + 2;
		check(total >= 8 && total <= 16, "SQ-CPT-02 range 8 to 16 nodes");
		ChartSession grass = walk(60, 0f);
		check(grass.pending().isEmpty(), "no node on grass");
		check(grass.finish(new ChartSession.Point(61, 64, 0)) == ChartSession.Result.LOW_QUALITY, "grass walk low_quality");
		check(walk(10, 1f).finish(new ChartSession.Point(11, 64, 0)) == ChartSession.Result.TOO_SHORT, "too short");
		ChartSession half = walk(60, 0.5f);
		check(half.finish(new ChartSession.Point(61, 64, 0)) == ChartSession.Result.LOW_QUALITY, "half path too low at 0.6");
		ChartSession jump = walk(30, 1f);
		check(jump.finish(new ChartSession.Point(90, 64, 0)) == ChartSession.Result.OFF_PATH, "end far from the last node");
		ChartSession mixed = new ChartSession(-1, new ChartSession.Point(0, 64, 0), RULES);
		for (int x = 1; x <= 40; x++) mixed.sample(new ChartSession.Point(x, 64, 0), x % 5 == 0 ? 0f : 1f);
		check(mixed.finish(new ChartSession.Point(41, 64, 0)) == ChartSession.Result.OK, "a few bad samples pass");
		for (ChartSession.Point p : mixed.pending()) check(p.x() % 5 != 0, "no node on a bad sample at " + p.x());
	}

	private static void signTests() {
		check(SignRules.cleanName("  \u00a7cRed  Gate\n ").equals("Red Gate"), "codes, controls, spaces");
		check(SignRules.cleanName("x".repeat(40)).length() == 32, "cut to 32");
		check(SignRules.validName("Eastgate") && !SignRules.validName("") && !SignRules.validName(" a") && !SignRules.validName("\u00a7a"), "valid names");
		check(!SignRules.validName("y".repeat(33)), "33 characters refused");
		check(SignRules.validIcon("tower") && !SignRules.validIcon("castle"), "icons");
		check(SignRules.validAccess("private") && !SignRules.validAccess("public"), "access values");
		PathGraph.Sign pub = new PathGraph.Sign("A", "house", "destination", "u1");
		PathGraph.Sign priv = new PathGraph.Sign("B", "house", "private", "u1");
		PathGraph.Sign acc = new PathGraph.Sign("C", "house", "access", "u1");
		check(SignRules.visibleTo(pub, "u2") && SignRules.visibleTo(priv, "u1") && !SignRules.visibleTo(priv, "u2") && !SignRules.visibleTo(acc, "u1"),
				"visibility");
		check(SignRules.mayEdit(pub, "u1", false) && !SignRules.mayEdit(pub, "u2", false) && SignRules.mayEdit(pub, "u2", true), "edit rights");
		check(!SignRules.mayEdit(new PathGraph.Sign("old", "signpost", "destination", ""), "", false), "1.1.3 sign: operators only");
		PathGraph g = new PathGraph();
		PathGraph.Node a = g.add(0, 64, 0), m = g.add(30, 64, 0), b = g.add(60, 64, 0), c = g.add(100, 64, 0), d = g.add(10, 64, 0), lone = g.add(500, 64, 0);
		a.sign = new PathGraph.Sign("West", "signpost", "destination", "u1");
		b.sign = new PathGraph.Sign("East", "tower", "destination", "u1");
		c.sign = new PathGraph.Sign("Far", "house", "private", "u1");
		d.sign = new PathGraph.Sign("Gate", "house", "access", "u1");
		lone.sign = new PathGraph.Sign("Lone", "house", "destination", "u1");
		g.connect(a.id, m.id, PathGraph.EdgeKind.CHARTED);
		g.connect(m.id, b.id, PathGraph.EdgeKind.CHARTED);
		g.connect(b.id, c.id, PathGraph.EdgeKind.OLD_LINK);
		g.connect(a.id, d.id, PathGraph.EdgeKind.CHARTED);
		Set<Long> all = Set.of(SignRules.posKey(0, 64, 0), SignRules.posKey(60, 64, 0), SignRules.posKey(100, 64, 0),
				SignRules.posKey(10, 64, 0), SignRules.posKey(500, 64, 0));
		List<SignRules.Destination> forOwner = SignRules.destinations(g, a, "u1", all);
		check(forOwner.size() == 2 && forOwner.get(0).node() == b && forOwner.get(1).node() == c, "owner sees East then Far, not Gate or Lone");
		check(Math.abs(forOwner.get(0).distance() - 60) < 1e-9, "distance");
		List<SignRules.Destination> forOther = SignRules.destinations(g, a, "u2", all);
		check(forOther.size() == 1 && forOther.get(0).node() == b, "others do not see a private sign");
		check(SignRules.destinations(g, a, "u1", Set.of(SignRules.posKey(100, 64, 0))).size() == 1, "undiscovered left out");
		check(g.signs(a.id).size() == 4 && g.networkId(c.id) == a.id, "signs and network id");
		check(g.at(60, 64, 0) == b && g.at(60, 65, 0) == null, "node at a block");
		check(SignRules.posKey(-5, -60, 28000) == (((long) -5 & 0x3FFFFFFL) << 38 | (28000L & 0x3FFFFFFL) << 12 | ((long) -60 & 0xFFFL)), "BlockPos packing");
	}

	private static TravelCheck.Facts facts(boolean... f) {
		return new TravelCheck.Facts(f[0], f[1], f[2], f[3], f[4], f[5], f[6], f[7], f[8], f[9], f[10], f[11], f[12], f[13]);
	}

	private static void travelTests() {
		boolean T = true, F = false;
		check(TravelCheck.check(facts(T, T, T, F, F, F, T, T, T, T, T, T, T, T)) == TravelCheck.Result.OK, "all fine");
		check(TravelCheck.check(facts(T, T, T, F, F, F, T, T, T, F, T, T, T, T)) == TravelCheck.Result.UNDISCOVERED, "SQ-CPT-03 undiscovered");
		check(TravelCheck.check(facts(T, T, F, F, F, F, T, T, T, T, T, T, T, T)) == TravelCheck.Result.TOO_FAR, "SQ-CPT-03 too_far");
		check(TravelCheck.check(facts(T, T, T, F, F, T, T, T, T, F, T, T, T, T)) == TravelCheck.Result.FATIGUE, "fatigue before discovery");
		check(TravelCheck.check(facts(F, F, F, F, F, F, F, F, F, F, F, F, F, F)) == TravelCheck.Result.OFF, "off first");
		check(TravelCheck.check(facts(T, T, T, F, F, F, T, F, T, T, T, T, T, T)) == TravelCheck.Result.VEHICLE, "vehicle");
		check(TravelCheck.check(facts(T, T, T, F, F, F, T, T, T, T, T, T, T, F)) == TravelCheck.Result.UNSAFE, "unsafe last");
		check(TravelCheck.check(facts(T, T, T, F, F, F, T, T, T, T, F, T, T, T)) == TravelCheck.Result.OTHER_NETWORK, "other network");
		check(TravelCheck.Result.NO_ACCESS.key().equals("no_access"), "result keys");
	}
}
