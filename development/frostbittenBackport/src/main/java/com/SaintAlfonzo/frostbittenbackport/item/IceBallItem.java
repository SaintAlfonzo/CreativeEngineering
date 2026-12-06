// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.frostbittenbackport.item;

import com.SaintAlfonzo.frostbittenbackport.FBRegistry;
import com.SaintAlfonzo.frostbittenbackport.FrostbittenRules;
import com.SaintAlfonzo.frostbittenbackport.entity.IceBall;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** The ice ball (row {@code temperature #29}): thrown like a snowball, a bit faster (1.5); stacks to 16. */
public class IceBallItem extends Item {

	public IceBallItem(Properties props) {
		super(props);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		level.playSound(null, player.getX(), player.getY(), player.getZ(), FBRegistry.ICE_BALL_THROW.get(), SoundSource.PLAYERS,
				0.5F, 0.4F / (level.getRandom().nextFloat() * 0.4F + 0.8F));
		if (!level.isClientSide) {
			IceBall ball = new IceBall(level, player);
			ball.setItem(stack);
			ball.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, FrostbittenRules.PLAYER_THROW_SPEED, 1.0F);
			level.addFreshEntity(ball);
		}
		player.awardStat(Stats.ITEM_USED.get(this));
		if (!player.getAbilities().instabuild) stack.shrink(1);
		return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
	}
}
