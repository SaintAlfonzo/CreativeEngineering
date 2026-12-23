package com.SaintAlfonzo.creativecompat.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.IPlantable;

/**
 * A Twigs silt pot filled with rooted dirt is soil for every plant, like a Supplementaries planter (which returns true
 * from {@code canSustainPlant} for any {@link IPlantable}): crops, saplings, cactus, sugar cane, nether wart, bushes.
 * Before, only {@code FlowerBlock}s went on it (Twigs' own mixin). An unfilled pot is unchanged. flower_pots.md 3.2.
 * Twigs' {@code use} (SRG m_6227_) answers CONSUME for every other item on a filled pot, so the held seed, sapling,
 * cane or cactus never reached its own placement: on the top face of a filled pot it now answers PASS for any item but
 * a shovel (empties the pot) and a flower (Twigs places it itself), and the item's {@code useOn} runs (POT-16).
 */
@Pseudo
@Mixin(targets = "com.ninni.twigs.block.enums.SiltPotBlock", remap = false)
public abstract class SiltPotSoilMixin extends Block {

	protected SiltPotSoilMixin(Properties properties) {
		super(properties);
	}

	@Override
	public boolean canSustainPlant(BlockState state, BlockGetter level, BlockPos pos, Direction facing, IPlantable plantable) {
		if (facing == Direction.UP && filled(state)) return true;
		return super.canSustainPlant(state, level, pos, facing, plantable);
	}

	@Inject(method = "m_6227_", at = @At("HEAD"), cancellable = true)
	private void ce$passToPlant(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand,
								BlockHitResult hit, CallbackInfoReturnable<InteractionResult> cir) {
		if (hit.getDirection() != Direction.UP || !filled(state)) return;
		ItemStack held = player.getItemInHand(hand);
		if (held.isEmpty() || held.getItem() instanceof ShovelItem) return;
		if (held.getItem() instanceof BlockItem block && block.getBlock() instanceof FlowerBlock) return;
		cir.setReturnValue(InteractionResult.PASS);
	}

	private static boolean filled(BlockState state) {
		for (var property : state.getProperties()) {
			if (property.getName().equals("filled") && property.getValueClass() == Boolean.class) {
				return (Boolean) state.getValue(property);
			}
		}
		return false;
	}
}
