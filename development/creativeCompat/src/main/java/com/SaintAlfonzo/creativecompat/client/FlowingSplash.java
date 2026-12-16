// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.client;

import com.SaintAlfonzo.creativecompat.CompatConfig;

/**
 * Marks the splash particles that Effective makes on flowing water, so only they are slowed (row interface #38,
 * plan_scratchpad_1214.md R34). Effective asks {@code EffectUtil.shouldSplashie}, adds the particles, then always asks
 * {@code shouldRipple}; both run on the client thread ({@code mixin/EffectiveFlowingSplashMixin}).
 */
public final class FlowingSplash {
	public static boolean active;

	private FlowingSplash() {}

	public static double speed() {
		return CompatConfig.SPEC.isLoaded() ? CompatConfig.WATER_SPLASH.speed.get() : 1.0;
	}
}
