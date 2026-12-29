// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.compat.wthit;

import com.SaintAlfonzo.creativedelight.CDConfig;
import com.SaintAlfonzo.creativedelight.farm.CowMilk;
import mcp.mobius.waila.api.IClientRegistrar;
import mcp.mobius.waila.api.ICommonRegistrar;
import mcp.mobius.waila.api.IDataProvider;
import mcp.mobius.waila.api.IDataWriter;
import mcp.mobius.waila.api.IEntityAccessor;
import mcp.mobius.waila.api.IEntityComponentProvider;
import mcp.mobius.waila.api.IPluginConfig;
import mcp.mobius.waila.api.IServerAccessor;
import mcp.mobius.waila.api.ITooltip;
import mcp.mobius.waila.api.IWailaClientPlugin;
import mcp.mobius.waila.api.IWailaCommonPlugin;
import mcp.mobius.waila.api.component.PairComponent;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Cow;

/** WTHIT: the milk (or stew) in an adult cow ({@link CowMilk}), sent by the server. */
public final class WthitCowMilk implements IWailaCommonPlugin, IWailaClientPlugin, IDataProvider<Cow>, IEntityComponentProvider {
	private static final ResourceLocation LINE = new ResourceLocation("creativedelight", "cow_milk");
	private static final String AMOUNT = "creativedelight:cow_milk", CAPACITY = "creativedelight:cow_milk_max";

	@Override
	public void register(ICommonRegistrar registrar) {
		registrar.entityData(this, Cow.class);
	}

	@Override
	public void register(IClientRegistrar registrar) {
		registrar.body(this, Cow.class);
	}

	@Override
	public void appendData(IDataWriter data, IServerAccessor<Cow> accessor, IPluginConfig config) {
		if (!CDConfig.COW_MILK.enabled.get() || accessor.getTarget().isBaby()) return;
		data.raw().putInt(AMOUNT, CowMilk.amount(accessor.getTarget()));
		data.raw().putInt(CAPACITY, CowMilk.capacity());
	}

	@Override
	public void appendBody(ITooltip tooltip, IEntityAccessor accessor, IPluginConfig config) {
		CompoundTag data = accessor.getData().raw();
		if (!data.contains(CAPACITY)) return;
		tooltip.setLine(LINE, new PairComponent(Component.translatable(switch (CowMilk.gives(accessor.<Cow>getEntity())) {
					case MILK -> "creativedelight.wthit.cow_milk";
					case MUSHROOM_STEW -> "item.minecraft.mushroom_stew";
					case SUSPICIOUS_STEW -> "item.minecraft.suspicious_stew";
				}),
				Component.translatable("creativedelight.wthit.cow_milk.value", data.getInt(AMOUNT), data.getInt(CAPACITY))));
	}
}
