// SPDX-License-Identifier: GPL-3.0-only
package xfacthd.framedblocks.common.util;
/** Stand-in for the mod's server config, which cannot load outside the game. */
public final class ServerConfig {
	public static boolean allowBlockEntities = false;
	public static boolean enableIntangibleFeature = false;
	public static net.minecraft.world.item.Item intangibleMarkerItem = null;
	public static boolean oneWayWindowOwnable = false;
	public static boolean consumeCamoItem = false;
}
