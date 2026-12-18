// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.compat;

import java.util.List;

import com.SaintAlfonzo.creativeatmosphere.temperature.ThermometerBlock;
import com.SaintAlfonzo.creativeatmosphere.temperature.ThermometerBlockEntity;
import com.SaintAlfonzo.creativeatmosphere.temperature.ThermometerLabel;
import com.simibubi.create.content.equipment.goggles.IHaveHoveringInformation;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;

/**
 * With Create: the wall Thermometer's always-on hover label (row temperature #168, CA-38), the box Create draws by the
 * crosshair for a looked-at block ({@link IHaveHoveringInformation}, shown with or without goggles): the temperature and
 * the comfort level. Loaded only when Create is ({@link ThermometerBlock#newBlockEntity}).
 */
public final class ThermometerHover extends ThermometerBlockEntity implements IHaveHoveringInformation {

	public ThermometerHover(BlockPos pos, BlockState state) {
		super(pos, state);
	}

	/** A new block entity of this class; called only when Create is loaded. */
	public static ThermometerBlockEntity make(BlockPos pos, BlockState state) {
		return new ThermometerHover(pos, state);
	}

	@Override
	public boolean addToTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
		List<Component> lines = ThermometerLabel.lines(temp());
		if (lines.isEmpty()) return false;
		tooltip.addAll(lines);
		return true;
	}
}
