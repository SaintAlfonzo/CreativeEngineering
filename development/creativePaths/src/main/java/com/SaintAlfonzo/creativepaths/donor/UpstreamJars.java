// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativepaths.donor;

import com.SaintAlfonzo.creativepaths.shared.DonorJars.Fetch;
import com.SaintAlfonzo.creativepaths.shared.DonorJars.Jar;

/**
 * The unmodified Via Romana 2.2.3 jar, the addon's art donor (R78, D116), pinned by sha1. Its Responsive Source License
 * lets an addon read it when the player gets it from an official source and nothing of it is bundled: the game
 * downloads it from Modrinth into {@code <game dir>/upstream/}; it is never in the pack's files. tools/build_deploy.py
 * and tools/donor_jars_md.py read the {@code new Jar("file", "sha1", Fetch.X, "url", "source")} line, so keep that shape.
 */
public final class UpstreamJars {
	public static final String FOLDER = "upstream";

	public static final Jar VIA_ROMANA_223 = new Jar("via_romana-2.2.3+1.20.1-forge.jar", "7a86fc66d23668a896e12468cae4a19c96e66291", Fetch.DIRECT,
			"https://cdn.modrinth.com/data/FVToiKwr/versions/vIdX4XS9/via_romana-2.2.3%2B1.20.1-forge.jar",
			"Modrinth, Via Romana 2.2.3 for Forge 1.20.1");

	private UpstreamJars() {
	}
}
