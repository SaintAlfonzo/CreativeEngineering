// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature;

import com.SaintAlfonzo.creativeatmosphere.AtmosphereConfig;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.Stray;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingSpawnEvent;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * 5% of naturally spawned strays hold the pack icicle instead of a bow (CS-82, CS-89, row {@code temperature #85};
 * plan_cold_sweat.md 11.5). The natural spawn check marks the stray; when it joins the level (after its bow was handed
 * out) the mark is rolled once and removed. Config {@code [temperature.mobs] strayIcicleChance}, {@code strayIcicleItem}.
 */
public final class StrayIcicles {
	private StrayIcicles() {}

	private static final String MARK = "creativeatmosphere:natural_stray";

	/** Forge bus: mark strays that pass a natural spawn check. */
	public static void onCheckSpawn(LivingSpawnEvent.CheckSpawn event) {
		if (event.getSpawnReason() == MobSpawnType.NATURAL && event.getEntity() instanceof Stray stray) {
			stray.getPersistentData().putBoolean(MARK, true);
		}
	}

	/** Forge bus: a marked stray rolls the icicle once. */
	public static void onJoin(EntityJoinLevelEvent event) {
		if (event.getLevel().isClientSide() || !(event.getEntity() instanceof Stray stray)) return;
		if (!stray.getPersistentData().getBoolean(MARK)) return;
		stray.getPersistentData().remove(MARK);
		double chance;
		String itemId;
		try {
			chance = AtmosphereConfig.TEMPERATURE.mobs.strayIcicleChance.get();
			itemId = AtmosphereConfig.TEMPERATURE.mobs.strayIcicleItem.get();
		} catch (IllegalStateException notLoaded) {
			return;
		}
		if (stray.getRandom().nextDouble() >= chance) return;
		ResourceLocation id = ResourceLocation.tryParse(itemId);
		var item = id == null ? null : ForgeRegistries.ITEMS.getValue(id);
		if (item == null || item == Items.AIR) return;
		stray.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(item));
		stray.reassessWeaponGoal();
	}
}
