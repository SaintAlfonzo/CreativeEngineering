// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.fats;

import com.SaintAlfonzo.creativedelight.cooking.CauldronBoilingRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.AbstractCauldronBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Pack addition (food.md 3.22.1, dairy-fats-and-batter #4): Blubber boiled down to whale oil over heat, the way Hearth and
 * Harvest's sap cauldron boils sap. One Blubber is one level; a full cauldron loses one level per step down to 1, and
 * shows oil from the first step on. The last level fills one container item. Fewer than 3 Blubber never boil, and come
 * back when the cauldron is broken (loot table). Step time, container and result are the block's
 * {@link CauldronBoilingRecipe} (Creative Delight fats.js); without one the cauldron takes no Blubber.
 */
public class WhaleOilCauldronBlock extends AbstractCauldronBlock {
	public static final IntegerProperty LEVEL = IntegerProperty.create("level", 1, 3);
	/** False = Blubber, true = whale oil. */
	public static final BooleanProperty OIL = BooleanProperty.create("oil");
	/** A full Blubber cauldron over heat, until its first step to oil: the model leaves out the globs under the surface. */
	public static final BooleanProperty BOILING = BooleanProperty.create("boiling");
	private static final ResourceLocation BLUBBER = new ResourceLocation("creativedelight", "blubber");
	/** Ticks until the next look when there is no recipe (a reload may bring one). */
	private static final int NO_RECIPE_WAIT = 480;

	public WhaleOilCauldronBlock(Properties properties) {
		super(properties, CauldronInteraction.EMPTY);
		registerDefaultState(stateDefinition.any().setValue(LEVEL, 1).setValue(OIL, false).setValue(BOILING, false));
	}

	@Override
	public ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state) {
		return new ItemStack(Items.CAULDRON);
	}

	@Override
	public boolean isFull(BlockState state) {
		return state.getValue(LEVEL) == 3;
	}

	@Override
	protected double getContentHeight(BlockState state) {
		return (6.0D + state.getValue(LEVEL) * 3.0D) / 16.0D;
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(LEVEL, OIL, BOILING);
	}

	private static BlockState withHeat(BlockState state, BlockGetter level, BlockPos pos) {
		return state.setValue(BOILING, !state.getValue(OIL) && state.getValue(LEVEL) == 3 && CauldronBoilingRecipe.heated(level, pos));
	}

	/** Lighting, putting out, placing or taking the heat below changes the look at once. */
	@Override
	public BlockState updateShape(BlockState state, Direction side, BlockState neighbor, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
		return side == Direction.DOWN ? withHeat(state, level, pos) : super.updateShape(state, side, neighbor, level, pos, neighborPos);
	}

	private static boolean isBlubber(ItemStack stack) {
		Item blubber = ForgeRegistries.ITEMS.getValue(BLUBBER);
		return blubber != null && blubber != Items.AIR && stack.is(blubber);
	}

	@Override
	public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		ItemStack held = player.getItemInHand(hand);
		int amount = state.getValue(LEVEL);
		if (!state.getValue(OIL)) {
			if (amount == 3 || !isBlubber(held)) return InteractionResult.PASS;
			addBlubber(level, pos, player, held, state.setValue(LEVEL, amount + 1));
			return InteractionResult.sidedSuccess(level.isClientSide);
		}
		if (amount != 1) return InteractionResult.PASS;
		CauldronBoilingRecipe recipe = CauldronBoilingRecipe.of(level, this);
		if (recipe == null || !recipe.container().test(held)) return InteractionResult.PASS;
		if (!level.isClientSide) {
			ItemStack result = recipe.result().copy();
			level.setBlock(pos, Blocks.CAULDRON.defaultBlockState(), 3);
			if (!player.getAbilities().instabuild) held.shrink(1);
			if (!player.getInventory().add(result)) player.drop(result, false);
			level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
		}
		return InteractionResult.sidedSuccess(level.isClientSide);
	}

	private static void addBlubber(Level level, BlockPos pos, Player player, ItemStack held, BlockState next) {
		if (level.isClientSide) return;
		level.setBlock(pos, withHeat(next, level, pos), 3);
		if (!player.getAbilities().instabuild) held.shrink(1);
		level.playSound(null, pos, SoundEvents.SLIME_BLOCK_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
	}

	/** Starts the step timer when the cauldron fills up and after every boiled level. */
	@Override
	public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
		super.onPlace(state, level, pos, oldState, isMoving);
		if (!level.isClientSide && boils(state)) level.scheduleTick(pos, this, stepTicks(level));
	}

	private static boolean boils(BlockState state) {
		int amount = state.getValue(LEVEL);
		return state.getValue(OIL) ? amount > 1 : amount == 3;
	}

	private int stepTicks(Level level) {
		CauldronBoilingRecipe recipe = CauldronBoilingRecipe.of(level, this);
		return recipe == null ? NO_RECIPE_WAIT : recipe.stepTicks();
	}

	@Override
	public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (!boils(state)) return;
		if (!CauldronBoilingRecipe.heated(level, pos) || CauldronBoilingRecipe.of(level, this) == null) {
			BlockState now = withHeat(state, level, pos);
			if (now != state) level.setBlock(pos, now, 3);
			level.scheduleTick(pos, this, stepTicks(level));
			return;
		}
		level.setBlock(pos, state.setValue(LEVEL, state.getValue(LEVEL) - 1).setValue(OIL, true).setValue(BOILING, false), 3);
		level.playSound(null, pos, SoundEvents.LAVA_EXTINGUISH, SoundSource.BLOCKS, 0.5F, 2.6F + (random.nextFloat() - random.nextFloat()) * 0.8F);
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		if ((state.getValue(OIL) || boils(state)) && CauldronBoilingRecipe.heated(level, pos) && random.nextFloat() < 0.2F) {
			level.addParticle(ParticleTypes.BUBBLE_POP, pos.getX() + 0.5D + (random.nextDouble() * 0.6D - 0.3D), pos.getY() + 1.0D, pos.getZ() + 0.5D + (random.nextDouble() * 0.6D - 0.3D), 0.0D, 0.1D, 0.0D);
		}
	}

	/** Blubber on an empty cauldron starts the first level. */
	public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
		Level level = event.getLevel();
		BlockPos pos = event.getPos();
		ItemStack held = event.getItemStack();
		if (!isBlubber(held) || !level.getBlockState(pos).is(Blocks.CAULDRON)) return;
		Block cauldron = WhaleOilCauldron.BLOCK.get();
		if (CauldronBoilingRecipe.of(level, cauldron) == null) return;
		addBlubber(level, pos, event.getEntity(), held, cauldron.defaultBlockState());
		event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
		event.setCanceled(true);
	}
}
