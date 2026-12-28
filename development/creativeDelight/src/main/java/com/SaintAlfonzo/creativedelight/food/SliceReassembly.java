// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.food;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CakeBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * A placed cake, pie, quiche or cheese wheel takes its own slice back: a right click with it adds one bite again
 * (TODO creativedelight/members #53). A full one keeps its normal use. The slice of a cake is the one of
 * {@link PlacedFoodSol}, of a pie its own, of cheese wheels and other placed food the
 * {@code reassemble} entry of the same file. A knife takes a slice off the placed food in its {@code knife} entry, which
 * is food whose own mod has no such use.
 */
public final class SliceReassembly {
	private static final ResourceLocation CAKE_SLICE = new ResourceLocation("farmersdelight", "cake_slice");
	/** Other cakes only count as this slice for the diet: a plain slice must not rebuild a golden cake. */
	private static final Set<String> PLAIN_CAKES = Set.of("minecraft", "supplementaries");

	private static final TagKey<Item> KNIVES = ItemTags.create(new ResourceLocation("forge", "tools/knives"));

	private static Map<Block, Item> slices;
	private static Map<Block, Item> knifeSlices;

	private SliceReassembly() {}

	@SubscribeEvent
	public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
		if (event.getHand() != InteractionHand.MAIN_HAND) return;
		ItemStack held = event.getItemStack();
		Player player = event.getEntity();
		if (held.isEmpty() || !held.isEdible() || player.isSpectator()) return;
		Level level = event.getLevel();
		BlockPos pos = event.getPos();
		BlockState state = level.getBlockState(pos);
		BlockState fuller = fuller(state);
		if (fuller == null || held.getItem() != sliceOf(state.getBlock())) return;
		if (!player.mayUseItemAt(pos, event.getFace(), held)) return;

		event.setCanceled(true);
		event.setCancellationResult(InteractionResult.SUCCESS);
		if (!(level instanceof ServerLevel server)) return;
		if (!server.mayInteract(player, pos)) {
			event.setCancellationResult(InteractionResult.FAIL);
			return;
		}
		server.setBlock(pos, fuller, Block.UPDATE_ALL);
		server.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
		SoundType sound = state.getSoundType(server, pos, player);
		server.playSound(null, pos, sound.getPlaceSound(), SoundSource.BLOCKS, 0.8F, sound.getPitch());
		if (!player.getAbilities().instabuild) held.shrink(1);
	}

	/** A knife cuts one slice off, as Farmer's Delight does with a cake; sneaking and a bare hand keep their use. */
	@SubscribeEvent
	public static void onKnife(PlayerInteractEvent.RightClickBlock event) {
		if (event.isCanceled() || event.getEntity().isSpectator() || event.getEntity().isSecondaryUseActive()) return;
		ItemStack knife = event.getItemStack();
		if (!knife.is(KNIVES)) return;
		Level level = event.getLevel();
		BlockPos pos = event.getPos();
		BlockState state = level.getBlockState(pos);
		if (knifeSlices == null) knifeSlices = PlacedFoodSol.load("knife");
		Item slice = knifeSlices.get(state.getBlock());
		if (slice == null || !state.hasProperty(BlockStateProperties.BITES)) return;
		if (!event.getEntity().mayUseItemAt(pos, event.getFace(), knife)) return;

		event.setCanceled(true);
		event.setCancellationResult(InteractionResult.SUCCESS);
		if (!(level instanceof ServerLevel server)) return;
		if (!server.mayInteract(event.getEntity(), pos)) {
			event.setCancellationResult(InteractionResult.FAIL);
			return;
		}
		int bites = state.getValue(BlockStateProperties.BITES);
		if (bites < CakeBlock.MAX_BITES) server.setBlock(pos, state.setValue(BlockStateProperties.BITES, bites + 1), Block.UPDATE_ALL);
		else server.removeBlock(pos, false);
		server.gameEvent(event.getEntity(), GameEvent.BLOCK_CHANGE, pos);
		Block.popResource(server, pos, new ItemStack(slice));
		server.playSound(null, pos, SoundEvents.WOOL_BREAK, SoundSource.PLAYERS, 0.8F, 0.8F);
	}

	/** The state with one bite or serving more, or null when it is full or no such food. */
	private static BlockState fuller(BlockState state) {
		for (var p : state.getProperties()) {
			if (!(p instanceof IntegerProperty count)) continue;
			int now = state.getValue(count);
			if (p.getName().equals("bites")) return now > 0 ? state.setValue(count, now - 1) : null;
			if (p.getName().equals("servings")) {
				return count.getPossibleValues().contains(now + 1) ? state.setValue(count, now + 1) : null;
			}
		}
		return null;
	}

	private static Item sliceOf(Block block) {
		if (slices == null) {
			slices = new HashMap<>(PlacedFoodSol.load("blocks"));
			slices.putAll(PlacedFoodSol.load("reassemble"));
		}
		Item slice = slices.getOrDefault(block, null);
		if (slice == null) slice = PlacedFoodSol.pieSlice(block);
		if (slice == null || slice == block.asItem()) return null;
		if (CAKE_SLICE.equals(ForgeRegistries.ITEMS.getKey(slice))
				&& !PLAIN_CAKES.contains(ForgeRegistries.BLOCKS.getKey(block).getNamespace())) return null;
		return slice;
	}
}
