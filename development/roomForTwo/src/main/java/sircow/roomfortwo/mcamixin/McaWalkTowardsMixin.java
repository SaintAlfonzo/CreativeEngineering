// SPDX-License-Identifier: GPL-3.0-only
// Room For Two fork (row room-for-two-fork #5): MCA villagers walk to their HOME at night through MCA's
// ExtendedWalkTowardsTask (VillagerTasksMCA.getRestPackage); a villager in a couple walks to tonight's bed instead
// (SleepPlanner.home). MCA 7.5.20 ships its own method names (run) with SRG names for Minecraft's, hence remap = false
// and SRG targets: the bridge m_6735_ (Behavior.start) marks the villager, run reads the HOME memory
// (Brain.getMemory = m_21952_). Applied only with MCA loaded (compat/McaMixinPlugin).
package sircow.roomfortwo.mcamixin;

import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sircow.roomfortwo.sleep.SleepPlanner;

@Pseudo
@Mixin(targets = "forge.net.mca.entity.ai.brain.tasks.ExtendedWalkTowardsTask", remap = false)
public class McaWalkTowardsMixin {
	@Inject(method = "m_6735_(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LivingEntity;J)V", at = @At("HEAD"), remap = false)
	private void roomfortwo$markWalker(ServerLevel level, LivingEntity villager, long time, CallbackInfo ci) {
		SleepPlanner.walking = villager;
	}

	@Inject(method = "m_6735_(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LivingEntity;J)V", at = @At("RETURN"), remap = false)
	private void roomfortwo$clearWalker(ServerLevel level, LivingEntity villager, long time, CallbackInfo ci) {
		SleepPlanner.walking = null;
	}

	@Redirect(
		method = "run",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/entity/ai/Brain;m_21952_(Lnet/minecraft/world/entity/ai/memory/MemoryModuleType;)Ljava/util/Optional;",
			remap = false
		),
		remap = false
	)
	private Optional<?> roomfortwo$walkTo(Brain<?> brain, MemoryModuleType<?> type) {
		Optional<?> memory = brain.getMemory(type);
		LivingEntity villager = SleepPlanner.walking;
		if (type != MemoryModuleType.HOME || villager == null || !(villager.getLevel() instanceof ServerLevel level)) {
			return memory;
		}
		return SleepPlanner.home(level, villager, memory);
	}
}
