// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeoxidation.client;

import java.util.Arrays;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

/**
 * A bounded cache keyed on a quad's sprite, its four UV pairs and the stage (P5, B3). Create's connected textures clone
 * their quads on every chunk rebuild, so a cache keyed on the quad itself grows for the whole session; the sprite and
 * UV combinations repeat. At {@link #maxSize} entries it starts over. No Minecraft types, so
 * tools/test_creative_oxidation.sh can check it.
 */
public final class QuadUvCache<V> {
	private final ConcurrentHashMap<Key, V> entries = new ConcurrentHashMap<>();
	private final int maxSize;

	public QuadUvCache(int maxSize) {
		this.maxSize = maxSize;
	}

	public V get(Key key, Supplier<V> maker) {
		V cached = entries.get(key);
		if (cached != null) return cached;
		V made = maker.get();
		if (entries.size() >= maxSize) entries.clear();
		entries.put(key, made);
		return made;
	}

	public void clear() {
		entries.clear();
	}

	public int size() {
		return entries.size();
	}

	/** Sprite and stage by identity, UVs by their raw float bits. */
	public static final class Key {
		private final Object sprite;
		private final Object stage;
		private final int[] uvs;
		private final int hash;

		public Key(Object sprite, Object stage, int[] uvs) {
			this.sprite = sprite;
			this.stage = stage;
			this.uvs = uvs;
			this.hash = 31 * (31 * System.identityHashCode(sprite) + System.identityHashCode(stage)) + Arrays.hashCode(uvs);
		}

		@Override
		public boolean equals(Object other) {
			return other instanceof Key key && sprite == key.sprite && stage == key.stage && Arrays.equals(uvs, key.uvs);
		}

		@Override
		public int hashCode() {
			return hash;
		}
	}
}
