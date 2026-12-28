// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.mobs.witchhat.client;

import com.SaintAlfonzo.creativeatmosphere.CreativeAtmosphere;
import com.SaintAlfonzo.creativeatmosphere.mobs.witchhat.WitchHatItem;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.renderers.geo.GeoArmorRenderer;

/** Client side of the witch hats: Witch Mobility's GeckoLib hat model on the head bone, one texture per variant. */
public final class WitchHatClient {
	private WitchHatClient() {}

	private static final ResourceLocation MODEL = new ResourceLocation(CreativeAtmosphere.MOD_ID, "geo/witch_hat.geo.json");
	private static final ResourceLocation ANIMATION = new ResourceLocation(CreativeAtmosphere.MOD_ID, "animations/witch_hat.animation.json");

	public static void register(IEventBus modBus) {
		modBus.addListener(WitchHatClient::addLayers);
	}

	private static void addLayers(EntityRenderersEvent.AddLayers e) {
		GeoArmorRenderer.registerArmorRenderer(WitchHatItem.class, Renderer::new);
	}

	static final class Model extends AnimatedGeoModel<WitchHatItem> {
		@Override
		public ResourceLocation getModelResource(WitchHatItem hat) {
			return MODEL;
		}

		@Override
		public ResourceLocation getTextureResource(WitchHatItem hat) {
			return new ResourceLocation(CreativeAtmosphere.MOD_ID, "textures/models/armor/" + hat.variant() + "_witch_hat.png");
		}

		@Override
		public ResourceLocation getAnimationResource(WitchHatItem hat) {
			return ANIMATION;
		}
	}

	static final class Renderer extends GeoArmorRenderer<WitchHatItem> {
		Renderer() {
			super(new Model());
			this.headBone = "armorHead";
		}
	}
}
