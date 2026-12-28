// SPDX-License-Identifier: GPL-3.0-only
package net.minecraftforge.fml.loading;

/** Test stand-in: the test passes the game folder itself. */
public enum FMLPaths {
	GAMEDIR;

	public java.nio.file.Path get() {
		return java.nio.file.Path.of(".");
	}
}
