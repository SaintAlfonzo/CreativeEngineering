package com.SaintAlfonzo.creativeworldgen.worldgen.donor;

import com.SaintAlfonzo.creativeworldgen.shared.DonorJars.Fetch;
import com.SaintAlfonzo.creativeworldgen.shared.DonorJars.Jar;

/**
 * The unmodified donor jars, pinned by sha1. tools/build_deploy.py and tools/donor_jars_md.py read the
 * {@code new Jar("file", "sha1", Fetch.X, "url", "source")} lines, so keep that shape.
 */
final class UpstreamJars {
	static final Jar FARMERS_STRUCTURES = new Jar("FarmersStructures-1.0.6-1.21.1_neoforge.jar", "94262398153d7ca5dc9ffb93e49acdbad85af223", Fetch.DIRECT,
			"https://mediafilez.forgecdn.net/files/8130/121/FarmersStructures-1.0.6-1.21.1_neoforge.jar",
			"Farmer's Structures 1.0.6 for NeoForge 1.21.1 (CurseForge / Modrinth)");

	private UpstreamJars() {
	}
}
