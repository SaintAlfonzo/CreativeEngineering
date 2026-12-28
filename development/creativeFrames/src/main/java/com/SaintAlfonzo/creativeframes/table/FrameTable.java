// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes.table;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The block table: creativeframes/blocks.json, written from feature_writeup/creative_frames_blocks.csv by
 * tools/gen_frame_table.py. Plain Java, no game classes. Ids of optional mods are in it too: look each up with
 * {@code containsKey} and skip an absent one.
 *
 * @param rows     every framed block, double block and tool, in JEI order; the dropped tools last
 * @param converts old block id -> block id that takes it over (the item may differ, see {@link Row#block()})
 */
public record FrameTable(List<Row> rows, Map<String, String> converts) {

	/**
	 * @param id       item id, the one JEI shows
	 * @param block    block id it places; null for a tool
	 * @param also     further block ids of the same item (the upright double half slope)
	 * @param kind     {@code block}, {@code double}, {@code item} or {@code dropped}
	 * @param family   sibling group in JEI
	 * @param order    place in JEI, 0 when not shown
	 * @param replaces old ids this row took over: converted, hidden in JEI, still registered
	 * @param siblings block ids without an item that belong to this row: never converted
	 * @param empty    {@code framed} when the block draws the FramedBlocks model until it is filled
	 * @param line     a click with the same item on the placed block goes on with the row it stands in
	 */
	public record Row(String id, String block, List<String> also, String name, String kind, String family, int order,
					  List<String> replaces, List<String> siblings, String empty, boolean line) {

		public boolean shown() {
			return order > 0;
		}
	}

	private static final class Holder {
		static final FrameTable TABLE = load();
	}

	public static FrameTable get() {
		return Holder.TABLE;
	}

	/** Item ids that leave JEI: the old ids another block took over, and the dropped tools. */
	public Set<String> hidden() {
		Set<String> out = new LinkedHashSet<>(converts.keySet());
		rows.stream().filter(r -> !r.shown()).forEach(r -> out.add(r.id()));
		return out;
	}

	public static FrameTable read(Reader json) {
		List<Row> rows = new ArrayList<>();
		for (JsonElement e : JsonParser.parseReader(json).getAsJsonObject().getAsJsonArray("rows")) rows.add(row(e.getAsJsonObject()));
		Map<String, String> converts = new LinkedHashMap<>();
		for (Row row : rows) {
			for (String old : row.replaces()) {
				if (converts.put(old, row.block()) != null) throw new IllegalStateException("two rows replace " + old);
			}
		}
		return new FrameTable(List.copyOf(rows), Collections.unmodifiableMap(converts));
	}

	private static FrameTable load() {
		try (InputStream in = FrameTable.class.getResourceAsStream("/creativeframes/blocks.json")) {
			if (in == null) throw new IllegalStateException("creativeframes/blocks.json is missing from the jar");
			return read(new InputStreamReader(in, StandardCharsets.UTF_8));
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	private static Row row(JsonObject o) {
		return new Row(text(o, "id"), text(o, "block"), list(o, "also"), text(o, "name"), text(o, "kind"), text(o, "family"),
				o.has("order") ? o.get("order").getAsInt() : 0, list(o, "replaces"), list(o, "siblings"), text(o, "empty"), o.has("line"));
	}

	private static String text(JsonObject o, String key) {
		return o.has(key) ? o.get(key).getAsString() : null;
	}

	private static List<String> list(JsonObject o, String key) {
		if (!o.has(key)) return List.of();
		List<String> out = new ArrayList<>();
		o.getAsJsonArray(key).forEach(e -> out.add(e.getAsString()));
		return List.copyOf(out);
	}
}
