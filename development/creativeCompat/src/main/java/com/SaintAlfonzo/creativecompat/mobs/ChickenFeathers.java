// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mobs;

import com.SaintAlfonzo.creativecompat.CompatConfig;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraftforge.event.entity.living.LivingDropsEvent;

/**
 * A killed grown chicken pops its feathers out at the same moment, each in its own direction, with a soft poof (row
 * mob-and-block-tweaks #12, plan_scratchpad_1214.md R56). Replaces the loot table's 0 to 2 feathers by 2 to 4; every
 * other drop stays. Chicks drop nothing, as in vanilla. Config {@code [chickens]}.
 */
public final class ChickenFeathers {

	private ChickenFeathers() {}

	public static void onDrops(LivingDropsEvent event) {
		if (!(event.getEntity() instanceof Chicken chicken) || chicken.isBaby() || !CompatConfig.Chickens.on()) return;
		if (!(chicken.level instanceof ServerLevel level) || !level.getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)) return;
		RandomSource random = chicken.getRandom();
		int min = CompatConfig.CHICKENS.feathersMin.get();
		int count = Mth.nextInt(random, min, Math.max(min, CompatConfig.CHICKENS.feathersMax.get()))
				+ random.nextInt(event.getLootingLevel() + 1);
		event.getDrops().removeIf(drop -> drop.getItem().is(Items.FEATHER));
		if (count <= 0) return;
		double start = random.nextDouble() * Math.PI * 2;
		for (int i = 0; i < count; i++) {
			// evenly around the circle with a small offset, so no two take the same way
			double angle = start + (i + random.nextDouble() * 0.4) * Math.PI * 2 / count;
			double out = 0.14 + random.nextDouble() * 0.06;
			ItemEntity feather = new ItemEntity(level, chicken.getX(), chicken.getY(0.6), chicken.getZ(), new ItemStack(Items.FEATHER),
					Math.cos(angle) * out, 0.24 + random.nextDouble() * 0.08, Math.sin(angle) * out);
			feather.setDefaultPickUpDelay();
			event.getDrops().add(feather);
		}
		level.playSound(null, chicken.getX(), chicken.getY(), chicken.getZ(), SoundEvents.WOOL_BREAK, SoundSource.NEUTRAL, 0.9F, 1.5F);
	}
}
