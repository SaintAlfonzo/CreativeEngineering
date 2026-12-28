// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.electrified;

import java.util.Collection;
import java.util.List;
import java.util.Set;

import blusunrize.immersiveengineering.api.wires.Connection;
import blusunrize.immersiveengineering.api.wires.ConnectionPoint;
import blusunrize.immersiveengineering.api.wires.GlobalWireNetwork;
import blusunrize.immersiveengineering.api.wires.LocalWireNetwork;
import blusunrize.immersiveengineering.api.wires.WireApi;
import blusunrize.immersiveengineering.common.blocks.generic.ConnectorBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * The connector at each end of a row, drawn sunk into the row's end block as Immersive Engineering's Feedthrough draws
 * its connectors (R73, R79): the wire meets it where it meets a Feedthrough's. The server reads the ends from
 * {@link RowData}, a client from {@link RowSync}; both give the same offset ({@code mixin/EnergyConnectorOffsetMixin}).
 */
public final class Embeds {

	/** Client: the embedded connector ends of the player's dimension. */
	static volatile Set<BlockPos> client = Set.of();

	private Embeds() {}

	/** Reads no blocks: Immersive Engineering asks for offsets while the connector's chunk loads. */
	static boolean embedded(Level level, BlockPos pos) {
		if (level instanceof ServerLevel server) return server.getServer().isSameThread() && RowData.get(server).embedded(pos);
		return level.isClientSide && client.contains(pos);
	}

	/**
	 * The wire end of an embedded connector, or null for any other: as FeedthroughBlockEntity.getConnectionOffset, the
	 * Feedthrough's connector offset of the tier's wire out from the face it is mounted on.
	 */
	public static Vec3 offset(BlockEntity connector) {
		Level level = connector.getLevel();
		BlockPos pos = connector.getBlockPos();
		if (level == null || !embedded(level, pos)) return null;
		BlockState state = connector.getBlockState();
		if (!state.hasProperty(ConnectorBlock.DEFAULT_FACING_PROP)) return null;
		Direction facing = state.getValue(ConnectorBlock.DEFAULT_FACING_PROP);
		int tier = WirePower.tier(connector);
		WireApi.FeedthroughModelInfo info = tier == 0 ? null : WireApi.INFOS.get(WirePower.wire(tier));
		if (info == null) return null;
		Direction out = facing.getOpposite();
		double l = info.connOffset() - 0.5;
		return new Vec3(0.5 + l * out.getStepX(), 0.5 + l * out.getStepY(), 0.5 + l * out.getStepZ());
	}

	/** Moves the wires of connectors that were embedded or freed; Immersive Engineering sends them to the players. */
	static void moveWires(ServerLevel level, Collection<BlockPos> ends) {
		GlobalWireNetwork net = GlobalWireNetwork.getNetwork(level);
		for (BlockPos pos : ends) {
			if (!level.isLoaded(pos) || !WirePower.connector(level.getBlockState(pos))) continue;
			ConnectionPoint point = new ConnectionPoint(pos, 0);
			LocalWireNetwork local = net.getNullableLocalNet(point);
			if (local == null || local.getConnector(point) == null) continue;
			for (Connection connection : List.copyOf(local.getConnections(point))) {
				if (!connection.isInternal()) net.updateCatenaryData(connection);
			}
		}
	}
}
