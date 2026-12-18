// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature;

import com.SaintAlfonzo.creativecompat.compat.VillagerClothes;
import com.SaintAlfonzo.creativecompat.villagers.VillagerHomes;
import com.SaintAlfonzo.creativecompat.villagers.VillagerInventoryMenus;
import forge.net.mca.entity.VillagerEntityMCA;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;

/**
 * Creative Compat's MCA villager clothing slots (mob-and-block-tweaks #11), kept in one class so that nothing else here
 * loads Compat or MCA classes. Only called when {@link VillagerOutfit#on} says both are loaded.
 */
public final class CompatClothes {

	private CompatClothes() {
	}

	/** The villager inventory screen shows the temperature level a reading last found (1 freezing to 7 burning). */
	public static void hook() {
		VillagerClothes.temperature = e -> e instanceof Mob mob ? MobTemperature.lastLevel(mob).ordinal() + 1 : 0;
	}

	static boolean has(LivingEntity entity) {
		return VillagerClothes.has(entity);
	}

	static ItemStack get(LivingEntity entity, EquipmentSlot slot) {
		return VillagerClothes.clothing(entity, slot);
	}

	static void set(LivingEntity entity, EquipmentSlot slot, ItemStack stack) {
		VillagerClothes.setClothing(entity, slot, stack);
	}

	@Nullable
	static SimpleContainer storage(LivingEntity entity) {
		return VillagerClothes.storage(entity);
	}

	static List<Container> homeChests(LivingEntity entity) {
		return entity instanceof VillagerEntityMCA v ? VillagerHomes.chests(v) : List.of();
	}

	/** A player has the villager's inventory open: hands off its clothes. */
	static boolean inUse(LivingEntity entity) {
		return VillagerInventoryMenus.inUse(entity, null);
	}
}
