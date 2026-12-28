// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Portable Wardrobe's six keys send a packet and use the player as soon as they go down, which crashed the game in menus
 * and while loading (mod-integration #217). Outside a world the press is dropped; releases always pass.
 */
@Pseudo
@Mixin(targets = {
		"net.mcreator.portablewardrobe.init.PortablewardrobeModKeyMappings$1",
		"net.mcreator.portablewardrobe.init.PortablewardrobeModKeyMappings$2",
		"net.mcreator.portablewardrobe.init.PortablewardrobeModKeyMappings$3",
		"net.mcreator.portablewardrobe.init.PortablewardrobeModKeyMappings$4",
		"net.mcreator.portablewardrobe.init.PortablewardrobeModKeyMappings$5",
		"net.mcreator.portablewardrobe.init.PortablewardrobeModKeyMappings$6"}, remap = false)
public abstract class PortableWardrobeKeyMixin {

	@Inject(method = "m_7249_(Z)V", at = @At("HEAD"), cancellable = true, require = 1)
	private void ce$onlyInWorld(boolean down, CallbackInfo ci) {
		Minecraft mc = Minecraft.getInstance();
		if (down && (mc.player == null || mc.getConnection() == null)) ci.cancel();
	}
}
