// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.compat.farmersrespite.client;

import com.SaintAlfonzo.creativedelight.CreativeDelight;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.ModList;

/** Registers {@link KettleFluidAreas} while Farmer's Respite is loaded; names none of its classes itself. */
@JeiPlugin
public class KettleFluidJEI implements IModPlugin {

	private static final ResourceLocation UID = new ResourceLocation(CreativeDelight.MOD_ID, "kettle_fluid");

	@Override
	public ResourceLocation getPluginUid() {
		return UID;
	}

	@Override
	public void registerGuiHandlers(IGuiHandlerRegistration registration) {
		if (ModList.get().isLoaded("farmersrespite")) KettleFluidAreas.register(registration);
	}
}
