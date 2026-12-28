// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.mixin.trainmap;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.SaintAlfonzo.creativeengineering.create6.trainmap.TrainMapTracks;
import com.simibubi.create.content.trains.graph.TrackGraphSyncPacket;

/** Client: tells the train map (#218) that the tracks changed; Create 6 counts a version in the railway manager here. */
@Mixin(value = TrackGraphSyncPacket.class, remap = false)
public abstract class TrackGraphSyncPacketMixin {
	@Inject(method = "handle(Lcom/simibubi/create/content/trains/GlobalRailwayManager;Lcom/simibubi/create/content/trains/graph/TrackGraph;)V",
			at = @At("HEAD"))
	private void creativeengineering$tracksChanged(CallbackInfo ci) {
		TrainMapTracks.changed();
	}
}
