// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.mixin.cc;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.SaintAlfonzo.creativeengineering.create6.cc.AttachedComputers;
import com.simibubi.create.compat.computercraft.implementation.peripherals.SyncedPeripheral;

import dan200.computercraft.api.peripheral.IComputerAccess;

/** Create 0.5.1 counts the computers of a peripheral; events need to know which they are (#225). */
@Mixin(value = SyncedPeripheral.class, remap = false)
public abstract class SyncedPeripheralMixin implements AttachedComputers {
	@Unique
	private final List<IComputerAccess> creativeengineering$computers = new CopyOnWriteArrayList<>();

	@Inject(method = "attach", at = @At("HEAD"))
	private void creativeengineering$attach(IComputerAccess computer, CallbackInfo ci) {
		creativeengineering$computers.add(computer);
	}

	@Inject(method = "detach", at = @At("HEAD"))
	private void creativeengineering$detach(IComputerAccess computer, CallbackInfo ci) {
		creativeengineering$computers.remove(computer);
	}

	@Override
	public int creativeengineering$count() {
		return creativeengineering$computers.size();
	}

	@Override
	public void creativeengineering$queue(String event, Object... args) {
		for (IComputerAccess computer : creativeengineering$computers) {
			Object[] all = new Object[args.length + 1];
			all[0] = computer.getAttachmentName();
			System.arraycopy(args, 0, all, 1, args.length);
			computer.queueEvent(event, all);
		}
	}
}
