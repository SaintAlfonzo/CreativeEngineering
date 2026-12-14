// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeworldgen.mixin;

import com.SaintAlfonzo.creativeworldgen.worldgen.MiscSpawnTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.NaturalSpawner;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * The second vanilla MISC gate (mob-spawns #1, MS-28): NaturalSpawner#isValidSpawnPostitionForType (m_220421_) starts
 * with {@code if (type.getCategory() == MISC) return false}, so a MISC type a mob_spawns rule keeps in another category
 * (lone villagers; SpawnerDataMiscMixin keeps it from becoming a pig) is still never spawned. The first category read
 * in that method answers CREATURE for the types {@link MiscSpawnTypes#kept} lists; the later reads (despawn distance,
 * 128 for both MISC and CREATURE) and every other type are untouched.
 */
@Mixin(value = NaturalSpawner.class, remap = false)
public abstract class NaturalSpawnerMiscMixin {

	// m_20674_ = EntityType.getCategory (no refmap: SRG names, remap = false)
	@Redirect(method = "m_220421_",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/EntityType;m_20674_()Lnet/minecraft/world/entity/MobCategory;",
					ordinal = 0),
			remap = false)
	private static MobCategory creativeworldgen$keptMiscIsCreature(EntityType<?> type) {
		MobCategory category = type.getCategory();
		return category == MobCategory.MISC && MiscSpawnTypes.kept(type) ? MobCategory.CREATURE : category;
	}
}
