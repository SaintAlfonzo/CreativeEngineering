package com.SaintAlfonzo.creativedelight.compat.supplementaries;

import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Supplementaries faucet fits the containers around it (TODO cooking/kitchen #26, kitchen.md 2.14). Client only in
 * use (FaucetFitModel, mixin FaucetStreamFitMixin); plain math on block shapes, no Supplementaries types.
 * <ul>
 * <li>Horizontal: the faucet (model and stream) moves toward the block it drains, by how far that block's shape
 * stands back from the shared face (a Supplementaries jar 3 px, a kettle, a pot), at most {@link #MAX_SHIFT}. The move
 * is then held so the 4 px spout stays over the shape of the block below, when that block is not empty.</li>
 * <li>Up and down (TODO kitchen #47): on a container whose drained side is lower than a block ({@link #BODIES}: jar
 * glass, cooking pot, kettle) the faucet moves so its wall plate is centered on that side; it may reach into the block
 * below.</li>
 * <li>Stream: it ends on the top of the block below (its shape's top) instead of a fixed 5 px above that
 * block's floor, read under the spout, so it meets a low container (a carpet), a full block's top or a cauldron's floor. Nothing below (an
 * empty shape): upstream length.</li>
 * </ul>
 */
public final class FaucetFit {

	/** The furthest the faucet moves toward its source, in blocks (6 px). */
	public static final double MAX_SHIFT = 6.0 / 16.0;
	/** Half the width of the spout and the stream, in blocks. */
	private static final double HALF_SPOUT = 2.0 / 16.0;
	/** Upstream's stream: 16 segments of 1/16 block, the first one's top 5/16 above the faucet block's floor. */
	public static final int UPSTREAM_SEGMENTS = 16;
	private static final double FIRST_TOP = 5.0 / 16.0;
	/** Middle of the faucet's wall plate above the block's floor: its own model, and the lower one over a jar. */
	private static final double PLATE = 11.0 / 16.0, PLATE_OVER_JAR = 6.0 / 16.0;

	/** The part of a container the faucet sits on, from its model: how high it is and how far in from the block edge. */
	private record Body(double height, double inset) {}

	private static final Body JAR = new Body(14.0 / 16.0, 3.0 / 16.0);
	private static final Map<ResourceLocation, Body> BODIES = Map.of(
			new ResourceLocation("supplementaries", "jar"), JAR,
			new ResourceLocation("supplementaries", "jar_tinted"), JAR,
			new ResourceLocation("farmersdelight", "cooking_pot"), new Body(10.0 / 16.0, 2.0 / 16.0),
			new ResourceLocation("farmersrespite", "kettle"), new Body(7.0 / 16.0, 3.0 / 16.0));

	private FaucetFit() {}

	private static Direction facing(BlockState faucet) {
		return faucet.hasProperty(BlockStateProperties.HORIZONTAL_FACING)
				? faucet.getValue(BlockStateProperties.HORIZONTAL_FACING) : Direction.NORTH;
	}

	private static Body body(BlockGetter level, BlockPos pos, BlockState faucet) {
		return BODIES.get(ForgeRegistries.BLOCKS.getKey(level.getBlockState(pos.relative(facing(faucet).getOpposite())).getBlock()));
	}

	/** The faucet's move up (or down, negative) in blocks, so its plate is centered on the source's side. */
	private static double lift(BlockGetter level, BlockPos pos, BlockState faucet) {
		Body body = body(level, pos, faucet);
		if (body == null) return 0;
		boolean overJar = faucet.getProperties().stream()
				.anyMatch(p -> p.getName().equals("has_jar") && Boolean.TRUE.equals(faucet.getValue(p)));
		return body.height() / 2 - (overJar ? PLATE_OVER_JAR : PLATE);
	}

	/** The faucet's shift {x, y, z} in blocks: toward its source, and level with its side. */
	public static double[] shift(BlockGetter level, BlockPos pos, BlockState faucet) {
		double[] flat = flatShift(level, pos, faucet);
		return new double[] {flat[0], lift(level, pos, faucet), flat[1]};
	}

	/** The faucet's shift {x, z} in blocks, toward its source. */
	private static double[] flatShift(BlockGetter level, BlockPos pos, BlockState faucet) {
		Direction facing = facing(faucet);
		Direction toSource = facing.getOpposite();
		BlockPos sourcePos = pos.relative(toSource);
		VoxelShape source = level.getBlockState(sourcePos).getShape(level, sourcePos);
		if (source.isEmpty()) return new double[] {0, 0};
		Direction.Axis axis = facing.getAxis();
		// how far the source's face toward the faucet stands back from the block edge
		Body body = body(level, pos, faucet);
		double inset = body != null ? body.inset()
				: facing.getAxisDirection() == Direction.AxisDirection.NEGATIVE ? source.min(axis) : 1.0 - source.max(axis);
		double amount = Math.max(0.0, Math.min(MAX_SHIFT, inset));
		if (amount <= 0.0) return new double[] {0, 0};
		double s = amount * toSource.getAxisDirection().getStep();
		// keep the spout over the block below, if there is one
		BlockPos belowPos = pos.below();
		VoxelShape below = level.getBlockState(belowPos).getShape(level, belowPos);
		if (!below.isEmpty()) {
			double lo = below.min(axis) - (0.5 - HALF_SPOUT);
			double hi = below.max(axis) - (0.5 + HALF_SPOUT);
			if (lo <= hi) s = Math.max(lo, Math.min(hi, s));
			if (Math.signum(s) != toSource.getAxisDirection().getStep()) s = 0;
		}
		return axis == Direction.Axis.X ? new double[] {s, 0} : new double[] {0, s};
	}

	/** Segments of the stream (1/16 block each) so it ends on the block below, under the spout moved by {@code shift}. */
	public static int segments(BlockGetter level, BlockPos pos, double[] shift) {
		BlockPos belowPos = pos.below();
		VoxelShape below = level.getBlockState(belowPos).getShape(level, belowPos);
		if (below.isEmpty()) return UPSTREAM_SEGMENTS;
		double top = below.max(Direction.Axis.Y, 0.5 + shift[2], 0.5 + shift[0]); // z, then x
		if (top == Double.NEGATIVE_INFINITY) top = below.max(Direction.Axis.Y);
		top -= 1.0; // relative to the faucet block's floor
		int n = (int) Math.round((FIRST_TOP + shift[1] - top) * 16.0);
		return Math.max(1, Math.min(32, n));
	}
}
