// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.dyeing;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.ToolActions;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;
import vazkii.quark.content.mobs.entity.Shiba;

/**
 * The clicks Supplementaries has no hook for (feature_writeup/dyeing.md 3.4, 3.5, 3.7): glow ink on wool and carpet,
 * shears on overgrown and flowered blocks, a hoe on muddy mangrove roots, soap on a pet's collar.
 */
public final class DyeClicks {

	private static final ResourceLocation SOAP = new ResourceLocation("supplementaries", "soap");

	private DyeClicks() {}

	@SubscribeEvent
	public static void onBlock(PlayerInteractEvent.RightClickBlock event) {
		ItemStack stack = event.getItemStack();
		if (stack.isEmpty()) return;
		Level level = event.getLevel();
		BlockPos pos = event.getPos();
		BlockState state = level.getBlockState(pos);
		Block to;
		SoundEvent sound;
		if (stack.is(Items.GLOW_INK_SAC)) {
			to = ColorFamilies.glowing(state.getBlock());
			sound = SoundEvents.GLOW_INK_SAC_USE;
		} else if (stack.canPerformAction(ToolActions.SHEARS_CARVE)) {
			to = UncleanBlocks.tooled(state.getBlock(), "shears");
			sound = SoundEvents.GROWING_PLANT_CROP;
		} else if (stack.canPerformAction(ToolActions.HOE_TILL)) {
			to = UncleanBlocks.tooled(state.getBlock(), "hoe");
			sound = SoundEvents.HOE_TILL;
		} else {
			return;
		}
		if (to == null || state.is(ColorFamilies.NO_WORLD_DYE)) return;
		if (!WorldDye.change(level, event.getEntity(), event.getHand(), stack, pos, state, to, sound)) return;
		event.setCanceled(true);
		event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
	}

	/**
	 * An own pet's collar goes back to red, a dyed sheep to white. Supplementaries means to do both, but compares the held
	 * item with its registry entry, so its soap does nothing to a mob.
	 */
	@SubscribeEvent(priority = EventPriority.HIGH)
	public static void onMob(PlayerInteractEvent.EntityInteract event) {
		ItemStack stack = event.getItemStack();
		if (stack.isEmpty() || !SOAP.equals(ForgeRegistries.ITEMS.getKey(stack.getItem()))) return;
		Player player = event.getEntity();
		Entity target = event.getTarget();
		Level level = event.getLevel();
		if (player.isSpectator() || !washed(target, player, !level.isClientSide)) return;
		if (!level.isClientSide) {
			if (!player.getAbilities().instabuild) stack.shrink(1);
			level.playSound(null, target, SoundEvents.HONEYCOMB_WAX_ON, SoundSource.PLAYERS, 1.0F, 1.0F);
		}
		event.setCanceled(true);
		event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
	}

	/** Whether soap does something to {@code target}; done only with {@code change}. */
	private static boolean washed(Entity target, Player player, boolean change) {
		if (target instanceof Sheep sheep) {
			if (sheep.getColor() == DyeColor.WHITE) return false;
			if (change) sheep.setColor(DyeColor.WHITE);
			return true;
		}
		return target instanceof TamableAnimal pet && pet.isTame() && pet.isOwnedBy(player) && redCollar(pet, change);
	}

	/** False when the pet has no collar or a red one. */
	private static boolean redCollar(TamableAnimal pet, boolean change) {
		if (pet instanceof Wolf wolf) {
			if (wolf.getCollarColor() == DyeColor.RED) return false;
			if (change) wolf.setCollarColor(DyeColor.RED);
			return true;
		}
		if (pet instanceof Cat cat) {
			if (cat.getCollarColor() == DyeColor.RED) return false;
			if (change) cat.setCollarColor(DyeColor.RED);
			return true;
		}
		return ModList.get().isLoaded("quark") && Shibas.redCollar(pet, change);
	}

	private static final class Shibas {
		static boolean redCollar(TamableAnimal pet, boolean change) {
			if (!(pet instanceof Shiba shiba) || shiba.getCollarColor() == DyeColor.RED) return false;
			if (change) shiba.setCollarColor(DyeColor.RED);
			return true;
		}
	}
}
