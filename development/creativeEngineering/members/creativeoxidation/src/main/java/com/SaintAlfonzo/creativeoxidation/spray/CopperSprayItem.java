// SPDX-License-Identifier: GPL-3.0-only
// After Create: Waxed Up 1.0.0 (Mr.Mulle, MIT; NOTICE-upstream-MIT.txt).
package com.SaintAlfonzo.creativeoxidation.spray;

import java.util.List;

import com.SaintAlfonzo.creativeoxidation.OxidationConfig;
import com.SaintAlfonzo.creativeoxidation.OxidationRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/** Copper Coating Spray and Oxidizer Spray ({@link SprayEvents} uses them). The last use leaves the glass bottle. */
public class CopperSprayItem extends Item {
	private final Treatment treatment;

	public CopperSprayItem(Treatment treatment, Properties properties) {
		super(properties);
		this.treatment = treatment;
	}

	public Treatment treatment() {
		return treatment;
	}

	@Override
	public int getMaxDamage(ItemStack stack) {
		return OxidationConfig.sprayUses(treatment == Treatment.WAX);
	}

	/** One use off the spray in this hand; an empty one becomes a glass bottle. */
	static void spend(Player player, InteractionHand hand) {
		if (player.getAbilities().instabuild) return;
		ItemStack stack = player.getItemInHand(hand);
		stack.hurtAndBreak(1, player, broken -> { });
		if (stack.isEmpty()) player.setItemInHand(hand, new ItemStack(Items.GLASS_BOTTLE));
	}

	static void playSound(Level level, BlockPos pos) {
		float pitch = 1.0F + (level.random.nextFloat() - level.random.nextFloat()) * 0.2F;
		level.playSound(null, pos, OxidationRegistry.SPRAY_USE.get(), SoundSource.BLOCKS, 1.0F, pitch);
	}

	@Override
	public void appendHoverText(ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
		lines.add(Component.translatable(getDescriptionId() + ".tooltip").withStyle(ChatFormatting.GRAY));
	}
}
