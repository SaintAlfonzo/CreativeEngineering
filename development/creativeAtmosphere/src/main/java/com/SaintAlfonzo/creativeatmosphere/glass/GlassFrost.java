// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.glass;

import com.SaintAlfonzo.creativeatmosphere.temperature.TempScale;
import com.SaintAlfonzo.creativeatmosphere.temperature.WorldTemperature;

import com.mojang.logging.LogUtils;

import java.lang.reflect.Field;
import java.util.Set;

import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.HoneycombItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.AbstractGlassBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Frost on glass (row temperature #148, CA-20): glass blocks and panes beside open sky frost over, slowly where it is
 * cold and fast where it is freezing, and turn back into their own kind where it is neither (or beside light). Waxed
 * glass ({@link GlassMarks}; honeycomb on, axe off) never frosts, never gets dirty and no thrown brick breaks it. Frosty
 * glass placed by hand keeps Immersive Weathering's own rules.
 */
public final class GlassFrost {

	private GlassFrost() {}

	private static final ResourceLocation FROSTY = new ResourceLocation("immersive_weathering", "frosty_glass"),
			FROSTY_PANE = new ResourceLocation("immersive_weathering", "frosty_glass_pane");
	/** Chance per random tick (one in about 68 s): at cold and at freezing, and of a thaw; block light that keeps frost off. */
	private static final float COLD = 0.06f, FREEZING = 0.4f, THAW = 0.3f;
	private static final int LIGHT = 8;

	private static final Set<Block> TICKS = new ReferenceOpenHashSet<>();

	/** Common setup, before any chunk loads: glass blocks and panes get random ticks. */
	public static void init() {
		if (!ForgeRegistries.BLOCKS.containsKey(FROSTY)) return;
		try {
			Field ticking = ObfuscationReflectionHelper.findField(BlockBehaviour.class, "f_60445_");
			for (Block b : ForgeRegistries.BLOCKS) {
				boolean pane = b instanceof IronBarsBlock && ForgeRegistries.BLOCKS.getKey(b).getPath().contains("glass");
				if (!pane && !(b instanceof AbstractGlassBlock)) continue;
				ticking.setBoolean(b, true);
				TICKS.add(b);
			}
		} catch (ReflectiveOperationException | RuntimeException e) {
			LogUtils.getLogger().error("[glass] no random ticks for glass, it will not frost", e);
		}
	}

	/** BlockStateBase.randomTick, before the block's own; true when it frosted or thawed, or keeps frost of ours. */
	public static boolean tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (!TICKS.contains(state.getBlock()) || !WorldTemperature.enabled()) return false;
		ResourceLocation id = ForgeRegistries.BLOCKS.getKey(state.getBlock());
		if (id.equals(FROSTY) || id.equals(FROSTY_PANE)) {
			Block was = GlassMarks.under(level, pos);
			if (was == null || was == Blocks.AIR) return false;
			if (random.nextFloat() < THAW && frostChance(level, pos) <= 0) {
				level.setBlock(pos, GlassHeat.copyShared(state, was.defaultBlockState()), Block.UPDATE_ALL);
			}
			return true;
		}
		if (!GlassHeat.isGlass(state) || random.nextFloat() >= frostChance(level, pos)) return false;
		if (level.getBlockEntity(pos) != null || GlassMarks.waxed(level, pos)) return false;
		Block frosty = ForgeRegistries.BLOCKS.getValue(state.is(GlassHeat.GLASS_PANES) ? FROSTY_PANE : FROSTY);
		if (frosty == null || frosty == Blocks.AIR) return false;
		level.setBlock(pos, GlassHeat.copyShared(state, frosty.defaultBlockState()), Block.UPDATE_ALL);
		GlassMarks.frost(level, pos, state.getBlock());
		return true;
	}

	/** Chance to frost here: the coldest open side under the sky counts; 0 beside light or with no such side. */
	private static float frostChance(ServerLevel level, BlockPos pos) {
		float best = 0;
		for (Direction d : Direction.values()) {
			BlockPos p = pos.relative(d);
			if (!level.hasChunkAt(p)) continue;
			if (level.getBrightness(LightLayer.BLOCK, p) >= LIGHT) return 0;
			if (best >= FREEZING || d == Direction.DOWN || !level.canSeeSky(p)) continue;
			TempScale.Level t = WorldTemperature.level(level, p);
			if (t == TempScale.Level.FREEZING) best = FREEZING;
			else if (t == TempScale.Level.COLD) best = Math.max(best, COLD);
		}
		return best;
	}

	/** Honeycomb waxes glass, an axe takes the wax off. */
	public static void onUse(PlayerInteractEvent.RightClickBlock event) {
		ItemStack stack = event.getItemStack();
		boolean wax = stack.getItem() instanceof HoneycombItem;
		if (!wax && !(stack.getItem() instanceof AxeItem)) return;
		BlockPos pos = event.getPos();
		BlockState state = event.getLevel().getBlockState(pos);
		if (!GlassHeat.isGlass(state)) return;
		if (event.getLevel().isClientSide) {
			if (wax) {
				event.setCancellationResult(InteractionResult.SUCCESS);
				event.setCanceled(true);
			}
			return;
		}
		ServerLevel level = (ServerLevel) event.getLevel();
		if (!GlassMarks.wax(level, pos, wax)) return;
		level.levelEvent(null, wax ? 3003 : 3004, pos, 0);
		if (!wax) {
			level.playSound(null, pos, SoundEvents.AXE_WAX_OFF, SoundSource.BLOCKS, 1, 1);
			stack.hurtAndBreak(1, event.getEntity(), p -> p.broadcastBreakEvent(event.getHand()));
		} else if (!event.getEntity().getAbilities().instabuild) {
			stack.shrink(1);
		}
		event.setCancellationResult(InteractionResult.SUCCESS);
		event.setCanceled(true);
	}
}
