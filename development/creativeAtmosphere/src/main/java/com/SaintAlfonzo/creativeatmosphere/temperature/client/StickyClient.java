// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature.client;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import javax.annotation.Nullable;

import com.SaintAlfonzo.creativeatmosphere.temperature.Sticky;
import com.SaintAlfonzo.creativeatmosphere.temperature.StickyRules;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Sticky on screen (CS-164, row temperature #74), client only. Drips: while the local player is Sticky outside the
 * fluid, drops of the fluid's color run slowly down the screen with a trail, like Cold Sweat's wet droplets (whose
 * renderer follows Cold Sweat's own wetness, so the pack draws its own). Textures: palette swaps of Cold Sweat's
 * droplet.png and droplet_trail.png to each fluid's still texture (plan_cold_sweat.md 11.12,
 * {@code textures/gui/overlay/sticky_droplet[_trail]_<fluid>.png}). The color is the last sticky fluid touched (eyes,
 * then feet); a honey block counts as honey, a slime block drips slime green (CS-200: Cold Sweat's droplets palette
 * swapped to the vanilla slime block texture). Fog: the camera in a
 * sticky fluid sees as in lava (murky); with Sugar Rush as in water, tinted by the fluid.
 */
public final class StickyClient {

	private StickyClient() {}

	enum Kind {
		CHOCOLATE, HONEY, MILK, SLIME;

		final ResourceLocation drop = new ResourceLocation("creativeatmosphere",
				"textures/gui/overlay/sticky_droplet_" + name().toLowerCase(java.util.Locale.ROOT) + ".png");
		final ResourceLocation trail = new ResourceLocation("creativeatmosphere",
				"textures/gui/overlay/sticky_droplet_trail_" + name().toLowerCase(java.util.Locale.ROOT) + ".png");
	}

	/** One drip: screen shares (0 to 1) for x, start y and y; speed in screen share a tick; size in GUI pixels. */
	static final class Drop {
		float x, y0, y, speed, alpha = 1;
		int size;
	}

	private static final List<Drop> DROPS = new ArrayList<>();
	private static final int MAX_DROPS = 24;
	private static final RandomSource RNG = RandomSource.create();
	@Nullable private static Kind kind;

	public static void registerOverlay(RegisterGuiOverlaysEvent event) {
		event.registerBelowAll("sticky_drips", StickyClient::render);
	}

	@Nullable
	static Kind kindOf(Fluid fluid) {
		ResourceLocation id = ForgeRegistries.FLUIDS.getKey(fluid);
		if (id == null) return null;
		String path = id.getPath();
		if (path.contains("chocolate")) return Kind.CHOCOLATE;
		if (path.contains("milk")) return Kind.MILK;
		if (path.contains("slime")) return Kind.SLIME;
		return Kind.HONEY;
	}

	public static void onClientTick(TickEvent.ClientTickEvent event) {
		if (event.phase != TickEvent.Phase.END) return;
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer player = mc.player;
		if (player == null || mc.level == null) {
			DROPS.clear();
			kind = null;
			return;
		}
		if (mc.isPaused()) return;
		int level = Sticky.level(player);
		boolean inFluid = Sticky.inFluid(player);
		Fluid fluid = Sticky.fluidAt(player);
		if (fluid != null) {
			Kind k = kindOf(fluid);
			if (k != null) kind = k;
		} else if (level > StickyRules.NONE) {
			BlockState touched = Sticky.touchedBlock(player);
			if (touched != null && touched.is(Blocks.HONEY_BLOCK)) kind = Kind.HONEY;
			else if (touched != null && touched.is(Blocks.SLIME_BLOCK)) kind = Kind.SLIME;
		}
		if (level == StickyRules.NONE && DROPS.isEmpty()) kind = null;
		// new drips while sticky outside the fluid: full sticky drips more
		if (level > StickyRules.NONE && !inFluid && kind != null && DROPS.size() < MAX_DROPS
				&& RNG.nextFloat() < (level >= StickyRules.FULL ? 0.2F : 0.08F)) {
			Drop d = new Drop();
			d.x = RNG.nextFloat();
			d.y0 = d.y = RNG.nextFloat() * 0.6F;
			d.speed = 0.0006F + RNG.nextFloat() * 0.0014F;
			d.size = 8 + RNG.nextInt(9);
			DROPS.add(d);
		}
		for (Iterator<Drop> it = DROPS.iterator(); it.hasNext();) {
			Drop d = it.next();
			d.y += d.speed;
			d.alpha -= level == StickyRules.NONE || inFluid ? 0.05F : 0.004F;
			if (d.alpha <= 0 || d.y > 1.1F) it.remove();
		}
	}

	private static void render(ForgeGui gui, PoseStack pose, float partial, int width, int height) {
		Kind k = kind;
		if (k == null || DROPS.isEmpty() || Minecraft.getInstance().options.hideGui) return;
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		RenderSystem.setShader(GameRenderer::getPositionTexShader);
		for (Drop d : DROPS) {
			int x = Math.round(d.x * width) - d.size / 2;
			int y = Math.round(d.y * height) - d.size / 2;
			int y0 = Math.round(d.y0 * height);
			int trail = y + d.size / 2 - y0;
			if (trail > 0) {
				RenderSystem.setShaderColor(1, 1, 1, Math.max(0, d.alpha) * 0.5F);
				RenderSystem.setShaderTexture(0, k.trail);
				int w = Math.max(1, d.size / 2);
				GuiComponent.blit(pose, x + (d.size - w) / 2, y0, w, trail, 0, 0, 8, 1, 8, 1);
			}
			RenderSystem.setShaderColor(1, 1, 1, Math.max(0, d.alpha));
			RenderSystem.setShaderTexture(0, k.drop);
			GuiComponent.blit(pose, x, y, d.size, d.size, 0, 0, 8, 8, 8, 8);
		}
		RenderSystem.setShaderColor(1, 1, 1, 1);
		RenderSystem.disableBlend();
	}

	/** The sticky fluid the camera is in, or null. */
	@Nullable
	static FluidState cameraFluid(Camera camera) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null) return null;
		BlockPos pos = camera.getBlockPosition();
		FluidState f = mc.level.getFluidState(pos);
		if (!Sticky.isStickyFluid(f)) return null;
		return camera.getPosition().y < pos.getY() + f.getHeight(mc.level, pos) ? f : null;
	}

	/** Murky like lava; with Sugar Rush clear as water (CS-164). */
	public static void onFog(ViewportEvent.RenderFog event) {
		if (cameraFluid(event.getCamera()) == null) return;
		LocalPlayer player = Minecraft.getInstance().player;
		if (player == null || player.isSpectator()) return;
		if (sugarRush(player)) {
			event.setNearPlaneDistance(-8.0F);
			event.setFarPlaneDistance(48.0F);
		} else {
			event.setNearPlaneDistance(0.25F);
			event.setFarPlaneDistance(1.0F);
		}
		event.setCanceled(true);
	}

	/** Milk has no fog color of its own: tint it milk white (chocolate and honey keep Create's). */
	public static void onFogColor(ViewportEvent.ComputeFogColor event) {
		FluidState f = cameraFluid(event.getCamera());
		if (f == null || kindOf(f.getType()) != Kind.MILK) return;
		event.setRed(0.94F);
		event.setGreen(0.94F);
		event.setBlue(0.92F);
	}

	private static boolean sugarRush(LocalPlayer player) {
		net.minecraft.world.effect.MobEffect e = ForgeRegistries.MOB_EFFECTS.getValue(new ResourceLocation("neapolitan", "sugar_rush"));
		return e != null && player.hasEffect(e);
	}
}
