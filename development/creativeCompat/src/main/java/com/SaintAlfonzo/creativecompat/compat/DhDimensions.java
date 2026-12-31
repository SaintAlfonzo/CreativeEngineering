package com.SaintAlfonzo.creativecompat.compat;

import java.util.Set;

/**
 * Per-dimension Distant Horizons settings (perf.md 19). DH 3.4.1 has only global ones; the pack narrows them here.
 * No DH classes are referenced, so common code may read this without DH installed.
 *
 * The Nether: no distant terrain at all. Nothing is generated for it (mixin.DhNoGenerationMixin), and it counts as one of
 * DH's own ignored dimensions (mixin.DhIgnoredDimensionMixin). The End's view is compat.DhDimensionView, client.
 */
public final class DhDimensions {

	public static final Set<String> NO_GENERATION = Set.of("minecraft:the_nether");

	private static final Set<String> HIDDEN = Set.of("minecraft:the_nether");

	public static final String END = "minecraft:the_end";

	private DhDimensions() {}

	/** Whether DH leaves a dimension alone. DH asks with the plain id or with its own prefix ({@code key@minecraft:the_end}). */
	public static boolean hidden(String dimension) {
		return HIDDEN.contains(dimension.substring(dimension.indexOf('@') + 1));
	}
}
