// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.fog;

import java.util.List;
import java.util.Map;

import com.SaintAlfonzo.creativecompat.CompatConfig;
import com.mojang.blaze3d.systems.RenderSystem;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.material.FogType;
import net.minecraftforge.fml.ModList;
import qouteall.imm_ptl.core.render.context_management.PortalRendering;

/**
 * Fog of the Nether and fog colors per biome (client; [fog] in the config).
 *
 * <p>Color: {@code Biome#getFogColor} answers the listed color ({@code mixin.BiomeFogColorMixin}), so vanilla's blend
 * between biomes, Rubidium's own sampler, Distant Horizons (which takes the world's fog color) and Immersive Portals
 * (which asks the same method for the world behind a portal) all show it.
 *
 * <p>Distance: after everything else in {@code FogRenderer#setupFog} ({@code mixin.NetherFogMixin}), because Distant
 * Horizons switches vanilla's terrain fog off there ({@code enableVanillaFog = false}). Fluids, Blindness, Darkness and
 * a boss's fog stay, and so does the fog through a portal ({@code portals.PortalFog}).
 */
public final class BiomeFog {

	private static volatile List<? extends String> readFrom;
	private static volatile Map<String, Integer> colors = Map.of();

	private BiomeFog() {}

	/** The listed fog color of a biome, or -1. */
	public static int color(Biome biome) {
		if (!CompatConfig.SPEC.isLoaded() || !RenderSystem.isOnRenderThread()) return -1;
		List<? extends String> lines = CompatConfig.FOG.colors.get();
		if (lines != readFrom) {
			colors = FogRules.colors(lines);
			readFrom = lines;
		}
		if (colors.isEmpty()) return -1;
		ClientLevel level = Minecraft.getInstance().level;
		if (level == null) return -1;
		ResourceLocation id = level.registryAccess().registryOrThrow(Registry.BIOME_REGISTRY).getKey(biome);
		return id == null ? -1 : colors.getOrDefault(id.toString(), -1);
	}

	/** After {@code setupFog} for the terrain of the level being drawn. */
	public static void terrain(Camera camera, float renderDistance) {
		if (!CompatConfig.SPEC.isLoaded() || !CompatConfig.FOG.nether.get()) return;
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null || mc.level.dimension() != Level.NETHER || camera.getFluidInCamera() != FogType.NONE) return;
		if (camera.getEntity() instanceof LivingEntity e && (e.hasEffect(MobEffects.BLINDNESS) || e.hasEffect(MobEffects.DARKNESS))) return;
		if (mc.gui.getBossOverlay().shouldCreateWorldFog()) return;
		if (ModList.get().isLoaded("imm_ptl_core") && Portals.drawing()) return;
		FogRules.Span span = FogRules.span(CompatConfig.FOG.netherStart.get(), CompatConfig.FOG.netherEnd.get(), renderDistance,
				ModList.get().isLoaded("distanthorizons") && com.SaintAlfonzo.creativecompat.compat.DhDimensionView.drawsFarTerrain());
		if (FogRules.keepsOther(RenderSystem.getShaderFogEnd(), renderDistance, span.end())) return;
		RenderSystem.setShaderFogStart(span.start());
		RenderSystem.setShaderFogEnd(span.end());
	}

	/** Loaded only with Immersive Portals. */
	private static final class Portals {
		static boolean drawing() {
			return PortalRendering.isRendering();
		}
	}
}
