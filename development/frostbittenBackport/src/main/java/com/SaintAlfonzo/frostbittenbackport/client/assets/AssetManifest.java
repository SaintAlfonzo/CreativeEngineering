// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.frostbittenbackport.client.assets;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;

/**
 * The list of Minecraft 26.4 files this mod uses ({@code frostbittenbackport/asset_manifest.csv} in the jar): where each
 * one goes in the asset cache, where it comes from in the 26.4 client, its SHA-1 there, and how it is converted.
 * <ul>
 *   <li>{@code copy}: bytes of a client jar entry, unchanged.</li>
 *   <li>{@code sound}: a sound object (source is its asset index name, sha1 its object hash).</li>
 *   <li>{@code json}: a client jar model, block state or particle file, rewritten to this mod's namespace.</li>
 *   <li>{@code item}: a client jar item definition ({@code items/*.json}), turned into a 1.19.2 item model.</li>
 * </ul>
 * Plain Java: no Minecraft classes, so the offline tests can build a cache too.
 */
public final class AssetManifest {
	public static final String RESOURCE = "/frostbittenbackport/asset_manifest.csv";

	public enum Kind { COPY, SOUND, JSON, ITEM }

	/** One file. {@code target} is relative to {@code assets/frostbittenbackport/}. */
	public record Entry(String target, Kind kind, String source, String sha1, String renderType) {
		public boolean fromJar() {
			return kind != Kind.SOUND;
		}
	}

	private final List<Entry> entries;
	private final String hash;

	private AssetManifest(List<Entry> entries, String hash) {
		this.entries = List.copyOf(entries);
		this.hash = hash;
	}

	public List<Entry> entries() {
		return entries;
	}

	/** SHA-1 of the manifest text: a cache built from another manifest is rebuilt. */
	public String hash() {
		return hash;
	}

	public static AssetManifest load() throws IOException {
		try (InputStream in = AssetManifest.class.getResourceAsStream(RESOURCE)) {
			if (in == null) throw new IOException("missing " + RESOURCE);
			return parse(in.readAllBytes());
		}
	}

	public static AssetManifest parse(byte[] csv) throws IOException {
		List<Entry> out = new ArrayList<>();
		try (BufferedReader r = new BufferedReader(new InputStreamReader(new java.io.ByteArrayInputStream(csv), StandardCharsets.UTF_8))) {
			String header = r.readLine();
			if (header == null || !header.startsWith("target,kind,source,sha1")) throw new IOException("bad manifest header: " + header);
			String line;
			while ((line = r.readLine()) != null) {
				if (line.isBlank()) continue;
				String[] f = line.split(",", -1);
				if (f.length < 5) throw new IOException("bad manifest line: " + line);
				out.add(new Entry(f[0], Kind.valueOf(f[1].toUpperCase(java.util.Locale.ROOT)), f[2], f[3], f[4]));
			}
		}
		return new AssetManifest(out, sha1(csv));
	}

	public static String sha1(byte[] bytes) {
		try {
			return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-1").digest(bytes));
		} catch (java.security.NoSuchAlgorithmException e) {
			throw new IllegalStateException(e);
		}
	}
}
