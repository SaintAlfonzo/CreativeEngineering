// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeflesh.mob;

import com.SaintAlfonzo.creativeflesh.CFConfig;
import com.SaintAlfonzo.creativeflesh.CreativeFlesh;
import com.SaintAlfonzo.creativeflesh.incubator.IncubatorPool;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Flesh mob type behavior on the Forge bus (plan_flesh_that_hates.md 3.2, R4):
 *
 * <ul>
 *   <li>fire damage ({@code DamageSource.isFire()}: in fire, on fire, lava, hot floor, fireballs) to a flesh mob x
 *   {@code fireMultiplier} (upstream's own extra burn damage is canceled, {@code FthNoExtraFireMixin});</li>
 *   <li>on joining a level: path malus for fire and lava and the {@link AvoidHazardGoal} at priority 0, the Drifter
 *   included; and the {@link InvestigateGoal} at priority 1 (it runs only without a target), not for incubators.</li>
 * </ul>
 */
@Mod.EventBusSubscriber(modid = CreativeFlesh.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class FleshMobEvents {

	private FleshMobEvents() {}

	@SubscribeEvent(priority = EventPriority.HIGH)
	public static void onHurt(LivingHurtEvent event) {
		if (!event.getSource().isFire() || !FleshMobs.isFlesh(event.getEntity())) return;
		event.setAmount((float) (event.getAmount() * CFConfig.FLESH_MOBS.fireMultiplier.get()));
	}

	@SubscribeEvent
	public static void onJoin(EntityJoinLevelEvent event) {
		if (event.getLevel().isClientSide() || !(event.getEntity() instanceof PathfinderMob mob)) return;
		if (!FleshMobs.isFleshType(mob.getType())) return;
		CFConfig.FleshMobs cfg = CFConfig.FLESH_MOBS;
		mob.setPathfindingMalus(BlockPathTypes.DAMAGE_FIRE, cfg.malusDamageFire.get().floatValue());
		mob.setPathfindingMalus(BlockPathTypes.DANGER_FIRE, cfg.malusDangerFire.get().floatValue());
		mob.setPathfindingMalus(BlockPathTypes.LAVA, cfg.malusLava.get().floatValue());
		if (cfg.hazardAvoidance.get() && !has(mob, AvoidHazardGoal.class)) mob.goalSelector.addGoal(0, new AvoidHazardGoal(mob));
		if (!IncubatorPool.isIncubator(mob.getType()) && !has(mob, InvestigateGoal.class)) {
			mob.goalSelector.addGoal(1, new InvestigateGoal(mob));
		}
	}

	private static boolean has(PathfinderMob mob, Class<? extends Goal> goal) {
		return mob.goalSelector.getAvailableGoals().stream().anyMatch(w -> goal.isInstance(w.getGoal()));
	}
}
