package com.SaintAlfonzo.creativemagic.item;

import com.SaintAlfonzo.creativemagic.CreativeMagic;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.FlintAndSteelItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

/**
 * Lights Dark Fire ({@code DarkFireBlock}) in the air next to the clicked face, on obsidian or crying obsidian only.
 * Any other block refuses it. Whether the fire opens a portal is {@code DarkFireBlock.onPlace}'s work.
 */
public class FlintAndTerraSteelItem extends FlintAndSteelItem {
	public FlintAndTerraSteelItem(Properties properties) {
		super(properties);
	}

	/** The blocks Dark Fire can be lit on. */
	private static boolean holdsDarkFire(BlockState state) {
		return state.is(Blocks.OBSIDIAN) || state.is(Blocks.CRYING_OBSIDIAN);
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		Level level = context.getLevel();
		BlockPos targetPos = context.getClickedPos().relative(context.getClickedFace());
		BlockState targetState = level.getBlockState(targetPos);

		if (!targetState.isAir() || !holdsDarkFire(level.getBlockState(context.getClickedPos()))) {
			return InteractionResult.FAIL;
		}

		level.playSound(context.getPlayer(), targetPos, SoundEvents.FLINTANDSTEEL_USE,
				SoundSource.BLOCKS, 1.0F, level.getRandom().nextFloat() * 0.4F + 0.8F);

		level.setBlock(targetPos, CreativeMagic.DARK_FIRE.get().defaultBlockState(), 11);
		level.gameEvent(context.getPlayer(), GameEvent.BLOCK_PLACE, targetPos);

		Player player = context.getPlayer();
		if (player != null) {
			ItemStack stack = context.getItemInHand();
			stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(context.getHand()));
		}

		return InteractionResult.sidedSuccess(level.isClientSide());
	}
}
