// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.itemphysic;

import com.SaintAlfonzo.creativecompat.compat.HookFaults;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.coremod.api.ASMAPI;

/**
 * The entities of one level that can stop a dropped item (boats, shulkers and modded ones), by chunk. Answers
 * {@code getEntityCollisions} for items with the same rules as vanilla (same sections searched, same tests), without
 * going through every other item of a pile. Filled once per tick, by the first item that asks.
 */
public final class CollidableIndex {

	/** Implemented by ServerLevel (mixin {@code ServerLevelItemCollisionMixin}). */
	public interface Holder {
		CollidableIndex creativeatmosphere$collidables();
	}

	/** Vanilla's margins around the box in {@code EntitySectionStorage.forEachAccessibleNonEmptySection}. */
	private static final double SIDE = 2.0, BELOW = 4.0;
	private static final double EPSILON = 1.0E-7;

	/** Whether a class has its own {@code canBeCollidedWith}; the one in Entity is always false. */
	private static final ClassValue<Boolean> COLLIDABLE = new ClassValue<>() {
		@Override
		protected Boolean computeValue(Class<?> type) {
			try {
				Method m = type.getMethod(ASMAPI.mapMethod("m_5829_"));
				return m.getDeclaringClass() != Entity.class;
			} catch (ReflectiveOperationException | LinkageError e) {
				HookFaults.once("CollidableIndex", e);
				return true;   // unknown: keep it, its own answer is asked anyway
			}
		}
	};

	private final Long2ObjectOpenHashMap<List<Entity>> chunks = new Long2ObjectOpenHashMap<>();
	private final List<Entity> parts = new ArrayList<>();
	private int filledAt = -1;

	private void fill(ServerLevel level) {
		chunks.clear();
		parts.clear();
		for (Entity e : level.getAllEntities()) {
			if (e == null || !COLLIDABLE.get(e.getClass())) continue;
			chunks.computeIfAbsent(e.chunkPosition().toLong(), k -> new ArrayList<>(4)).add(e);
		}
		for (Entity part : level.getPartEntities()) if (COLLIDABLE.get(part.getClass())) parts.add(part);
	}

	/** {@code EntityGetter.getEntityCollisions} for a dropped item. */
	public List<VoxelShape> collisions(ServerLevel level, ItemEntity item, AABB around) {
		if (around.getSize() < EPSILON) return List.of();
		int now = level.getServer().getTickCount();
		if (now != filledAt) {
			fill(level);
			filledAt = now;
		}
		if (chunks.isEmpty() && parts.isEmpty()) return List.of();
		AABB box = around.inflate(EPSILON);
		List<VoxelShape> out = null;
		if (!chunks.isEmpty()) {
			int x1 = SectionPos.posToSectionCoord(box.maxX + SIDE), z1 = SectionPos.posToSectionCoord(box.maxZ + SIDE);
			int y0 = SectionPos.posToSectionCoord(box.minY - BELOW), y1 = SectionPos.posToSectionCoord(box.maxY);
			for (int cx = SectionPos.posToSectionCoord(box.minX - SIDE); cx <= x1; cx++) {
				for (int cz = SectionPos.posToSectionCoord(box.minZ - SIDE); cz <= z1; cz++) {
					List<Entity> here = chunks.get(ChunkPos.asLong(cx, cz));
					if (here == null) continue;
					for (Entity e : here) {
						int cy = SectionPos.posToSectionCoord(e.getY());
						if (cy >= y0 && cy <= y1) out = add(out, item, e, box);
					}
				}
			}
		}
		for (Entity part : parts) out = add(out, item, part, box);
		return out == null ? List.of() : out;
	}

	private static List<VoxelShape> add(List<VoxelShape> out, ItemEntity item, Entity e, AABB box) {
		if (e.isRemoved() || e.isSpectator() || !e.getBoundingBox().intersects(box) || !item.canCollideWith(e)) return out;
		if (out == null) out = new ArrayList<>(2);
		out.add(Shapes.create(e.getBoundingBox()));
		return out;
	}
}
