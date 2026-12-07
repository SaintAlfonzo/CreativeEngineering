// SPDX-License-Identifier: GPL-3.0-only
// Derived from Room For Two 0.2.0 BedBlockMixin.java (Sir_Cow, MIT, see NOTICE-upstream-MIT.txt). Upstream made
// BedBlock.use read every bed as unoccupied, so a player joined any sleeper. Fork changes: the player joins only other
// players or their MCA partner; a bed with any other villager in it stays occupied, so vanilla kicks that villager out
// (room-for-two-fork #4, PFR-12). The click point is kept to pick the player's side of the bed (#3). A bed with two
// sleepers is full: the player gets vanilla's bed-occupied message and nobody is kicked out (#7, PFR-19).
package sircow.roomfortwo.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import sircow.roomfortwo.sleep.SleepPlanner;
import sircow.roomfortwo.util.BedOccupancyTracker;

@Mixin({BedBlock.class})
public class BedBlockMixin {
	@Inject(
		method = {"use(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/phys/BlockHitResult;)Lnet/minecraft/world/InteractionResult;"},
		at = {@At("HEAD")}
	)
	private void roomfortwo$rememberClick(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit,
		CallbackInfoReturnable<InteractionResult> cir) {
		if (!level.isClientSide()) {
			BedOccupancyTracker.rememberClick(player, hit.getLocation());
		}
	}

	// The OCCUPIED read (the fourth getValue in use). The head state is the receiver; the bed's head position is
	// worked out again from the clicked one.
	@Redirect(
		method = {"use(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/phys/BlockHitResult;)Lnet/minecraft/world/InteractionResult;"},
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/level/block/state/BlockState;getValue(Lnet/minecraft/world/level/block/state/properties/Property;)Ljava/lang/Comparable;",
			ordinal = 3
		)
	)
	private Comparable<?> roomfortwo$use(BlockState head, Property<?> property, BlockState clicked, Level level, BlockPos pos, Player player,
		InteractionHand hand, BlockHitResult hit) {
		if (!(level instanceof ServerLevel serverLevel) || !head.hasProperty(BedBlock.OCCUPIED)) {
			return false;
		}
		BlockPos headPos = clicked.is(head.getBlock()) && clicked.hasProperty(BedBlock.PART) && clicked.getValue(BedBlock.PART) != BedPart.HEAD
			? pos.relative(clicked.getValue(BedBlock.FACING))
			: pos;
		return SleepPlanner.blocksPlayer(serverLevel, head, headPos, player);
	}

	// A full bed (two sleepers, PFR-19) kicks nobody out: vanilla then shows the bed-occupied message.
	@Redirect(
		method = {"use(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/phys/BlockHitResult;)Lnet/minecraft/world/InteractionResult;"},
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/level/block/BedBlock;kickVillagerOutOfBed(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)Z"
		)
	)
	private boolean roomfortwo$kick(BedBlock bed, Level level, BlockPos headPos) {
		return !BedOccupancyTracker.isFull(level, headPos, -1) && this.kickVillagerOutOfBed(level, headPos);
	}

	@Shadow
	private boolean kickVillagerOutOfBed(Level level, BlockPos pos) {
		throw new AssertionError();
	}
}
