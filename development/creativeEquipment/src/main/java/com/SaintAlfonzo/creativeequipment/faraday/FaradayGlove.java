// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeequipment.faraday;

import com.SaintAlfonzo.creativeequipment.CreativeEquipment;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import top.theillusivec4.curios.api.CuriosApi;

/** Faraday Gloves (TODO electrified-blocks #2): the Curios hands item that makes live blocks safe to mine and use. */
public final class FaradayGlove {

	private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, CreativeEquipment.NS);
	public static final RegistryObject<Item> ITEM = ITEMS.register("faraday_glove",
			() -> new Item(new Item.Properties().stacksTo(1).tab(CreativeModeTab.TAB_COMBAT)));
	/** Chestplates that act as the gloves. */
	private static final TagKey<Item> CHESTPLATE = TagKey.create(Registry.ITEM_REGISTRY, new ResourceLocation("creativecommon", "faraday_chestplate"));

	private FaradayGlove() {}

	public static void register(IEventBus modEventBus) {
		ITEMS.register(modEventBus);
	}

	/** True when gloves are drawn: worn in the hands slot and shown, or the chestplate's while that slot is empty. */
	public static boolean drawn(LivingEntity entity) {
		var hands = CuriosApi.getCuriosHelper().getCuriosHandler(entity).resolve().flatMap(h -> h.getStacksHandler("hands")).orElse(null);
		boolean empty = true;
		for (int i = 0; hands != null && i < hands.getStacks().getSlots(); i++) {
			var stack = hands.getStacks().getStackInSlot(i);
			if (stack.is(ITEM.get())) return hands.getRenders().get(i);
			empty &= stack.isEmpty();
		}
		return empty && entity.getItemBySlot(EquipmentSlot.CHEST).is(CHESTPLATE);
	}
}
