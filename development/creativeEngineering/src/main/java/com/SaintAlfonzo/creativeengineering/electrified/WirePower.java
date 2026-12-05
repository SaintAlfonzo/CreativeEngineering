// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.electrified;

import java.util.Map;

import blusunrize.immersiveengineering.api.wires.ConnectionPoint;
import blusunrize.immersiveengineering.api.wires.GlobalWireNetwork;
import blusunrize.immersiveengineering.api.wires.LocalWireNetwork;
import blusunrize.immersiveengineering.api.wires.localhandlers.EnergyTransferHandler;
import blusunrize.immersiveengineering.common.blocks.generic.ConnectorBlock;
import blusunrize.immersiveengineering.common.blocks.metal.EnergyConnectorBlockEntity;
import blusunrize.immersiveengineering.common.config.IEServerConfig;
import blusunrize.immersiveengineering.common.wires.IEWireTypes;
import com.mojang.datafixers.util.Pair;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.ForgeRegistries;

/** Immersive Engineering's energy connectors as the power of rows and pylons, read the way its live wires read it. */
final class WirePower {

	private WirePower() {}

	/** 1 to 3 for an LV, MV or HV connector at {@code pos} mounted on the block in direction {@code on}, else 0. */
	static int tier(Level level, BlockPos pos, Direction on) {
		BlockState state = level.getBlockState(pos);
		if (!(state.getBlock() instanceof ConnectorBlock<?>) || !state.hasProperty(ConnectorBlock.DEFAULT_FACING_PROP)
				|| state.getValue(ConnectorBlock.DEFAULT_FACING_PROP) != on) return 0;
		BlockEntity entity = level.getBlockEntity(pos);
		if (!(entity instanceof EnergyConnectorBlockEntity)) return 0;
		Pair<String, Boolean> spec = EnergyConnectorBlockEntity.NAME_TO_SPEC.get(ForgeRegistries.BLOCK_ENTITY_TYPES.getKey(entity.getType()));
		if (spec == null || spec.getSecond()) return 0;
		return switch (spec.getFirst()) {
			case "LV" -> 1;
			case "MV" -> 2;
			default -> 3;
		};
	}

	/** Energy the sources wired to the connector at {@code pos} could give this tick. */
	static int available(Level level, BlockPos pos) {
		return visit(level, pos, 0);
	}

	/** Takes up to {@code amount} from the sources wired to the connector, as a live wire's shock does. */
	static void drain(Level level, BlockPos pos, int amount) {
		visit(level, pos, amount);
	}

	/** Immersive Engineering's wire loss of a tier over 16 blocks. */
	static double lossPer16(int tier) {
		IEWireTypes.IEWireType wire = tier == 1 ? IEWireTypes.IEWireType.COPPER
				: tier == 2 ? IEWireTypes.IEWireType.ELECTRUM : IEWireTypes.IEWireType.STEEL;
		return IEServerConfig.WIRES.energyWireConfigs.get(wire).lossRatio.get() * 16 / IEServerConfig.WIRES.wireConfigs.get(wire).maxLength.get();
	}

	private static int visit(Level level, BlockPos pos, int take) {
		ConnectionPoint here = new ConnectionPoint(pos, 0);
		LocalWireNetwork net = GlobalWireNetwork.getNetwork(level).getNullableLocalNet(here);
		EnergyTransferHandler handler = net == null ? null : net.getHandler(EnergyTransferHandler.ID, EnergyTransferHandler.class);
		if (handler == null) return 0;
		Map<ConnectionPoint, EnergyTransferHandler.Path> paths = null;
		int total = 0;
		for (Map.Entry<ConnectionPoint, EnergyTransferHandler.EnergyConnector> source : handler.getSources().entrySet()) {
			int energy = source.getValue().getAvailableEnergy();
			if (energy <= 0 || source.getKey().equals(here)) continue;
			if (paths == null) paths = handler.getPathsFromSource(here);
			if (!paths.containsKey(source.getKey())) continue;
			total += energy;
			int taken = Math.min(energy, take);
			if (taken > 0) {
				source.getValue().extractEnergy(taken);
				take -= taken;
			}
		}
		return total;
	}
}
