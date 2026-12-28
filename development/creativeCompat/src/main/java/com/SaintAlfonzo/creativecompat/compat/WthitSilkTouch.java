package com.SaintAlfonzo.creativecompat.compat;

import com.SaintAlfonzo.creativecompat.CreativeCompat;
import com.SaintAlfonzo.creativecommon.CommonConfig;
import com.SaintAlfonzo.creativecommon.CreativeCommon;

import mcp.mobius.waila.api.IBlockAccessor;
import mcp.mobius.waila.api.IBlockComponentProvider;
import mcp.mobius.waila.api.IClientRegistrar;
import mcp.mobius.waila.api.IPluginConfig;
import mcp.mobius.waila.api.ITooltip;
import mcp.mobius.waila.api.IWailaClientPlugin;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * WTHIT plugin: "Silk Touch Required: True / Drops Differently / False" in three colors (green, yellow, red), or
 * "Doesn't drop" (red) on a block that drops nothing with any tool ({@code creativecommon:wthit/doesnt_drop}).
 * True = the block tag {@code creativecommon:wthit/needs_silk_touch} (nothing drops without Silk Touch),
 * Drops Differently = {@code wthit/silk_touch_differs} (something else drops, Silk Touch gives the block itself),
 * False = any other block, shown only with {@code [wthit] silkTouchShowFalse}. The tags are generated from the loot
 * dump by tools/gen_silk_touch_blocks.py (loot tables never reach the client; block tags do). Hidden while the
 * main-hand tool has Silk Touch, except "Doesn't drop". Client-side only. Off with {@code [wthit] silkTouch}.
 * feature_writeup/wthit_lines.md 2.11.
 */
public final class WthitSilkTouch implements IWailaClientPlugin, IBlockComponentProvider {

	private static final ResourceLocation LINE = new ResourceLocation(CreativeCompat.MOD_ID, "silk_touch");
	private static final TagKey<Block> NEEDS_SILK_TOUCH =
			BlockTags.create(new ResourceLocation(CreativeCommon.NS, "wthit/needs_silk_touch"));
	private static final TagKey<Block> DIFFERS =
			BlockTags.create(new ResourceLocation(CreativeCommon.NS, "wthit/silk_touch_differs"));
	private static final TagKey<Block> DOESNT_DROP =
			BlockTags.create(new ResourceLocation(CreativeCommon.NS, "wthit/doesnt_drop"));

	@Override
	public void register(IClientRegistrar registrar) {
		registrar.body(this, Block.class);
	}

	@Override
	public void appendBody(ITooltip tooltip, IBlockAccessor accessor, IPluginConfig config) {
		if (!com.SaintAlfonzo.creativecompat.CompatConfig.WTHIT.silkTouch.get()) {
			return;
		}
		BlockState state = accessor.getBlockState();
		if (state.is(DOESNT_DROP)) {
			tooltip.setLine(LINE, Component.translatable("creativecommon.wthit.silk_touch.never").withStyle(ChatFormatting.RED));
			return;
		}
		if (EnchantmentHelper.getItemEnchantmentLevel(Enchantments.SILK_TOUCH, accessor.getPlayer().getMainHandItem()) > 0) {
			return;
		}
		String key;
		ChatFormatting color;
		if (state.is(NEEDS_SILK_TOUCH)) {
			key = "true";
			color = ChatFormatting.GREEN;
		} else if (state.is(DIFFERS)) {
			key = "differs";
			color = ChatFormatting.YELLOW;
		} else if (com.SaintAlfonzo.creativecompat.CompatConfig.WTHIT.silkTouchShowFalse.get()) {
			key = "false";
			color = ChatFormatting.RED;
		} else {
			return;
		}
		tooltip.setLine(LINE, Component.translatable("creativecommon.wthit.silk_touch." + key).withStyle(color));
	}
}
