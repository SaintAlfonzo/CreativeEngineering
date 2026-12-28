// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.create6.cc;

import javax.annotation.Nullable;

import com.simibubi.create.Create;
import com.simibubi.create.compat.computercraft.implementation.peripherals.SyncedPeripheral;
import com.simibubi.create.content.trains.entity.Train;
import com.simibubi.create.content.trains.observer.TrackObserver;
import com.simibubi.create.content.trains.observer.TrackObserverBlockEntity;

import dan200.computercraft.api.lua.LuaFunction;

/** From Create 6's TrackObserverPeripheral (MIT). Events: train_passing and train_passed, with the train's name. */
public final class TrackObserverPeripheral extends SyncedPeripheral<TrackObserverBlockEntity> {
	TrackObserverPeripheral(TrackObserverBlockEntity observer) {
		super(observer);
	}

	@Nullable
	private Train train() {
		TrackObserver observer = blockEntity.getObserver();
		return observer == null || observer.getCurrentTrain() == null ? null : Create.RAILWAYS.trains.get(observer.getCurrentTrain());
	}

	@LuaFunction(mainThread = true)
	public final boolean isTrainPassing() {
		return train() != null;
	}

	@Nullable
	@LuaFunction(mainThread = true)
	public final String getPassingTrainName() {
		Train train = train();
		return train == null ? null : train.name.getString();
	}

	@Override
	public String getType() {
		return "Create_TrainObserver";
	}
}
