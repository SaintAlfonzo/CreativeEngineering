// SPDX-License-Identifier: GPL-3.0-only
// Who keeps an object alive: java -Xmx7g HeapPath.java DUMP.hprof CLASS [CLASS...]
// Reads a heap dump (jcmd PID GC.heap_dump FILE) and prints, for every live instance of each named class, the shortest
// chain of strong references from a GC root. Weak, soft and phantom references are not followed. Limits: 8 byte ids,
// heap under 8 GB, file under 16 GB. HeapPath.java DUMP.hprof -all ADDRESS lists instead every holder of one object (an address
// from a first run): the search stops at that object, so each stored name that leads to it shows, not only the nearest. Run it with the game stopped: give it 7 GB for a pack server's dump,
// and a memory group of its own (systemd-run --user --scope -p MemoryMax=9G java ...), or systemd-oomd stops the editor it runs in.
import java.io.RandomAccessFile;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HeapPath {
	static final int SEG = 30;
	static final int POS = 34; // low bits of an entry: the place in the file; above them the address, counted from the lowest
	static long base = Long.MAX_VALUE;
	static MappedByteBuffer[] map;
	static long size;
	static final int[] WIDTH = {0, 0, 8, 0, 1, 2, 4, 8, 1, 2, 4, 8};
	static final Map<Long, String> STRINGS = new HashMap<>();
	static final Map<Long, Long> CLASS_NAME = new HashMap<>();
	static final Map<Long, Cls> CLASSES = new HashMap<>();
	static final Map<Long, String> ROOTS = new HashMap<>();
	static long[] objs = new long[1 << 24], ids = new long[1 << 24];
	static int count;

	static class Cls {
		long id, sup;
		long[] names;
		byte[] types;
		List<long[]> statics = new ArrayList<>();
	}

	static int u1(long p) { return map[(int) (p >>> SEG)].get((int) (p & ((1L << SEG) - 1))) & 255; }

	static long read(long p, int n) {
		int off = (int) (p & ((1L << SEG) - 1));
		if (off + n <= 1L << SEG) {
			MappedByteBuffer b = map[(int) (p >>> SEG)];
			if (n == 8) return b.getLong(off);
			if (n == 4) return b.getInt(off) & 0xffffffffL;
			if (n == 2) return b.getShort(off) & 0xffffL;
		}
		long v = 0;
		for (int i = 0; i < n; i++) v = v << 8 | u1(p + i);
		return v;
	}

	static void add(long id, long pos) {
		if (count == objs.length) {
			objs = Arrays.copyOf(objs, count + (count >> 1));
			ids = Arrays.copyOf(ids, objs.length);
		}
		ids[count] = id;
		objs[count++] = pos;
		base = Math.min(base, id);
	}

	static void sort() {
		for (int i = 0; i < count; i++) {
			long key = ids[i] - base >>> 3;
			if (key >>> 64 - POS != 0 || objs[i] >>> POS != 0) throw new IllegalStateException("heap over 8 GB or file over 16 GB");
			objs[i] = (objs[i] | key << POS) ^ Long.MIN_VALUE; // the flipped top bit keeps the signed sort in address order
		}
		ids = null;
		Arrays.parallelSort(objs, 0, count);
	}

	static int find(long id) {
		if (id < base) return -1;
		long key = id - base >>> 3;
		int lo = 0, hi = count - 1;
		while (lo <= hi) {
			int mid = lo + hi >>> 1;
			long k = (objs[mid] ^ Long.MIN_VALUE) >>> POS;
			if (k < key) lo = mid + 1;
			else if (k > key) hi = mid - 1;
			else return mid;
		}
		return -1;
	}

	static long idOf(int i) { return ((objs[i] ^ Long.MIN_VALUE) >>> POS << 3) + base; }

	static long segment(long p, long end) {
		while (p < end) {
			long at = p;
			int tag = u1(p++);
			switch (tag) {
				case 0xff -> { ROOTS.putIfAbsent(read(p, 8), "root: unknown"); p += 8; }
				case 0x01 -> { ROOTS.putIfAbsent(read(p, 8), "root: JNI global"); p += 16; }
				case 0x02 -> { ROOTS.putIfAbsent(read(p, 8), "root: JNI local"); p += 16; }
				case 0x03 -> { ROOTS.putIfAbsent(read(p, 8), "root: stack frame"); p += 16; }
				case 0x04, 0x06 -> { ROOTS.putIfAbsent(read(p, 8), "root: native stack"); p += 12; }
				case 0x05 -> { ROOTS.putIfAbsent(read(p, 8), "root: system class"); p += 8; }
				case 0x07 -> { ROOTS.putIfAbsent(read(p, 8), "root: monitor"); p += 8; }
				case 0x08 -> { ROOTS.putIfAbsent(read(p, 8), "root: thread"); p += 16; }
				case 0x20 -> {
					Cls c = new Cls();
					c.id = read(p, 8);
					c.sup = read(p + 12, 8);
					p += 8 + 4 + 8 * 6 + 4;
					int n = (int) read(p, 2);
					p += 2;
					for (int i = 0; i < n; i++) p += 3 + WIDTH[u1(p + 2)];
					n = (int) read(p, 2);
					p += 2;
					for (int i = 0; i < n; i++) {
						int t = u1(p + 8);
						if (t == 2) c.statics.add(new long[]{read(p, 8), read(p + 9, 8)});
						p += 9 + WIDTH[t];
					}
					n = (int) read(p, 2);
					p += 2;
					c.names = new long[n];
					c.types = new byte[n];
					for (int i = 0; i < n; i++, p += 9) {
						c.names[i] = read(p, 8);
						c.types[i] = (byte) u1(p + 8);
					}
					CLASSES.put(c.id, c);
					add(c.id, at);
				}
				case 0x21 -> { add(read(p, 8), at); p += 24 + read(p + 20, 4); }
				case 0x22 -> { add(read(p, 8), at); p += 24 + 8 * read(p + 12, 4); }
				case 0x23 -> { add(read(p, 8), at); p += 17 + read(p + 12, 4) * WIDTH[u1(p + 16)]; }
				default -> throw new IllegalStateException("tag " + Integer.toHexString(tag) + " at " + at);
			}
		}
		return p;
	}

	interface Edge { void to(long id, long name, int index); }

	static void edges(int i, Edge out) {
		long p = objs[i] & (1L << POS) - 1;
		int tag = u1(p++);
		if (tag == 0x23) return;
		if (tag == 0x20) {
			Cls c = CLASSES.get(read(p, 8));
			for (long[] s : c.statics) out.to(s[1], s[0], -1);
		} else if (tag == 0x22) {
			int n = (int) read(p + 12, 4);
			for (int k = 0; k < n; k++) out.to(read(p + 24 + 8L * k, 8), 0, k);
		} else {
			long f = p + 24;
			for (Cls c = CLASSES.get(read(p + 12, 8)); c != null; c = CLASSES.get(c.sup)) {
				boolean ref = "java.lang.ref.Reference".equals(name(c.id));
				for (int k = 0; k < c.types.length; k++) {
					if (c.types[k] == 2 && !(ref && "referent".equals(STRINGS.get(c.names[k])))) out.to(read(f, 8), c.names[k], -1);
					f += WIDTH[c.types[k]];
				}
			}
		}
	}

	/** The text of a java.lang.String, or null for anything else. */
	static String text(long id) {
		int i = find(id);
		if (i < 0 || !type(i).equals("java.lang.String")) return null;
		String[] out = {null};
		edges(i, (v, n, k) -> {
			int t = find(v);
			if (t < 0) return;
			long p = objs[t] & (1L << POS) - 1;
			int len = (int) Math.min(80, read(p + 13, 4));
			StringBuilder b = new StringBuilder();
			for (int j = 0; j < len; j++) b.append((char) u1(p + 18 + j));
			out[0] = b.toString();
		});
		return out[0];
	}

	/** " (key)" for a map node or a script object's slot: the name its value is stored under. */
	static String key(int i) {
		String[] out = {""};
		edges(i, (v, n, k) -> {
			String f = k >= 0 ? "" : STRINGS.get(n);
			if (!"key".equals(f) && !"name".equals(f)) return;
			String t = text(v);
			if (t != null) out[0] = " (" + t + ")";
		});
		return out[0];
	}

	static String name(long cls) {
		Long n = CLASS_NAME.get(cls);
		return n == null ? "?" : STRINGS.getOrDefault(n, "?").replace('/', '.');
	}

	static String type(int i) {
		long p = objs[i] & (1L << POS) - 1;
		return switch (u1(p)) {
			case 0x20 -> "class " + name(idOf(i));
			case 0x22 -> name(read(p + 17, 8));
			case 0x23 -> "primitive array";
			default -> name(read(p + 13, 8));
		};
	}

	public static void main(String[] a) throws Exception {
		try (RandomAccessFile f = new RandomAccessFile(a[0], "r")) {
			size = f.length();
			map = new MappedByteBuffer[(int) (size - 1 >>> SEG) + 1];
			for (int i = 0; i < map.length; i++) {
				map[i] = f.getChannel().map(FileChannel.MapMode.READ_ONLY, (long) i << SEG, Math.min(1L << SEG, size - ((long) i << SEG)));
			}
		}
		long p = 0;
		while (u1(p) != 0) p++;
		if (read(p + 1, 4) != 8) throw new IllegalStateException("id size is not 8");
		p += 13;
		while (p < size) {
			int tag = u1(p);
			long len = read(p + 5, 4), b = p + 9;
			if (tag == 0x01) {
				byte[] s = new byte[(int) len - 8];
				for (int i = 0; i < s.length; i++) s[i] = (byte) u1(b + 8 + i);
				STRINGS.put(read(b, 8), new String(s, StandardCharsets.UTF_8));
			} else if (tag == 0x02) {
				CLASS_NAME.put(read(b + 4, 8), read(b + 16, 8));
			} else if (tag == 0x0c || tag == 0x1c) {
				segment(b, b + len);
			}
			p = b + len;
		}
		sort();
		System.out.println(count + " objects, " + CLASSES.size() + " classes, " + ROOTS.size() + " roots");
		boolean all = a[1].equals("-all");
		int stop = all ? find(Long.parseLong(a[2], 16)) : -1;
		Map<String, Integer> holders = new java.util.TreeMap<>();
		int[] parent = new int[count], queue = new int[count];
		Arrays.fill(parent, -2);
		int[] tail = {0};
		for (long r : ROOTS.keySet()) {
			int i = find(r);
			if (i >= 0 && parent[i] == -2) { parent[i] = -1; queue[tail[0]++] = i; }
		}
		// classes of live loaders count as live: a static field is a holder like any other
		for (long c : CLASSES.keySet()) {
			int i = find(c);
			if (i >= 0 && parent[i] == -2) { parent[i] = -1; queue[tail[0]++] = i; }
		}
		for (int h = 0; h < tail[0]; h++) {
			int i = queue[h];
			edges(i, (id, n, k) -> {
				int t = find(id);
				if (all && t == stop) {
					StringBuilder names = new StringBuilder();
					for (int c = i; c >= 0; c = parent[c]) {
						String s = key(c);
						if (!s.isEmpty()) names.insert(0, s);
						if (parent[c] < 0) names.insert(0, type(c));
					}
					holders.merge(names.substring(0, Math.min(150, names.length())), 1, Integer::sum);
					return;
				}
				if (t >= 0 && parent[t] == -2) { parent[t] = i; queue[tail[0]++] = t; }
			});
		}
		if (all) {
			holders.forEach((k, v) -> System.out.println(v + " x " + k));
			return;
		}
		List<String> want = Arrays.asList(a).subList(1, a.length);
		for (int h = 0; h < tail[0]; h++) {
			int i = queue[h];
			if (!want.contains(type(i))) continue;
			System.out.println("\n== " + type(i) + " @" + Long.toHexString(idOf(i)));
			List<String> chain = new ArrayList<>();
			int c = i;
			for (; parent[c] >= 0; c = parent[c]) {
				long child = idOf(c);
				String[] via = {"?"};
				edges(parent[c], (id, n, k) -> { if (id == child) via[0] = k >= 0 ? "[" + k + "]" : STRINGS.get(n); });
				chain.add("  " + type(parent[c]) + " ." + via[0] + key(parent[c]));
			}
			chain.add("  " + ROOTS.getOrDefault(idOf(c), "static or class"));
			Collections.reverse(chain);
			chain.forEach(System.out::println);
		}
	}
}
