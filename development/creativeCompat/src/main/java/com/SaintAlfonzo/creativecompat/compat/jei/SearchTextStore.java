// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.compat.jei;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Predicate;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

/**
 * The file behind {@link JeiSearchCache}: per JEI entry its tooltip search strings and its colors, and the state of the
 * game folder they were made from ({@link #parts}: name -> size, time or checksum). Plain Java, so
 * tools/test_jei_search_cache.sh runs it.
 */
public final class SearchTextStore {
	private static final int MAGIC = 0x4A534331; // "JSC1": change it with the format

	public final Map<String, String> parts = new TreeMap<>();
	public final Map<String, String[]> tooltips = new HashMap<>();
	public final Map<String, int[]> colors = new HashMap<>();

	/** Names of the parts that differ between two states, new and gone ones included. */
	public static List<String> changed(Map<String, String> then, Map<String, String> now, Predicate<String> counts) {
		TreeSet<String> names = new TreeSet<>(then.keySet());
		names.addAll(now.keySet());
		List<String> out = new ArrayList<>();
		for (String n : names) {
			if (counts.test(n) && !java.util.Objects.equals(then.get(n), now.get(n))) out.add(n);
		}
		return out;
	}

	/** Writes beside the file first, so a game that closes meanwhile leaves the old one. */
	public void save(Path file) throws IOException {
		Files.createDirectories(file.getParent());
		Path part = file.resolveSibling(file.getFileName() + ".part");
		Map<String, Integer> index = new HashMap<>();
		List<String> table = new ArrayList<>();
		for (String[] strings : tooltips.values()) {
			for (String s : strings) {
				if (index.putIfAbsent(s, table.size()) == null) table.add(s);
			}
		}
		try (DataOutputStream out = new DataOutputStream(new BufferedOutputStream(new GZIPOutputStream(Files.newOutputStream(part)), 1 << 16))) {
			out.writeInt(MAGIC);
			out.writeInt(parts.size());
			for (Map.Entry<String, String> e : parts.entrySet()) {
				text(out, e.getKey());
				text(out, e.getValue());
			}
			out.writeInt(table.size());
			for (String s : table) text(out, s);
			out.writeInt(tooltips.size());
			for (Map.Entry<String, String[]> e : tooltips.entrySet()) {
				text(out, e.getKey());
				out.writeInt(e.getValue().length);
				for (String s : e.getValue()) out.writeInt(index.get(s));
			}
			out.writeInt(colors.size());
			for (Map.Entry<String, int[]> e : colors.entrySet()) {
				text(out, e.getKey());
				out.writeInt(e.getValue().length);
				for (int c : e.getValue()) out.writeInt(c);
			}
		}
		Files.move(part, file, StandardCopyOption.REPLACE_EXISTING);
	}

	/** The stored file, or null when there is none or it has another format. */
	public static SearchTextStore load(Path file) throws IOException {
		if (!Files.isRegularFile(file)) return null;
		SearchTextStore s = new SearchTextStore();
		try (DataInputStream in = new DataInputStream(new BufferedInputStream(new GZIPInputStream(Files.newInputStream(file)), 1 << 16))) {
			if (in.readInt() != MAGIC) return null;
			for (int n = in.readInt(); n > 0; n--) s.parts.put(text(in), text(in));
			String[] table = new String[in.readInt()];
			for (int i = 0; i < table.length; i++) table[i] = text(in);
			for (int n = in.readInt(); n > 0; n--) {
				String key = text(in);
				String[] strings = new String[in.readInt()];
				for (int i = 0; i < strings.length; i++) strings[i] = table[in.readInt()];
				s.tooltips.put(key, strings);
			}
			for (int n = in.readInt(); n > 0; n--) {
				String key = text(in);
				int[] c = new int[in.readInt()];
				for (int i = 0; i < c.length; i++) c[i] = in.readInt();
				s.colors.put(key, c);
			}
		} catch (RuntimeException e) {
			throw new IOException("damaged: " + e, e);
		}
		return s;
	}

	// writeUTF stops at 64 KiB, and an item's data can be longer
	private static void text(DataOutputStream out, String s) throws IOException {
		byte[] b = s.getBytes(StandardCharsets.UTF_8);
		out.writeInt(b.length);
		out.write(b);
	}

	private static String text(DataInputStream in) throws IOException {
		int n = in.readInt();
		byte[] b = in.readNBytes(n);
		if (b.length != n) throw new IOException("file ends early");
		return new String(b, StandardCharsets.UTF_8);
	}
}
