// SPDX-License-Identifier: GPL-3.0-only
package xfacthd.framedblocks.client.util;
/** Stand-in for the mod's client config, which cannot load outside the game. */
public final class ClientConfig {
	public static boolean useDiscreteUVSteps = false;
	public static boolean fancyHitboxes = false;
	public static boolean detailedCulling = false;
	public static xfacthd.framedblocks.api.util.ConTexMode conTexMode = xfacthd.framedblocks.api.util.ConTexMode.NONE;
}
