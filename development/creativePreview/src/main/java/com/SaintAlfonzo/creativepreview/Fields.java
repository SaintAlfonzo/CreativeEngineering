// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativepreview;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.DensityFunctions;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Walks through the pack's terrain formulas and puts the numbers of a world file in place of the three that decide where
 * land, ranges and valleys are; the height offset gets the file's extra blocks added. Everything else stays as it is.
 */
public final class Fields implements DensityFunction.Visitor {
	private static final String LAND = "minecraft:overworld/continents", RANGES = "tectonic:overworld/ridges",
			EROSION = "tectonic:overworld/erosion", OFFSET = "minecraft:overworld/offset", RUGGED = "tectonic:overworld/wackiness";
	private final PreviewWorld world;
	private final Map<DensityFunction, DensityFunction> same = new HashMap<>();
	private final Map<String, DensityFunction> made = new HashMap<>();
	public final Set<String> found = new HashSet<>();

	public Fields(PreviewWorld world) {
		this.world = world;
	}

	@Override
	public DensityFunction apply(DensityFunction f) {
		return same.computeIfAbsent(f, k -> k);
	}

	/** Called for every named formula ({@code HolderHolderMixin}); null = nothing to replace. */
	@Nullable
	public DensityFunction named(Holder<DensityFunction> holder) {
		String id = holder.unwrapKey().map(ResourceKey::location).map(Object::toString).orElse("");
		switch (id) {
			case LAND, RANGES, EROSION, OFFSET, RUGGED -> found.add(id);
			default -> {
				return null;
			}
		}
		DensityFunction old = made.get(id);
		if (old != null) return old;
		DensityFunction f = switch (id) {
			case LAND -> flat(world.continents, 1, false);
			case RANGES -> flat(world.ridges, 1, true);
			case EROSION -> flat(world.erosion, 1, false);
			case RUGGED -> DensityFunctions.mul(holder.value().mapAll(this), flat(world.calm, 1, false));      // no walls where the ranges change their sign (RIV-149)
			default -> DensityFunctions.add(holder.value().mapAll(this), flat(world.lift, 1 / 128., false));
		};
		made.put(id, f);
		return f;
	}

	private static DensityFunction flat(PreviewWorld.Grid g, double scale, boolean signed) {
		return DensityFunctions.flatCache(DensityFunctions.cache2d(new Field(g, scale, signed, g.min() * scale, g.max() * scale)));
	}

	/** One grid as a formula. Compared by identity: the game uses formulas as keys. */
	private static final class Field implements DensityFunction.SimpleFunction {
		private final PreviewWorld.Grid grid;
		private final double scale, min, max;
		private final boolean signed;

		Field(PreviewWorld.Grid grid, double scale, boolean signed, double min, double max) {
			this.signed = signed;
			this.grid = grid;
			this.scale = scale;
			this.min = min;
			this.max = max;
		}

		@Override
		public double compute(FunctionContext c) {
			return (signed ? grid.signed(c.blockX(), c.blockZ()) : grid.at(c.blockX(), c.blockZ())) * scale;
		}

		@Override
		public double minValue() {
			return min;
		}

		@Override
		public double maxValue() {
			return max;
		}

		@Override
		public KeyDispatchDataCodec<? extends DensityFunction> codec() {
			return KeyDispatchDataCodec.of(MapCodec.unit(this));
		}
	}
}
