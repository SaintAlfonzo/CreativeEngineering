// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeflesh.fth;

import com.SaintAlfonzo.creativeflesh.CreativeFlesh;
import net.mcreator.fleshthathates.entity.SCP6101Entity;
import net.mcreator.fleshthathates.entity.SCP6102Entity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Flesh Humanoid and Flesh Animal models (FTH plan 3.1, intake 17; test FTH-38). Upstream picks the Humanoid's model
 * with chained coin flips (about 9, 28, 38 and 25 %) and only in {@code finalizeSpawn}, so a mob added without it keeps
 * the invisible default texture. Here every spawn path ends uniform: the spawn procedure is replaced
 * ({@code FthHumanoidSpawnMixin}) and any Humanoid or Animal that joins a server level still on the default gets one.
 */
@Mod.EventBusSubscriber(modid = CreativeFlesh.MOD_ID)
public final class FthModels {

	private static final String DEFAULT_TEXTURE = "invisible_texture";

	private FthModels() {}

	/** One of {@code humanoid1} to {@code humanoid4}, each 25 %. */
	public static void pickHumanoid(SCP6101Entity humanoid) {
		// Vanilla methods through a vanilla-typed variable, so reobf maps them (memory srg-mixin-compile-gotchas).
		LivingEntity entity = humanoid;
		humanoid.setTexture("humanoid" + (1 + entity.getRandom().nextInt(4)));
	}

	/** One of {@code animal1}, {@code animal2}, each 50 % (as upstream). */
	public static void pickAnimal(SCP6102Entity animal) {
		LivingEntity entity = animal;
		animal.setTexture("animal" + (1 + entity.getRandom().nextInt(2)));
	}

	@SubscribeEvent
	public static void onJoin(EntityJoinLevelEvent event) {
		if (event.getLevel().isClientSide()) return;
		Entity entity = event.getEntity();
		if (entity instanceof SCP6101Entity humanoid && DEFAULT_TEXTURE.equals(humanoid.getTexture())) pickHumanoid(humanoid);
		else if (entity instanceof SCP6102Entity animal && DEFAULT_TEXTURE.equals(animal.getTexture())) pickAnimal(animal);
	}
}
