// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.electrified;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import blusunrize.immersiveengineering.api.wires.Connection;
import blusunrize.immersiveengineering.api.wires.ConnectionPoint;
import blusunrize.immersiveengineering.api.wires.GlobalWireNetwork;
import blusunrize.immersiveengineering.api.wires.LocalWireNetwork;
import blusunrize.immersiveengineering.api.wires.WireType;
import blusunrize.immersiveengineering.api.wires.localhandlers.EnergyTransferHandler;
import blusunrize.immersiveengineering.api.wires.localhandlers.WireDamageHandler;
import blusunrize.immersiveengineering.common.blocks.generic.ConnectorBlock;
import blusunrize.immersiveengineering.common.blocks.metal.EnergyConnectorBlockEntity;
import com.SaintAlfonzo.creativecommon.effect.LineShocks;
import com.SaintAlfonzo.creativecommon.effect.ShockRules;
import com.mojang.datafixers.util.Pair;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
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
		return tier(level.getBlockEntity(pos));
	}

	/** 1 to 3 for an LV, MV or HV energy connector (not a relay), else 0. */
	static int tier(BlockEntity entity) {
		if (!(entity instanceof EnergyConnectorBlockEntity)) return 0;
		Pair<String, Boolean> spec = EnergyConnectorBlockEntity.NAME_TO_SPEC.get(ForgeRegistries.BLOCK_ENTITY_TYPES.getKey(entity.getType()));
		if (spec == null || spec.getSecond()) return 0;
		return switch (spec.getFirst()) {
			case "LV" -> 1;
			case "MV" -> 2;
			default -> 3;
		};
	}

	/** True for a block of Immersive Engineering's connectors. */
	static boolean connector(BlockState state) {
		return state.getBlock() instanceof ConnectorBlock<?>;
	}

	/**
	 * A source wired to a connector: what it can give this tick, the loss of the wire path to it, and that path in its
	 * network's handler (a drain counts toward the transfer on it, as a live wire's shock does).
	 */
	record Source(EnergyTransferHandler.EnergyConnector connector, int amount, double loss, EnergyTransferHandler handler,
			Connection[] path) {}

	/** True when a source wired to the connector at {@code pos} can give energy this tick. */
	static boolean available(Level level, BlockPos pos) {
		Map<ConnectionPoint, Source> found = new HashMap<>();
		sources(level, pos, found);
		return !found.isEmpty();
	}

	/**
	 * Adds the sources wired to the connector at {@code pos} that hold energy, keyed by their connection point so that a
	 * source reached from both ends of a row counts once (WireDamageHandler.getAvailableEnergy).
	 */
	static void sources(Level level, BlockPos pos, Map<ConnectionPoint, Source> into) {
		ConnectionPoint here = new ConnectionPoint(pos, 0);
		LocalWireNetwork net = GlobalWireNetwork.getNetwork(level).getNullableLocalNet(here);
		EnergyTransferHandler handler = net == null ? null : net.getHandler(EnergyTransferHandler.ID, EnergyTransferHandler.class);
		if (handler == null) return;
		Map<ConnectionPoint, EnergyTransferHandler.Path> paths = null;
		for (Map.Entry<ConnectionPoint, EnergyTransferHandler.EnergyConnector> source : handler.getSources().entrySet()) {
			int energy = source.getValue().getAvailableEnergy();
			if (energy <= 0 || source.getKey().equals(here) || into.containsKey(source.getKey())) continue;
			if (paths == null) paths = handler.getPathsFromSource(here);
			EnergyTransferHandler.Path path = paths.get(source.getKey());
			if (path != null) into.put(source.getKey(), new Source(source.getValue(), energy, path.loss, handler, path.conns));
		}
	}

	/**
	 * True when a wire carries power as Immersive Engineering's live wire shock reads it (WireDamageHandler.onCollided): a
	 * source in its network holds energy and has a path to the wire's first end.
	 */
	static boolean live(Level level, Connection conn) {
		LocalWireNetwork net = GlobalWireNetwork.getNetwork(level).getNullableLocalNet(conn.getEndA());
		EnergyTransferHandler handler = net == null ? null : net.getHandler(EnergyTransferHandler.ID, EnergyTransferHandler.class);
		if (handler == null) return false;
		Map<ConnectionPoint, EnergyTransferHandler.Path> paths = null;
		for (Map.Entry<ConnectionPoint, EnergyTransferHandler.EnergyConnector> source : handler.getSources().entrySet()) {
			if (source.getValue().getAvailableEnergy() <= 0) continue;
			if (paths == null) paths = handler.getPathsFromSource(conn.getEndA());
			if (paths.get(source.getKey()) != null) return true;
		}
		return false;
	}

	/**
	 * The sources a live wire's shock reads (WireDamageHandler.getAvailableEnergy): those in its network that hold energy
	 * and have a path to the wire's first end.
	 */
	static List<Source> sources(Level level, Connection conn) {
		List<Source> found = new ArrayList<>();
		LocalWireNetwork net = GlobalWireNetwork.getNetwork(level).getNullableLocalNet(conn.getEndA());
		EnergyTransferHandler handler = net == null ? null : net.getHandler(EnergyTransferHandler.ID, EnergyTransferHandler.class);
		if (handler == null) return found;
		Map<ConnectionPoint, EnergyTransferHandler.Path> paths = null;
		for (Map.Entry<ConnectionPoint, EnergyTransferHandler.EnergyConnector> source : handler.getSources().entrySet()) {
			int energy = source.getValue().getAvailableEnergy();
			if (energy <= 0) continue;
			if (paths == null) paths = handler.getPathsFromSource(conn.getEndA());
			EnergyTransferHandler.Path path = paths.get(source.getKey());
			if (path != null) found.add(new Source(source.getValue(), energy, path.loss, handler, path.conns));
		}
		return found;
	}

	/**
	 * The shock a player line takes from a live Immersive Engineering wire (R114): the wire's own damage for its type and
	 * the energy its sources can deliver, up to its transfer rate (WireDamageHandler.onCollided), and the drain of a shock
	 * that lands. Read when the shock lands.
	 */
	static LineShocks.Discharge lineDischarge(Level level, Connection conn, WireDamageHandler.IShockingWire wire) {
		return new LineShocks.Discharge() {
			private List<Source> sources;

			@Override
			public float damage(LivingEntity target) {
				sources = sources(level, conn);
				if (sources.isEmpty()) return 0;
				int energy = Math.min((int) delivered(sources), wire.getTransferRate());
				return energy <= 0 ? 0 : wire.getDamageAmount(target, conn, energy);
			}

			@Override
			public void drain() {
				if (sources != null) WirePower.drain(sources, 1);
			}
		};
	}

	/** Energy the sources can deliver after the loss on their paths (WireDamageHandler.onCollided). */
	static double delivered(Collection<Source> sources) {
		double total = 0;
		for (Source source : sources) total += source.amount() * (1 - source.loss());
		return total;
	}

	/**
	 * Takes {@code part} (0 to 1) of what each source holds, as a live wire's shock does (WireDamageHandler.onCollided).
	 * Only a source the shock drains to 0 counts it toward the transfer on the wires to it, which can burn them out
	 * (R106).
	 */
	static void drain(Collection<Source> sources, double part) {
		for (Source source : sources) {
			double amount = source.amount() * Math.min(1, part);
			int take = Mth.ceil(amount);
			if (take <= 0) continue;
			source.connector().extractEnergy(take);
			if (!ShockRules.burnsWires(source.connector().getAvailableEnergy())) continue;
			for (Connection conn : source.path()) source.handler().getTransferredNextTick().mergeDouble(conn, amount, Double::sum);
		}
	}

	/** The transfer rate of Immersive Engineering's wire of a tier (copper, electrum, steel). */
	static int transferRate(int tier) {
		return wire(tier) instanceof EnergyTransferHandler.IEnergyWire energy ? energy.getTransferRate() : 0;
	}

	/** Immersive Engineering's uninsulated wire of a tier, which its Feedthrough also uses. */
	static WireType wire(int tier) {
		return tier == 1 ? WireType.COPPER : tier == 2 ? WireType.ELECTRUM : WireType.STEEL;
	}
}
