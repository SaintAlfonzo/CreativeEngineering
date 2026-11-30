// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeflesh.mixin.fth.client;

import net.mcreator.fleshthathates.init.FleshThatHatesModEntityRenderers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.registries.RegistryObject;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Renderers for the kept mobs only (the Bulwark and the Spawner are not registered; see FthEntitiesMixin). */
@Mixin(value = FleshThatHatesModEntityRenderers.class, remap = false)
public abstract class FthEntityRenderersMixin {

	@Redirect(method = "registerEntityRenderers", at = @At(value = "INVOKE",
			target = "Lnet/minecraftforge/registries/RegistryObject;get()Ljava/lang/Object;"))
	private static Object creativeflesh$presentOnly(RegistryObject<?> object) {
		return object.isPresent() ? object.get() : null;
	}

	@SuppressWarnings({"unchecked", "rawtypes"})
	@Redirect(method = "registerEntityRenderers", at = @At(value = "INVOKE",
			target = "Lnet/minecraftforge/client/event/EntityRenderersEvent$RegisterRenderers;registerEntityRenderer(Lnet/minecraft/world/entity/EntityType;Lnet/minecraft/client/renderer/entity/EntityRendererProvider;)V"))
	private static void creativeflesh$skipAbsent(EntityRenderersEvent.RegisterRenderers event, EntityType type,
			EntityRendererProvider provider) {
		if (type != null) event.registerEntityRenderer((EntityType<Entity>) type, provider);
	}
}
