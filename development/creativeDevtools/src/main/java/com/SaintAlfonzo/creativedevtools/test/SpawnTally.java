package com.SaintAlfonzo.creativedevtools.test;

import java.util.Map;
import java.util.TreeMap;

/**
 * The pure part of the {@code natspawn} verb (TestSpawns): per entity type, how many mobs the natural spawner made,
 * how many came out as babies, and the same two counts for the first mob of each spawner call (always the first of its
 * spawn group, so never a baby under vanilla's AgeableMobGroupData rule). No Minecraft classes, so the headless
 * harness (tools/scratch_query/cdevtest_harness) tests it.
 */
public final class SpawnTally {

	/** Counts for one entity type. */
	public static final class Row {
		public int n, baby, first, firstBaby;

		/** Baby share in percent, 3 decimals; 0 when nothing spawned. */
		public double pct() {
			return n == 0 ? 0.0 : Math.round(baby * 100000.0 / n) / 1000.0;
		}
	}

	private final Map<String, Row> rows = new TreeMap<>();
	private int mobs;

	public void add(String type, boolean baby, boolean firstInCall) {
		Row r = rows.computeIfAbsent(type, k -> new Row());
		r.n++;
		if (baby) r.baby++;
		if (firstInCall) {
			r.first++;
			if (baby) r.firstBaby++;
		}
		mobs++;
	}

	public Map<String, Row> rows() {
		return rows;
	}

	public int mobs() {
		return mobs;
	}
}
