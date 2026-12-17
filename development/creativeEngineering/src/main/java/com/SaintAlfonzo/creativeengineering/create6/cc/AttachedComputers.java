// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.create6.cc;

/** On Create's SyncedPeripheral (SyncedPeripheralMixin), which only counts its computers. */
public interface AttachedComputers {
	void creativeengineering$queue(String event, Object... args);

	/** How many computers are attached. */
	int creativeengineering$count();
}
