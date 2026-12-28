// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeworldgen.worldgen;

/** A NoiseChunk whose noise range {@link DistantClip} cut at the bottom (mixin/NoiseChunkDistantSurfaceMixin). */
public interface ClippedSampler {

	/** The lowest height of the cut range. */
	void creativeworldgen$clippedAt(int clip);
}
