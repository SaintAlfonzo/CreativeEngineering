// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes;

import com.SaintAlfonzo.creativeframes.shared.GatedMixinPlugin;
import java.util.Map;
import java.util.Set;
import net.minecraftforge.fml.loading.FMLPaths;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Applies a mixin of creativeframes.mixins.json only when its switch is on and every mod it needs is loaded in the range it
 * was read against ({@link FramesSwitches}). A changed target jar therefore turns that one feature off with a warning.
 */
public class FramesMixinPlugin extends GatedMixinPlugin {

	private static final Logger LOGGER = LoggerFactory.getLogger(FramesMixinPlugin.class);

	/** Tested versions: lower bound the pack's jar, upper bound its next minor version. */
	private static final Map<String, String> MOD_RANGE = Map.of(
			"framedblocks", "[6.8.6,6.9)",
			"copycats", "[2.2.2+mc.1.19.2-forge,2.3)",
			"create", "[0.5.1.i,0.5.2)",
			"dramaticdoors", "[1.19.2-3.2.7,1.19.2-3.3)");

	private Set<String> switchedOff;

	public FramesMixinPlugin() {
		super("[creativeframes]", Map.of(), MOD_RANGE);
	}

	@Override
	public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
		String name = mixinClassName.substring(mixinClassName.lastIndexOf('.') + 1);
		FramesSwitches.Row row = FramesSwitches.MIXINS.get(name);
		if (row == null) {
			LOGGER.warn("[creativeframes] mixin {} has no row in FramesSwitches: it is off", name);
			return false;
		}
		if (switchedOff == null) {
			switchedOff = FramesSwitches.off(FMLPaths.CONFIGDIR.get().resolve("creativeframes-common.toml"));
			if (!switchedOff.isEmpty()) LOGGER.info("[creativeframes] mixins switched off in [mixins]: {}", switchedOff);
		}
		return !switchedOff.contains(name) && row.mods().stream().allMatch(this::modOn);
	}
}
