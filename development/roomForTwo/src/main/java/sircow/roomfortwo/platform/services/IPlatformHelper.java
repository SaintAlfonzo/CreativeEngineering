// SPDX-License-Identifier: MIT
// Room For Two 0.2.0 IPlatformHelper.java (Sir_Cow, MIT, see NOTICE-upstream-MIT.txt), recovered from the release jar
// (roomfortwo-forge-1.19.2-0.2.0.jar) with Vineflower and Mojang names; unchanged.
package sircow.roomfortwo.platform.services;

public interface IPlatformHelper {
	String getPlatformName();

	boolean isModLoaded(String var1);

	boolean isDevelopmentEnvironment();

	default String getEnvironmentName() {
		return this.isDevelopmentEnvironment() ? "development" : "production";
	}
}
