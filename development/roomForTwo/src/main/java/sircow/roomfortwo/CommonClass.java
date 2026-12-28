// SPDX-License-Identifier: MIT
// Room For Two 0.2.0 CommonClass.java (Sir_Cow, MIT, see NOTICE-upstream-MIT.txt), recovered from the release jar
// (roomfortwo-forge-1.19.2-0.2.0.jar) with Vineflower and Mojang names; unchanged.
package sircow.roomfortwo;

import sircow.roomfortwo.platform.Services;

public class CommonClass {
	public static void init() {
		if (Services.PLATFORM.isModLoaded("roomfortwo")) {
			Constants.LOG.info("Initialising {}", "RoomForTwo");
		}
	}
}
