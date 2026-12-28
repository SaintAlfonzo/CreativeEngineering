// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.create6.cc;

import com.simibubi.create.Create;
import com.simibubi.create.compat.computercraft.implementation.CreateLuaTable;
import com.simibubi.create.compat.computercraft.implementation.peripherals.SyncedPeripheral;
import com.simibubi.create.content.trains.entity.Train;
import com.simibubi.create.content.trains.signal.SignalBlock;
import com.simibubi.create.content.trains.signal.SignalBlockEntity;
import com.simibubi.create.content.trains.signal.SignalBoundary;
import com.simibubi.create.content.trains.signal.SignalEdgeGroup;

import dan200.computercraft.api.lua.LuaException;
import dan200.computercraft.api.lua.LuaFunction;

/** From Create 6's SignalPeripheral (MIT). Event: train_signal_state_change, with the new state. */
public final class SignalPeripheral extends SyncedPeripheral<SignalBlockEntity> {
	SignalPeripheral(SignalBlockEntity signal) {
		super(signal);
	}

	private SignalBoundary signal() throws LuaException {
		SignalBoundary signal = blockEntity.getSignal();
		if (signal == null) throw new LuaException("no signal");
		return signal;
	}

	@LuaFunction
	public final String getState() {
		return blockEntity.getState().toString();
	}

	@LuaFunction
	public final boolean isForcedRed() {
		return blockEntity.getBlockState().getValue(SignalBlock.POWERED);
	}

	@LuaFunction(mainThread = true)
	public final void setForcedRed(boolean powered) {
		if (blockEntity.isRemoved() || blockEntity.getLevel() == null) return;
		blockEntity.getLevel().setBlock(blockEntity.getBlockPos(), blockEntity.getBlockState().setValue(SignalBlock.POWERED, powered), 2);
	}

	@LuaFunction(mainThread = true)
	public final CreateLuaTable listBlockingTrainNames() throws LuaException {
		SignalBoundary signal = signal();
		CreateLuaTable names = new CreateLuaTable();
		int i = 1;
		for (boolean side : new boolean[] {true, false}) {
			if (!signal.blockEntities.get(side).containsKey(blockEntity.getBlockPos())) continue;
			SignalEdgeGroup group = Create.RAILWAYS.signalEdgeGroups.get(signal.groups.get(side));
			if (group == null) continue;
			for (Train train : group.trains) names.put((double) i++, train.name.getString());
		}
		return names;
	}

	@LuaFunction(mainThread = true)
	public final String getSignalType() throws LuaException {
		return signal().getTypeFor(blockEntity.getBlockPos()).toString();
	}

	@LuaFunction(mainThread = true)
	public final void cycleSignalType() throws LuaException {
		signal().cycleSignalType(blockEntity.getBlockPos());
	}

	@Override
	public String getType() {
		return "Create_Signal";
	}
}
