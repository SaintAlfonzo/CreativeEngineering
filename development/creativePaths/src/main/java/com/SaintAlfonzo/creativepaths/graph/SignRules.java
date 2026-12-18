// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativepaths.graph;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

/**
 * Sign names, icons and access, and the destination list a player sees at a sign (mod-integration #212, brief
 * misc_2026-12-17 section 13 step 6, D115). Pure Java, tested headless (tools/test_paths.sh).
 */
public final class SignRules {

	/** Longest sign name. */
	public static final int MAX_NAME = 32;

	/** The icons, named after Via Romana 2.2.3's marker sprites ({@code textures/screens/marker_<icon>.png}). */
	public static final List<String> ICONS = List.of("signpost", "house", "shop", "tower", "portal", "cave", "crop", "book");

	/**
	 * Access as in Via Romana 2.x: {@code destination} anyone may travel to it; {@code private} only its linker sees it;
	 * {@code access} a sign to leave from, never a destination.
	 */
	public static final List<String> ACCESS = List.of("destination", "private", "access");

	private SignRules() {
	}

	/** Plain text of at most {@link #MAX_NAME} characters: formatting codes and control characters removed, trimmed. */
	public static String cleanName(String raw) {
		if (raw == null) return "";
		StringBuilder out = new StringBuilder();
		for (int i = 0; i < raw.length(); i++) {
			char c = raw.charAt(i);
			if (c == '\u00a7') {
				i++;
				continue;
			}
			if (Character.isISOControl(c)) continue;
			out.append(c);
		}
		String s = out.toString().trim().replaceAll("\\s+", " ");
		return s.length() > MAX_NAME ? s.substring(0, MAX_NAME).trim() : s;
	}

	/** Whether a name typed by a player is acceptable as it is (the server refuses, never edits, a sent name). */
	public static boolean validName(String name) {
		return name != null && !name.isEmpty() && name.equals(cleanName(name));
	}

	public static boolean validIcon(String icon) {
		return ICONS.contains(icon);
	}

	public static boolean validAccess(String access) {
		return ACCESS.contains(access);
	}

	/** Whether {@code viewer} (UUID as text) may see this sign as a destination. */
	public static boolean visibleTo(PathGraph.Sign sign, String viewer) {
		return switch (sign.access()) {
			case "destination" -> true;
			case "private" -> sign.owner().equals(viewer);
			default -> false;
		};
	}

	/** Whether {@code editor} may change the sign: its linker, or an operator. */
	public static boolean mayEdit(PathGraph.Sign sign, String editor, boolean operator) {
		return operator || (!sign.owner().isEmpty() && sign.owner().equals(editor));
	}

	/** A destination in the list: the node, and its straight distance from the sign the list was opened at. */
	public record Destination(PathGraph.Node node, double distance) {
	}

	/**
	 * The signs a player may travel to from {@code from}: same network, discovered by the player (block positions as
	 * keys, {@link #posKey}), visible to them, not the sign itself; nearest first.
	 */
	public static List<Destination> destinations(PathGraph graph, PathGraph.Node from, String viewer, Set<Long> discovered) {
		List<Destination> out = new ArrayList<>();
		for (PathGraph.Node n : graph.signs(from.id)) {
			if (n.id == from.id || !discovered.contains(posKey(n.x, n.y, n.z)) || !visibleTo(n.sign, viewer)) continue;
			double dx = n.x - from.x, dy = n.y - from.y, dz = n.z - from.z;
			out.add(new Destination(n, Math.sqrt(dx * dx + dy * dy + dz * dz)));
		}
		out.sort(Comparator.comparingDouble(Destination::distance).thenComparing(d -> d.node().sign.name()));
		return out;
	}

	/** Same packing as Minecraft's {@code BlockPos.asLong}, so saved keys and live positions agree. */
	public static long posKey(int x, int y, int z) {
		return ((long) x & 0x3FFFFFFL) << 38 | ((long) z & 0x3FFFFFFL) << 12 | ((long) y & 0xFFFL);
	}

	/** Names of many signs at once, for messages and logs. */
	public static String names(Collection<PathGraph.Node> nodes) {
		List<String> names = new ArrayList<>();
		for (PathGraph.Node n : nodes) if (n.sign != null) names.add(n.sign.name());
		return String.join(", ", names);
	}
}
