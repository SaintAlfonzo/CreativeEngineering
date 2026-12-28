// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.compat.jei;

import com.SaintAlfonzo.creativecompat.CreativeCompat;
import com.SaintAlfonzo.creativecompat.client.BackpackArrows;
import java.util.List;
import javax.annotation.ParametersAreNonnullByDefault;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.gui.handlers.IGuiContainerHandler;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.ModList;
import net.p3pp3rf1y.sophisticatedbackpacks.client.gui.BackpackScreen;

/** JEI keeps its item list off the backpack arrows (client/BackpackArrows, storage-and-item-loss #19). */
@ParametersAreNonnullByDefault
@JeiPlugin
public class BackpackArrowsJEI implements IModPlugin {

	private static final ResourceLocation ID = new ResourceLocation(CreativeCompat.MOD_ID, "backpack_arrows");

	@Override
	public ResourceLocation getPluginUid() {
		return ID;
	}

	@Override
	public void registerGuiHandlers(IGuiHandlerRegistration registration) {
		if (ModList.get().isLoaded("sophisticatedbackpacks")) Areas.register(registration);
	}

	/** Names the screen class, so it is loaded only with the mod. */
	private static final class Areas implements IGuiContainerHandler<BackpackScreen> {

		static void register(IGuiHandlerRegistration registration) {
			registration.addGuiContainerHandler(BackpackScreen.class, new Areas());
		}

		@Override
		public List<Rect2i> getGuiExtraAreas(BackpackScreen screen) {
			return BackpackArrows.areas(screen);
		}
	}
}
