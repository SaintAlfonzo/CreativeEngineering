package com.SaintAlfonzo.creativecompat.compat;

import com.SaintAlfonzo.creativecompat.CompatConfig;
import com.SaintAlfonzo.creativecompat.CreativeCompat;
import com.SaintAlfonzo.creativecompat.fog.BiomeFog;
import com.SaintAlfonzo.creativecompat.fog.FogRules;
import com.seibel.distanthorizons.api.DhApi;
import com.seibel.distanthorizons.api.enums.rendering.EDhApiFogColorMode;
import com.seibel.distanthorizons.api.enums.rendering.EDhApiFogFalloff;
import com.seibel.distanthorizons.api.enums.rendering.EDhApiHeightFogMixMode;
import com.seibel.distanthorizons.api.interfaces.config.IDhApiConfig;
import com.seibel.distanthorizons.api.interfaces.config.IDhApiConfigValue;
import com.seibel.distanthorizons.api.interfaces.config.client.IDhApiFarFogConfig;
import com.seibel.distanthorizons.api.interfaces.config.client.IDhApiGraphicsConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * Client half of {@link DhDimensions}: in the Nether, DH API overrides for its LOD radius and far fog; in any other level
 * they are cleared, so the config file applies again. API overrides are never written to DistantHorizons.toml.
 *
 * The level the player is in decides, looked at each tick: Immersive Portals creates (and so loads) a second client level
 * for the far side of a portal, and changes the player's level without loading one. The first level of a session is
 * known when it loads, before DH's own level-load handler (HIGHEST).
 *
 * The far-fog distances are fractions of the LOD radius. With [fog] nether off, the shorter radius pulls the fog in by
 * itself and the fog is pinned on (end 1.0 = the LOD edge, max thickness 1.0), so the cutoff is never a hard edge. With it
 * on, DH either draws no fog or the same fog as near terrain (ruling B164): between the same two distances from the
 * camera in all directions, along the game's curve ({@code FogRules.FAR_DENSITY}), in the world's fog color, which DH asks
 * {@code FogRenderer} for each frame, so [fog] colors and the blend between biomes apply. The distances depend on the biome,
 * so they are compared each tick; DH reads them for each frame and reloads nothing.
 */
public final class DhDimensionView {

	private static boolean applied;
	/** The fog distant terrain has now; null while [fog] nether does not set it. */
	private static FogRules.Span span;
	private static float radius;

	private DhDimensionView() {}

	@SubscribeEvent(priority = EventPriority.HIGHEST)
	public static void onLevelLoad(LevelEvent.Load event) {
		if (event.getLevel() instanceof ClientLevel level && Minecraft.getInstance().level == null) apply(isNether(level));
	}

	@SubscribeEvent
	public static void onClientTick(TickEvent.ClientTickEvent event) {
		if (event.phase != TickEvent.Phase.END) return;
		ClientLevel level = Minecraft.getInstance().level;
		if (level != null && isNether(level) != applied) apply(!applied);
		if (applied && span != null) applySpan(DhApi.Delayed.configs.graphics().fog().farFog());
	}

	@SubscribeEvent
	public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
		apply(false);
	}

	/** Whether DH draws terrain past the render distance. */
	public static boolean drawsFarTerrain() {
		IDhApiConfig configs = DhApi.Delayed.configs;
		return configs != null && Boolean.TRUE.equals(configs.graphics().renderingEnabled().getValue());
	}

	private static boolean isNether(ClientLevel level) {
		return DhDimensions.NETHER.equals(level.dimension().location().toString());
	}

	private static void apply(boolean nether) {
		if (!nether && !applied) return;
		IDhApiConfig configs = DhApi.Delayed.configs;
		if (configs == null) return;
		applied = nether;
		try {
			IDhApiGraphicsConfig graphics = configs.graphics();
			IDhApiFarFogConfig farFog = graphics.fog().farFog();
			CompatConfig.Fog ours = CompatConfig.FOG;
			span = null;
			if (!nether) {
				graphics.chunkRenderDistance().clearValue();
				graphics.fog().enableDhFog().clearValue();
				farFog.farFogStartDistance().clearValue();
				farFog.farFogEndDistance().clearValue();
				farFog.farFogMinThickness().clearValue();
				farFog.farFogMaxThickness().clearValue();
				farFog.farFogFalloff().clearValue();
				farFog.farFogDensity().clearValue();
				graphics.fog().heightFog().heightFogMixMode().clearValue();
				graphics.fog().color().clearValue();
			} else if (ours.nether.get()) {
				int chunks = ours.netherFarTerrain.get();
				radius = chunks * 16.0F;
				set(graphics.chunkRenderDistance(), chunks);
				set(graphics.fog().enableDhFog(), ours.netherFarTerrainFog.get());
				applySpan(farFog);
				set(farFog.farFogMinThickness(), 0.0F);
				set(farFog.farFogMaxThickness(), FogRules.FAR_THICKNESS);
				set(farFog.farFogFalloff(), EDhApiFogFalloff.EXPONENTIAL_SQUARED);
				set(farFog.farFogDensity(), FogRules.FAR_DENSITY);
				set(graphics.fog().heightFog().heightFogMixMode(), EDhApiHeightFogMixMode.SPHERICAL);
				set(graphics.fog().color(), EDhApiFogColorMode.USE_WORLD_FOG_COLOR);
			} else {
				set(graphics.chunkRenderDistance(), DhDimensions.NETHER_LOD_RADIUS);
				set(graphics.fog().enableDhFog(), true);
				set(farFog.farFogEndDistance(), 1.0F);
				set(farFog.farFogMaxThickness(), 1.0F);
			}
		} catch (Throwable t) {
			CreativeCompat.LOGGER.error("[creativecompat] Distant Horizons dimension overrides failed", t);
		}
	}

	private static void applySpan(IDhApiFarFogConfig farFog) {
		FogRules.Span now = BiomeFog.span();
		if (now.equals(span)) return;
		span = now;
		float limit = 1.41F; // DH takes no distance past 1.414 of the radius
		set(farFog.farFogStartDistance(), Math.min(now.start() / radius, limit - 0.01F));
		set(farFog.farFogEndDistance(), Math.min(now.end() / radius, limit));
	}

	private static <T> void set(IDhApiConfigValue<T> value, T to) {
		if (!value.setValue(to)) CreativeCompat.LOGGER.warn("[creativecompat] Distant Horizons refused an API override");
	}
}
