package com.SaintAlfonzo.creativecompat.compat;

import com.SaintAlfonzo.creativecompat.CompatConfig;
import com.SaintAlfonzo.creativecompat.CreativeCompat;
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
 * The End's distant terrain (client): {@code [fog] endFarTerrain} chunks of it, past the outer islands as seen from the
 * center island, with DH's far fog closing at that edge. These are DH API overrides; in any other level they are cleared, so
 * the config file applies again. API overrides are never written to DistantHorizons.toml.
 *
 * The level the player is in decides, looked at each tick: Immersive Portals creates (and so loads) a second client level
 * for the far side of a portal, and changes the player's level without loading one. The first level of a session is
 * known when it loads, before DH's own level-load handler (HIGHEST).
 *
 * DH's far-fog distances are fractions of its terrain radius, measured from the camera in all directions. The color is the
 * world's fog color, which DH asks {@code FogRenderer} for each frame: the End's dark purple, or a biome's from [fog] colors.
 */
public final class DhDimensionView {

	private static boolean applied;

	private DhDimensionView() {}

	@SubscribeEvent(priority = EventPriority.HIGHEST)
	public static void onLevelLoad(LevelEvent.Load event) {
		if (event.getLevel() instanceof ClientLevel level && Minecraft.getInstance().level == null) apply(isEnd(level));
	}

	@SubscribeEvent
	public static void onClientTick(TickEvent.ClientTickEvent event) {
		if (event.phase != TickEvent.Phase.END) return;
		ClientLevel level = Minecraft.getInstance().level;
		if (level != null && isEnd(level) != applied) apply(!applied);
	}

	@SubscribeEvent
	public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
		apply(false);
		AnsweredSections.CLIENT.clear();
	}

	private static boolean isEnd(ClientLevel level) {
		return DhDimensions.END.equals(level.dimension().location().toString());
	}

	private static void apply(boolean end) {
		if (!end && !applied) return;
		IDhApiConfig configs = DhApi.Delayed.configs;
		if (configs == null) return;
		applied = end;
		try {
			IDhApiGraphicsConfig graphics = configs.graphics();
			IDhApiFarFogConfig farFog = graphics.fog().farFog();
			int chunks = CompatConfig.FOG.endFarTerrain.get();
			if (!end || chunks == 0) {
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
			} else {
				set(graphics.chunkRenderDistance(), chunks);
				set(graphics.fog().enableDhFog(), true);
				set(farFog.farFogStartDistance(), FogRules.END_START);
				set(farFog.farFogEndDistance(), 1.0F);
				set(farFog.farFogMinThickness(), 0.0F);
				set(farFog.farFogMaxThickness(), FogRules.FAR_THICKNESS);
				set(farFog.farFogFalloff(), EDhApiFogFalloff.EXPONENTIAL_SQUARED);
				set(farFog.farFogDensity(), FogRules.FAR_DENSITY);
				set(graphics.fog().heightFog().heightFogMixMode(), EDhApiHeightFogMixMode.SPHERICAL);
				set(graphics.fog().color(), EDhApiFogColorMode.USE_WORLD_FOG_COLOR);
			}
		} catch (Throwable t) {
			CreativeCompat.LOGGER.error("[creativecompat] Distant Horizons dimension overrides failed", t);
		}
	}

	private static <T> void set(IDhApiConfigValue<T> value, T to) {
		if (!value.setValue(to)) CreativeCompat.LOGGER.warn("[creativecompat] Distant Horizons refused an API override");
	}
}
