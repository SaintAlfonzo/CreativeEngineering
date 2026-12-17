// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.mixin.trainmap;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import com.simibubi.create.content.trains.entity.TrainStatus;

/** Why a train stands still, for the train map (#218). Both fields are true from the moment it went wrong. */
@Mixin(value = TrainStatus.class, remap = false)
public interface TrainStatusAccessor {
	@Accessor("navigation")
	boolean creativeengineering$navigationFailed();

	@Accessor("conductor")
	boolean creativeengineering$conductorMissing();
}
