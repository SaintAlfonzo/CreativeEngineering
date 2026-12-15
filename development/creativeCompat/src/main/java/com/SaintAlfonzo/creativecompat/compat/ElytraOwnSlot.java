// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.compat;

import java.util.List;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ElytraItem;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.SlotResult;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;

/**
 * Worn elytra and their Curios slot (creative-compat-publish #38, #39; mixin/ElytraSlotCanEquipMixin,
 * mixin/CustomizableElytraCanEquipMixin, mixin/CustomizableElytraRenderToggleMixin). Both elytra mods refuse a second
 * elytra by asking whether any is worn. Curios asks the same question again for the elytra already in the slot, when a
 * world loads and after every tag reload, so the elytra refused itself and went to the inventory. Only loaded with Curios.
 */
public final class ElytraOwnSlot {

	private ElytraOwnSlot() {
	}

	/** Whether the only elytra worn is the one in the slot being asked about. */
	public static boolean allows(SlotContext slot) {
		LivingEntity wearer = slot.entity();
		if (wearer == null || slot.cosmetic() || isElytra(wearer.getItemBySlot(EquipmentSlot.CHEST))) return false;
		List<SlotResult> worn = CuriosApi.getCuriosHelper().findCurios(wearer, ElytraOwnSlot::isElytra);
		if (worn.isEmpty()) return false;
		for (SlotResult w : worn) {
			if (w.slotContext().index() != slot.index() || !w.slotContext().identifier().equals(slot.identifier())) return false;
		}
		return true;
	}

	/** Whether the Curios slot holding this worn stack is shown (its eye button); true when the stack is in none. */
	public static boolean shown(LivingEntity wearer, ItemStack worn) {
		return CuriosApi.getCuriosHelper().findFirstCurio(wearer, s -> s == worn).map(found -> {
			SlotContext slot = found.slotContext();
			return CuriosApi.getCuriosHelper().getCuriosHandler(wearer).resolve()
					.flatMap(curios -> curios.getStacksHandler(slot.identifier()))
					.map(ICurioStacksHandler::getRenders)
					.map(renders -> slot.index() >= renders.size() || renders.get(slot.index())).orElse(true);
		}).orElse(true);
	}

	private static boolean isElytra(ItemStack stack) {
		return stack.getItem() instanceof ElytraItem;
	}
}
