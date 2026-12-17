// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativemagic.mixin;

import com.SaintAlfonzo.creativemagic.dimension.EnchantingAptitude;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/**
 * The enchanting table picks with its player's Enchanting Aptitude ({@link EnchantingAptitude}; tnt-and-portal #44). Easy
 * Magic's menu extends this one and calls the same getEnchantmentList through an accessor, so one wrap serves both. The
 * menu does not keep its player: taken from the constructor's inventory. SRG: m_39471_ = getEnchantmentList, m_220297_ =
 * EnchantmentHelper.selectEnchantment.
 */
@Mixin(EnchantmentMenu.class)
public abstract class EnchantmentMenuAptitudeMixin {

	@Unique
	private Player creativemagic$player;

	@Inject(method = "<init>(ILnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/world/inventory/ContainerLevelAccess;)V",
			at = @At("RETURN"), remap = false, require = 1)
	private void creativemagic$keepPlayer(int id, Inventory inventory, ContainerLevelAccess access, CallbackInfo ci) {
		creativemagic$player = inventory.player;
	}

	@Redirect(method = "m_39471_", remap = false, require = 1, at = @At(value = "INVOKE", remap = false,
			target = "Lnet/minecraft/world/item/enchantment/EnchantmentHelper;m_220297_(Lnet/minecraft/util/RandomSource;Lnet/minecraft/world/item/ItemStack;IZ)Ljava/util/List;"))
	private List<EnchantmentInstance> creativemagic$pickWithAptitude(RandomSource random, ItemStack stack, int level, boolean treasure) {
		return EnchantingAptitude.listFor(creativemagic$player,
				() -> EnchantmentHelper.selectEnchantment(random, stack, level, treasure));
	}
}
