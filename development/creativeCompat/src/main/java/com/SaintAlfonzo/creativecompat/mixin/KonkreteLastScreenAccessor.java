package com.SaintAlfonzo.creativecompat.mixin;

import de.keksuccino.konkrete.rendering.CurrentScreenHandler;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Konkrete's note of the screen opened last, for {@code client.KonkreteLastScreen}. */
@Mixin(value = CurrentScreenHandler.class, remap = false)
public interface KonkreteLastScreenAccessor {

	@Accessor(value = "lastScreen", remap = false)
	static Screen creativecompat$getLastScreen() {
		throw new AssertionError();
	}

	@Accessor(value = "lastScreen", remap = false)
	static void creativecompat$setLastScreen(Screen screen) {
		throw new AssertionError();
	}
}
