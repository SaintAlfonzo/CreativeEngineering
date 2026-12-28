// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.mixin;

import java.io.FileNotFoundException;
import java.util.function.Predicate;

import com.SaintAlfonzo.creativeatmosphere.surface.LeafPileTexture;
import com.ordana.immersive_weathering.dynamicpack.ClientDynamicResourcesHandler;
import net.mehvahdjukaar.moonlight.api.resources.RPUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Leaf piles, heavy piles and falling leaves of the fruit trees are made from the plain leaves texture (row trees #8;
 * {@link LeafPileTexture}): the texture lookups in Immersive Weathering's client resource generator, all of them in
 * its lambdas (particles and heavy piles on reload, pile models at startup). {@code remap = false}; applied only with the mod.
 */
@Mixin(value = ClientDynamicResourcesHandler.class, remap = false)
public abstract class IwLeafPileTextureMixin {

	@Redirect(method = {"lambda$regenerateDynamicAssets$5", "lambda$regenerateDynamicAssets$6"}, remap = false, at = @At(value = "INVOKE", remap = false, target =
			"Lnet/mehvahdjukaar/moonlight/api/resources/RPUtils;findFirstBlockTextureLocation(Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/world/level/block/Block;)Lnet/minecraft/resources/ResourceLocation;"))
	private ResourceLocation creativeatmosphere$plainLeaves(ResourceManager manager, Block block) throws FileNotFoundException {
		return LeafPileTexture.plain(manager, RPUtils.findFirstBlockTextureLocation(manager, block));
	}

	@Redirect(method = "lambda$generateStaticAssetsOnStartup$3", remap = false, at = @At(value = "INVOKE", remap = false, target =
			"Lnet/mehvahdjukaar/moonlight/api/resources/RPUtils;findFirstBlockTextureLocation(Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/world/level/block/Block;Ljava/util/function/Predicate;)Lnet/minecraft/resources/ResourceLocation;"))
	private ResourceLocation creativeatmosphere$plainLeavesWhere(ResourceManager manager, Block block, Predicate<String> where)
			throws FileNotFoundException {
		return LeafPileTexture.plain(manager, RPUtils.findFirstBlockTextureLocation(manager, block, where));
	}
}
