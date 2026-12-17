// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.create6.cc;

import com.simibubi.create.compat.computercraft.implementation.peripherals.SyncedPeripheral;
import com.simibubi.create.content.kinetics.motor.CreativeMotorBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;

import dan200.computercraft.api.lua.LuaFunction;

/** From Create 6's CreativeMotorPeripheral (MIT). */
public final class CreativeMotorPeripheral extends SyncedPeripheral<CreativeMotorBlockEntity> {
	CreativeMotorPeripheral(CreativeMotorBlockEntity motor) {
		super(motor);
	}

	private ScrollValueBehaviour speed() {
		return blockEntity.getBehaviour(ScrollValueBehaviour.TYPE);
	}

	@LuaFunction(mainThread = true)
	public final void setGeneratedSpeed(int speed) {
		speed().setValue(speed);
	}

	@LuaFunction
	public final float getGeneratedSpeed() {
		return speed().getValue();
	}

	@Override
	public String getType() {
		return "Create_CreativeMotor";
	}
}
