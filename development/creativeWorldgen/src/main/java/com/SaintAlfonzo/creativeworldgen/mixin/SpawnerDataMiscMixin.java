// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeworldgen.mixin;

import com.SaintAlfonzo.creativeworldgen.worldgen.MiscSpawnTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.MobSpawnSettings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Vanilla's SpawnerData constructor swaps a MISC-category type for a pig ({@code type.getCategory() == MISC ? PIG
 * : type}). A mob_spawns rule that spawns a MISC mob in another category (lone villagers, owner ruling R1,
 * plan_scratch_fixes_r1126q.md B3) keeps its type: the category read inside the constructor answers CREATURE for
 * the types {@link MiscSpawnTypes#kept} lists. Every other type, and every other call, is untouched.
 */
@Mixin(value = MobSpawnSettings.SpawnerData.class, remap = false)
public abstract class SpawnerDataMiscMixin {

	// m_20674_ = EntityType.getCategory (no refmap: SRG names, remap = false)
	@Redirect(method = "<init>(Lnet/minecraft/world/entity/EntityType;Lnet/minecraft/util/random/Weight;II)V",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/EntityType;m_20674_()Lnet/minecraft/world/entity/MobCategory;"),
			remap = false)
	private MobCategory creativeworldgen$keepMiscType(EntityType<?> type) {
		MobCategory category = type.getCategory();
		return category == MobCategory.MISC && MiscSpawnTypes.kept(type) ? MobCategory.CREATURE : category;
	}
}
