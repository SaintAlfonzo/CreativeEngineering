// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import com.SaintAlfonzo.creativecommon.util.DataNamespaces;
import dev.latvian.mods.kubejs.server.ServerScriptManager;
import net.minecraft.server.packs.resources.ResourceManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * KubeJS 1902.6 runs the server scripts' tag handlers in its pre-tag pass ({@code PreTagEventJS.handle}) inside
 * {@code ServerScriptManager.wrapResourceManager}, when the reload's resource manager is built and before
 * {@code ReloadableServerResources.loadResources} ({@link ReloadableServerResourcesMixin}) captures the namespaces.
 * On the first load the tag helper's {@code global.has.datapack} then saw an empty set and dropped every ported
 * structure datapack id from the structure tags ({@code [absent mods] skipped ... forest_ruins}; SQ-TER-07, TODO
 * terrain-adaptation #1, plan_scratch_fixes_r1126q.md C1). {@code reloadScriptManager} gets the wrapped manager (the
 * KubeJS data folder and its virtual packs included) right before that pass: capture it there too.
 */
@Mixin(value = ServerScriptManager.class, remap = false)
public class KubeJSServerScriptsNamespacesMixin {

	@Inject(method = "reloadScriptManager", at = @At("HEAD"), require = 1, remap = false)
	private void creativecommon$dataNamespaces(ResourceManager resources, CallbackInfo ci) {
		DataNamespaces.capture(resources);
	}
}
