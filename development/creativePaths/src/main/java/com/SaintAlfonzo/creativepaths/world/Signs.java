// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativepaths.world;

import com.SaintAlfonzo.creativepaths.graph.PathGraph;
import com.SaintAlfonzo.creativepaths.graph.SignRules;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SignBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;

/** Sign blocks, their text, and sign nodes of the graph. */
public final class Signs {

	/** Reach of the search for a sign next to a charting player. */
	public static final int NEAR = 3;

	private Signs() {
	}

	/** A sign as 1.1.3 sees one (path {@code *_sign} or {@code sign_*}, so Supplementaries' sign posts too), or any vanilla sign block. */
	public static boolean isSign(BlockState state) {
		if (state.getBlock() instanceof SignBlock) return true;
		ResourceLocation id = ForgeRegistries.BLOCKS.getKey(state.getBlock());
		return id != null && (id.getPath().endsWith("_sign") || id.getPath().startsWith("sign_"));
	}

	public static boolean isSign(Level level, BlockPos pos) {
		return level.isLoaded(pos) && isSign(level.getBlockState(pos));
	}

	/** The first written line of the sign, as plain text, cleaned ({@link SignRules#cleanName}); empty when none. */
	public static String text(Level level, BlockPos pos) {
		BlockEntity be = level.getBlockEntity(pos);
		if (be instanceof SignBlockEntity sign) {
			for (int line = 0; line < 4; line++) {
				String s = SignRules.cleanName(sign.getMessage(line, false).getString());
				if (!s.isEmpty()) return s;
			}
		}
		return "";
	}

	/** The nearest sign block within {@link #NEAR} blocks of {@code center}, or null. */
	@Nullable
	public static BlockPos near(Level level, BlockPos center) {
		BlockPos best = null;
		double bestSq = Double.MAX_VALUE;
		for (BlockPos p : BlockPos.betweenClosed(center.offset(-NEAR, -2, -NEAR), center.offset(NEAR, 2, NEAR))) {
			if (!isSign(level, p)) continue;
			double d = p.distSqr(center);
			if (d < bestSq) {
				bestSq = d;
				best = p.immutable();
			}
		}
		return best;
	}

	/**
	 * The sign node at {@code pos}, made when missing (a plain node already there gets the sign). Name from the sign's
	 * text; access {@code destination}; owner the linker (empty for a 1.1.3 link).
	 */
	public static PathGraph.Node ensure(PathData data, ServerLevel level, BlockPos pos, String owner) {
		PathGraph.Node n = data.graph.at(pos.getX(), pos.getY(), pos.getZ());
		if (n == null) n = data.graph.add(pos.getX(), pos.getY(), pos.getZ());
		if (n.sign == null) {
			n.sign = new PathGraph.Sign(level.isLoaded(pos) ? text(level, pos) : "", SignRules.ICONS.get(0), "destination", owner);
			data.signsChanged();
		} else if (n.sign.name().isEmpty() && level.isLoaded(pos)) {
			String name = text(level, pos);
			if (!name.isEmpty()) {
				n.sign = n.sign.withName(name);
				data.setDirty();
			}
		}
		return n;
	}

	/** The name shown for a sign: its own, or its position when it has none. */
	public static String shownName(PathGraph.Node n) {
		return n.sign != null && !n.sign.name().isEmpty() ? n.sign.name() : n.x + ", " + n.y + ", " + n.z;
	}
}
