// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.client.LocalMultiblockTemplates;

import blusunrize.immersiveengineering.common.blocks.multiblocks.StaticTemplateManager;

import java.util.Map;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraftforge.common.data.ExistingFileHelper;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * JEI's multiblock pages on a client that joined a server (fixes_compat.md 2.37). The server sends Immersive
 * Engineering's multiblock layouts at login, after JEI has built its pages, and a layout asked for before that threw:
 * all 27 pages were dropped. Until the server's copy is there, the client reads its own.
 */
@Mixin(value = StaticTemplateManager.class, remap = false)
public abstract class IeClientTemplateMixin {

	@Shadow
	public static ExistingFileHelper EXISTING_HELPER;

	@Shadow
	public static Map<ResourceLocation, StructureTemplate> SYNCED_CLIENT_TEMPLATES;

	@Inject(method = "loadStaticTemplate", at = @At("HEAD"), cancellable = true)
	private static void creativecompat$ownCopy(ResourceLocation loc, MinecraftServer server,
			CallbackInfoReturnable<StructureTemplate> cir) {
		if (server != null || EXISTING_HELPER != null || SYNCED_CLIENT_TEMPLATES.containsKey(loc)) return;
		StructureTemplate own = LocalMultiblockTemplates.read(loc);
		if (own != null) cir.setReturnValue(own);
	}
}
