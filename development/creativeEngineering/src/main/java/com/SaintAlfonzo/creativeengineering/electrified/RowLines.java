// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.electrified;

import java.lang.reflect.Field;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import com.SaintAlfonzo.creativecommon.effect.LineRules;
import com.SaintAlfonzo.creativecommon.effect.LineShocks;
import com.SaintAlfonzo.creativecommon.effect.ShockRules;
import com.mojang.logging.LogUtils;

import blusunrize.immersiveengineering.api.wires.GlobalWireNetwork;
import blusunrize.immersiveengineering.api.wires.WireCollisionData;
import blusunrize.immersiveengineering.api.wires.localhandlers.WireDamageHandler;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Live rows, pylons and Immersive Engineering wires as a source for player lines ({@link LineShocks}, TODO
 * electrified-blocks #8, plan_shocked_electrified.md R100). Per level it keeps the sections that hold a row block or an
 * uninsulated Immersive Engineering wire, rebuilt every 5 s while lines are checked. A line's blocks then look up the
 * live tier of a row block there ({@link Rows#liveTier}, against the block's collision boxes) and Immersive Engineering's
 * wire collision data for that block (the wire's own sagging path), with an exact segment distance and the wire's
 * network read as its live shock reads it ({@link WirePower#live}). A shock through a line deals the touched source's own
 * damage and drains it as its touches do ({@link Rows#lineDischarge}, {@link WirePower#lineDischarge}, R114).
 */
final class RowLines implements LineShocks.Source {

	/** Ticks a section cache is used before it is built again. */
	private static final int STALE = 100;

	private static final class Cache {
		long built = Long.MIN_VALUE;
		final LongOpenHashSet rows = new LongOpenHashSet();
		final LongOpenHashSet wires = new LongOpenHashSet();
		/** Immersive Engineering's block index could not be read: every section may hold a wire. */
		boolean allWires;
	}

	private final Map<ServerLevel, Cache> caches = new WeakHashMap<>();
	private static Field blockToWires;
	private static boolean reflected;

	@Override
	public boolean mayHave(ServerLevel level, long section) {
		Cache cache = cache(level);
		return cache.allWires || cache.rows.contains(section) || cache.wires.contains(section);
	}

	@Override
	public LineShocks.Hit hit(ServerLevel level, double[] a, double[] b, LongArrayList cells) {
		Cache cache = cache(level);
		if (!cache.allWires && cache.rows.isEmpty() && cache.wires.isEmpty()) return null;
		WireCollisionData collisions = null;
		LineShocks.Hit best = null;
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		for (int i = 0; i < cells.size(); i++) {
			long cell = cells.getLong(i);
			int x = BlockPos.getX(cell), y = BlockPos.getY(cell), z = BlockPos.getZ(cell);
			long section = LineRules.section(x, y, z);
			pos.set(x, y, z);
			if (cache.rows.contains(section)) {
				LineShocks.Hit row = row(level, pos, a, b);
				if (row != null && (best == null || row.s() > best.s())) best = row;
			}
			if (!cache.allWires && !cache.wires.contains(section)) continue;
			if (collisions == null) collisions = GlobalWireNetwork.getNetwork(level).getCollisionData();
			for (WireCollisionData.CollisionInfo info : collisions.getCollisionInfo(pos)) {
				if (!(info.connection().type instanceof WireDamageHandler.IShockingWire wire)) continue;
				Vec3 ia = info.intersectA(), ib = info.intersectB();
				double[] p = {x + ia.x, y + ia.y, z + ia.z}, q = {x + ib.x, y + ib.y, z + ib.z};
				double[] near = LineRules.closest(a, b, p, q);
				double reach = LineRules.WIRE_REACH + wire.getDamageRadius();
				if (near[0] > reach * reach || best != null && near[1] <= best.s()) continue;
				int tier = ShockRules.wireLevel(wire.getElectricSource().level);
				if (tier <= 0 || !WirePower.live(level, info.connection())) continue;
				double t = near[2];
				best = new LineShocks.Hit(tier, near[1], p[0] + (q[0] - p[0]) * t, p[1] + (q[1] - p[1]) * t, p[2] + (q[2] - p[2]) * t,
						WirePower.lineDischarge(level, info.connection(), wire));
			}
		}
		return best;
	}

	/** A live row or pylon block at {@code pos} the segment passes through: where it enters its collision boxes. */
	private static LineShocks.Hit row(ServerLevel level, BlockPos pos, double[] a, double[] b) {
		int tier = Rows.liveTier(level, pos);
		if (tier <= 0) return null;
		double first = -1;
		for (AABB box : level.getBlockState(pos).getCollisionShape(level, pos).toAabbs()) {
			double s = LineRules.entry(a, b, pos.getX() + box.minX, pos.getY() + box.minY, pos.getZ() + box.minZ,
					pos.getX() + box.maxX, pos.getY() + box.maxY, pos.getZ() + box.maxZ);
			if (s >= 0 && (first < 0 || s < first)) first = s;
		}
		if (first < 0) return null;
		return new LineShocks.Hit(tier, first, a[0] + (b[0] - a[0]) * first, a[1] + (b[1] - a[1]) * first, a[2] + (b[2] - a[2]) * first,
				Rows.lineDischarge(level, pos.immutable()));
	}

	private Cache cache(ServerLevel level) {
		Cache cache = caches.computeIfAbsent(level, k -> new Cache());
		long now = level.getGameTime();
		// a new cache (built == MIN_VALUE) is always built: now - MIN_VALUE overflows to a negative number, which read as
		// fresh and kept every cache empty, so no line ever met a row or wire (electrified-blocks #15)
		if (cache.built != Long.MIN_VALUE && now >= cache.built && now - cache.built < STALE) return cache;
		cache.built = now;
		cache.rows.clear();
		cache.wires.clear();
		RowData data = RowData.get(level);
		if (!data.idle()) {
			for (Row row : data.rows()) {
				for (int i = 0; i < row.length(); i++) {
					BlockPos at = row.at(i);
					cache.rows.add(LineRules.section(at.getX(), at.getY(), at.getZ()));
				}
			}
		}
		Map<BlockPos, List<WireCollisionData.CollisionInfo>> wires = blockToWires(GlobalWireNetwork.getNetwork(level).getCollisionData());
		cache.allWires = wires == null;
		if (wires != null) {
			for (Map.Entry<BlockPos, List<WireCollisionData.CollisionInfo>> entry : wires.entrySet()) {
				if (!shocking(entry.getValue())) continue;
				BlockPos at = entry.getKey();
				cache.wires.add(LineRules.section(at.getX(), at.getY(), at.getZ()));
			}
		}
		return cache;
	}

	private static boolean shocking(Collection<WireCollisionData.CollisionInfo> infos) {
		for (WireCollisionData.CollisionInfo info : infos) {
			if (info.connection().type instanceof WireDamageHandler.IShockingWire) return true;
		}
		return false;
	}

	/** Immersive Engineering's server-side block index of wires (private), or null when it cannot be read. */
	@SuppressWarnings("unchecked")
	private static Map<BlockPos, List<WireCollisionData.CollisionInfo>> blockToWires(WireCollisionData data) {
		if (!reflected) {
			reflected = true;
			try {
				blockToWires = WireCollisionData.class.getDeclaredField("blockToWires");
				blockToWires.setAccessible(true);
			} catch (ReflectiveOperationException | RuntimeException e) {
				LogUtils.getLogger().warn("Line shocks: no Immersive Engineering wire index ({}); every section is checked", e.toString());
			}
		}
		if (blockToWires == null) return null;
		try {
			return (Map<BlockPos, List<WireCollisionData.CollisionInfo>>) blockToWires.get(data);
		} catch (ReflectiveOperationException | RuntimeException e) {
			return null;
		}
	}
}
