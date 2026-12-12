// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.frostbittenbackport.client.assets;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Turns the 26.4 source files of the manifest into this mod's resource pack files. Model, block state and particle
 * references to files this mod takes ({@code minecraft:block/snow_bricks}) move to its namespace, Frostbite names become
 * Frostbitten, 26.4's {@code shade_direction_override} becomes 1.19.2's {@code "shade": false}, and the manifest's render
 * type is added. Item definitions become a model with the item's block or item model as parent.
 */
public final class AssetBuilder {
	public static final String NS = "frostbittenbackport";
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

	/** Paths this mod provides, as a model or texture reference would name them ({@code block/snow_bricks}). */
	private final Set<String> own = new HashSet<>();

	public AssetBuilder(AssetManifest manifest) {
		for (AssetManifest.Entry e : manifest.entries()) {
			String t = e.target();
			if (t.startsWith("textures/") && t.endsWith(".png")) own.add(t.substring(9, t.length() - 4));
			if (t.startsWith("models/") && t.endsWith(".json")) own.add(t.substring(7, t.length() - 5));
		}
		own.add("item/sharp_icicle");
	}

	/** The file to write for one entry, from its verified source bytes. */
	public byte[] convert(AssetManifest.Entry e, byte[] source) throws IOException {
		return switch (e.kind()) {
			case COPY, SOUND -> source;
			case JSON -> json(e, source);
			case ITEM -> item(source);
		};
	}

	private byte[] json(AssetManifest.Entry e, byte[] source) throws IOException {
		JsonElement root = e.target().startsWith("particles/") ? particle(parse(source)) : rewrite(parse(source));
		if (!e.renderType().isEmpty() && root.isJsonObject()) root.getAsJsonObject().addProperty("render_type", e.renderType());
		return (GSON.toJson(root) + "\n").getBytes(StandardCharsets.UTF_8);
	}

	private byte[] item(byte[] source) throws IOException {
		JsonObject def = parse(source).getAsJsonObject();
		JsonObject model = def.getAsJsonObject("model");
		if (model == null || !"minecraft:model".equals(model.get("type").getAsString())) {
			throw new IOException("unsupported item definition: " + def);
		}
		JsonObject out = new JsonObject();
		out.addProperty("parent", ref(model.get("model").getAsString()));
		return (GSON.toJson(out) + "\n").getBytes(StandardCharsets.UTF_8);
	}

	private static JsonElement parse(byte[] source) throws IOException {
		try {
			return JsonParser.parseString(new String(source, StandardCharsets.UTF_8));
		} catch (RuntimeException ex) {
			throw new IOException("bad JSON", ex);
		}
	}

	/** Particle definitions name sprites without the {@code particle/} folder ({@code minecraft:freezing_0}). */
	private JsonElement particle(JsonElement el) throws IOException {
		JsonObject in = el.getAsJsonObject(), out = in.deepCopy();
		JsonArray textures = new JsonArray();
		for (JsonElement t : in.getAsJsonArray("textures")) {
			String s = t.getAsString(), name = s.substring(s.indexOf(':') + 1);
			textures.add(own.contains("particle/" + name) ? NS + ":" + name : s);
		}
		out.add("textures", textures);
		return out;
	}

	private JsonElement rewrite(JsonElement el) {
		if (el.isJsonObject()) {
			JsonObject in = el.getAsJsonObject(), out = new JsonObject();
			for (Map.Entry<String, JsonElement> m : in.entrySet()) {
				if (m.getKey().equals("shade_direction_override")) {
					out.addProperty("shade", false);
					continue;
				}
				out.add(m.getKey(), rewrite(m.getValue()));
			}
			return out;
		}
		if (el.isJsonArray()) {
			JsonArray out = new JsonArray();
			for (JsonElement x : el.getAsJsonArray()) out.add(rewrite(x));
			return out;
		}
		if (el.isJsonPrimitive() && el.getAsJsonPrimitive().isString()) return new JsonPrimitive(ref(el.getAsString()));
		return el;
	}

	/** A reference to one of this mod's files moves to its namespace; anything else stays. */
	String ref(String s) {
		if (s.startsWith("#") || s.indexOf('/') < 0) return s;
		String path;
		if (s.startsWith("minecraft:")) path = s.substring(10);
		else if (s.indexOf(':') < 0) path = s;
		else return s;
		String renamed = path.replace("frostbite", "frostbitten");
		if (own.contains(renamed)) return NS + ":" + renamed;
		if (own.contains(path)) return NS + ":" + path;
		return s;
	}

	/** {@code pack.mcmeta} of the cache pack (resource pack format 9, Minecraft 1.19.2). */
	public static void writeMeta(Path packRoot, String description) throws IOException {
		JsonObject pack = new JsonObject();
		pack.addProperty("pack_format", 9);
		pack.addProperty("description", description);
		JsonObject meta = new JsonObject();
		meta.add("pack", pack);
		Files.writeString(packRoot.resolve("pack.mcmeta"), GSON.toJson(meta) + "\n");
	}
}
