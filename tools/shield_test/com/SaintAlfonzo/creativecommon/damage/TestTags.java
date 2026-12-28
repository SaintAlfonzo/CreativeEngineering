package com.SaintAlfonzo.creativecommon.damage;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Stream;

import com.google.gson.JsonParser;

import net.minecraft.resources.ResourceLocation;

/** Loads the damage tag files of every Creative jar the way the game does, for ShieldConfigTest. */
public final class TestTags {
	private TestTags() {}

	/** Installs the tags of {@code development/<jar>/src/main/resources/data/<ns>/damage_tags}; returns the warnings. */
	public static List<String> install(Path development) throws IOException {
		Map<ResourceLocation, List<DamageTagSnapshot.Raw>> raw = new TreeMap<>();
		List<String> warnings = new java.util.ArrayList<>();
		try (Stream<Path> jars = Files.list(development)) {
			for (Path data : (Iterable<Path>) jars.map(j -> j.resolve("src/main/resources/data")).filter(Files::isDirectory)::iterator) {
				try (Stream<Path> files = Files.walk(data, 3)) {
					for (Path f : (Iterable<Path>) files.filter(p -> p.getParent().endsWith("damage_tags") && p.toString().endsWith(".json"))::iterator) {
						ResourceLocation tag = new ResourceLocation(data.relativize(f).getName(0).toString(), f.getFileName().toString().replace(".json", ""));
						try (Reader r = Files.newBufferedReader(f)) {
							raw.computeIfAbsent(tag, k -> new java.util.ArrayList<>()).add(DamageTagLoader.parse(f.toString(), tag, JsonParser.parseReader(r)));
						}
					}
				}
			}
		}
		DamageTags.install(DamageTagSnapshot.build(raw, warnings::add));
		return warnings;
	}

	/** Tags of a hit with this message id and these live flags. */
	public static Set<ResourceLocation> of(String msgId, DamageFlag... flags) {
		int mask = 0;
		for (DamageFlag f : flags) mask |= 1 << f.ordinal();
		return LOOKUP.apply(msgId, mask);
	}

	private static final java.util.function.BiFunction<String, Integer, Set<ResourceLocation>> LOOKUP = (id, mask) -> {
		try {
			var f = DamageTags.class.getDeclaredField("snapshot");
			f.setAccessible(true);
			return ((DamageTagSnapshot) f.get(null)).tagsFor(id, mask);
		} catch (ReflectiveOperationException e) {
			throw new AssertionError(e);
		}
	};
}
