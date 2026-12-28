// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.mixin;

import com.SaintAlfonzo.creativeatmosphere.itemphysic.CollidableIndex;
import com.SaintAlfonzo.creativeatmosphere.itemphysic.LootPiles;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.storage.WritableLevelData;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/**
 * Gives ServerLevel its own {@code getEntityCollisions} (vanilla has only the interface default): a dropped item is
 * answered by the {@link CollidableIndex}, both in its stuck check and when it moves; every other entity as before.
 */
@Mixin(ServerLevel.class)
public abstract class ServerLevelItemCollisionMixin extends Level implements CollidableIndex.Holder {

	@Unique
	private CollidableIndex creativeatmosphere$collidables;

	private ServerLevelItemCollisionMixin(WritableLevelData data, ResourceKey<Level> dimension, Holder<DimensionType> type,
										  Supplier<ProfilerFiller> profiler, boolean client, boolean debug, long seed, int updates) {
		super(data, dimension, type, profiler, client, debug, seed, updates);
	}

	@Override
	public CollidableIndex creativeatmosphere$collidables() {
		if (creativeatmosphere$collidables == null) creativeatmosphere$collidables = new CollidableIndex();
		return creativeatmosphere$collidables;
	}

	@Override
	public List<VoxelShape> getEntityCollisions(@Nullable Entity entity, AABB box) {
		if (entity instanceof ItemEntity item && LootPiles.collidableOnly()) {
			return creativeatmosphere$collidables().collisions((ServerLevel) (Object) this, item, box);
		}
		return super.getEntityCollisions(entity, box);
	}
}
