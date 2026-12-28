// SPDX-License-Identifier: GPL-3.0-only
// After Create: Waxed Up 1.0.0 (Mr.Mulle, MIT; NOTICE-upstream-MIT.txt).
package com.SaintAlfonzo.creativeoxidation.spray;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import com.SaintAlfonzo.creativeoxidation.CreativeOxidation;
import com.SaintAlfonzo.creativeoxidation.OxidationRegistry;
import com.simibubi.create.content.kinetics.deployer.DeployerApplicationRecipe;
import com.simibubi.create.content.kinetics.deployer.DeployerBlockEntity;
import com.simibubi.create.content.kinetics.deployer.DeployerRecipeSearchEvent;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.BlockSnapshot;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;

/**
 * The sprays at work: a click on a block (by hand or deployer, before the block's own use, so a door does not open), copper
 * placed with a spray in the off hand, items on belts and depots under a deployer, and a glass bottle filled from a tank.
 */
public final class SprayEvents {
	private static final int BOTTLE = 250;

	private SprayEvents() {
	}

	public static void register() {
		MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGH, SprayEvents::onBottle);
		MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, SprayEvents::onPlace);
		MinecraftForge.EVENT_BUS.addListener(SprayEvents::onDeployerSearch);
	}

	/** From OxidationEvents' right-click listener. */
	public static void onUse(PlayerInteractEvent.RightClickBlock event, CopperSprayItem spray) {
		Level level = event.getLevel();
		BlockPos pos = event.getPos();
		if (!spray.treatment().applies(level.getBlockState(pos))) return;
		if (!level.isClientSide) {
			Player player = event.getEntity();
			if (spray.treatment().treat(level, pos).isEmpty()) return;
			level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, level.getBlockState(pos)));
			CopperSprayItem.playSound(level, pos);
			player.awardStat(Stats.ITEM_USED.get(spray));
			CopperSprayItem.spend(player, event.getHand());
		}
		event.setCanceled(true);
		event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
	}

	/** One use per placed block, one for a door; a block the placement only reshaped stays as it is. */
	private static void onPlace(BlockEvent.EntityPlaceEvent event) {
		if (!(event.getEntity() instanceof Player player) || !(event.getLevel() instanceof Level level) || level.isClientSide) return;
		if (!(player.getOffhandItem().getItem() instanceof CopperSprayItem spray)) return;
		List<BlockSnapshot> placed = event instanceof BlockEvent.EntityMultiPlaceEvent multi
				? multi.getReplacedBlockSnapshots() : List.of(event.getBlockSnapshot());
		Set<BlockPos> treated = new HashSet<>();
		for (BlockSnapshot snapshot : new ArrayList<>(placed)) {
			BlockPos pos = snapshot.getPos();
			if (treated.contains(pos) || placed.size() > 1 && snapshot.getReplacedBlock().is(level.getBlockState(pos).getBlock())) continue;
			if (!(player.getOffhandItem().getItem() instanceof CopperSprayItem)) return;
			List<BlockPos> changed = spray.treatment().treat(level, pos);
			if (changed.isEmpty()) continue;
			treated.addAll(changed);
			CopperSprayItem.playSound(level, pos);
			CopperSprayItem.spend(player, InteractionHand.OFF_HAND);
		}
	}

	private static void onBottle(PlayerInteractEvent.RightClickBlock event) {
		ItemStack held = event.getItemStack();
		if (!held.is(Items.GLASS_BOTTLE)) return;
		Level level = event.getLevel();
		BlockEntity tank = level.getBlockEntity(event.getPos());
		IFluidHandler handler = tank == null ? null : tank.getCapability(ForgeCapabilities.FLUID_HANDLER, event.getFace()).orElse(null);
		if (handler == null) return;
		for (int i = 0; i < handler.getTanks(); i++) {
			Fluid fluid = handler.getFluidInTank(i).getFluid();
			boolean coating = fluid == OxidationRegistry.COPPER_COATING_MIXTURE.get();
			if (!coating && fluid != OxidationRegistry.OXIDIZER_MIXTURE.get()) continue;
			FluidStack wanted = new FluidStack(fluid, BOTTLE);
			if (handler.drain(wanted, IFluidHandler.FluidAction.SIMULATE).getAmount() < BOTTLE) continue;
			if (!level.isClientSide) {
				handler.drain(wanted, IFluidHandler.FluidAction.EXECUTE);
				Player player = event.getEntity();
				ItemStack filled = new ItemStack(coating ? OxidationRegistry.COPPER_COATING.get() : OxidationRegistry.OXIDIZER.get());
				player.setItemInHand(event.getHand(), ItemUtils.createFilledResult(held, player, filled));
				player.awardStat(Stats.ITEM_USED.get(Items.GLASS_BOTTLE));
				level.playSound(null, event.getPos(), SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
			}
			event.setCanceled(true);
			event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
			return;
		}
	}

	private static void onDeployerSearch(DeployerRecipeSearchEvent event) {
		if (!(event.getInventory().getItem(1).getItem() instanceof CopperSprayItem spray)) return;
		ItemStack input = event.getInventory().getItem(0);
		event.addRecipe(() -> {
			ItemStack out = spray.treatment().treatItem(input);
			return out.isEmpty() ? Optional.empty() : Optional.of(sprayRecipe(event.getBlockEntity(), spray, input, out));
		}, 100);
	}

	private static DeployerApplicationRecipe sprayRecipe(DeployerBlockEntity deployer, CopperSprayItem spray, ItemStack input, ItemStack out) {
		ResourceLocation id = Registry.ITEM.getKey(input.getItem());
		return new ProcessingRecipeBuilder<>(params -> new SprayRecipe(params, deployer),
				new ResourceLocation(CreativeOxidation.MOD_ID, "spray/" + id.getNamespace() + "/" + id.getPath()))
				.require(Ingredient.of(input.getItem())).require(Ingredient.of(spray)).output(out).toolNotConsumed().build();
	}

	/**
	 * One item under a deployer. Create would break an empty spray itself and the bottle would be lost (upstream bug B1), so
	 * the recipe keeps the held item and the use is spent here, where Create rolls the result.
	 */
	private static final class SprayRecipe extends DeployerApplicationRecipe {
		private final DeployerBlockEntity deployer;

		private SprayRecipe(ProcessingRecipeBuilder.ProcessingRecipeParams params, DeployerBlockEntity deployer) {
			super(params);
			this.deployer = deployer;
		}

		@Override
		public List<ItemStack> rollResults(List<ProcessingOutput> outputs) {
			Level level = deployer.getLevel();
			if (level != null && !level.isClientSide && deployer.getPlayer() != null
					&& deployer.getPlayer().getMainHandItem().getItem() instanceof CopperSprayItem) {
				BlockState state = deployer.getBlockState();
				Direction facing = state.hasProperty(BlockStateProperties.FACING) ? state.getValue(BlockStateProperties.FACING) : Direction.DOWN;
				CopperSprayItem.playSound(level, deployer.getBlockPos().relative(facing, 2));
				CopperSprayItem.spend(deployer.getPlayer(), InteractionHand.MAIN_HAND);
			}
			return super.rollResults(outputs);
		}
	}
}
