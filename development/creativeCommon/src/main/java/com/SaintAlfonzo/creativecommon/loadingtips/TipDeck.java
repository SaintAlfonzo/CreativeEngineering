// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.loadingtips;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;
import java.util.function.Predicate;

/**
 * A shuffled deck of tips. A tip of weight N is in it N times, spread over the deck, so no tip comes back before every
 * other one of its weight has shown, and never twice in a row. Plain Java (tools/test_loading_tips.sh).
 */
public final class TipDeck {
	private final Random random;
	private final List<Tip> tips;
	private final List<Tip> deck = new ArrayList<>();
	private int next;
	@Nullable
	private Tip last;

	public TipDeck(List<Tip> tips, Random random) {
		this.tips = tips;
		this.random = random;
	}

	/** The next tip its reader may see; null when there is none. A hidden tip keeps its place for later in the deck. */
	@Nullable
	public Tip next(Predicate<Tip> shows) {
		for (int round = 0; round < 2; round++) {
			for (int i = next; i < deck.size(); i++) {
				Tip tip = deck.get(i);
				if (tip.equals(last) || !shows.test(tip)) continue;
				deck.remove(i);
				deck.add(next++, tip);
				last = tip;
				return tip;
			}
			shuffle();
		}
		return last != null && tips.contains(last) && shows.test(last) ? last : null;
	}

	private void shuffle() {
		record Placed(Tip tip, double at) {}
		List<Placed> placed = new ArrayList<>();
		for (Tip tip : tips) {
			for (int i = 0; i < tip.weight(); i++) placed.add(new Placed(tip, (i + random.nextDouble()) / tip.weight()));
		}
		placed.sort(Comparator.comparingDouble(Placed::at));
		deck.clear();
		for (Placed p : placed) deck.add(p.tip());
		next = 0;
	}
}
