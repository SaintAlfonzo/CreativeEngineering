// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.create6;

import com.SaintAlfonzo.creativeengineering.create6.trainmap.TrainMapClient;
import com.simibubi.create.foundation.blockEntity.renderer.SmartBlockEntityRenderer;
import com.simibubi.create.foundation.item.ItemDescription;
import com.simibubi.create.foundation.item.TooltipHelper;
import com.simibubi.create.foundation.item.TooltipModifier;

import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/** Client side of the Create 6 parts. */
final class Create6Client {
	private Create6Client() {
	}

	static void register(IEventBus modBus) {
		modBus.addListener(Create6Client::onSetup);
		modBus.addListener(Create6Client::onRenderers);
		modBus.addListener(WrenchMenuKey::register);
		MinecraftForge.EVENT_BUS.addListener(WrenchMenuKey::onTick);
		TrainMapClient.register();
		if (ModList.get().isLoaded("dustrial_decor")) {
			modBus.addListener(CardboardStealthClient::registerOverlay);
			MinecraftForge.EVENT_BUS.register(CardboardStealthClient.class);
		}
	}

	private static void onSetup(FMLClientSetupEvent event) {
		event.enqueueWork(() -> {
			Block hatch = Create6Parts.ITEM_HATCH.get();
			ItemBlockRenderTypes.setRenderLayer(hatch, RenderType.cutoutMipped());
			TooltipModifier.REGISTRY.register(hatch.asItem(), new ItemDescription.Modifier(hatch.asItem(), TooltipHelper.Palette.STANDARD_CREATE));
		});
	}

	private static void onRenderers(EntityRenderersEvent.RegisterRenderers event) {
		event.registerBlockEntityRenderer(Create6Parts.ITEM_HATCH_ENTITY.get(), SmartBlockEntityRenderer::new);
	}
}
