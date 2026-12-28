// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.mixin;

import java.lang.reflect.Method;
import java.util.stream.Stream;

import com.SaintAlfonzo.creativecompat.compat.HookFaults;
import com.SaintAlfonzo.creativeatmosphere.temperature.LevelEffect;
import com.SaintAlfonzo.creativeatmosphere.temperature.TempClientConfig;
import com.SaintAlfonzo.creativeatmosphere.temperature.TempScale;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.TextureAtlasHolder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Badge toggle for the freezing and burning effect icons (CS-218, row temperature #26). The mob effect atlas stitches
 * one sprite per registered effect, so RETURN of {@code MobEffectTextureManager#getResourcesToLoad} ({@code m_7535_})
 * adds the two badge-free sprites ({@code textures/mob_effect/<level>_nobadge.png}), and HEAD of
 * {@code MobEffectTextureManager#get(MobEffect)} ({@code m_118732_}, used by JEI and JEED effect pages) answers the
 * badge-free sprite while the client config {@code temperature.effectIconBadges} is false, read on every call.
 * Client only.
 */
@Mixin(targets = "net.minecraft.client.resources.MobEffectTextureManager", remap = false)
public abstract class MobEffectBadgeMixin {

	@Unique
	private static final ResourceLocation creativeatmosphere$freezing = new ResourceLocation("creativeatmosphere", "freezing_nobadge");
	@Unique
	private static final ResourceLocation creativeatmosphere$burning = new ResourceLocation("creativeatmosphere", "burning_nobadge");
	@Unique
	private static Method creativeatmosphere$getSprite;

	@SuppressWarnings({"rawtypes", "unchecked"})
	@Inject(method = "m_7535_", at = @At("RETURN"), cancellable = true, remap = false)
	private void creativeatmosphere$addNoBadge(CallbackInfoReturnable cir) {
		try {
			Stream<ResourceLocation> ids = (Stream<ResourceLocation>) cir.getReturnValue();
			cir.setReturnValue(Stream.concat(ids, Stream.of(creativeatmosphere$freezing, creativeatmosphere$burning)));
		} catch (Throwable t) {
			HookFaults.once("MobEffectBadgeMixin.load", t);
		}
	}

	@SuppressWarnings({"rawtypes", "unchecked"})
	@Inject(method = "m_118732_", at = @At("HEAD"), cancellable = true, remap = false)
	private void creativeatmosphere$noBadge(MobEffect effect, CallbackInfoReturnable cir) {
		try {
			if (!(effect instanceof LevelEffect level)) return;
			ResourceLocation id;
			if (level.level == TempScale.Level.FREEZING) id = creativeatmosphere$freezing;
			else if (level.level == TempScale.Level.BURNING) id = creativeatmosphere$burning;
			else return;
			if (!TempClientConfig.SPEC.isLoaded() || TempClientConfig.EFFECT_ICON_BADGES.get()) return;
			Method m = creativeatmosphere$getSprite;
			if (m == null) {
				m = ObfuscationReflectionHelper.findMethod(TextureAtlasHolder.class, "m_118901_", ResourceLocation.class);
				creativeatmosphere$getSprite = m;
			}
			cir.setReturnValue((TextureAtlasSprite) m.invoke(this, id));
		} catch (Throwable t) {
			HookFaults.once("MobEffectBadgeMixin", t);
		}
	}
}
