// SPDX-License-Identifier: MIT
// Room For Two 0.2.0 Constants.java (Sir_Cow, MIT, see NOTICE-upstream-MIT.txt), recovered from the release jar
// (roomfortwo-forge-1.19.2-0.2.0.jar) with Vineflower and Mojang names; unchanged.
package sircow.roomfortwo;

import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Constants {
	public static final String MOD_ID = "roomfortwo";
	public static final String MOD_NAME = "RoomForTwo";
	public static final Logger LOG = LoggerFactory.getLogger("RoomForTwo");

	public static ResourceLocation id(String name) {
		return new ResourceLocation("roomfortwo", name);
	}
}
