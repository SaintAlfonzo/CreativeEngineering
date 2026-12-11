package com.SaintAlfonzo.creativecommon.compat;

import com.mojang.logging.LogUtils;
import org.slf4j.Logger;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * Block state cut (perf.md 11.4, TODO {@code performance-and-server #42}): the Every Compat ids the owner marked cut in
 * feature_writeup/block_state_cut_list.csv, read from {@code creativecommon/block_cuts.csv} in this jar (written by
 * tools/gen_block_cuts.py). {@code EveryCompatCutMixin} keeps them from registering. The list is in the jar, not a
 * config: Every Compat registers its blocks before any config of ours is read. Saves: the swap list
 * {@code data/creativecommon/swaps/block_cuts.json} moves each cut block and item to a kept one.
 *
 * <p>Whole woods of other mods (TODO {@code performance-and-server #44}, decision DF45): {@code creativecommon/mod_block_cuts.csv}
 * lists every block and item id that goes with a cut wood: Create: Dreams &amp; Desires' own blocks of that wood, the Steam 'n'
 * Rails tracks built on it, and the ids other mods build from its wood type (they vanish with it). The D&amp;D and Railways
 * mixins read the wood names from it; {@code TagLoaderBlockCutsMixin} and {@code JsonReloadBlockCutsMixin} drop the ids from
 * tag files, recipes and block loot tables, so nothing fails to load. Swaps: {@code data/creativecommon/swaps/mod_block_cuts.json}.
 */
public final class BlockCuts {
	private static final Logger LOGGER = LogUtils.getLogger();
	private static final String RESOURCE = "/creativecommon/block_cuts.csv";
	private static final Set<String> EVERY_COMPAT = load();
	private static final String MOD_RESOURCE = "/creativecommon/mod_block_cuts.csv";
	private static final Set<String> MOD_IDS = loadModIds();
	private static int skipped;

	private BlockCuts() {}

	/** Path of an Every Compat id ({@code af/create_dd/rose_bench}) that is cut. */
	public static boolean isEveryCompatCut(String path) {
		if (!EVERY_COMPAT.contains(path)) return false;
		skipped++;
		return true;
	}

	public static int skipped() {
		return skipped;
	}

	public static int listed() {
		return EVERY_COMPAT.size();
	}

	/** A full block or item id ({@code create_dd:rose_planks}) of a cut wood of another mod. */
	public static boolean isModCut(String id) {
		return MOD_IDS.contains(id);
	}

	public static boolean hasModCuts() {
		return !MOD_IDS.isEmpty();
	}

	/** Create: Dreams &amp; Desires wood by its display name ("Rose"): cut when its planks are listed. */
	public static boolean isDesiresWoodCut(String name) {
		return name != null && MOD_IDS.contains("create_dd:" + name.toLowerCase(java.util.Locale.ROOT).replace(' ', '_') + "_planks");
	}

	/** Steam 'n' Rails track wood of Create: Dreams &amp; Desires ("rose"): cut when its standard track is listed. */
	public static boolean isDesiresTrackCut(String name) {
		return name != null && MOD_IDS.contains("railways:track_create_dd_" + name);
	}

	private static Set<String> loadModIds() {
		Set<String> out = new HashSet<>();
		try (InputStream in = BlockCuts.class.getResourceAsStream(MOD_RESOURCE)) {
			if (in == null) {
				LOGGER.error("[block cuts] {} is missing from the jar: no wood of another mod is cut", MOD_RESOURCE);
				return Collections.emptySet();
			}
			BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
			String line = reader.readLine(); // header: id
			while ((line = reader.readLine()) != null) {
				line = line.trim();
				if (line.indexOf(':') > 0) out.add(line);
			}
		} catch (Exception e) {
			LOGGER.error("[block cuts] could not read {}: no wood of another mod is cut", MOD_RESOURCE, e);
			return Collections.emptySet();
		}
		LOGGER.info("[block cuts] {} block and item ids of cut woods of other mods listed", out.size());
		return Collections.unmodifiableSet(out);
	}

	private static Set<String> load() {
		Set<String> out = new HashSet<>();
		try (InputStream in = BlockCuts.class.getResourceAsStream(RESOURCE)) {
			if (in == null) {
				LOGGER.error("[block cuts] {} is missing from the jar: nothing is cut", RESOURCE);
				return Collections.emptySet();
			}
			BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
			String line = reader.readLine(); // header: id
			while ((line = reader.readLine()) != null) {
				line = line.trim();
				if (line.startsWith("everycomp:")) out.add(line.substring("everycomp:".length()));
			}
		} catch (Exception e) {
			LOGGER.error("[block cuts] could not read {}: nothing is cut", RESOURCE, e);
			return Collections.emptySet();
		}
		LOGGER.info("[block cuts] {} Every Compat blocks listed as cut", out.size());
		return Collections.unmodifiableSet(out);
	}
}
