// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeflesh.mixin.fth;

import net.mcreator.fleshthathates.procedures.BigSCP6106EntityDiesProcedure;
import net.mcreator.fleshthathates.procedures.BigSCP6106OnEntityTickUpdateProcedure;
import net.mcreator.fleshthathates.procedures.FleshPlayerFinishesUsingItemProcedure;
import net.mcreator.fleshthathates.procedures.InfectedPillagerEntityDiesProcedure;
import net.mcreator.fleshthathates.procedures.InfectedPillagerOnInitialEntitySpawnProcedure;
import net.mcreator.fleshthathates.procedures.InfectedPillagerThisEntityKillsAnotherOneProcedure;
import net.mcreator.fleshthathates.procedures.MobDiesWithInfectionProcedure;
import net.mcreator.fleshthathates.procedures.PlayerScrapsLogsProcedure;
import net.mcreator.fleshthathates.procedures.SCP61011EntityDiesProcedure;
import net.mcreator.fleshthathates.procedures.SCP6101EntityDiesProcedure;
import net.mcreator.fleshthathates.procedures.SCP6101ThisEntityKillsAnotherOneProcedure;
import net.mcreator.fleshthathates.procedures.SCP6102EntityDiesProcedure;
import net.mcreator.fleshthathates.procedures.SCP6103EntityDiesProcedure;
import net.mcreator.fleshthathates.procedures.SCP6105EntityDiesProcedure;
import net.mcreator.fleshthathates.procedures.SCP6105PlayerCollidesWithThisEntityProcedure;
import net.mcreator.fleshthathates.procedures.SCP6107EntityDiesProcedure;
import net.mcreator.fleshthathates.procedures.SCP6108EntityDiesProcedure;
import net.mcreator.fleshthathates.procedures.SmallSCP6106EntityDiesProcedure;
import net.mcreator.fleshthathates.procedures.SmallSCP6106OnEntityTickUpdateProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Flesh That Hates procedures that never run (plan_creative_flesh.md D2, FTH plan 3.3). Each names a left-out id (Flesh
 * Infection, Call of the Hive, the Bulwark, the Spawner, a flesh block) or does what the pack removes:
 *
 * <ul>
 *   <li>Every death procedure: Flesh item drops (loot tables later, plan section 5), small incubators hatching from
 *   corpses (S7), Call of the Hive on the killer.</li>
 *   <li>Both kill procedures: the kill conversions (S5; the Visceral Heap's own come with FTH plan section 4) and the
 *   Flesh Humanoid's fourth-kill evolution.</li>
 *   <li>Both incubator tick procedures: block conversion under them (S3), pack spawns through the Spawner, the
 *   48000-tick growth into a Big Incubator, the burning explosion and the extra fire damage per tick (FTH plan section
 *   5 replaces incubators).</li>
 *   <li>Infection on eating Flesh and on infected deaths (S6); Call of the Hive when a Snatcher touches a player.</li>
 *   <li>The axe "cure" on flesh logs (right-click on any block read a left-out block every time).</li>
 *   <li>The Flesh Pillager's spawn check: it discarded mobs in light, before day 3 or with an incubator within 9999
 *   blocks (report B2), which would also remove incubator-made Pillagers.</li>
 * </ul>
 */
@Mixin(value = {
		BigSCP6106EntityDiesProcedure.class, InfectedPillagerEntityDiesProcedure.class, SCP61011EntityDiesProcedure.class,
		SCP6101EntityDiesProcedure.class, SCP6102EntityDiesProcedure.class, SCP6103EntityDiesProcedure.class,
		SCP6105EntityDiesProcedure.class, SCP6107EntityDiesProcedure.class, SCP6108EntityDiesProcedure.class,
		SmallSCP6106EntityDiesProcedure.class,
		InfectedPillagerThisEntityKillsAnotherOneProcedure.class, SCP6101ThisEntityKillsAnotherOneProcedure.class,
		SmallSCP6106OnEntityTickUpdateProcedure.class, BigSCP6106OnEntityTickUpdateProcedure.class,
		FleshPlayerFinishesUsingItemProcedure.class, MobDiesWithInfectionProcedure.class,
		SCP6105PlayerCollidesWithThisEntityProcedure.class, PlayerScrapsLogsProcedure.class,
		InfectedPillagerOnInitialEntitySpawnProcedure.class
}, remap = false)
public abstract class FthCancelProceduresMixin {

	// "execute*": MobDiesWithInfectionProcedure and PlayerScrapsLogsProcedure have a public execute(...) wrapper first
	// and a private execute(Event, ...) that their event handler calls; a name-only selector would cancel only the
	// wrapper (Mixin 0.8.5 takes the first match), so the event path kept running. The wildcard cancels both.
	@Inject(method = "execute*", at = @At("HEAD"), cancellable = true, require = 1)
	private static void creativeflesh$off(CallbackInfo ci) {
		ci.cancel();
	}
}
