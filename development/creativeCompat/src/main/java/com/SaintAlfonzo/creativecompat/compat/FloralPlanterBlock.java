// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.compat;

import javax.annotation.Nullable;

import net.mehvahdjukaar.supplementaries.common.block.blocks.PlanterBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.common.IPlantable;

/**
 * {@link FloralPlanter}'s block. From Supplementaries' planter (the superclass): soil for any plant on top, no random
 * offset for it, the {@code extended} state (soil up to the rim under a plant), rooted dirt under a growing tree. From its
 * flower box: 3 places in a row, picked by where the block is clicked; a plant goes in from the hand, an empty main hand
 * takes it back, breaking the block drops them.
 */
public class FloralPlanterBlock extends PlanterBlock implements EntityBlock {

	public static final int PLACES = 3;
	public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
	/** The brightest plant inside. */
	public static final IntegerProperty LIGHT_LEVEL = IntegerProperty.create("light_level", 0, 15);

	private static final TagKey<Item> BOX_PLANTS = ItemTags.create(new ResourceLocation("supplementaries", "flower_box_plantable"));
	/** The foot and the rim of the model; what stands on it meets the planter's own collision (15 px high). */
	private static final VoxelShape SHAPE = Shapes.or(Block.box(2, 0, 2, 14, 8, 14), Block.box(0, 8, 0, 16, 16, 16));

	public FloralPlanterBlock(Properties properties) {
		super(properties);
		registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(LIGHT_LEVEL, 0));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(FACING, LIGHT_LEVEL);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		BlockState state = super.getStateForPlacement(context);
		return state == null ? null : state.setValue(FACING, context.getHorizontalDirection().getOpposite());
	}

	@Override
	@SuppressWarnings("deprecation")
	public BlockState rotate(BlockState state, Rotation rotation) {
		return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
	}

	@Override
	@SuppressWarnings("deprecation")
	public BlockState mirror(BlockState state, Mirror mirror) {
		return state.setValue(FACING, mirror.mirror(state.getValue(FACING)));
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	public boolean canSustainPlant(BlockState state, BlockGetter level, BlockPos pos, Direction facing, IPlantable plantable) {
		return facing == Direction.UP || super.canSustainPlant(state, level, pos, facing, plantable);
	}

	@Nullable
	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new FloralPlanterBlockEntity(pos, state);
	}

	/** What goes inside: the flower box's plants, but none that is two blocks tall (those grow on top). */
	public static boolean goesInside(ItemStack stack) {
		if (!(stack.getItem() instanceof BlockItem item) || stack.is(PlantBoxModels.NOT_IN_BOXES)) return false;
		Block plant = item.getBlock();
		if (plant instanceof DoublePlantBlock || plant.defaultBlockState().is(BlockTags.TALL_FLOWERS)) return false;
		return stack.is(BOX_PLANTS) || PlantBoxModels.specialModel(item) != null;
	}

	/** The place under a hit: along the block's width, from its left as the flower box counts them. */
	static int placeAt(Direction facing, BlockPos pos, Vec3 hit) {
		double along = facing.getAxis() == Direction.Axis.X ? hit.z - pos.getZ() : hit.x - pos.getX();
		int place = Mth.clamp((int) (along * PLACES), 0, PLACES - 1);
		return facing == Direction.WEST || facing == Direction.SOUTH ? PLACES - 1 - place : place;
	}

	/**
	 * A plant for the inside goes in where the block is clicked; on a taken place the click does nothing, so it is not
	 * planted on top by mistake (sneaking does plant it there). Everything else passes, so tall flowers and saplings no
	 * box takes go on top when the top is clicked.
	 */
	@SuppressWarnings("deprecation")
	@Override
	public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand,
			BlockHitResult hit) {
		if (!(level.getBlockEntity(pos) instanceof FloralPlanterBlockEntity planter)) return InteractionResult.PASS;
		int place = placeAt(state.getValue(FACING), pos, hit.getLocation());
		ItemStack held = player.getItemInHand(hand);
		if (held.isEmpty()) {
			if (hand != InteractionHand.MAIN_HAND || planter.get(place).isEmpty()) return InteractionResult.PASS;
			if (!level.isClientSide) player.setItemInHand(hand, planter.set(place, ItemStack.EMPTY));
		} else {
			if (!goesInside(held)) return InteractionResult.PASS;
			if (!planter.get(place).isEmpty()) return InteractionResult.CONSUME;
			if (!level.isClientSide) {
				ItemStack one = held.copy();
				one.setCount(1);
				planter.set(place, one);
				if (!player.getAbilities().instabuild) held.shrink(1);
				level.playSound(null, pos, SoundEvents.CROP_PLANTED, SoundSource.BLOCKS, 1f, level.random.nextFloat() * 0.1f + 0.95f);
			}
		}
		level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
		return InteractionResult.sidedSuccess(level.isClientSide);
	}

	/** The planter comes from the loot table; the plants inside drop here (mined, exploded, replaced by rooted dirt). */
	@SuppressWarnings("deprecation")
	@Override
	public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
		if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof FloralPlanterBlockEntity planter) {
			for (int i = 0; i < PLACES; i++) {
				Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), planter.get(i));
			}
		}
		super.onRemove(state, level, pos, newState, moved);
	}
}
