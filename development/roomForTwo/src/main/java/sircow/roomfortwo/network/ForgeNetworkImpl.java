// SPDX-License-Identifier: MIT
// Room For Two 0.2.0 ForgeNetworkImpl.java (Sir_Cow, MIT, see NOTICE-upstream-MIT.txt), recovered from the release jar
// (roomfortwo-forge-1.19.2-0.2.0.jar) with Vineflower and Mojang names; unchanged.
package sircow.roomfortwo.network;

import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.PacketDistributor.TargetPoint;
import sircow.roomfortwo.platform.services.IPlatformNetwork;

public class ForgeNetworkImpl implements IPlatformNetwork {
	@Override
	public void broadcastBedOccupancy(ServerLevel level, BlockPos bedPos, Map<Integer, Integer> entitySlots) {
		BedOccupancySyncPayload payload = new BedOccupancySyncPayload(entitySlots);
		double x = (double)bedPos.getX();
		double y = (double)bedPos.getY();
		double z = (double)bedPos.getZ();
		double radius = 128.0;
		TargetPoint targetPoint = new TargetPoint(null, x, y, z, radius, level.dimension());
		ForgeNetworkRegistry.INSTANCE.send(PacketDistributor.NEAR.with(() -> targetPoint), payload);
	}
}
