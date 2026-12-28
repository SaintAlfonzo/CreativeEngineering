// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.compat.jei;

import com.SaintAlfonzo.creativecompat.CreativeCompat;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.resources.ResourceLocation;

/** Whether the player types in JEI's search box, which is no part of the open screen ({@code client.ShareKeys}). */
@JeiPlugin
public class JeiTyping implements IModPlugin {

	private static final ResourceLocation ID = new ResourceLocation(CreativeCompat.MOD_ID, "typing");
	private static IJeiRuntime runtime;

	@Override
	public ResourceLocation getPluginUid() {
		return ID;
	}

	@Override
	public void onRuntimeAvailable(IJeiRuntime available) {
		runtime = available;
	}

	@Override
	public void onRuntimeUnavailable() {
		runtime = null;
	}

	/** Only to be called with JEI loaded. */
	public static boolean now() {
		return runtime != null && runtime.getIngredientListOverlay().hasKeyboardFocus();
	}
}
