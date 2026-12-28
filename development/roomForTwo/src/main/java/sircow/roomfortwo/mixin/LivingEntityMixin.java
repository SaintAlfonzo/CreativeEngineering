// SPDX-License-Identifier: GPL-3.0-only
// Derived from Room For Two 0.2.0 LivingEntityMixin.java (Sir_Cow, MIT, see NOTICE-upstream-MIT.txt), recovered from
// the release jar. Fork changes (room-for-two-fork #3): a player's side comes from where they clicked the bed
// (BedOccupancyTracker.entryPoint); a bed someone still sleeps in stays occupied when the other sleeper gets up; a third sleeper
// is refused (#7, PFR-19).
package sircow.roomfortwo.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sircow.roomfortwo.SleepDebug;
import sircow.roomfortwo.util.BedOccupancyTracker;

@Mixin({LivingEntity.class})
public class LivingEntityMixin {
	@Unique
	private Vec3 roomfortwo$preSleepPos;
	@Unique
	private BlockPos roomfortwo$leftBed;

	@Inject(
		method = {"startSleeping"},
		at = {@At("HEAD")}
	)
	private void roomfortwo$onStartSleepingHead(BlockPos pos, CallbackInfo ci) {
		LivingEntity self = (LivingEntity)(Object)this;
		this.roomfortwo$preSleepPos = self.position();
	}

	@Inject(
		method = {"startSleeping"},
		at = {@At("TAIL")}
	)
	private void roomfortwo$onStartSleepingTail(BlockPos pos, CallbackInfo ci) {
		LivingEntity self = (LivingEntity)(Object)this;
		if (!self.getLevel().isClientSide() && self.getLevel() instanceof ServerLevel serverLevel) {
			Vec3 entry = BedOccupancyTracker.entryPoint(self, this.roomfortwo$preSleepPos);
			this.roomfortwo$preSleepPos = null;
			boolean entered = BedOccupancyTracker.updateBedOccupancy(serverLevel, pos, -1, self.getId(), entry);
			SleepDebug.start(self, pos, BedOccupancyTracker.getSlot(self), entered);
			if (!entered) {
				// a third sleeper that got past the bed rules (a command or another mod): refused, gets up (PFR-19)
				self.stopSleeping();
			}
		}
	}

	@Inject(
		method = {"stopSleeping"},
		at = {@At("HEAD")}
	)
	private void roomfortwo$onStopSleeping(CallbackInfo ci) {
		LivingEntity self = (LivingEntity)(Object)this;
		SleepDebug.stop(self);
		this.roomfortwo$leftBed = null;
		if (!self.getLevel().isClientSide() && self.getLevel() instanceof ServerLevel serverLevel) {
			self.getSleepingPos().ifPresent(pos -> {
				this.roomfortwo$leftBed = pos;
				BedOccupancyTracker.updateBedOccupancy(serverLevel, pos, self.getId(), -1, null);
			});
		}
	}

	@Inject(
		method = {"stopSleeping"},
		at = {@At("TAIL")}
	)
	private void roomfortwo$keepBedOccupied(CallbackInfo ci) {
		LivingEntity self = (LivingEntity)(Object)this;
		if (this.roomfortwo$leftBed != null && self.getLevel() instanceof ServerLevel serverLevel) {
			BedOccupancyTracker.keepOccupied(serverLevel, this.roomfortwo$leftBed, self.getId());
		}
		this.roomfortwo$leftBed = null;
	}
}
