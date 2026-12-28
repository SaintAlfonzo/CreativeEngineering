// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.compat;

import com.SaintAlfonzo.creativecompat.CompatConfig;
import mcp.mobius.waila.api.IBlockAccessor;
import mcp.mobius.waila.api.IBlockComponentProvider;
import mcp.mobius.waila.api.IClientRegistrar;
import mcp.mobius.waila.api.IPluginConfig;
import mcp.mobius.waila.api.ITooltip;
import mcp.mobius.waila.api.IWailaClientPlugin;
import mcp.mobius.waila.api.WailaConstants;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * WTHIT plugin: icicle names by column length (FB-5, row {@code temperature #31}; plan_cold_sweat.md 2.8). Both icicles
 * come from one item, so a column of 1 or 2 is just "Icicle"; from 3 on, Frostbitten Backport's 26.4 icicle is
 * "Thin Icicle" and Immersive Weathering's "Thick Icicle". The column is the run of the same block above and below the
 * looked-at segment (client world). Off with {@code [icicles] wthitNames}.
 */
public final class WthitIcicles implements IWailaClientPlugin, IBlockComponentProvider {

	private static final ResourceLocation THIN = new ResourceLocation("frostbittenbackport", "icicle");
	private static final ResourceLocation THICK = new ResourceLocation("immersive_weathering", "icicle");
	/** Same as Frostbitten Backport's FrostbittenRules.ICICLE_TYPE_NAME_LENGTH (no compile dependency on it). */
	static final int TYPE_NAME_LENGTH = 3;
	private static final int MAX_SCAN = 16;

	@Override
	public void register(IClientRegistrar registrar) {
		registrar.head(this, Block.class, 2000);
	}

	@Override
	public void appendHead(ITooltip tooltip, IBlockAccessor accessor, IPluginConfig config) {
		if (!CompatConfig.ICICLES.wthitNames.get()) return;
		Block block = accessor.getBlock();
		ResourceLocation id = ForgeRegistries.BLOCKS.getKey(block);
		boolean thin = THIN.equals(id);
		if (!thin && !THICK.equals(id)) return;
		int length = columnLength(accessor.getWorld(), accessor.getPosition(), block);
		String key = length < TYPE_NAME_LENGTH ? "creativecompat.wthit.icicle"
				: thin ? "creativecompat.wthit.icicle.thin" : "creativecompat.wthit.icicle.thick";
		tooltip.setLine(WailaConstants.OBJECT_NAME_TAG, Component.translatable(key).withStyle(ChatFormatting.WHITE));
	}

	static int columnLength(Level level, BlockPos pos, Block block) {
		int length = 1;
		for (Direction d : new Direction[] {Direction.UP, Direction.DOWN}) {
			BlockPos.MutableBlockPos p = pos.mutable();
			for (int i = 0; i < MAX_SCAN && level.getBlockState(p.move(d)).is(block); i++) length++;
		}
		return length;
	}
}
