package com.SaintAlfonzo.creativecompat.compat;

import java.util.Set;

/**
 * Per-dimension Distant Horizons settings (perf.md 19). DH 3.4.1 has only global ones; the pack narrows them here.
 * No DH classes are referenced, so common code may read this without DH installed.
 *
 * The Nether: no distant generation (mixin.DhNoGenerationMixin), LODs drawn to {@link #NETHER_LOD_RADIUS} chunks
 * instead of the config's lodChunkRenderDistanceRadius, with DH's far fog reaching full thickness at that edge; with
 * [fog] nether on, to that section's distance and fog (compat.DhDimensionView, client).
 */
public final class DhDimensions {

	public static final Set<String> NO_GENERATION = Set.of("minecraft:the_nether");

	public static final String NETHER = "minecraft:the_nether";
	/** With [fog] nether off; [fog] netherFarTerrain counts while it is on. */
	public static final int NETHER_LOD_RADIUS = 32;

	private DhDimensions() {}
}
