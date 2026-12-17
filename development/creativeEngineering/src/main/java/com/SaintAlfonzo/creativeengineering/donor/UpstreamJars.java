// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.donor;

import com.SaintAlfonzo.creativeengineering.shared.DonorJars.Fetch;
import com.SaintAlfonzo.creativeengineering.shared.DonorJars.Jar;

/**
 * The unmodified donor jars, pinned by sha1. tools/build_deploy.py and tools/donor_jars_md.py read the
 * {@code new Jar("file", "sha1", Fetch.X, "url", "source")} lines, so keep that shape.
 */
final class UpstreamJars {
	static final String FOLDER = "upstream";

	static final Jar CREATE_6 = new Jar("create-1.21.1-6.0.10.jar", "0e97e49837bed766e6f28a4c95b04885d6acc353", Fetch.DIRECT,
			"https://cdn.modrinth.com/data/LNytGWDc/versions/UjX6dr61/create-1.21.1-6.0.10.jar",
			"Create 6.0.10 for NeoForge 1.21.1 (Modrinth)");

	private UpstreamJars() {
	}
}
