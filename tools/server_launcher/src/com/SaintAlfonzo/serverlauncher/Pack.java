// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.serverlauncher;

import java.util.LinkedHashMap;
import java.util.Map;

/** One published version as the server sees it; also what state.json keeps of the installed one. */
final class Pack {
	/** A file of the server's half. No url: from the site. hand: its author allows no program to download it. */
	static final class Entry {
		String sha1;
		long size;
		String url;
		boolean hand;
	}

	String folder;     // on the site, like 1.4.0-12
	long number;
	String version;
	Map<String, Entry> files = new LinkedHashMap<>();

	String label() {
		return folder == null ? "unknown version" : version + " (" + folder + ")";
	}
}
