// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.surface;

import com.SaintAlfonzo.creativecommon.effect.SteadyRules;

import org.jetbrains.annotations.Nullable;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Spiders plan paths through every web block (row mobs/tweaks #26): for a mob the web tier never slows
 * ({@code passthrough_exempt/cobweb}), a dry block of that tier is open to walk through. Cobwebs, reinforced and
 * furniture webs, hanging cobwebs and barbed wire already read as open for every mob; Immersive Engineering's blocks,
 * razor wire with them, all read as blocked. Hooks: {@code mixin/SnowPathMixin} (start and end of a search) and
 * {@code mixin/LeafPilePathMixin} (path types).
 */
public final class WebPaths {

	private WebPaths() {}

	private static final ThreadLocal<boolean[]> WEB_PATH = ThreadLocal.withInitial(() -> new boolean[1]);

	/** Start of a path search. */
	public static void beginPath(@Nullable Mob mob) {
		WEB_PATH.get()[0] = mob != null && webWalker(mob.getType());
	}

	public static void endPath() {
		WEB_PATH.get()[0] = false;
	}

	private static boolean webWalker(EntityType<?> type) {
		return type.is(PassThrough.exemptTag(PassTier.COBWEB)) || type.is(PassThrough.exemptAllTag());
	}

	/** Razor wire's own slowdown leaves this entity alone (mixin/IeRazorWireMixin). */
	public static boolean passesRazorWire(Entity e) {
		return webWalker(e.getType()) || SteadyRules.isSteady(e);
	}

	/** This block is open to the mob planning now. */
	public static boolean openForPath(BlockState state) {
		return WEB_PATH.get()[0] && !state.isAir() && PassThrough.tierOf(state) == PassTier.COBWEB
				&& state.getFluidState().isEmpty();
	}
}
