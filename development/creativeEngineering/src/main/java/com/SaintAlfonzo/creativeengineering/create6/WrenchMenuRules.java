// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.create6;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.content.equipment.wrench.WrenchItem;
import com.simibubi.create.content.kinetics.base.GeneratingKineticBlockEntity;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.trains.bogey.AbstractBogeyBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * What the wrench menu (#219) may turn, and the turn itself on the server. From Create 6's RadialWrenchMenu and
 * RadialWrenchMenuSubmitPacket (MIT, NOTICE-thirdparty-create6.txt).
 *
 * <p>Create 6's server takes any state of the same block at any distance. Here a client names one of the listed
 * properties and a value; the server checks the wrench, the reach and the claim, and turns the block itself.
 */
final class WrenchMenuRules {
	/** A property the menu offers and the lang key of its name. */
	record Turn(Property<?> property, String label) {}

	/** Create 6's list, in its order. A packet names a property by its index here. */
	static final List<Turn> TURNS = List.of(
			new Turn(BlockStateProperties.AXIS, "axis"),
			new Turn(BlockStateProperties.FACING, "facing"),
			new Turn(BlockStateProperties.HORIZONTAL_AXIS, "axis"),
			new Turn(BlockStateProperties.HORIZONTAL_FACING, "facing"),
			new Turn(BlockStateProperties.FACING_HOPPER, "facing"),
			new Turn(BlockStateProperties.ATTACH_FACE, "target"),
			// Create's sequenced gearshift
			new Turn(BooleanProperty.create("vertical"), "vertical"));

	/** Create 6's exclusions: the large water wheel and the blocks around it. */
	private static final Set<ResourceLocation> EXCLUDED = Set.of(
			new ResourceLocation("create", "large_water_wheel"), new ResourceLocation("create", "water_wheel_structure"));

	/** Names of properties that mark one block of several: beds and belts, doors of three blocks. */
	private static final Set<String> PART_NAMES = Set.of("part", "third");

	private WrenchMenuRules() {
	}

	static boolean isWrench(ItemStack stack) {
		return stack.getItem() instanceof WrenchItem;
	}

	/** The indexes into {@link #TURNS} that the menu offers for {@code state}; empty when it does not open. */
	static List<Integer> turnsFor(BlockState state, BlockGetter level, BlockPos pos) {
		List<Integer> out = new ArrayList<>();
		if (!turnable(state, level, pos)) return out;
		for (int i = 0; i < TURNS.size(); i++) if (state.hasProperty(TURNS.get(i).property)) out.add(i);
		return out;
	}

	/**
	 * Beyond Create 6's two exclusions: no block that is one part of a larger one, none that cannot be broken, and from
	 * mods without Create's wrench interface none with a block entity (Immersive Engineering's multiblocks use the
	 * vanilla facing property).
	 */
	private static boolean turnable(BlockState state, BlockGetter level, BlockPos pos) {
		Block block = state.getBlock();
		ResourceLocation id = ForgeRegistries.BLOCKS.getKey(block);
		if (id == null || EXCLUDED.contains(id) || block instanceof AbstractBogeyBlock<?> || state.getDestroySpeed(level, pos) < 0) return false;
		if (state.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF)) return false;
		if (state.hasProperty(BlockStateProperties.EXTENDED) && state.getValue(BlockStateProperties.EXTENDED)) return false;
		if (state.hasProperty(BlockStateProperties.CHEST_TYPE) && state.getValue(BlockStateProperties.CHEST_TYPE) != ChestType.SINGLE) return false;
		for (Property<?> p : state.getProperties()) if (PART_NAMES.contains(p.getName())) return false;
		if (block instanceof IWrenchable) return true;
		if (block.asItem() == Items.AIR) return false;
		return id.getNamespace().equals("minecraft") || !state.hasBlockEntity();
	}

	static <T extends Comparable<T>> Optional<BlockState> with(BlockState state, Property<T> property, String value) {
		return property.getValue(value).map(v -> state.setValue(property, v));
	}

	/** Every state the menu shows for one property, the current value first. */
	static <T extends Comparable<T>> List<BlockState> states(BlockState state, Property<T> property) {
		List<BlockState> out = new ArrayList<>();
		BlockState s = state;
		do {
			out.add(s);
			s = s.cycle(property);
		} while (s != state && out.size() < 32);
		return out;
	}

	static <T extends Comparable<T>> String valueName(BlockState state, Property<T> property) {
		return property.getName(state.getValue(property));
	}

	/** Server: a player picked a value in the menu. */
	static void turn(ServerPlayer player, BlockPos pos, int index, String value) {
		if (!Create6Config.WRENCH_MENU.get() || index < 0 || index >= TURNS.size()) return;
		ServerLevel level = player.getLevel();
		ItemStack wrench = player.getMainHandItem();
		if (!isWrench(wrench) || !level.isLoaded(pos) || !player.canInteractWith(pos, 1.0)) return;
		BlockState state = level.getBlockState(pos);
		if (!turnsFor(state, level, pos).contains(index)) return;
		BlockState turned = with(state, TURNS.get(index).property, value).orElse(state);
		if (turned == state || !turned.canSurvive(level, pos)) return;

		// as a right-click of the wrench on the block: spawn protection, the world border, adventure mode, claims
		Vec3 eyes = player.getEyePosition();
		Direction face = Direction.getNearest(eyes.x - pos.getX() - 0.5, eyes.y - pos.getY() - 0.5, eyes.z - pos.getZ() - 0.5);
		if (player.isSpectator() || !level.mayInteract(player, pos) || !player.mayUseItemAt(pos, face, wrench)) return;
		BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(pos), face, pos, false);
		PlayerInteractEvent.RightClickBlock event = ForgeHooks.onRightClickBlock(player, InteractionHand.MAIN_HAND, pos, hit);
		if (event.isCanceled() || event.getUseItem() == net.minecraftforge.eventbus.api.Event.Result.DENY || level.getBlockState(pos) != state) return;

		BlockState updated = state.getBlock() instanceof IWrenchable wrenchable
				? wrenchable.updateAfterWrenched(turned, new UseOnContext(player, InteractionHand.MAIN_HAND, hit))
				: Block.updateFromNeighbourShapes(turned, level, pos);
		if (!updated.is(state.getBlock())) return;
		KineticBlockEntity.switchToBlockState(level, pos, updated);
		if (level.getBlockEntity(pos) instanceof GeneratingKineticBlockEntity generator) generator.reActivateSource = true;
		com.simibubi.create.AllSoundEvents.WRENCH_ROTATE.playOnServer(level, pos, 1.0F, level.random.nextFloat() + 0.5F);
	}
}
