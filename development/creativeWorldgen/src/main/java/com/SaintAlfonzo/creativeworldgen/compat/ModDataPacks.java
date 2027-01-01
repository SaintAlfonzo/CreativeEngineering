package com.SaintAlfonzo.creativeworldgen.compat;

import com.SaintAlfonzo.creativeworldgen.CreativeWorldgen;
import com.SaintAlfonzo.creativeworldgen.shared.BuiltInPacks;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.fml.ModList;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

/**
 * Worldgen data that names a mod this jar does not require: {@code packs/<modid>/} in this jar, each added as a required,
 * hidden data pack only while that mod is loaded ({@code packs/<modA>+<modB>/}: only while all of them are) (Forge 1.19.2 has no conditions for worldgen registries, so a feature
 * or biome modifier naming an absent block would break world loading). Same pattern as Creative Equipment's
 * compat/ModDataPacks and Creative Delight's CompartmentPacks.
 * Ids under creativeworldgen: upgrade_aquatic (driftwood on
 * land, the flotilla driftwood meta part), farmersdelight and fungidelight (wild mushroom colonies and patches),
 * miners_delight (cave carrots), vintagedelight (wild ghost peppers).
 * packs/villagesandpillages/: the witch village without its terrain carving (structures/terrain #8). A pack, not this jar's own
 * data/: the packs are above every mod's data, the order between two mods' data is the load order.
 * packs/revamped_shipwrecks/: wrecks by size and position, written by tools/gen_wrecks.py (structure-rates-and-groups #18).
 * packs/immersive_weathering/: frost patches on bare stone in frozen biomes (temperature #148).
 * packs/immersive_weathering+upgrade_aquatic/: Immersive Weathering coral growth for Upgrade Aquatic corals.
 * packs/frostbittenbackport+immersive_weathering/: 26.4 (thin) icicle clusters beside Immersive Weathering's in icy
 * biomes (FB-5; the pack's kubejs/data halves Immersive Weathering's own). packs/frostbittenbackport+immersive_weathering+terralith/:
 * 26.4 ice crystals and thin-ice crevasses in Terralith's ice caves (temperature #32, plan_cold_sweat.md 2.8).
 * packs/frostbittenbackport+immersive_weathering+rare_ice+terralith/: Rare Ice's vein run again after the ice cave
 * lining and crevasses, so their ice holds rare ice at Rare Ice's chance (CS-159, mod-integration #162).
 * packs/biomesoplenty+creativeflesh/: the Visceral Heap's Nether surface rule and biome tags, on only with Creative Flesh
 * (plan_creative_flesh.md A3; the BOP containment itself is Java, visceralheap/, and stays on with BOP alone).
 * packs/biomancy+biomesoplenty+creativeflesh/: Bile lakes and falls and bone wrecks in the Visceral Heap (mod-integration #196, #199).
 * Also Upgrade Aquatic's own overridden ids (upgrade_aquatic:river_tree configured feature, trees_river
 * and driftwood_* placed features), here so a pack without Upgrade Aquatic boots (plan_post_scratch_1115.md D5). UA registers those in Java, so a datapack entry here still overrides them.
 */
public final class ModDataPacks {

	private ModDataPacks() {}

	public static void add(AddPackFindersEvent event) {
		if (event.getPackType() != PackType.SERVER_DATA) return;
		Path root = ModList.get().getModFileById(CreativeWorldgen.MOD_ID).getFile().findResource("packs");
		if (!Files.isDirectory(root)) return;
		List<String> on = new ArrayList<>();
		List<String> off = new ArrayList<>();
		try (Stream<Path> dirs = Files.list(root)) {
			for (Path dir : dirs.filter(Files::isDirectory).sorted().toList()) {
				String mod = dir.getFileName().toString().replace("/", "");
				// "a+b": every listed mod must be loaded (data naming two mods, e.g. felsic_gear+nullscape)
				if (!java.util.Arrays.stream(mod.split("\\+")).allMatch(ModList.get()::isLoaded)) {
					off.add(mod);
					continue;
				}
				on.add(mod);
				BuiltInPacks.addFolder(event, dir, CreativeWorldgen.MOD_ID + ":" + mod, "Creative Worldgen: " + mod,
						Pack.Position.BOTTOM, "Creative Worldgen");
			}
		} catch (IOException e) {
			throw new IllegalStateException("Creative Worldgen: cannot list packs/", e);
		}
		CreativeWorldgen.LOGGER.info("[creativeworldgen] mod data packs on: {}; off (mod not loaded): {}",
				on.isEmpty() ? "none" : on, off.isEmpty() ? "none" : off);
	}

	/** Worldgen ids (any kind: placed and configured features, biome modifiers...) that only packs/ defines, -> whether one of those packs is on. */
	private static volatile Map<String, Boolean> packOnly;

	/**
	 * False when {@code id} (e.g. "creativeworldgen:wild/cave_carrots/core") is a worldgen file of this jar that exists
	 * only in packs whose mods are not loaded; true otherwise (also for ids this jar does not define). The server scripts'
	 * mod guards call this: a namespace check passes creativeworldgen ids, and a biome modifier naming a feature of an
	 * off pack fails datapack validation ("Unbound values in registry ... placed_feature").
	 */
	public static boolean available(String id) {
		Boolean on = index().get(id.indexOf(':') < 0 ? "minecraft:" + id : id);
		return on == null || on;
	}

	private static Map<String, Boolean> index() {
		Map<String, Boolean> map = packOnly;
		if (map != null) return map;
		map = new HashMap<>();
		var file = ModList.get().getModFileById(CreativeWorldgen.MOD_ID).getFile();
		Set<String> base = new HashSet<>();
		collect(file.findResource("data"), base);
		Path root = file.findResource("packs");
		if (Files.isDirectory(root)) {
			try (Stream<Path> dirs = Files.list(root)) {
				for (Path dir : dirs.filter(Files::isDirectory).toList()) {
					String mod = dir.getFileName().toString().replace("/", "");
					boolean on = java.util.Arrays.stream(mod.split("\\+")).allMatch(ModList.get()::isLoaded);
					Set<String> ids = new HashSet<>();
					collect(dir.resolve("data"), ids);
					for (String id : ids) if (!base.contains(id)) map.merge(id, on, Boolean::logicalOr);
				}
			} catch (IOException e) {
				CreativeWorldgen.LOGGER.error("[creativeworldgen] cannot index packs/, pack-only ids unchecked", e);
			}
		}
		packOnly = map;
		return map;
	}

	/** ids of data/<ns>/worldgen/<kind>/<path>.json and data/<ns>/forge/biome_modifier/<path>.json under {@code data}. */
	private static void collect(Path data, Set<String> out) {
		if (!Files.isDirectory(data)) return;
		try (Stream<Path> nss = Files.list(data)) {
			for (Path nsDir : nss.filter(Files::isDirectory).toList()) {
				String ns = nsDir.getFileName().toString().replace("/", "");
				List<Path> kinds = new ArrayList<>();
				Path worldgen = nsDir.resolve("worldgen");
				if (Files.isDirectory(worldgen)) try (Stream<Path> k = Files.list(worldgen)) { kinds.addAll(k.filter(Files::isDirectory).toList()); }
				Path modifiers = nsDir.resolve("forge").resolve("biome_modifier");
				if (Files.isDirectory(modifiers)) kinds.add(modifiers);
				for (Path kind : kinds) {
					try (Stream<Path> files = Files.walk(kind)) {
						files.filter(p -> p.toString().endsWith(".json")).forEach(p -> {
							String rel = kind.relativize(p).toString().replace('\\', '/');
							out.add(ns + ":" + rel.substring(0, rel.length() - 5));
						});
					}
				}
			}
		} catch (IOException e) {
			CreativeWorldgen.LOGGER.error("[creativeworldgen] cannot index {}", data, e);
		}
	}
}
