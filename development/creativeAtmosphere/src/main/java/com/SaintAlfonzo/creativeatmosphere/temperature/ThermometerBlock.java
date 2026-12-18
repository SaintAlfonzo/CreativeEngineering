// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature;

import java.util.List;

import com.SaintAlfonzo.creativeatmosphere.CreativeAtmosphere;
import com.SaintAlfonzo.creativeatmosphere.glass.AtmosphereGlass;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.fml.ModList;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.Material;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * The Thermometer on a wall, {@code creativeatmosphere:thermometer} (rows temperature #150, #168; CA-33, CA-38, CA-42):
 * a gauge in Create's gauge art, a needle on a half dial, flat on the side of a block. Cold Sweat's Thermometer places it
 * ({@link #place}, called from {@code mixin/ColdSweatThermometerMixin}) and is what it drops. No item of its own;
 * registered only with Cold Sweat. The needle, WTHIT ({@link WthitThermometer}) and, with Create, the hover label show the
 * temperature where it hangs ({@link ThermometerBlockEntity}).
 */
public class ThermometerBlock extends Block implements SimpleWaterloggedBlock, EntityBlock {

	public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, CreativeAtmosphere.MOD_ID);
	public static final RegistryObject<Block> BLOCK = BLOCKS.register("thermometer", () -> new ThermometerBlock(
			BlockBehaviour.Properties.of(Material.DECORATION).strength(0.3F).sound(SoundType.METAL).noCollission().noOcclusion().noLootTable()));

	public static final DeferredRegister<BlockEntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, CreativeAtmosphere.MOD_ID);
	@SuppressWarnings("DataFlowIssue")
	public static final RegistryObject<BlockEntityType<ThermometerBlockEntity>> ENTITY = ENTITIES.register("thermometer",
			() -> BlockEntityType.Builder.of(ThermometerBlock::entity, BLOCK.get()).build(null));

	/** Away from the wall. */
	public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
	public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

	private static final VoxelShape NORTH = Block.box(0, 1, 14.5, 16, 15, 16), SOUTH = Block.box(0, 1, 0, 16, 15, 1.5),
			WEST = Block.box(14.5, 1, 0, 16, 15, 16), EAST = Block.box(0, 1, 0, 1.5, 15, 16);

	/** Only with Cold Sweat: the block, and the item model drawn upside down without the temperature steps (row temperature #160). */
	public static void register(IEventBus modBus) {
		BLOCKS.register(modBus);
		ENTITIES.register(modBus);
		modBus.addListener((net.minecraftforge.event.AddPackFindersEvent event) ->
				AtmosphereGlass.builtInPack(event, "thermometer", "Thermometer"));
	}

	ThermometerBlock(Properties properties) {
		super(properties);
		registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(WATERLOGGED, false));
	}

	/** With Create, the block entity that also shows Create's hover label. */
	private static ThermometerBlockEntity entity(BlockPos pos, BlockState state) {
		return ModList.get().isLoaded("create") ? com.SaintAlfonzo.creativeatmosphere.compat.ThermometerHover.make(pos, state)
				: new ThermometerBlockEntity(pos, state);
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return entity(pos, state);
	}

	@Override
	@SuppressWarnings("unchecked")
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
		if (type != ENTITY.get()) return null;
		BlockEntityTicker<ThermometerBlockEntity> ticker = level.isClientSide ? ThermometerBlockEntity::clientTick : ThermometerBlockEntity::serverTick;
		return (BlockEntityTicker<T>) ticker;
	}

	private static Item item() {
		Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation("cold_sweat", "thermometer"));
		return item == null ? Items.AIR : item;
	}

	/** The Thermometer used on a block: placed on a side that is whole behind it; PASS (nothing done) anywhere else. */
	public static InteractionResult place(UseOnContext use) {
		Direction side = use.getClickedFace();
		Player player = use.getPlayer();
		ItemStack stack = use.getItemInHand();
		if (side.getAxis().isVertical() || stack.isEmpty()) return InteractionResult.PASS;
		BlockPlaceContext at = new BlockPlaceContext(use);
		Level level = use.getLevel();
		BlockPos pos = at.getClickedPos();
		BlockState state = BLOCK.get().defaultBlockState().setValue(FACING, side)
				.setValue(WATERLOGGED, level.getFluidState(pos).getType() == Fluids.WATER);
		if (!at.canPlace() || !state.canSurvive(level, pos) || player != null && !player.mayUseItemAt(pos, side, stack)
				|| !level.setBlock(pos, state, Block.UPDATE_ALL_IMMEDIATE)) return InteractionResult.PASS;
		SoundType sound = state.getSoundType(level, pos, player);
		level.playSound(player, pos, sound.getPlaceSound(), net.minecraft.sounds.SoundSource.BLOCKS, (sound.getVolume() + 1) / 2, sound.getPitch() * 0.8F);
		level.gameEvent(GameEvent.BLOCK_PLACE, pos, GameEvent.Context.of(player, state));
		if (player == null || !player.getAbilities().instabuild) stack.shrink(1);
		return InteractionResult.sidedSuccess(level.isClientSide);
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, WATERLOGGED);
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return switch (state.getValue(FACING)) {
			case SOUTH -> SOUTH;
			case WEST -> WEST;
			case EAST -> EAST;
			default -> NORTH;
		};
	}

	@Override
	public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
		Direction facing = state.getValue(FACING);
		BlockPos wall = pos.relative(facing.getOpposite());
		return level.getBlockState(wall).isFaceSturdy(level, wall, facing);
	}

	@Override
	public BlockState updateShape(BlockState state, Direction side, BlockState other, LevelAccessor level, BlockPos pos, BlockPos from) {
		if (state.getValue(WATERLOGGED)) level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
		return side == state.getValue(FACING).getOpposite() && !state.canSurvive(level, pos) ? Blocks.AIR.defaultBlockState() : state;
	}

	@Override
	public FluidState getFluidState(BlockState state) {
		return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
	}

	@Override
	public BlockState rotate(BlockState state, Rotation rotation) {
		return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
	}

	@Override
	public BlockState mirror(BlockState state, Mirror mirror) {
		return state.rotate(mirror.getRotation(state.getValue(FACING)));
	}

	/** One Thermometer; no loot table, whose item id would log an error without Cold Sweat. */
	@Override
	public List<ItemStack> getDrops(BlockState state, LootContext.Builder loot) {
		return item() == Items.AIR ? List.of() : List.of(new ItemStack(item()));
	}

	@Override
	public ItemStack getCloneItemStack(BlockState state, HitResult target, BlockGetter level, BlockPos pos, Player player) {
		return new ItemStack(item());
	}
}
