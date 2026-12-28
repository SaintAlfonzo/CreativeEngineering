// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.compat;

import com.SaintAlfonzo.creativecompat.dyeing.BlockOwners;
import com.SaintAlfonzo.creativecompat.mixin.SoapColorInvoker;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Soapy air (row dyeing #10, plan_scratchpad_1214.md R35): a Create fan or Supplementaries bellows blowing through a wet
 * sponge that touches a soap block washes what is behind the sponge. Dirty glass becomes clean and dyed things lose
 * their dye, as blocks in the airflow and as items (thrown, on belts and depots: {@link SoapyWashingType}). An item's clean
 * form is what the crafting grid gives for it and one soap, so the pack's own soap recipes count. Copper keeps its
 * patina: only soap in the hand takes that off.
 */
public final class SoapyAir {

	private static final ResourceLocation SOAP_BLOCK = new ResourceLocation("supplementaries", "soap_block");
	private static final ResourceLocation SOAP = new ResourceLocation("supplementaries", "soap");
	private static final ResourceLocation SUDS = new ResourceLocation("supplementaries", "suds");
	private static final Map<ResourceLocation, ResourceLocation> GLASS = Map.of(
			new ResourceLocation("quark", "dirty_glass"), new ResourceLocation("minecraft", "glass"),
			new ResourceLocation("quark", "dirty_glass_pane"), new ResourceLocation("minecraft", "glass_pane"));

	/** Ticks between two looks at the blocks in one airflow. */
	private static final int EVERY = 10;

	private SoapyAir() {}

	/** A wet sponge with a soap block on any side. */
	public static boolean soapySponge(Level level, BlockPos pos) {
		if (!level.getBlockState(pos).is(Blocks.WET_SPONGE)) return false;
		for (Direction d : Direction.values()) {
			if (SOAP_BLOCK.equals(ForgeRegistries.BLOCKS.getKey(level.getBlockState(pos.relative(d)).getBlock()))) return true;
		}
		return false;
	}

	// ── items ──

	private record Key(Item item, @Nullable CompoundTag tag) {
	}

	/** Clean form per item and tag; a fan asks every tick. Emptied now and then, so a /reload is seen. */
	private static final class Cache {
		final Map<Key, ItemStack> clean = new HashMap<>();
		long since;
	}

	private static final Cache SERVER = new Cache();
	private static final Cache CLIENT = new Cache();

	/** What one of {@code stack} becomes; empty when soap does nothing to it. Do not change the result. */
	static ItemStack clean(ItemStack stack, Level level) {
		if (stack.isEmpty()) return ItemStack.EMPTY;
		Cache cache = level.isClientSide ? CLIENT : SERVER;
		long now = level.getGameTime();
		if (now - cache.since > 600 || now < cache.since || cache.clean.size() > 512) {
			cache.clean.clear();
			cache.since = now;
		}
		Key key = new Key(stack.getItem(), stack.getTag() == null ? null : stack.getTag().copy());
		ItemStack known = cache.clean.get(key);
		if (known == null) cache.clean.put(key, known = lookUp(stack, level));
		return known;
	}

	private static ItemStack lookUp(ItemStack stack, Level level) {
		ResourceLocation glass = GLASS.get(ForgeRegistries.ITEMS.getKey(stack.getItem()));
		if (glass != null) return new ItemStack(ForgeRegistries.ITEMS.getValue(glass));
		Item soap = ForgeRegistries.ITEMS.getValue(SOAP);
		if (soap == null || stack.is(soap)) return ItemStack.EMPTY;
		CraftingContainer grid = new CraftingContainer(new AbstractContainerMenu(null, -1) {
			@Override
			public ItemStack quickMoveStack(Player player, int slot) {
				return ItemStack.EMPTY;
			}

			@Override
			public boolean stillValid(Player player) {
				return false;
			}
		}, 2, 1);
		ItemStack one = stack.copy();
		one.setCount(1);
		grid.setItem(0, one);
		grid.setItem(1, new ItemStack(soap));
		ItemStack out = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level).map(r -> r.assemble(grid)).orElse(ItemStack.EMPTY);
		return ItemStack.isSameItemSameTags(out, one) ? ItemStack.EMPTY : out;
	}

	/** The whole stack washed; null when soap does nothing to it. */
	@Nullable
	static List<ItemStack> wash(ItemStack stack, Level level) {
		ItemStack clean = clean(stack, level);
		if (clean.isEmpty()) return null;
		List<ItemStack> out = new ArrayList<>();
		for (int left = stack.getCount() * clean.getCount(); left > 0; ) {
			ItemStack part = clean.copy();
			part.setCount(Math.min(left, part.getMaxStackSize()));
			left -= part.getCount();
			out.add(part);
		}
		return out;
	}

	// ── blocks ──

	/**
	 * Air leaves {@code from} toward {@code facing} and reaches {@code range} blocks: everything past the first soapy
	 * sponge is washed, up to the block that stops the air. {@code items}: loose items too (bellows; a fan washes those
	 * itself).
	 */
	public static void blow(Level level, BlockPos from, Direction facing, int range, boolean items) {
		if (!(level instanceof ServerLevel server) || (level.getGameTime() + from.asLong()) % EVERY != 0) return;
		int sponge = 0;
		for (int i = 1; i <= range && sponge == 0; i++) {
			BlockPos at = from.relative(facing, i);
			if (!level.isLoaded(at)) return;
			if (soapySponge(level, at)) sponge = i;
		}
		if (sponge == 0) return;
		for (int i = sponge + 1; i <= range + 1; i++) {
			BlockPos at = from.relative(facing, i);
			if (!level.isLoaded(at)) return;
			BlockState state = level.getBlockState(at);
			if (!state.isAir() && washBlock(level, at, state)) {
				suds(server, at);
			}
			if (items) {
				for (ItemEntity e : level.getEntitiesOfClass(ItemEntity.class, new AABB(at))) washItem(server, e);
			}
			if (Block.isShapeFullBlock(state.getCollisionShape(level, at)) && !state.is(Blocks.WET_SPONGE)) return;
		}
	}

	private static boolean washBlock(Level level, BlockPos pos, BlockState state) {
		ResourceLocation glass = GLASS.get(ForgeRegistries.BLOCKS.getKey(state.getBlock()));
		if (glass != null) {
			return level.setBlock(pos, Block.updateFromNeighbourShapes(
					ForgeRegistries.BLOCKS.getValue(glass).withPropertiesOf(state), level, pos), 3);
		}
		// nobody is there to ask: somebody's shop or waystone keeps its color
		if (BlockOwners.owned(level, pos, state)) return false;
		return SoapColorInvoker.creativecompat$changeColor(level, pos, state);
	}

	private static void washItem(ServerLevel level, ItemEntity entity) {
		List<ItemStack> out = wash(entity.getItem(), level);
		if (out == null) return;
		entity.setItem(out.get(0));
		for (ItemStack more : out.subList(1, out.size())) {
			ItemEntity e = new ItemEntity(level, entity.getX(), entity.getY(), entity.getZ(), more);
			e.setDeltaMovement(entity.getDeltaMovement());
			level.addFreshEntity(e);
		}
		suds(level, entity.blockPosition());
	}

	static ParticleOptions particle() {
		return Optional.ofNullable(ForgeRegistries.PARTICLE_TYPES.getValue(SUDS))
				.filter(p -> p instanceof ParticleOptions).map(p -> (ParticleOptions) p).orElse(ParticleTypes.BUBBLE_POP);
	}

	private static void suds(ServerLevel level, BlockPos pos) {
		level.sendParticles(particle(), pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 12, 0.45, 0.45, 0.45, 0.02);
		level.playSound(null, pos, SoundEvents.BUBBLE_COLUMN_BUBBLE_POP, SoundSource.BLOCKS, 0.7F, 1.0F);
	}
}
