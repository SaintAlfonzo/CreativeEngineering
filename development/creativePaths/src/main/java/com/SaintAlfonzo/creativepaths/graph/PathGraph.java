// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativepaths.graph;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * One dimension's path network: nodes 4 to 8 blocks apart along charted paths, edges between them, and signs on some
 * nodes. Looked up by chunk, so a per-tick check near a player is cheap. Pure Java with no Minecraft classes, so it is
 * tested headless (tools/test_paths.sh); desire paths (mod-integration #213) read the same graph.
 */
public final class PathGraph {

	/** Closest and farthest spacing of two charted nodes. */
	public static final int MIN_SPACING = 4, MAX_SPACING = 8;

	/** Charted edges follow a walked path; old links come from 1.1.3 sign data and are drawn dashed. */
	public enum EdgeKind { CHARTED, OLD_LINK }

	/**
	 * A sign on a node. {@code access} is one of {@link SignRules#ACCESS}; {@code owner} is the linker's UUID as text,
	 * empty for a sign read from a 1.1.3 link (operators only may edit it).
	 */
	public record Sign(String name, String icon, String access, String owner) {
		public Sign withName(String n) {
			return new Sign(n, icon, access, owner);
		}
	}

	public static final class Node {
		public final long id;
		public final int x, y, z;
		public float quality;
		public int clearance;
		public Sign sign;
		final Map<Long, EdgeKind> edges = new LinkedHashMap<>();

		Node(long id, int x, int y, int z) {
			this.id = id;
			this.x = x;
			this.y = y;
			this.z = z;
		}

		public Map<Long, EdgeKind> edges() {
			return Collections.unmodifiableMap(edges);
		}

		public double distanceSq(double px, double py, double pz) {
			double dx = x + 0.5 - px, dy = y - py, dz = z + 0.5 - pz;
			return dx * dx + dy * dy + dz * dz;
		}
	}

	private final Map<Long, Node> nodes = new HashMap<>();
	private final Map<Long, List<Long>> byChunk = new HashMap<>();
	private long nextId = 1;

	public static long chunkKey(int chunkX, int chunkZ) {
		return ((long) chunkX << 32) ^ (chunkZ & 0xffffffffL);
	}

	public Node add(int x, int y, int z) {
		return put(new Node(nextId++, x, y, z));
	}

	/** Restores a saved node with its id. */
	public Node restore(long id, int x, int y, int z) {
		if (nodes.containsKey(id)) throw new IllegalArgumentException("node " + id + " exists");
		nextId = Math.max(nextId, id + 1);
		return put(new Node(id, x, y, z));
	}

	private Node put(Node n) {
		nodes.put(n.id, n);
		byChunk.computeIfAbsent(chunkKey(n.x >> 4, n.z >> 4), k -> new ArrayList<>()).add(n.id);
		return n;
	}

	/** The node standing exactly at this block, or null. */
	public Node at(int x, int y, int z) {
		for (Node n : inChunk(x >> 4, z >> 4)) {
			if (n.x == x && n.y == y && n.z == z) return n;
		}
		return null;
	}

	/** A network's id: the smallest node id in it, so it stays the same however the network is reached. */
	public long networkId(long start) {
		long min = Long.MAX_VALUE;
		for (long id : network(start)) min = Math.min(min, id);
		return min == Long.MAX_VALUE ? -1 : min;
	}

	/** The nodes of {@code start}'s network that carry a sign. */
	public List<Node> signs(long start) {
		List<Node> out = new ArrayList<>();
		for (long id : network(start)) {
			Node n = nodes.get(id);
			if (n.sign != null) out.add(n);
		}
		return out;
	}

	public Node get(long id) {
		return nodes.get(id);
	}

	public int size() {
		return nodes.size();
	}

	public Collection<Node> all() {
		return Collections.unmodifiableCollection(nodes.values());
	}

	/** Joins two nodes; a charted edge replaces an old link between the same two. */
	public void connect(long a, long b, EdgeKind kind) {
		Node na = nodes.get(a), nb = nodes.get(b);
		if (na == null || nb == null || a == b) throw new IllegalArgumentException("connect " + a + " " + b);
		EdgeKind old = na.edges.get(b);
		if (old == EdgeKind.CHARTED && kind == EdgeKind.OLD_LINK) return;
		na.edges.put(b, kind);
		nb.edges.put(a, kind);
	}

	public void disconnect(long a, long b) {
		Node na = nodes.get(a), nb = nodes.get(b);
		if (na != null) na.edges.remove(b);
		if (nb != null) nb.edges.remove(a);
	}

	public void remove(long id) {
		Node n = nodes.remove(id);
		if (n == null) return;
		for (long other : n.edges.keySet()) {
			Node o = nodes.get(other);
			if (o != null) o.edges.remove(id);
		}
		List<Long> list = byChunk.get(chunkKey(n.x >> 4, n.z >> 4));
		if (list != null) {
			list.remove(id);
			if (list.isEmpty()) byChunk.remove(chunkKey(n.x >> 4, n.z >> 4));
		}
	}

	public List<Node> inChunk(int chunkX, int chunkZ) {
		List<Long> ids = byChunk.get(chunkKey(chunkX, chunkZ));
		if (ids == null) return List.of();
		List<Node> out = new ArrayList<>(ids.size());
		for (long id : ids) out.add(nodes.get(id));
		return out;
	}

	/** The nearest node within {@code radius} blocks, looking only at the chunks that radius touches; null if none. */
	public Node nearest(double px, double py, double pz, double radius) {
		Node best = null;
		double bestSq = radius * radius;
		int c0x = (int) Math.floor(px - radius) >> 4, c1x = (int) Math.floor(px + radius) >> 4;
		int c0z = (int) Math.floor(pz - radius) >> 4, c1z = (int) Math.floor(pz + radius) >> 4;
		for (int cx = c0x; cx <= c1x; cx++) {
			for (int cz = c0z; cz <= c1z; cz++) {
				for (Node n : inChunk(cx, cz)) {
					double d = n.distanceSq(px, py, pz);
					if (d <= bestSq) {
						bestSq = d;
						best = n;
					}
				}
			}
		}
		return best;
	}

	/** Every node reachable from {@code start} over any edge: the start's network. */
	public Set<Long> network(long start) {
		Set<Long> seen = new HashSet<>();
		if (!nodes.containsKey(start)) return seen;
		ArrayDeque<Long> todo = new ArrayDeque<>();
		todo.add(start);
		seen.add(start);
		while (!todo.isEmpty()) {
			for (long next : nodes.get(todo.poll()).edges.keySet()) {
				if (seen.add(next)) todo.add(next);
			}
		}
		return seen;
	}

	/** Whether a charting player at this position is far enough from the last node for the next one. */
	public static boolean nextNodeDue(Node last, double px, double py, double pz) {
		return last.distanceSq(px, py, pz) >= MAX_SPACING * MAX_SPACING;
	}
}
