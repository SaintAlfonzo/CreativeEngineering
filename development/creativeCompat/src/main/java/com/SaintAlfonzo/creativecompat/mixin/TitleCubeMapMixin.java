package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.client.title.TitlePanorama;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.CubeMap;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

/**
 * The title screen's cube map shows the picked panorama ({@link TitlePanorama}). m_108854_ is {@code preload}, called for
 * the title pictures at the start of every resource load, m_108849_ {@code render}, f_108846_ {@code images}. By the
 * pictures' path, not by instance: the Panorama mod puts its own cube map into the title screen, with the same path.
 */
@Mixin(value = CubeMap.class, remap = false)
public abstract class TitleCubeMapMixin {

	@Shadow(remap = false) @Final private ResourceLocation[] f_108846_;

	@Unique
	private boolean creativeengineering$title;

	@Inject(method = "<init>", at = @At("RETURN"), remap = false, require = 1)
	private void creativeengineering$isTitle(ResourceLocation base, CallbackInfo ci) {
		creativeengineering$title = TitlePanorama.isTitle(base);
	}

	@Inject(method = "m_108854_", at = @At("HEAD"), remap = false, require = 1)
	private void creativeengineering$pick(TextureManager textures, Executor executor, CallbackInfoReturnable<CompletableFuture<Void>> cir) {
		if (!creativeengineering$title) return;
		TitlePanorama.pick(Minecraft.getInstance().getResourceManager());
		TitlePanorama.apply(f_108846_);
	}

	@Inject(method = "m_108849_", at = @At("HEAD"), remap = false, require = 1)
	private void creativeengineering$show(Minecraft mc, float pitch, float yaw, float alpha, CallbackInfo ci) {
		if (creativeengineering$title) TitlePanorama.apply(f_108846_);
	}
}
