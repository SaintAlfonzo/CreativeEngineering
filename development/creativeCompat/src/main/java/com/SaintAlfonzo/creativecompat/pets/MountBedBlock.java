// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.pets;

import com.SaintAlfonzo.creativecompat.CreativeCompat;
import com.github.alexthe668.domesticationinnovation.server.block.DITileEntityRegistry;
import com.github.alexthe668.domesticationinnovation.server.block.PetBedBlock;
import com.github.alexthe668.domesticationinnovation.server.block.PetBedBlockEntity;
import com.github.alexthe668.domesticationinnovation.server.misc.DICreativeModeTab;
import java.util.HashSet;
import java.util.List;
import java.util.ArrayList;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * The 2x2 pet beds for horses and other mounts: Large Pet Bed (16 colors) and Hay Bed (plan_pet_overhaul.md PET-36,
 * PET-52). A Domestication Innovation pet bed of four blocks, so everything in {@link PetRevival} applies; only the
 * north-west block (part 0) has the block entity, and every pet is linked to that one. Models, loot and names come from
 * tools/gen_mount_beds.py. Only loaded with Domestication Innovation.
 */
public final class MountBedBlock extends PetBedBlock {

	/** East half + 2 * south half. */
	public static final IntegerProperty PART = IntegerProperty.create("part", 0, 3);

	private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, CreativeCompat.MOD_ID);
	private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, CreativeCompat.MOD_ID);
	private static final List<RegistryObject<Block>> BEDS = new ArrayList<>();

	private MountBedBlock(String name, DyeColor color) {
		super(name, color);
		registerDefaultState(defaultBlockState().setValue(PART, 0));
	}

	public static void register(IEventBus modBus) {
		for (DyeColor color : DyeColor.values()) add("large_pet_bed_" + color.getName(), color);
		add("hay_bed", DyeColor.YELLOW);
		BLOCKS.register(modBus);
		ITEMS.register(modBus);
		modBus.addListener((FMLCommonSetupEvent event) -> event.enqueueWork(MountBedBlock::allowBlockEntity));
	}

	private static void add(String name, DyeColor color) {
		RegistryObject<Block> bed = BLOCKS.register(name, () -> new MountBedBlock(name, color));
		BEDS.add(bed);
		ITEMS.register(name, () -> new BlockItem(bed.get(), new Item.Properties().tab(DICreativeModeTab.INSTANCE)));
	}

	/** DI's pet bed block entity ticks only in blocks its type lists ({@code f_58915_} is BlockEntityType.validBlocks). */
	private static void allowBlockEntity() {
		BlockEntityType<?> type = DITileEntityRegistry.PET_BED.get();
		Set<Block> valid = new HashSet<>(ObfuscationReflectionHelper.<Set<Block>, BlockEntityType<?>>getPrivateValue(cast(), type, "f_58915_"));
		BEDS.forEach(bed -> valid.add(bed.get()));
		ObfuscationReflectionHelper.setPrivateValue(cast(), type, valid, "f_58915_");
	}

	@SuppressWarnings("unchecked")
	private static Class<BlockEntityType<?>> cast() {
		return (Class<BlockEntityType<?>>) (Class<?>) BlockEntityType.class;
	}

	/** Where a pet stands on the bed at {@code main}: the middle of all four blocks, or of a single one. */
	static Vec3 center(BlockPos main, BlockState state) {
		return state.getBlock() instanceof MountBedBlock ? new Vec3(main.getX() + 1, main.getY() + 0.5, main.getZ() + 1)
				: Vec3.upFromBottomCenterOf(main, 0.5);
	}

	private static BlockPos main(BlockPos pos, BlockState state) {
		int part = state.getValue(PART);
		return pos.offset(-(part & 1), 0, -(part >> 1));
	}

	private static BlockPos at(BlockPos main, int part) {
		return main.offset(part & 1, 0, part >> 1);
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(PART);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		BlockPos clicked = context.getClickedPos();
		Direction look = context.getHorizontalDirection();
		Direction right = look.getClockWise();
		// the clicked block is the near left one
		int west = Math.min(0, look.getStepX() + right.getStepX());
		int north = Math.min(0, look.getStepZ() + right.getStepZ());
		BlockPos main = clicked.offset(west, 0, north);
		Level level = context.getLevel();
		for (int part = 0; part < 4; part++) {
			BlockPos pos = at(main, part);
			if (!level.getBlockState(pos).canBeReplaced(context) || !level.getWorldBorder().isWithinBounds(pos)) return null;
		}
		return super.getStateForPlacement(context).setValue(PART, -west - 2 * north);
	}

	@Override
	public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
		super.setPlacedBy(level, pos, state, placer, stack);
		if (level.isClientSide) return;
		BlockPos main = main(pos, state);
		for (int part = 0; part < 4; part++) {
			BlockPos other = at(main, part);
			if (other.equals(pos)) continue;
			// 18: clients, no neighbor shape updates until all four stand
			level.setBlock(other, state.setValue(PART, part)
					.setValue(WATERLOGGED, level.getFluidState(other).getType() == Fluids.WATER), 18);
		}
		for (int part = 0; part < 4; part++) level.blockUpdated(at(main, part), this);
	}

	/** Gone as soon as a neighboring quarter is. */
	@Override
	public BlockState updateShape(BlockState state, Direction direction, BlockState other, LevelAccessor level, BlockPos pos, BlockPos otherPos) {
		int part = state.getValue(PART);
		boolean quarter = direction == ((part & 1) == 0 ? Direction.EAST : Direction.WEST)
				|| direction == (part >> 1 == 0 ? Direction.SOUTH : Direction.NORTH);
		if (quarter && !other.is(this)) {
			return state.getValue(WATERLOGGED) ? Blocks.WATER.defaultBlockState() : Blocks.AIR.defaultBlockState();
		}
		return super.updateShape(state, direction, other, level, pos, otherPos);
	}

	/** Part 0 drops the bed; in creative it goes first, without a drop. */
	@Override
	public void playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
		if (!level.isClientSide && player.isCreative() && state.getValue(PART) != 0) {
			BlockPos main = main(pos, state);
			BlockState first = level.getBlockState(main);
			if (first.is(this) && first.getValue(PART) == 0) {
				level.setBlock(main, first.getValue(WATERLOGGED) ? Blocks.WATER.defaultBlockState() : Blocks.AIR.defaultBlockState(), 35);
			}
		}
		super.playerWillDestroy(level, pos, state, player);
	}

	@Override
	public PushReaction getPistonPushReaction(BlockState state) {
		return PushReaction.BLOCK;
	}

	/** A pet on any quarter is on the bed at part 0. */
	@Override
	public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
		BlockPos main = main(pos, state);
		BlockState first = level.getBlockState(main);
		if (first.is(this) && first.getValue(PART) == 0) super.entityInside(first, level, main, entity);
	}

	/** Turned as a whole (structures), each quarter takes the place it turns to. */
	@Override
	public BlockState rotate(BlockState state, Rotation rotation) {
		int part = state.getValue(PART);
		for (int i = 0; i < rotation.ordinal(); i++) part = (part >> 1 ^ 1) | (part & 1) << 1;
		return super.rotate(state, rotation).setValue(PART, part);
	}

	@Override
	public BlockState mirror(BlockState state, Mirror mirror) {
		int part = state.getValue(PART);
		if (mirror == Mirror.FRONT_BACK) part ^= 1;
		if (mirror == Mirror.LEFT_RIGHT) part ^= 2;
		Direction facing = mirror.mirror(state.getValue(FACING));
		return state.setValue(FACING, facing).setValue(PART, part);
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return state.getValue(PART) == 0 ? new PetBedBlockEntity(pos, state) : null;
	}
}
