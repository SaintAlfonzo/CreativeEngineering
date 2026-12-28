// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativepaths.world;

import com.SaintAlfonzo.creativepaths.graph.PathGraph;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongArrayTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * One dimension's saved path network ({@code data/creativepaths_paths.dat} of that dimension): the graph, which signs
 * each player discovered, and which Via Romana 1.1.3 links were already read (each is read once, R77).
 */
public final class PathData extends SavedData {

	private static final String NAME = "creativepaths_paths";

	public final PathGraph graph = new PathGraph();
	/** Player UUID -> discovered sign positions ({@link BlockPos#asLong}). */
	private final Map<UUID, Set<Long>> discovered = new HashMap<>();
	/** {@code x,y,z|key|data} of every 1.1.3 link already read. */
	private final Set<String> imported = new HashSet<>();
	/** Set when signs were added or removed, so the players' sign lists are sent again. */
	private boolean signsChanged;

	public static PathData get(ServerLevel level) {
		return level.getDataStorage().computeIfAbsent(PathData::load, PathData::new, NAME);
	}

	public Set<Long> discovered(UUID player) {
		return discovered.getOrDefault(player, Set.of());
	}

	/** True when the sign was new to this player. */
	public boolean discover(UUID player, BlockPos sign) {
		boolean added = discovered.computeIfAbsent(player, k -> new HashSet<>()).add(sign.asLong());
		if (added) setDirty();
		return added;
	}

	public boolean imported(String key) {
		return imported.contains(key);
	}

	public void markImported(String key) {
		if (imported.add(key)) setDirty();
	}

	public void signsChanged() {
		signsChanged = true;
		setDirty();
	}

	/** Whether signs changed since the last call. */
	public boolean takeSignsChanged() {
		boolean was = signsChanged;
		signsChanged = false;
		return was;
	}

	/** The sign node at this block, or null. */
	public PathGraph.Node signAt(BlockPos pos) {
		PathGraph.Node n = graph.at(pos.getX(), pos.getY(), pos.getZ());
		return n != null && n.sign != null ? n : null;
	}

	@Override
	public CompoundTag save(CompoundTag tag) {
		ListTag nodes = new ListTag();
		for (PathGraph.Node n : graph.all()) {
			CompoundTag t = new CompoundTag();
			t.putLong("id", n.id);
			t.putIntArray("pos", new int[] {n.x, n.y, n.z});
			t.putFloat("quality", n.quality);
			t.putInt("clearance", n.clearance);
			long[] charted = n.edges().entrySet().stream().filter(e -> e.getValue() == PathGraph.EdgeKind.CHARTED)
					.mapToLong(Map.Entry::getKey).toArray();
			long[] old = n.edges().entrySet().stream().filter(e -> e.getValue() == PathGraph.EdgeKind.OLD_LINK)
					.mapToLong(Map.Entry::getKey).toArray();
			t.put("charted", new LongArrayTag(charted));
			t.put("old", new LongArrayTag(old));
			if (n.sign != null) {
				CompoundTag s = new CompoundTag();
				s.putString("name", n.sign.name());
				s.putString("icon", n.sign.icon());
				s.putString("access", n.sign.access());
				s.putString("owner", n.sign.owner());
				t.put("sign", s);
			}
			nodes.add(t);
		}
		tag.put("nodes", nodes);
		CompoundTag disc = new CompoundTag();
		discovered.forEach((player, signs) -> disc.put(player.toString(), new LongArrayTag(signs.stream().mapToLong(Long::longValue).toArray())));
		tag.put("discovered", disc);
		ListTag imp = new ListTag();
		for (String key : imported) imp.add(StringTag.valueOf(key));
		tag.put("imported", imp);
		return tag;
	}

	private static PathData load(CompoundTag tag) {
		PathData d = new PathData();
		ListTag nodes = tag.getList("nodes", Tag.TAG_COMPOUND);
		for (int i = 0; i < nodes.size(); i++) {
			CompoundTag t = nodes.getCompound(i);
			int[] p = t.getIntArray("pos");
			if (p.length != 3) continue;
			PathGraph.Node n = d.graph.restore(t.getLong("id"), p[0], p[1], p[2]);
			n.quality = t.getFloat("quality");
			n.clearance = t.getInt("clearance");
			if (t.contains("sign", Tag.TAG_COMPOUND)) {
				CompoundTag s = t.getCompound("sign");
				n.sign = new PathGraph.Sign(s.getString("name"), s.getString("icon"), s.getString("access"), s.getString("owner"));
			}
		}
		for (int i = 0; i < nodes.size(); i++) {
			CompoundTag t = nodes.getCompound(i);
			long id = t.getLong("id");
			if (d.graph.get(id) == null) continue;
			for (long other : t.getLongArray("old")) {
				if (d.graph.get(other) != null && other != id) d.graph.connect(id, other, PathGraph.EdgeKind.OLD_LINK);
			}
			for (long other : t.getLongArray("charted")) {
				if (d.graph.get(other) != null && other != id) d.graph.connect(id, other, PathGraph.EdgeKind.CHARTED);
			}
		}
		CompoundTag disc = tag.getCompound("discovered");
		for (String key : disc.getAllKeys()) {
			try {
				Set<Long> set = new HashSet<>();
				for (long v : disc.getLongArray(key)) set.add(v);
				d.discovered.put(UUID.fromString(key), set);
			} catch (IllegalArgumentException ignored) {
				// not a UUID: skipped
			}
		}
		ListTag imp = tag.getList("imported", Tag.TAG_STRING);
		for (int i = 0; i < imp.size(); i++) d.imported.add(imp.getString(i));
		return d;
	}
}
