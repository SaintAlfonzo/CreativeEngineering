package com.SaintAlfonzo.creativecompat.compat;

import com.illusivesoulworks.polymorph.api.PolymorphApi;
import com.illusivesoulworks.polymorph.client.recipe.widget.FurnaceRecipesWidget;

/**
 * Polymorph selection button on Engineer's Decor's two furnace screens (client half of
 * {@link EdFurnacePolymorphCompat}). Their output is slot 2, as in a vanilla furnace, with free space above it, so
 * Polymorph's own furnace widget fits as it is.
 */
public final class EdFurnacePolymorphClient {

	private EdFurnacePolymorphClient() {}

	public static void register() {
		PolymorphApi.client().registerWidget(screen ->
				screen.getMenu() instanceof EdFurnacePolymorphCompat.PolymorphFurnaceMenu ? new FurnaceRecipesWidget(screen) : null);
	}
}
