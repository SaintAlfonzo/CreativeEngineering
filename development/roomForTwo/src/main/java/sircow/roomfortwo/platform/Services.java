// SPDX-License-Identifier: MIT
// Room For Two 0.2.0 Services.java (Sir_Cow, MIT, see NOTICE-upstream-MIT.txt), recovered from the release jar
// (roomfortwo-forge-1.19.2-0.2.0.jar) with Vineflower and Mojang names; unchanged.
package sircow.roomfortwo.platform;

import java.util.ServiceLoader;
import sircow.roomfortwo.Constants;
import sircow.roomfortwo.platform.services.IPlatformHelper;
import sircow.roomfortwo.platform.services.IPlatformNetwork;

public class Services {
	public static final IPlatformHelper PLATFORM = load(IPlatformHelper.class);
	public static final IPlatformNetwork NETWORK = ServiceLoader.load(IPlatformNetwork.class)
		.findFirst()
		.orElseThrow(() -> new IllegalStateException("Failed to load IPlatformNetwork service"));

	public static <T> T load(Class<T> clazz) {
		T loadedService = ServiceLoader.load(clazz).findFirst().orElseThrow(() -> new NullPointerException("Failed to load service for " + clazz.getName()));
		Constants.LOG.debug("Loaded {} for service {}", loadedService, clazz);
		return loadedService;
	}
}
