// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.compat;

import com.SaintAlfonzo.creativecompat.CompatConfig;
import com.SaintAlfonzo.creativecompat.CreativeCompat;
import com.seibel.distanthorizons.api.DhApi;
import com.seibel.distanthorizons.api.enums.worldGeneration.EDhApiGeneratorPlan;
import com.seibel.distanthorizons.api.interfaces.config.IDhApiConfig;
import com.seibel.distanthorizons.api.methods.events.DhApiEventRegister;
import com.seibel.distanthorizons.api.methods.events.abstractEvents.DhApiAfterDhInitEvent;
import com.seibel.distanthorizons.api.methods.events.sharedParameterObjects.DhApiEventParam;
import net.minecraftforge.event.server.ServerAboutToStartEvent;

/**
 * Distant Horizons 3.4 dropped {@code enableServerGeneration}: one {@code generatorPlan} in DistantHorizons.toml now
 * covers singleplayer and dedicated servers, and a server sends its plan to the players on it. With
 * {@code [distant_horizons] serverGeneration = false} the plan is DISABLED on a dedicated server through a DH API
 * override, which is never written to the file. feature_writeup/perf.md 21. What the server has stored is still sent where
 * {@link DhStoredTerrain} says so.
 */
public final class DhServerGeneration {

	private DhServerGeneration() {}

	/** Before the first level loads. DH fills {@code Delayed.configs} in its own init; when that is later, wait for it. */
	public static void onServerAboutToStart(ServerAboutToStartEvent event) {
		if (CompatConfig.DISTANT_HORIZONS.serverGeneration.get()) return;
		if (DhApi.Delayed.configs != null) {
			disable(DhApi.Delayed.configs);
			return;
		}
		DhApiEventRegister.on(DhApiAfterDhInitEvent.class, new DhApiAfterDhInitEvent() {
			@Override
			public void afterDistantHorizonsInit(DhApiEventParam<Void> input) {
				disable(DhApi.Delayed.configs);
			}
		});
	}

	private static void disable(IDhApiConfig configs) {
		if (configs.worldGenerator().GeneratorPlan().setValue(EDhApiGeneratorPlan.DISABLED)) {
			CreativeCompat.LOGGER.info("[creativecompat] Distant Horizons generation is off on this server ([distant_horizons] serverGeneration)");
			DhStoredTerrain.start(CompatConfig.DISTANT_HORIZONS.sendStoredTerrain.get());
		} else {
			CreativeCompat.LOGGER.warn("[creativecompat] Distant Horizons refused to turn its server generation off");
		}
	}
}
