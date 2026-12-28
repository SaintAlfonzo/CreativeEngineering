// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.create6.cc;

import java.util.Map;

import javax.annotation.Nullable;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BehaviourType;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import dan200.computercraft.api.lua.LuaException;
import dan200.computercraft.api.lua.LuaValues;
import net.minecraft.nbt.CompoundTag;

/**
 * The two lamps a program lit in a nixie tube (setSignal), in the place of its digits. Sent to clients, not saved. From
 * Create 6's NixieTubeBlockEntity.ComputerSignal (MIT).
 */
public final class NixieSignal extends BlockEntityBehaviour {
	public static final BehaviourType<NixieSignal> TYPE = new BehaviourType<>();
	private static final String TAG = "ComputerSignal";

	private static final String[] NAMES = {"r", "g", "b", "blinkPeriod", "blinkOffTime", "glowWidth", "glowHeight"};
	private static final int[] LEAST = {0, 0, 0, 0, 0, 1, 1};
	private static final int[] MOST = {255, 255, 255, 255, 255, 4, 4};
	private static final int[] START = {63, 63, 63, 0, 0, 1, 1};

	/** One lamp, as NAMES. */
	public record Lamp(int r, int g, int b, int blinkPeriod, int blinkOffTime, int glowWidth, int glowHeight) {
		public boolean lit(float time) {
			return blinkPeriod != 0 && (blinkPeriod == 1 || time % blinkPeriod >= blinkOffTime);
		}
	}

	@Nullable private int[] values;

	public NixieSignal(SmartBlockEntity be) {
		super(be);
	}

	void clear() {
		if (values == null) return;
		values = null;
		blockEntity.notifyUpdate();
	}

	void set(int tube, Map<?, ?> table) throws LuaException {
		int size = NAMES.length;
		int[] next = values == null ? new int[2 * size] : values.clone();
		if (values == null) for (int i = 0; i < next.length; i++) next[i] = START[i % size];
		int at = tube * size;
		for (int i = 0; i < size; i++) {
			Object raw = table.get(NAMES[i]);
			if (raw == null) continue;
			if (!(raw instanceof Number number)) throw LuaValues.badField(NAMES[i], "number", LuaValues.getType(raw));
			int value = number.intValue();
			if (value < LEAST[i] || value > MOST[i]) throw new LuaException("field " + NAMES[i] + " must be in range " + LEAST[i] + "-" + MOST[i]);
			next[at + i] = value;
		}
		if (next[at] == 0 && next[at + 1] == 0 && next[at + 2] == 0) {
			next[at + 3] = 0;
			next[at + 4] = 0;
		} else if (next[at + 3] == 0) {
			next[at + 3] = 1;
			next[at + 4] = 0;
		}
		values = next;
	}

	/** The lamp of the first (0) or second tube, or null without a signal. */
	@Nullable
	public Lamp lamp(int tube) {
		int[] v = values;
		if (v == null) return null;
		int at = tube * NAMES.length;
		return new Lamp(v[at], v[at + 1], v[at + 2], v[at + 3], v[at + 4], v[at + 5], v[at + 6]);
	}

	@Override
	public void write(CompoundTag tag, boolean clientPacket) {
		super.write(tag, clientPacket);
		if (clientPacket && values != null) tag.putIntArray(TAG, values);
	}

	@Override
	public void read(CompoundTag tag, boolean clientPacket) {
		super.read(tag, clientPacket);
		if (!clientPacket) return;
		int[] sent = tag.getIntArray(TAG);
		values = sent.length == 2 * NAMES.length ? sent : null;
	}

	@Override
	public BehaviourType<?> getType() {
		return TYPE;
	}
}
