// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeflesh.mixin.fth;

import net.mcreator.fleshthathates.init.FleshThatHatesModEntities;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.registries.RegistryObject;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Attributes for the kept mobs only: the Bulwark and the Spawner are never registered (FthAllowlist), and their
 * {@code RegistryObject.get()} would throw. An absent object reads as null and its {@code put} is skipped.
 */
@Mixin(value = FleshThatHatesModEntities.class, remap = false)
public abstract class FthEntitiesMixin {

	@Redirect(method = "registerAttributes", at = @At(value = "INVOKE",
			target = "Lnet/minecraftforge/registries/RegistryObject;get()Ljava/lang/Object;"))
	private static Object creativeflesh$presentOnly(RegistryObject<?> object) {
		return object.isPresent() ? object.get() : null;
	}

	@SuppressWarnings("unchecked")
	@Redirect(method = "registerAttributes", at = @At(value = "INVOKE",
			target = "Lnet/minecraftforge/event/entity/EntityAttributeCreationEvent;put(Lnet/minecraft/world/entity/EntityType;Lnet/minecraft/world/entity/ai/attributes/AttributeSupplier;)V"))
	private static void creativeflesh$skipAbsent(EntityAttributeCreationEvent event, EntityType<?> type, AttributeSupplier attributes) {
		if (type != null) event.put((EntityType<? extends LivingEntity>) type, attributes);
	}
}
