// SPDX-License-Identifier: MIT
// Room For Two 0.2.0 IPlatformNetwork.java (Sir_Cow, MIT, see NOTICE-upstream-MIT.txt), recovered from the release jar
// (roomfortwo-forge-1.19.2-0.2.0.jar) with Vineflower and Mojang names; unchanged.
package sircow.roomfortwo.platform.services;

import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

public interface IPlatformNetwork {
	void broadcastBedOccupancy(ServerLevel var1, BlockPos var2, Map<Integer, Integer> var3);
}
