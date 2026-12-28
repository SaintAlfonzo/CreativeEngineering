// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.client;

import com.SaintAlfonzo.creativecompat.compat.CosmeticFit;
import com.SaintAlfonzo.creativecompat.compat.HookFaults;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.CuriosRendererRegistry;
import top.theillusivec4.curios.api.client.ICurioRenderer;

/**
 * Draws a cosmetic Curios item in an armor place (compat/CosmeticFit) with its own Curios renderer, on players (Cosmetic
 * Armor Reworked puts its items in the armor slots while a player is drawn) and armor stands. An item in the head place
 * with no Curios renderer (Simple Hats) is drawn by vanilla's head layer; one that has a renderer is kept from it by
 * mixin/CustomHeadCosmeticMixin. Only loaded with Curios.
 */
public final class CosmeticFitLayer<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {

	private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

	private final RenderLayerParent<T, M> parent;

	private CosmeticFitLayer(RenderLayerParent<T, M> parent) {
		super(parent);
		this.parent = parent;
	}

	private static ICurioRenderer renderer(ItemStack stack, EquipmentSlot slot) {
		return CosmeticFit.fits(stack, slot) ? CuriosRendererRegistry.getRenderer(stack.getItem()).orElse(null) : null;
	}

	/** Whether this layer draws the item in the head place, so vanilla's head layer must not. */
	public static boolean drawsHead(LivingEntity entity, ItemStack stack) {
		return (entity instanceof Player || entity instanceof ArmorStand) && renderer(stack, EquipmentSlot.HEAD) != null;
	}

	@Override
	public void render(PoseStack pose, MultiBufferSource buffers, int light, T entity, float limbSwing,
			float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
		if (entity.isInvisible()) return;
		for (EquipmentSlot slot : SLOTS) {
			ItemStack stack = entity.getItemBySlot(slot);
			ICurioRenderer renderer = renderer(stack, slot);
			if (renderer == null) continue;
			pose.pushPose();
			try {
				renderer.render(stack, new SlotContext(slot == EquipmentSlot.HEAD ? "head" : "body", entity, 0, true, true), pose,
						parent, buffers, light, limbSwing, limbSwingAmount, partialTick, ageInTicks, netHeadYaw, headPitch);
			} catch (RuntimeException e) {
				HookFaults.once("drawing a cosmetic Curios item in an armor slot", e);
			}
			pose.popPose();
		}
	}

	public static void register(IEventBus modBus) {
		modBus.addListener(EventPriority.NORMAL, false, EntityRenderersEvent.AddLayers.class, event -> addLayers(event));
	}

	@SuppressWarnings({"rawtypes", "unchecked"})
	private static void addLayers(EntityRenderersEvent.AddLayers event) {
		for (String skin : event.getSkins()) {
			LivingEntityRenderer renderer = event.getSkin(skin);
			if (renderer != null) renderer.addLayer(new CosmeticFitLayer(renderer));
		}
		LivingEntityRenderer stand = event.getRenderer(EntityType.ARMOR_STAND);
		if (stand != null) stand.addLayer(new CosmeticFitLayer(stand));
	}
}
