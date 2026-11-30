// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeflesh.fth;

import com.SaintAlfonzo.creativeflesh.CreativeFlesh;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.forgespi.language.IModFileInfo;
import net.minecraftforge.forgespi.locating.IModFile;
import net.minecraftforge.resource.PathPackResources;

import java.io.ByteArrayInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

/**
 * Flesh That Hates' mod pack as the pack serves it (plan_creative_flesh.md D2). The files stay in FTH's jar under its own
 * ids; nothing is copied out.
 *
 * <ul>
 *   <li>Tags: entries naming a left-out id ({@link FthAllowlist}) are dropped from the JSON. One missing entry makes
 *   vanilla drop the whole tag, and FTH adds its blocks to {@code minecraft:logs}, {@code leaves}, {@code planks} and
 *   others.</li>
 *   <li>Recipes: only Flesh -> Cooked Flesh (smelting, smoking, campfire). The wood sets, the detector and the six
 *   malformed campfire and smoker recipes (report B1) are hidden.</li>
 *   <li>Biome modifier: hidden, so the Flesh Pillager has no natural spawn anywhere (report B2).</li>
 *   <li>{@code lang/en_us.json}: keys of left-out content dropped, then the pack's names laid over it from
 *   {@code assets/creativeflesh/fth/lang/en_us.json} in this jar (FTH plan 3.4: no "SCP", "610" or "Infected"). Served
 *   from FTH's own pack, so no jar order decides it (agent memory forge-shared-asset-path).</li>
 * </ul>
 */
public final class FthPackResources extends PathPackResources {

	private static final Set<String> RECIPES = Set.of("recipes/flesh_cook.json", "recipes/flesh_smelt.json",
			"recipes/flesh_smoke.json");
	private static final String LANG = "lang/en_us.json";
	private static final String[] OVERLAY = {"assets", CreativeFlesh.MOD_ID, "fth", "lang", "en_us.json"};

	private final IModFile file;

	public FthPackResources(IModFileInfo info) {
		super(info.getFile().getFileName(), info.getFile().getFilePath());
		this.file = info.getFile();
	}

	private static boolean visible(PackType type, String namespace, String path) {
		if (type != PackType.SERVER_DATA) return true;
		if (path.startsWith("recipes/")) return RECIPES.contains(path);
		return !path.startsWith("forge/biome_modifier/");
	}

	@Override
	protected Path resolve(String... paths) {
		return file.findResource(paths);
	}

	@Override
	public boolean hasResource(PackType type, ResourceLocation location) {
		return visible(type, location.getNamespace(), location.getPath()) && super.hasResource(type, location);
	}

	@Override
	public InputStream getResource(PackType type, ResourceLocation location) throws IOException {
		String path = location.getPath();
		if (!visible(type, location.getNamespace(), path)) throw new FileNotFoundException(location.toString());
		if (type == PackType.SERVER_DATA && path.startsWith("tags/")) return filteredTag(path, super.getResource(type, location));
		if (type == PackType.CLIENT_RESOURCES && FthAllowlist.MOD_ID.equals(location.getNamespace()) && LANG.equals(path)) {
			return packLang(super.getResource(type, location));
		}
		return super.getResource(type, location);
	}

	@Override
	public Collection<ResourceLocation> getResources(PackType type, String namespace, String path, Predicate<ResourceLocation> filter) {
		return super.getResources(type, namespace, path, filter).stream()
				.filter(location -> visible(type, location.getNamespace(), location.getPath()))
				.toList();
	}

	private static JsonObject read(InputStream original) throws IOException {
		try (InputStream in = original; InputStreamReader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
			return JsonParser.parseReader(reader).getAsJsonObject();
		}
	}

	private static InputStream stream(JsonObject json) {
		return new ByteArrayInputStream(json.toString().getBytes(StandardCharsets.UTF_8));
	}

	/** {@code tags/<folder>/<name>.json}: drops plain entries ({@code "ns:id"} or {@code {"id": ...}}) naming a left-out id. */
	private static InputStream filteredTag(String path, InputStream original) throws IOException {
		JsonObject tag = read(original);
		String[] parts = path.split("/", 3);
		ResourceLocation registry = parts.length == 3 ? FthAllowlist.tagRegistry(parts[1]) : null;
		JsonElement values = tag.get("values");
		if (registry == null || values == null || !values.isJsonArray()) return stream(tag);
		JsonArray kept = new JsonArray();
		for (JsonElement value : values.getAsJsonArray()) {
			String id = value.isJsonObject() && value.getAsJsonObject().has("id")
					? value.getAsJsonObject().get("id").getAsString()
					: value.isJsonPrimitive() ? value.getAsString() : null;
			ResourceLocation location = id == null || id.startsWith("#") ? null : ResourceLocation.tryParse(id);
			if (location == null || !FthAllowlist.removed(registry, location)) kept.add(value);
		}
		tag.add("values", kept);
		return stream(tag);
	}

	private static InputStream packLang(InputStream original) throws IOException {
		JsonObject lang = read(original);
		JsonObject served = new JsonObject();
		for (Map.Entry<String, JsonElement> entry : lang.entrySet()) {
			if (!leftOut(entry.getKey())) served.add(entry.getKey(), entry.getValue());
		}
		Path overlay = ModList.get().getModFileById(CreativeFlesh.MOD_ID).getFile().findResource(OVERLAY);
		if (Files.exists(overlay)) {
			for (Map.Entry<String, JsonElement> entry : read(Files.newInputStream(overlay)).entrySet()) {
				served.add(entry.getKey(), entry.getValue());
			}
		} else {
			CreativeFlesh.LOGGER.warn("[creativeflesh] Flesh That Hates names: {} missing", String.join("/", OVERLAY));
		}
		return stream(served);
	}

	/** Lang keys of left-out content: every block, removed items, entities and effects, the potion, the detector sounds. */
	static boolean leftOut(String key) {
		if (key.startsWith("block." + FthAllowlist.MOD_ID + ".")) return true;
		if (key.contains("flesh_infection_potion") || key.startsWith("subtitles.item.detector.")) return true;
		for (Map.Entry<String, String> prefix : Map.of("item.", "minecraft:item", "entity.", "minecraft:entity_type",
				"effect.", "minecraft:mob_effect").entrySet()) {
			String start = prefix.getKey() + FthAllowlist.MOD_ID + ".";
			if (key.startsWith(start)) {
				return !FthAllowlist.keep(new ResourceLocation(prefix.getValue()), key.substring(start.length()));
			}
		}
		return false;
	}
}
