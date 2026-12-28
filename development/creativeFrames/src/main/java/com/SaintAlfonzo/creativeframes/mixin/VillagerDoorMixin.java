// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes.mixin;

import com.SaintAlfonzo.creativeframes.block.ShortFramedDoor;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.InteractWithDoor;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Villagers open and close the short framed door as they do other wooden doors; vanilla looks for its own door class only.
 * m_6735_ = start, m_23298_ = closeDoorsThatIHaveOpenedOrPassedThrough, m_23325_ = rememberDoorToClose,
 * m_23303_ = areOtherMobsComingThroughDoor, m_23307_ = isDoorTooFarAway.
 */
@Mixin(value = InteractWithDoor.class, remap = false)
public abstract class VillagerDoorMixin {

	@Shadow
	private void m_23325_(ServerLevel level, LivingEntity mob, BlockPos pos) {}

	@Shadow
	private static boolean m_23303_(ServerLevel level, LivingEntity mob, BlockPos pos) {
		throw new AssertionError();
	}

	@Shadow
	private static boolean m_23307_(ServerLevel level, LivingEntity mob, GlobalPos pos) {
		throw new AssertionError();
	}

	@Inject(method = "m_6735_", at = @At("HEAD"))
	private void creativeframes$open(ServerLevel level, LivingEntity mob, long time, CallbackInfo ci) {
		Path path = mob.getBrain().getMemory(MemoryModuleType.PATH).orElse(null);
		if (path == null || path.notStarted() || path.isDone()) return;
		for (Node node : new Node[]{path.getPreviousNode(), path.getNextNode()}) {
			if (node == null) continue;
			BlockPos pos = node.asBlockPos();
			BlockState state = level.getBlockState(pos);
			if (!(state.getBlock() instanceof ShortFramedDoor door) || door.iron()) continue;
			boolean opened = !state.getValue(ShortFramedDoor.OPEN);
			door.setOpen(mob, level, pos, state, true);
			if (opened || node == path.getPreviousNode()) m_23325_(level, mob, pos);
		}
	}

	@Inject(method = "m_23298_", at = @At("HEAD"))
	private static void creativeframes$close(ServerLevel level, LivingEntity mob, Node last, Node next, CallbackInfo ci) {
		Set<GlobalPos> doors = mob.getBrain().getMemory(MemoryModuleType.DOORS_TO_CLOSE).orElse(null);
		if (doors == null) return;
		doors.removeIf(door -> {
			BlockPos pos = door.pos();
			if (last != null && last.asBlockPos().equals(pos) || next != null && next.asBlockPos().equals(pos)) return false;
			if (m_23307_(level, mob, door)) return true;
			BlockState state = level.getBlockState(pos);
			if (!(state.getBlock() instanceof ShortFramedDoor block)) return false;
			if (!m_23303_(level, mob, pos)) block.setOpen(mob, level, pos, state, false);
			return true;
		});
	}
}
