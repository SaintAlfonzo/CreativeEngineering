package com.SaintAlfonzo.creativecompat.compat;

import com.illusivesoulworks.polymorph.api.PolymorphApi;
import com.illusivesoulworks.polymorph.client.recipe.widget.PlayerRecipesWidget;

/**
 * Polymorph selection button on the Crafting Blueprint screen (client half of {@link BlueprintPolymorphCompat}), at
 * Polymorph's default spot above the result, which is free there. Polymorph's fallback widget needs a vanilla result
 * slot, and the blueprint has none.
 */
public final class BlueprintPolymorphClient {

	private BlueprintPolymorphClient() {}

	public static void register() {
		PolymorphApi.client().registerWidget(screen ->
				screen.getMenu() instanceof BlueprintPolymorphCompat.PolymorphBlueprintMenu menu
						? new PlayerRecipesWidget(screen, menu.creativeengineering$resultSlot()) : null);
	}
}
