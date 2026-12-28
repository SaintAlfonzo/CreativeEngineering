// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.client;

import com.SaintAlfonzo.creativecompat.compat.VillagerClothes;
import com.mojang.blaze3d.vertex.PoseStack;
import forge.net.mca.client.render.VillagerLikeEntityMCARenderer;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Draws an MCA villager's clothing slots ({@link VillagerClothes}, mob-and-block-tweaks #11): while the villager is drawn,
 * each empty armor slot shows its clothing piece, so every layer draws it as before the slots were split. Where armor and
 * clothing meet, only the armor is drawn, except an apron, vest or chiton (no armor item: its own shape, drawn by
 * Creative Equipment's Wardrobe layer), which a layer right after the armor layer puts in for the layers that follow.
 */
public final class VillagerClothesRender {

	private static final Map<LivingEntity, ItemStack[]> SHOWN = new IdentityHashMap<>();
	private static final EquipmentSlot[] OVER_ARMOR = {EquipmentSlot.CHEST, EquipmentSlot.LEGS};

	private VillagerClothesRender() {
	}

	public static void register(IEventBus modEventBus) {
		modEventBus.addListener(VillagerClothesRender::onAddLayers);
		// last, so that no later listener cancels the draw (which would skip Post) after the swap
		MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, false, RenderLivingEvent.Pre.class, VillagerClothesRender::onPre);
		MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGHEST, true, RenderLivingEvent.Post.class, VillagerClothesRender::onPost);
	}

	/** From the sync message. */
	public static void receive(int entityId, List<ItemStack> stacks) {
		var level = Minecraft.getInstance().level;
		Entity entity = level == null ? null : level.getEntity(entityId);
		if (entity instanceof LivingEntity living && VillagerClothes.has(living)) VillagerClothes.apply(living, stacks);
	}

	private static void onPre(RenderLivingEvent.Pre<?, ?> event) {
		LivingEntity entity = event.getEntity();
		restore(entity);
		if (!VillagerClothes.has(entity) || !(entity.getArmorSlots() instanceof List<ItemStack> armor) || armor.size() < 4) return;
		SimpleContainer clothes = VillagerClothes.clothes(entity);
		if (clothes.isEmpty()) return;
		ItemStack[] kept = new ItemStack[armor.size()];
		for (int i = 0; i < kept.length; i++) kept[i] = armor.get(i);
		for (EquipmentSlot slot : VillagerClothes.SLOTS) {
			ItemStack piece = clothes.getItem(VillagerClothes.index(slot));
			if (kept[slot.getIndex()].isEmpty() && !piece.isEmpty()) armor.set(slot.getIndex(), piece);
		}
		SHOWN.put(entity, kept);
	}

	private static void onPost(RenderLivingEvent.Post<?, ?> event) {
		restore(event.getEntity());
	}

	private static void restore(LivingEntity entity) {
		ItemStack[] kept = SHOWN.remove(entity);
		if (kept == null || !(entity.getArmorSlots() instanceof List<ItemStack> armor)) return;
		for (int i = 0; i < kept.length && i < armor.size(); i++) armor.set(i, kept[i]);
	}

	/** After the armor layer: aprons and the like under armor, for the layers that follow. */
	private static <T extends LivingEntity, M extends net.minecraft.client.model.EntityModel<T>> RenderLayer<T, M> overArmor(RenderLayerParent<T, M> parent) {
		return new RenderLayer<>(parent) {
			@Override
			public void render(PoseStack pose, MultiBufferSource buffers, int light, T entity, float limbSwing, float limbSwingAmount,
					float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
				ItemStack[] kept = SHOWN.get(entity);
				if (kept == null || !(entity.getArmorSlots() instanceof List<ItemStack> armor)) return;
				SimpleContainer clothes = VillagerClothes.clothes(entity);
				for (EquipmentSlot slot : OVER_ARMOR) {
					ItemStack piece = clothes.getItem(VillagerClothes.index(slot));
					if (!kept[slot.getIndex()].isEmpty() && !piece.isEmpty() && !(piece.getItem() instanceof ArmorItem)) {
						armor.set(slot.getIndex(), piece);
					}
				}
			}
		};
	}

	/** MOD bus: the layer goes in right after the armor layer of each MCA villager renderer. */
	@SuppressWarnings({"rawtypes", "unchecked"})
	private static void onAddLayers(EntityRenderersEvent.AddLayers event) {
		java.util.Set<Object> done = java.util.Collections.newSetFromMap(new IdentityHashMap<>());
		for (EntityType<?> type : ForgeRegistries.ENTITY_TYPES) {
			EntityRenderer<?> found;
			try {
				found = event.getRenderer((EntityType) type);
			} catch (ClassCastException notLiving) {
				continue;
			}
			if (!(found instanceof VillagerLikeEntityMCARenderer<?> renderer) || !done.add(renderer)) continue;
			List<RenderLayer> layers = ObfuscationReflectionHelper.getPrivateValue(LivingEntityRenderer.class, (LivingEntityRenderer) renderer, "f_115291_");
			if (layers == null) continue;
			int at = 0;
			for (int i = 0; i < layers.size(); i++) if (layers.get(i) instanceof HumanoidArmorLayer) at = i + 1;
			layers.add(at, overArmor((RenderLayerParent) renderer));
		}
	}
}
