// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.compat;

import com.SaintAlfonzo.creativecompat.mobs.CrowWires;
import com.github.alexthe666.alexsmobs.entity.EntityCrow;

import mcp.mobius.waila.api.ICommonRegistrar;
import mcp.mobius.waila.api.IDataProvider;
import mcp.mobius.waila.api.IDataWriter;
import mcp.mobius.waila.api.IPluginConfig;
import mcp.mobius.waila.api.IServerAccessor;
import mcp.mobius.waila.api.IWailaCommonPlugin;
import mcp.mobius.waila.api.data.EnergyData;

/**
 * WTHIT plugin: a joke. A rare crow (5 %) that sits on a wire shows an energy bar that fills while it sits
 * ({@link CrowWires}, new-blocks #3). Nothing is taken from the wire and the crow has no energy.
 */
public final class WthitCrow implements IWailaCommonPlugin, IDataProvider<EntityCrow> {

	@Override
	public void register(ICommonRegistrar registrar) {
		registrar.entityData(this, EntityCrow.class);
	}

	@Override
	public void appendData(IDataWriter data, IServerAccessor<EntityCrow> accessor, IPluginConfig config) {
		int charge = accessor.getTarget().getPersistentData().getInt(CrowWires.CHARGE);
		if (charge > 0) data.add(EnergyData.class, res -> res.add(EnergyData.of(charge, CrowWires.CAPACITY)));
	}
}
