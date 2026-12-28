// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeequipment.compat.client;

import com.SaintAlfonzo.creativeequipment.faraday.client.FaradayGloveClient;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.registries.ForgeRegistries;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotTypePreset;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;

/**
 * Alex's Mobs' Falconry Glove in the Curios hands slot, drawn on the arm opposite the main hand
 * (creative-compat-publish #40): the mod draws it only as a held item. Its model texture has the same 4x4x5 box layout as
 * the Faraday Gloves', so their model draws it. The slot's render toggle hides it. Only loaded with Curios.
 */
public final class FalconryGloveLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {

	private static final ResourceLocation ITEM = new ResourceLocation("alexsmobs", "falconry_glove");
	private static final ResourceLocation TEXTURE = new ResourceLocation("alexsmobs", "textures/item/falconry_glove_model.png");

	private final Item glove;

	private FalconryGloveLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent, Item glove) {
		super(parent);
		this.glove = glove;
	}

	/** MOD bus. */
	public static void addLayers(EntityRenderersEvent.AddLayers event) {
		if (!ForgeRegistries.ITEMS.containsKey(ITEM)) return;
		Item glove = ForgeRegistries.ITEMS.getValue(ITEM);
		for (String skin : event.getSkins()) {
			if (event.getSkin(skin) instanceof PlayerRenderer renderer) renderer.addLayer(new FalconryGloveLayer(renderer, glove));
		}
	}

	@Override
	public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player, float limbSwing,
			float limbSwingAmount, float partialTick, float ageInTicks, float headYaw, float headPitch) {
		if (player.isInvisible() || !worn(player)) return;
		FaradayGloveClient.draw(getParentModel(), player.getMainArm().getOpposite(), player, pose, buffers, light, TEXTURE);
	}

	private boolean worn(AbstractClientPlayer player) {
		ICurioStacksHandler hands = CuriosApi.getCuriosHelper().getCuriosHandler(player).resolve()
				.flatMap(h -> h.getStacksHandler(SlotTypePreset.HANDS.getIdentifier())).orElse(null);
		for (int i = 0; hands != null && i < hands.getSlots(); i++) {
			if (hands.getStacks().getStackInSlot(i).is(glove) && hands.getRenders().get(i)) return true;
		}
		return false;
	}
}
