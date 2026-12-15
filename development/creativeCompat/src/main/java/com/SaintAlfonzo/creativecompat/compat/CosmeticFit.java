// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.compat;

import com.SaintAlfonzo.creativecompat.CreativeCompat;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.ModList;
import top.theillusivec4.curios.api.CuriosApi;

import java.util.Set;

/**
 * Cosmetic Curios items (#creativecompat:cosmetic_curios) in Cosmetic Armor Reworked's cosmetic slots and on armor stands,
 * never in the real armor slots (creative-compat-publish #55, gameplay/misc #14; owner, 2026-12-14). The place follows
 * the item's Curios types ({@link CosmeticFitRules}); client/CosmeticFitLayer draws it.
 */
public final class CosmeticFit {

	public static final TagKey<Item> COSMETIC = TagKey.create(Registry.ITEM_REGISTRY,
			new ResourceLocation(CreativeCompat.MOD_ID, "cosmetic_curios"));
	private static final boolean CURIOS = ModList.get().isLoaded("curios");

	private CosmeticFit() {
	}

	/** A cosmetic Curios item with no armor slot of its own (Creative Equipment gives the aprons one). */
	private static boolean cosmetic(ItemStack stack) {
		return CURIOS && !stack.isEmpty() && stack.is(COSMETIC)
				&& Mob.getEquipmentSlotForItem(stack).getType() != EquipmentSlot.Type.ARMOR;
	}

	public static boolean fits(ItemStack stack, EquipmentSlot slot) {
		return slot.getType() == EquipmentSlot.Type.ARMOR && cosmetic(stack)
				&& CosmeticFitRules.fits(Curios.types(stack), slot.getIndex());
	}

	/** The armor place of {@code stack} on an armor stand, or null when it is no cosmetic Curios item. */
	public static EquipmentSlot standSlot(LivingEntity stand, ItemStack stack) {
		if (!cosmetic(stack)) return null;
		boolean[] taken = new boolean[4];
		for (EquipmentSlot slot : EquipmentSlot.values()) {
			if (slot.getType() == EquipmentSlot.Type.ARMOR) taken[slot.getIndex()] = stand.hasItemInSlot(slot);
		}
		int place = CosmeticFitRules.place(Curios.types(stack), taken);
		return place < 0 ? null : EquipmentSlot.byTypeAndIndex(EquipmentSlot.Type.ARMOR, place);
	}

	/** Loaded only with Curios. */
	private static final class Curios {
		static Set<String> types(ItemStack stack) {
			return CuriosApi.getCuriosHelper().getCurioTags(stack.getItem());
		}
	}
}
