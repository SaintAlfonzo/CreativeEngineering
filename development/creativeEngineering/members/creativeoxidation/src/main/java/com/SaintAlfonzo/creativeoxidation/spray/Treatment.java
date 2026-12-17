// SPDX-License-Identifier: GPL-3.0-only
// After Create: Waxed Up 1.0.0 (Mr.Mulle, MIT; NOTICE-upstream-MIT.txt).
package com.SaintAlfonzo.creativeoxidation.spray;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.SaintAlfonzo.creativeoxidation.OxidationItemData;
import com.SaintAlfonzo.creativeoxidation.OxidationManager;
import com.SaintAlfonzo.creativeoxidation.OxidationProperties;
import com.SaintAlfonzo.creativeoxidation.OxidationStage;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.HoneycombItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Property;

/**
 * What the two copper sprays do (mod-integration #226, R80): the coating waxes, the oxidizer ages one stage. Staged blocks
 * and items (OxidationTargets) go through OxidationManager and OxidationItemData. Other copper becomes another block: by
 * vanilla's wax table and the block's own next stage, and where its mod keeps tables of its own (Everything Copper,
 * Dramatic Doors, Metal Fences) by the id of the next block ({@link #nextPaths}).
 */
public enum Treatment {
	WAX,
	OXIDIZE;

	/** Dramatic Doors puts the size and the other mod first: tall_ec_exposed_copper_door. */
	private static final Pattern DOOR_PREFIX = Pattern.compile("^(?:tall|short)_(?:[a-z]+_)?(?=(?:exposed_|weathered_|oxidized_)?copper)");

	/** Whether this does anything to the block. */
	public boolean applies(BlockState state) {
		if (OxidationProperties.isOxidizable(state)) {
			return !state.getValue(OxidationProperties.WAXED)
					&& (this == WAX || state.getValue(OxidationProperties.STAGE) != OxidationStage.OXIDIZED);
		}
		return next(state).isPresent();
	}

	/**
	 * Treats the block at {@code pos}, a door with all its parts. Server side.
	 *
	 * @return the positions changed, none when nothing happened
	 */
	public List<BlockPos> treat(Level level, BlockPos pos) {
		BlockState clicked = level.getBlockState(pos);
		List<BlockPos> changed = new ArrayList<>();
		if (!applies(clicked)) return changed;
		List<BlockPos> parts = parts(level, pos, clicked);
		for (BlockPos part : parts) {
			BlockState state = level.getBlockState(part);
			boolean done;
			if (OxidationProperties.isOxidizable(state)) {
				done = this == WAX ? OxidationManager.wax(level, part, state) : OxidationManager.oxidize(level, part, state);
			} else {
				Optional<BlockState> next = next(state);
				next.ifPresent(to -> replace(level, part, to, parts.size() > 1));
				done = next.isPresent();
				if (done && this == WAX) level.levelEvent(3003, part, 0);
			}
			if (done) changed.add(part);
		}
		return changed;
	}

	/** The treated item (belts and depots, upstream bug B2: staged items keep and gain their stage), or empty. */
	public ItemStack treatItem(ItemStack input) {
		ItemStack one = input.copy();
		one.setCount(1);
		if (OxidationItemData.isTargetItem(one)) {
			OxidationItemData.StoredState stored = OxidationItemData.read(one)
					.orElse(new OxidationItemData.StoredState(OxidationStage.UNAFFECTED, false));
			if (stored.waxed() || this == OXIDIZE && stored.stage() == OxidationStage.OXIDIZED) return ItemStack.EMPTY;
			return OxidationItemData.staged(one, this == WAX ? stored.stage() : stored.stage().next(), this == WAX);
		}
		if (!(one.getItem() instanceof BlockItem item)) return ItemStack.EMPTY;
		return next(item.getBlock().defaultBlockState()).map(state -> {
			ItemStack out = new ItemStack(state.getBlock());
			if (!out.isEmpty() && one.getTag() != null) out.setTag(one.getTag().copy());
			return out;
		}).orElse(ItemStack.EMPTY);
	}

	/** The block an unstaged copper block turns into. */
	private Optional<BlockState> next(BlockState state) {
		ResourceLocation id = Registry.BLOCK.getKey(state.getBlock());
		// iron ages and waxes through the same vanilla classes
		if (!id.getPath().contains("copper") || OxidationProperties.hasProperties(state)) return Optional.empty();
		Optional<BlockState> known = this == WAX ? HoneycombItem.getWaxed(state)
				: state.getBlock() instanceof WeatheringCopper copper ? copper.getNext(state) : Optional.empty();
		if (known.isPresent()) return known;
		return nextPaths(id.getPath()).stream()
				.flatMap(path -> Registry.BLOCK.getOptional(new ResourceLocation(id.getNamespace(), path)).stream())
				.findFirst().map(block -> block.withPropertiesOf(state));
	}

	/**
	 * The names the next block may have: {@code waxed_} goes in front, a stage word gives way to the next one, and the first
	 * stage goes in front or right before "copper" (chipped_exposed_copper_anvil). None for a waxed or fully oxidized one.
	 */
	public List<String> nextPaths(String path) {
		if (path.contains("waxed_") || !path.contains("copper")) return List.of();
		Matcher m = DOOR_PREFIX.matcher(path);
		String prefix = m.find() ? m.group() : "";
		String rest = path.substring(prefix.length());
		if (this == WAX) return List.of(prefix + "waxed_" + rest);
		if (rest.contains("oxidized_")) return List.of();
		if (rest.contains("weathered_")) return List.of(prefix + rest.replace("weathered_", "oxidized_"));
		if (rest.contains("exposed_")) return List.of(prefix + rest.replace("exposed_", "weathered_"));
		return List.of(prefix + "exposed_" + rest, prefix + rest.replaceFirst("copper", "exposed_copper"));
	}

	/** The block and the other parts of its door: the second half, or the two other thirds of a Dramatic Doors tall door. */
	private static List<BlockPos> parts(Level level, BlockPos pos, BlockState state) {
		List<BlockPos> out = new ArrayList<>();
		out.add(pos.immutable());
		int below = 0;
		int height = 1;
		if (state.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF)) {
			height = 2;
			below = state.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.UPPER ? 1 : 0;
		} else {
			Property<?> third = state.getBlock().getStateDefinition().getProperty("third");
			if (third != null) {
				height = 3;
				below = switch (name(state, third)) {
					case "middle" -> 1;
					case "upper" -> 2;
					default -> 0;
				};
			}
		}
		for (int y = 0; y < height; y++) {
			BlockPos part = pos.above(y - below);
			if (y != below && level.getBlockState(part).is(state.getBlock())) out.add(part);
		}
		return out;
	}

	private static <T extends Comparable<T>> String name(BlockState state, Property<T> property) {
		return property.getName(state.getValue(property));
	}

	/**
	 * Swaps the block and hands its block entity's data on, so a hopper neither drops nor loses its items. A door part is set
	 * without shape updates: the half that is still the old block would break it.
	 */
	private static void replace(Level level, BlockPos pos, BlockState to, boolean partOfDoor) {
		BlockEntity old = level.getBlockEntity(pos);
		CompoundTag data = old == null ? null : old.saveWithoutMetadata();
		if (old != null) level.removeBlockEntity(pos);
		level.setBlock(pos, to, partOfDoor ? Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE : Block.UPDATE_ALL);
		BlockEntity fresh = data == null ? null : level.getBlockEntity(pos);
		if (fresh != null) {
			fresh.load(data);
			fresh.setChanged();
		}
	}
}
