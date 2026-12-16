// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.crops;

import com.SaintAlfonzo.creativedelight.CDConfig;
import com.SaintAlfonzo.creativedelight.CreativeDelight;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.Material;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.common.IPlantable;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.List;

/**
 * Cranberries planted under water (row crops #70, plan_scratchpad_1214.md R36, R65). A cranberry used on soil under still
 * water plants this stem; it grows up to the surface, at most {@link #MAX_DEPTH} blocks, and Fruits Delight's own cranberry
 * bush grows on top, above the water. The bush ripens as on land, and picking it over water gives twice the berries
 * ({@link #waterYield}). The bush on land is unchanged. Without Fruits Delight nothing plants a stem.
 */
public final class CranberryStem extends Block implements LiquidBlockContainer, BonemealableBlock {

	/** Deepest water a stem is planted in. */
	static final int MAX_DEPTH = 4;
	static final ResourceLocation BUSH = new ResourceLocation("fruitsdelight", "cranberry_bush");
	static final ResourceLocation BERRY = new ResourceLocation("fruitsdelight", "cranberry");

	private static final VoxelShape SHAPE = Block.box(3, 0, 3, 13, 16, 13);

	private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, CreativeDelight.MOD_ID);
	public static final RegistryObject<Block> STEM = BLOCKS.register("cranberry_stem", CranberryStem::new);

	private CranberryStem() {
		super(BlockBehaviour.Properties.of(Material.WATER_PLANT).noCollission().randomTicks().instabreak().sound(SoundType.WET_GRASS));
	}

	public static void register(IEventBus modBus) {
		BLOCKS.register(modBus);
	}

	private static Item berry() {
		return ForgeRegistries.ITEMS.getValue(BERRY);
	}

	private static boolean soil(BlockState state) {
		return state.is(BlockTags.DIRT) || state.is(BlockTags.SAND) || state.is(Blocks.CLAY) || state.is(Blocks.GRAVEL) || state.is(Blocks.FARMLAND);
	}

	private static boolean stillWater(LevelReader level, BlockPos pos) {
		FluidState fluid = level.getFluidState(pos);
		return fluid.is(FluidTags.WATER) && fluid.isSource();
	}

	// ── planting ──

	@SubscribeEvent
	public static void onUse(PlayerInteractEvent.RightClickBlock event) {
		ItemStack stack = event.getItemStack();
		if (!BERRY.equals(ForgeRegistries.ITEMS.getKey(stack.getItem()))) return;
		Level level = event.getLevel();
		BlockPos at = event.getPos().relative(event.getFace() == null ? Direction.UP : event.getFace());
		if (!level.getBlockState(at).is(Blocks.WATER) || !soil(level.getBlockState(at.below()))) return;
		Player player = event.getEntity();
		if (!player.mayUseItemAt(at, Direction.UP, stack)) return;
		// the bush itself must not take the water's place
		event.setCanceled(true);
		int depth = 1;
		while (depth <= MAX_DEPTH && stillWater(level, at.above(depth))) depth++;
		if (depth > MAX_DEPTH || !stillWater(level, at) || !level.isEmptyBlock(at.above(depth))) {
			event.setCancellationResult(InteractionResult.FAIL);
			if (!level.isClientSide) player.displayClientMessage(Component.translatable("creativedelight.cranberry_stem.too_deep", MAX_DEPTH), true);
			return;
		}
		event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
		if (level.isClientSide) return;
		level.setBlock(at, STEM.get().defaultBlockState(), 3);
		level.playSound(null, at, SoundType.WET_GRASS.getPlaceSound(), SoundSource.BLOCKS, 1.0F, 0.9F);
		if (!player.getAbilities().instabuild) stack.shrink(1);
	}

	// ── growing ──

	@Override
	public boolean isRandomlyTicking(BlockState state) {
		return true;
	}

	@Override
	public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (random.nextInt(5) == 0) grow(level, pos);
	}

	private boolean canGrow(BlockGetter level, BlockPos pos) {
		BlockState above = level.getBlockState(pos.above());
		return above.is(Blocks.WATER) && above.getFluidState().isSource() || above.isAir() && ForgeRegistries.BLOCKS.containsKey(BUSH);
	}

	private void grow(ServerLevel level, BlockPos pos) {
		if (!canGrow(level, pos)) return;
		BlockPos up = pos.above();
		if (!level.getBlockState(up).isAir()) {
			level.setBlock(up, defaultBlockState(), 3);
			return;
		}
		BlockState bush = ForgeRegistries.BLOCKS.getValue(BUSH).defaultBlockState();
		if (bush.hasProperty(BlockStateProperties.AGE_4)) bush = bush.setValue(BlockStateProperties.AGE_4, 0);
		level.setBlock(up, bush, 3);
	}

	@Override
	public boolean isValidBonemealTarget(BlockGetter level, BlockPos pos, BlockState state, boolean client) {
		return canGrow(level, pos);
	}

	@Override
	public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
		return true;
	}

	@Override
	public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
		grow(level, pos);
	}

	/** The stack picked from a bush at {@code pos}, doubled on a stem. */
	public static ItemStack waterYield(Level level, BlockPos pos, ItemStack stack) {
		if (level != null && !level.isClientSide && level.getBlockState(pos.below()).is(STEM.get())) {
			stack.setCount((int) Math.min(stack.getMaxStackSize(), Math.round(stack.getCount() * CDConfig.CROP_DROPS.cranberryWaterYield())));
		}
		return stack;
	}

	// ── standing ──

	@Override
	public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
		BlockState below = level.getBlockState(pos.below());
		return below.is(this) || soil(below);
	}

	/** Only the cranberry bush stands on it. */
	@Override
	public boolean canSustainPlant(BlockState state, BlockGetter level, BlockPos pos, Direction facing, IPlantable plant) {
		return facing == Direction.UP && plant instanceof Block b && BUSH.equals(ForgeRegistries.BLOCKS.getKey(b));
	}

	@Override
	public BlockState updateShape(BlockState state, Direction direction, BlockState neighbor, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
		if (direction == Direction.DOWN && !canSurvive(state, level, pos)) level.scheduleTick(pos, this, 1);
		level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
		return super.updateShape(state, direction, neighbor, level, pos, neighborPos);
	}

	@Override
	public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (!canSurvive(state, level, pos)) level.destroyBlock(pos, true);
	}

	@Override
	public FluidState getFluidState(BlockState state) {
		return Fluids.WATER.getSource(false);
	}

	@Override
	public boolean canPlaceLiquid(BlockGetter level, BlockPos pos, BlockState state, Fluid fluid) {
		return false;
	}

	@Override
	public boolean placeLiquid(LevelAccessor level, BlockPos pos, BlockState state, FluidState fluid) {
		return false;
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	/** The planted berry comes back from a stem without a bush; with one, the bush drops its own. */
	@Override
	public List<ItemStack> getDrops(BlockState state, LootContext.Builder builder) {
		return List.of();
	}

	@Override
	public void playerDestroy(Level level, Player player, BlockPos pos, BlockState state, @javax.annotation.Nullable net.minecraft.world.level.block.entity.BlockEntity be, ItemStack tool) {
		super.playerDestroy(level, player, pos, state, be, tool);
		if (!level.getBlockState(pos.above()).is(this) && !BUSH.equals(ForgeRegistries.BLOCKS.getKey(level.getBlockState(pos.above()).getBlock()))
				&& !level.isClientSide && berry() != null) {
			popResource(level, pos, new ItemStack(berry()));
		}
	}

	@Override
	public ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state) {
		return berry() == null ? ItemStack.EMPTY : new ItemStack(berry());
	}
}
