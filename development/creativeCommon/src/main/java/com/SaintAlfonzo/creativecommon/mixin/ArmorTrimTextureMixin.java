// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

/**
 * The trim layer draws the trim pattern on every armor item (ruling B85, investigations_1.4.0/renders.md 1). Armor Trims
 * 1.3.3 adds {@code getTrimResource} to {@link HumanoidArmorLayer} and asks the armor item there
 * ({@code Item.getArmorTexture}) for the texture of the trim layer. Items that always answer with their own suit
 * texture (Everything Copper, Create: Deep Dark's echo, felsic) were drawn a second time in the trim's color, without a
 * pattern. Here the trim's own texture is used without asking.
 * <p>
 * The method is one Armor Trims' own mixin (priority 1000) merged, so this one has a higher priority; with another
 * version of the mod ({@code require = 0}) the old look stays.
 */
@Mixin(value = HumanoidArmorLayer.class, priority = 1500, remap = false)
public abstract class ArmorTrimTextureMixin {

	@Redirect(method = "getTrimResource", remap = false, require = 0, at = @At(value = "INVOKE", remap = false,
			target = "Lnet/minecraftforge/client/ForgeHooksClient;getArmorTexture(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/item/ItemStack;Ljava/lang/String;Lnet/minecraft/world/entity/EquipmentSlot;Ljava/lang/String;)Ljava/lang/String;"))
	private String creativecommon$trimTexture(Entity entity, ItemStack stack, String trimTexture, EquipmentSlot slot, String type) {
		return trimTexture;
	}
}
