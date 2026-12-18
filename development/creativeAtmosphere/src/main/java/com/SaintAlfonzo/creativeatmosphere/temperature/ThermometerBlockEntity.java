// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The wall Thermometer's reading (row temperature #168, CA-38): the server reads the temperature where it hangs every
 * {@link #EVERY} ticks ({@link BlockHeat#at}, the value a keg reads: rooms and sources included) and sends it when it
 * moved; the client turns the needle toward it ({@code client.ThermometerRenderer}) and shows it in WTHIT and, with
 * Create, in the hover label ({@code compat.ThermometerHover}).
 */
public class ThermometerBlockEntity extends BlockEntity {

	static final int EVERY = 40;
	/** Needle angle swing per client tick toward the reading (share of the rest). */
	private static final float CHASE = 0.2F;

	/** The temperature here, 0 to 100; NaN until read (or with the pack temperature off). */
	private float temp = Float.NaN;
	/** Client: needle angle in degrees, this and last tick. */
	public float angle, prevAngle;

	public ThermometerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	public ThermometerBlockEntity(BlockPos pos, BlockState state) {
		this(ThermometerBlock.ENTITY.get(), pos, state);
	}

	/** The temperature here, 0 to 100, or NaN when not known. */
	public double temp() {
		return temp;
	}

	/**
	 * Needle angle for a temperature (CA-38): 0 (horizontal) at comfortable's middle, +90 (straight up) at the scale's
	 * top, -90 (straight down) at its bottom, linear on each side: Create's gauges sweep 90 degrees, and this half dial
	 * sweeps that much each way.
	 */
	public static float needleAngle(double t, TempParams p) {
		if (Double.isNaN(t)) return 0;
		double c = TempScale.comfortableCenter(p);
		double a = t >= c ? 90 * (t - c) / Math.max(1e-6, TempParams.MAX - c) : -90 * (c - t) / Math.max(1e-6, c - TempParams.MIN);
		return (float) Math.max(-90, Math.min(90, a));
	}

	static void serverTick(Level level, BlockPos pos, BlockState state, ThermometerBlockEntity be) {
		if ((level.getGameTime() + pos.asLong()) % EVERY != 0) return;
		float now = (float) BlockHeat.at(level, pos);
		float before = be.temp;
		boolean nan = Float.isNaN(now), wasNan = Float.isNaN(before);
		if (nan == wasNan && (nan || Math.abs(now - before) < 0.1F)) return;
		be.temp = now;
		be.setChanged();
		level.sendBlockUpdated(pos, state, state, Block.UPDATE_CLIENTS);
	}

	static void clientTick(Level level, BlockPos pos, BlockState state, ThermometerBlockEntity be) {
		be.prevAngle = be.angle;
		float target = needleAngle(be.temp, WorldTemperature.params());
		be.angle += (target - be.angle) * CHASE;
	}

	@Override
	public void load(CompoundTag tag) {
		super.load(tag);
		temp = tag.contains("Temp") ? tag.getFloat("Temp") : Float.NaN;
	}

	@Override
	protected void saveAdditional(CompoundTag tag) {
		super.saveAdditional(tag);
		if (!Float.isNaN(temp)) tag.putFloat("Temp", temp);
	}

	@Override
	public CompoundTag getUpdateTag() {
		return saveWithoutMetadata();
	}

	@Override
	@Nullable
	public Packet<ClientGamePacketListener> getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}
}
