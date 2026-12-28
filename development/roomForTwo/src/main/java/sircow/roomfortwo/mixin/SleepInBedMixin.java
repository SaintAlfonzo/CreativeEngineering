// SPDX-License-Identifier: GPL-3.0-only
// Room For Two fork (rows room-for-two-fork #4, #5): vanilla's SleepInBed behavior (villagers, MCA's included) reads
// the HOME memory as the bed; a villager in a couple reads tonight's bed instead (SleepPlanner.home), and may lie down
// in an occupied bed when its one sleeper is its partner (SleepPlanner.blocksVillager). Without MCA both are vanilla.
package sircow.roomfortwo.mixin;

import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.behavior.SleepInBed;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import sircow.roomfortwo.sleep.SleepPlanner;

@Mixin({SleepInBed.class})
public class SleepInBedMixin {
	private static final String GET_MEMORY = "Lnet/minecraft/world/entity/ai/Brain;getMemory(Lnet/minecraft/world/entity/ai/memory/MemoryModuleType;)Ljava/util/Optional;";

	@Redirect(method = {"checkExtraStartConditions"}, at = @At(value = "INVOKE", target = GET_MEMORY))
	private Optional<?> roomfortwo$startBed(Brain<?> brain, MemoryModuleType<?> type, ServerLevel level, LivingEntity entity) {
		return roomfortwo$bed(brain, type, level, entity);
	}

	@Redirect(method = {"canStillUse", "start"}, at = @At(value = "INVOKE", target = GET_MEMORY))
	private Optional<?> roomfortwo$sleepBed(Brain<?> brain, MemoryModuleType<?> type, ServerLevel level, LivingEntity entity, long time) {
		return roomfortwo$bed(brain, type, level, entity);
	}

	private static Optional<?> roomfortwo$bed(Brain<?> brain, MemoryModuleType<?> type, ServerLevel level, LivingEntity entity) {
		Optional<?> memory = brain.getMemory(type);
		return type == MemoryModuleType.HOME ? SleepPlanner.home(level, entity, memory) : memory;
	}

	@Redirect(
		method = {"checkExtraStartConditions"},
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/level/block/state/BlockState;getValue(Lnet/minecraft/world/level/block/state/properties/Property;)Ljava/lang/Comparable;"
		)
	)
	private Comparable<?> roomfortwo$occupied(BlockState state, Property<?> property, ServerLevel level, LivingEntity entity) {
		Optional<?> bed = roomfortwo$bed(entity.getBrain(), MemoryModuleType.HOME, level, entity);
		if (bed.isEmpty()) {
			return state.getValue(property);
		}
		return SleepPlanner.blocksVillager(level, state, ((net.minecraft.core.GlobalPos)bed.get()).pos(), entity);
	}
}
