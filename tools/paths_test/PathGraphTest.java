// SPDX-License-Identifier: GPL-3.0-only
import com.SaintAlfonzo.creativepaths.graph.OldLink;
import com.SaintAlfonzo.creativepaths.graph.PathGraph;

/** Headless check of Creative Paths' graph and old-link reader (mod-integration #212); run by tools/test_paths.sh. */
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
		System.out.println(failed == 0 ? "ALL " + ok + " OK" : failed + " FAILED");
	}
}
