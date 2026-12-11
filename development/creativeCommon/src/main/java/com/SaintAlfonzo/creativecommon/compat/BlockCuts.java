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
 */
public final class BlockCuts {
	private static final Logger LOGGER = LogUtils.getLogger();
	private static final String RESOURCE = "/creativecommon/block_cuts.csv";
	private static final Set<String> EVERY_COMPAT = load();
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
