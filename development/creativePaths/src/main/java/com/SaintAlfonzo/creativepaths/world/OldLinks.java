// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativepaths.world;

import com.SaintAlfonzo.creativepaths.graph.OldLink;
import com.SaintAlfonzo.creativepaths.graph.PathGraph;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.List;

/**
 * Via Romana 1.1.3's sign links (R77): read once, on a click, a {@code /cpaths sign} query and when the sign's chunk
 * loads, into a dashed edge between the two signs. The sign's own data stays as it is, so turning the addon off gives
 * 1.1.3 its links back. Charting a path between the two signs again replaces the dashed edge.
 */
public final class OldLinks {

	/** The keys 1.1.3 writes into a sign's Forge data: one for a plain sign, two for a Supplementaries sign post. */
	public static final List<String> KEYS = List.of("linkedSign", "linkedSignTop", "linkedSignBottom");

	private OldLinks() {
	}

	/** Whether the block entity holds any 1.1.3 link data. */
	public static boolean hasData(BlockEntity be) {
		CompoundTag data = be.getPersistentData();
		for (String key : KEYS) if (!data.getString(key).isEmpty()) return true;
		return false;
	}

	/** Reads the sign's links not read yet; returns how many became edges. */
	public static int read(ServerLevel level, BlockPos pos) {
		if (!level.isLoaded(pos) || !Signs.isSign(level.getBlockState(pos))) return 0;
		BlockEntity be = level.getBlockEntity(pos);
		if (be == null || !hasData(be)) return 0;
		PathData data = PathData.get(level);
		int added = 0;
		for (String key : KEYS) {
			String raw = be.getPersistentData().getString(key);
			if (raw.isEmpty()) continue;
			String id = pos.getX() + "," + pos.getY() + "," + pos.getZ() + "|" + key + "|" + raw;
			if (data.imported(id)) continue;
			data.markImported(id);
			OldLink link = OldLink.parse(raw, level.getMinBuildHeight(), level.getMaxBuildHeight());
			if (link == null) continue;
			BlockPos partner = new BlockPos((int) Math.floor(link.to()[0]), (int) Math.floor(link.to()[1]), (int) Math.floor(link.to()[2]));
			if (partner.equals(pos)) continue;
			PathGraph.Node own = Signs.ensure(data, level, pos, "");
			PathGraph.Node other = Signs.ensure(data, level, partner, "");
			if (own.edges().get(other.id) == null) {
				data.graph.connect(own.id, other.id, PathGraph.EdgeKind.OLD_LINK);
				added++;
			}
			data.signsChanged();
		}
		return added;
	}

	/** Takes 1.1.3's data off a sign that is broken, so 1.1.3 does not reach for the partner's possibly unloaded chunk. */
	public static void clear(BlockEntity be) {
		CompoundTag data = be.getPersistentData();
		for (String key : KEYS) data.remove(key);
	}
}
