// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.dyeing;

import com.railwayteam.railways.content.buffer.DyeableBlockEntity;
import com.railwayteam.railways.content.buffer.headstock.CopycatHeadstockBlockEntity;
import com.railwayteam.railways.content.smokestack.block.be.SmokeStackBlockEntity;
import com.SaintAlfonzo.creativecompat.mixin.RailsBufferColorAccessor;
import com.SaintAlfonzo.creativecompat.mixin.RailsHeadstockColorAccessor;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.kinetics.belt.BeltBlockEntity;
import com.simibubi.create.content.redstone.nixieTube.NixieTubeBlock;
import com.simibubi.create.content.trains.display.FlapDisplayBlockEntity;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import dan200.computercraft.shared.turtle.blocks.TileTurtle;
import dan200.computercraft.shared.turtle.core.TurtleBrain;
import me.desht.pneumaticcraft.common.block.PneumaticDoorBlock;
import me.desht.pneumaticcraft.common.block.entity.AphorismTileBlockEntity;
import me.desht.pneumaticcraft.common.block.entity.PneumaticDoorBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;
import xfacthd.framedblocks.common.blockentity.FramedTargetBlockEntity;

import java.util.Arrays;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;

/**
 * Soap on blocks that keep their color in a block entity or a block state (feature_writeup/dyeing.md 3.4), one adapter
 * per mod: back to the look the block is placed with. The block itself never changes, so nothing in it can be lost.
 */
public final class SoapAdapters {

	interface Adapter {
		/** Takes the color off, or on the client says whether there is one to take off. */
		boolean wash(Level level, BlockPos pos, BlockState state);
	}

	/** The namespaces a mod's blocks are in; each supplier loads its class only when the mod is there. */
	private static final Map<String, Supplier<Adapter>> BY_NAMESPACE = Map.of(
			"cookingforblockheads", () -> SoapAdapters::kitchen,
			"create", () -> CreateBlocks::wash,
			"railways", () -> RailsBlocks::wash,
			"pneumaticcraft", () -> PneumaticBlocks::wash,
			"framedblocks", () -> FramedTarget::wash,
			"computercraft", () -> Turtles::wash);

	private SoapAdapters() {}

	static boolean wash(Level level, BlockPos pos, BlockState state) {
		String ns = ForgeRegistries.BLOCKS.getKey(state.getBlock()).getNamespace();
		Supplier<Adapter> adapter = BY_NAMESPACE.get(ns);
		return adapter != null && ModList.get().isLoaded(ns) && adapter.get().wash(level, pos, state);
	}

	// ── Cooking for Blockheads: the color is in the block state, on both halves of a large fridge ──

	private static boolean kitchen(Level level, BlockPos pos, BlockState state) {
		if (!(property(state, "has_color") instanceof BooleanProperty colored) || !state.getValue(colored)) return false;
		if (level.isClientSide) return true;
		level.setBlock(pos, state.setValue(colored, false), Block.UPDATE_ALL);
		Property<?> model = property(state, "model");
		if (model != null) {
			String half = String.valueOf(state.getValue(model)).toLowerCase(java.util.Locale.ROOT);
			BlockPos other = half.contains("lower") ? pos.above() : half.contains("upper") ? pos.below() : null;
			if (other != null) {
				BlockState there = level.getBlockState(other);
				if (there.is(state.getBlock()) && there.getValue(colored)) {
					level.setBlock(other, there.setValue(colored, false), Block.UPDATE_ALL);
				}
			}
		}
		return true;
	}

	private static Property<?> property(BlockState state, String name) {
		return state.getBlock().getStateDefinition().getProperty(name);
	}

	// ── Create: a whole belt, a row of nixie tubes, every line of a flap display ──

	private static final class CreateBlocks {

		static boolean wash(Level level, BlockPos pos, BlockState state) {
			if (state.getBlock() instanceof NixieTubeBlock) {
				if (AllBlocks.ORANGE_NIXIE_TUBE.has(state)) return false;
				if (!level.isClientSide) {
					NixieTubeBlock.walkNixies(level, pos, (at, i) ->
							level.setBlockAndUpdate(at, NixieTubeBlock.withColor(level.getBlockState(at), DyeColor.ORANGE)));
				}
				return true;
			}
			BlockEntity entity = level.getBlockEntity(pos);
			if (entity instanceof BeltBlockEntity belt) return belt.applyColor(null);
			if (entity instanceof FlapDisplayBlockEntity part) {
				FlapDisplayBlockEntity display = part.getController();
				if (display == null || Arrays.stream(display.colour).noneMatch(Objects::nonNull)) return false;
				if (!level.isClientSide) {
					Arrays.fill(display.colour, null);
					display.notifyUpdate();
				}
				return true;
			}
			return false;
		}
	}

	// ── Steam 'n' Rails ──

	private static final class RailsBlocks {

		static boolean wash(Level level, BlockPos pos, BlockState state) {
			BlockEntity entity = level.getBlockEntity(pos);
			if (entity instanceof SmokeStackBlockEntity stack) {
				if (stack.getColor() == null) return false;
				if (!level.isClientSide) stack.setColor(null);
				return true;
			}
			if (entity instanceof DyeableBlockEntity buffer) {
				if (buffer.getColor() == null) return false;
				if (!level.isClientSide) {
					((RailsBufferColorAccessor) buffer).creativecompat$setColor(null);
					buffer.notifyUpdate();
				}
				return true;
			}
			if (entity instanceof CopycatHeadstockBlockEntity headstock) {
				if (headstock.getColor() == null) return false;
				if (!level.isClientSide) {
					((RailsHeadstockColorAccessor) headstock).creativecompat$setColor(null);
					((SmartBlockEntity) headstock).notifyUpdate();
				}
				return true;
			}
			return false;
		}
	}

	// ── PneumaticCraft: white door, blue on white tile, as placed ──

	private static final class PneumaticBlocks {

		static boolean wash(Level level, BlockPos pos, BlockState state) {
			if (state.getBlock() instanceof PneumaticDoorBlock) {
				BlockPos lower = state.getValue(PneumaticDoorBlock.TOP_DOOR) ? pos.below() : pos;
				if (!(level.getBlockEntity(lower) instanceof PneumaticDoorBlockEntity door)) return false;
				if (level.isClientSide) return door.color != (byte) DyeColor.WHITE.getId();
				return door.setColor(DyeColor.WHITE);
			}
			if (level.getBlockEntity(pos) instanceof AphorismTileBlockEntity tile) {
				boolean border = tile.getBorderColor() != DyeColor.BLUE.getId();
				boolean back = tile.getBackgroundColor() != DyeColor.WHITE.getId();
				if (tile.isInvisible() || !border && !back) return false;
				if (!level.isClientSide) {
					tile.setBorderColor(DyeColor.BLUE.getId());
					tile.setBackgroundColor(DyeColor.WHITE.getId());
					tile.setChanged();
				}
				return true;
			}
			return false;
		}
	}

	// ── FramedBlocks: the target's red rings ──

	private static final class FramedTarget {

		static boolean wash(Level level, BlockPos pos, BlockState state) {
			return level.getBlockEntity(pos) instanceof FramedTargetBlockEntity target && target.setOverlayColor(DyeColor.RED);
		}
	}

	// ── CC: Tweaked ──

	private static final class Turtles {

		static boolean wash(Level level, BlockPos pos, BlockState state) {
			if (!(level.getBlockEntity(pos) instanceof TileTurtle turtle)) return false;
			if (!(turtle.getAccess() instanceof TurtleBrain brain) || brain.getColour() == -1) return false;
			if (!level.isClientSide) brain.setColour(-1);
			return true;
		}
	}
}
