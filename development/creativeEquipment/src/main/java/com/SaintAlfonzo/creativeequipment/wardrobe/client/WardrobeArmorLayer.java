// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeequipment.wardrobe.client;

import com.SaintAlfonzo.creativeequipment.wardrobe.WardrobeWear;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.registries.ForgeRegistries;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.CuriosRendererRegistry;
import top.theillusivec4.curios.api.client.ICurioRenderer;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

/**
 * Draws a Wardrobe item worn in an armor slot (the aprons and the chiton in the chest slot, wardrobe/WardrobeWear;
 * temperature #101) with Wardrobe's own Curios renderer, as if it sat in the Curios body slot. HumanoidArmorLayer draws
 * only ArmorItems, so these need their own layer. Added to the player skins and to every living renderer with a
 * humanoid model, which covers MCA villagers (a player model), zombies, skeletons and armor stands. Only loaded with
 * Curios and Wardrobe.
 */
public final class WardrobeArmorLayer<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {

	private static final EquipmentSlot[] SLOTS = {EquipmentSlot.CHEST, EquipmentSlot.LEGS};

	private final RenderLayerParent<T, M> parent;

	private WardrobeArmorLayer(RenderLayerParent<T, M> parent) {
		super(parent);
		this.parent = parent;
	}

	@Override
	public void render(PoseStack pose, MultiBufferSource buffers, int light, T entity, float limbSwing,
			float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
		if (entity.isInvisible()) return;
		for (EquipmentSlot slot : SLOTS) {
			ItemStack stack = entity.getItemBySlot(slot);
			if (stack.isEmpty() || WardrobeWear.armorSlot(stack) != slot) continue;
			ICurioRenderer renderer = CuriosRendererRegistry.getRenderer(stack.getItem()).orElse(null);
			if (renderer == null) continue;
			pose.pushPose();
			renderer.render(stack, new SlotContext(WardrobeWear.CURIOS_SLOT, entity, 0, false, true), pose, parent, buffers,
					light, limbSwing, limbSwingAmount, partialTick, ageInTicks, netHeadYaw, headPitch);
			pose.popPose();
		}
	}

	/** MOD bus, EntityRenderersEvent.AddLayers. */
	@SuppressWarnings({"rawtypes", "unchecked"})
	public static void addLayers(EntityRenderersEvent.AddLayers event) {
		Set<LivingEntityRenderer> done = Collections.newSetFromMap(new IdentityHashMap<>());
		for (String skin : event.getSkins()) {
			LivingEntityRenderer renderer = event.getSkin(skin);
			if (renderer != null && done.add(renderer)) renderer.addLayer(new WardrobeArmorLayer(renderer));
		}
		for (EntityType<?> type : ForgeRegistries.ENTITY_TYPES) {
			EntityRenderer<?> found;
			try {
				found = event.getRenderer((EntityType) type);
			} catch (ClassCastException notLiving) {
				continue;
			}
			if (found instanceof LivingEntityRenderer renderer && renderer.getModel() instanceof HumanoidModel
					&& done.add(renderer))
				renderer.addLayer(new WardrobeArmorLayer(renderer));
		}
	}
}
