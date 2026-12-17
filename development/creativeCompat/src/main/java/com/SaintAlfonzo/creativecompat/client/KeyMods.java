// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.client;

import net.minecraftforge.client.settings.KeyModifier;
import org.lwjgl.glfw.GLFW;

/**
 * Whether a key press carries the modifier a key mapping wants, read from the press itself (its GLFW modifier bits), not
 * from the keyboard: a press made by another program or a test driver has the bits but no key held down
 * (mod-integration #133, CQ-PET-10). Only Shift, Control and Alt count; NONE means none of the three.
 */
public final class KeyMods {

	private static final int SHIFT = GLFW.GLFW_MOD_SHIFT, CONTROL = GLFW.GLFW_MOD_CONTROL, ALT = GLFW.GLFW_MOD_ALT;

	private KeyMods() {}

	public static boolean held(KeyModifier wanted, int mods) {
		return switch (wanted) {
			case SHIFT -> (mods & SHIFT) != 0;
			case CONTROL -> (mods & CONTROL) != 0;
			case ALT -> (mods & ALT) != 0;
			case NONE -> (mods & (SHIFT | CONTROL | ALT)) == 0;
		};
	}
}
