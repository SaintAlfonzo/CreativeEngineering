// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes.block;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import xfacthd.framedblocks.api.block.IFramedBlock;

/** What framed metal doors and trapdoors share: clicks, signals and timers. */
public interface MetalFrame extends IFramedBlock {

	BooleanProperty OPEN = BlockStateProperties.OPEN;
	BooleanProperty POWERED = BlockStateProperties.POWERED;

	Metal metal();

	/** The position whose block entity holds the lock and counts the clicks. */
	BlockPos lockPos(BlockState state, BlockPos pos);

	boolean hasSignal(BlockState state, Level level, BlockPos pos);

	/** Sets the state and tells the rest of the block, as the vanilla block does. */
	void change(Level level, BlockPos pos, BlockState state);

	void playMove(Player player, Level level, BlockPos pos, boolean open);

	/** Name of the block in the lock messages of Supplementaries. */
	String lockName();

	default InteractionResult click(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		InteractionResult frame = handleUse(state, level, pos, player, hand, hit);
		if (frame.consumesAction()) return frame;
		boolean powered = state.getValue(POWERED);
		switch (metal()) {
			case GOLD, TOOTH -> {
				if (powered) return InteractionResult.PASS;
			}
			case SILVER -> {
				if (!powered) return InteractionResult.PASS;
			}
			case LEAD, NETHERITE -> {
				// Only the server knows the clicks and the key, so it alone moves the door
				if (level.isClientSide) return InteractionResult.SUCCESS;
				BlockPos lock = lockPos(state, pos);
				if (level.getBlockEntity(lock) instanceof FrameTile tile) {
					if (metal() == Metal.NETHERITE) {
						if (!KeyLock.opens(tile, player, hand, lockName())) return InteractionResult.CONSUME;
					} else if (++tile.clicks < 3) {
						level.playSound(null, pos, SoundEvents.NETHERITE_BLOCK_STEP, SoundSource.BLOCKS, 1, 1);
						level.scheduleTick(lock, (Block) this, metal().delay);
						return InteractionResult.CONSUME;
					} else {
						tile.clicks = 0;
					}
				}
				player = null;
			}
			default -> {
				return InteractionResult.PASS;
			}
		}
		move(player, level, pos, state, !state.getValue(OPEN));
		if (metal() == Metal.TOOTH) level.scheduleTick(pos, (Block) this, metal().delay);
		return InteractionResult.sidedSuccess(level.isClientSide);
	}

	default void move(Player player, Level level, BlockPos pos, BlockState state, boolean open) {
		change(level, pos, state.setValue(OPEN, open));
		playMove(player, level, pos, open);
		level.gameEvent(player, open ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, pos);
	}

	default void signal(BlockState state, Level level, BlockPos pos) {
		Metal metal = metal();
		boolean on = hasSignal(state, level, pos);
		if (metal == Metal.LEAD || metal == Metal.NETHERITE || on == state.getValue(POWERED)) return;
		state = state.setValue(POWERED, on);
		boolean open = switch (metal) {
			case RUSTED -> on ? !state.getValue(OPEN) : state.getValue(OPEN);
			case TOOTH -> on;
			default -> state.getValue(OPEN);
		};
		if (metal.late()) level.scheduleTick(pos, (Block) this, on ? 1 : metal.delay);
		if (open == state.getValue(OPEN)) change(level, pos, state);
		else move(null, level, pos, state, open);
	}

	default void timer(BlockState state, Level level, BlockPos pos) {
		Metal metal = metal();
		if (metal == Metal.LEAD) {
			if (level.getBlockEntity(pos) instanceof FrameTile tile) tile.clicks = 0;
		} else if (metal.late()) {
			// The signal of this moment decides, so one that came back before the delay ended keeps it open
			if (state.getValue(OPEN) != state.getValue(POWERED)) move(null, level, pos, state, state.getValue(POWERED));
		} else if (metal == Metal.TOOTH && state.getValue(OPEN) && !state.getValue(POWERED)) {
			move(null, level, pos, state, false);
		}
	}

	/** A new block next to a signal starts as the original does. */
	default BlockState placed(BlockState state) {
		if (state == null) return null;
		return switch (metal()) {
			case GOLD, SILVER -> state.setValue(OPEN, false);
			case LEAD, NETHERITE -> state.setValue(OPEN, false).setValue(POWERED, false);
			default -> state;
		};
	}
}
