// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.cats;

import com.SaintAlfonzo.creativecompat.pets.MountBedBlock;
import com.github.alexthe668.domesticationinnovation.server.block.PetBedBlock;
import com.github.alexthe668.domesticationinnovation.server.block.PetBedBlockEntity;
import java.util.Optional;
import java.util.UUID;
import net.cozy.cozysimprovedcats.config.ModConfig;
import net.cozy.cozysimprovedcats.entity.custom.ImprovedCatEntity;
import net.cozy.cozysimprovedcats.entity.state.CatHomeService;
import net.cozy.cozysimprovedcats.entity.state.CatWorldState;
import net.cozy.cozysimprovedcats.item.ModItems;
import net.cozy.cozysimprovedcats.menu.CatBedMenu;
import net.cozy.cozysimprovedcats.platform.ExtendedMenuProvider;
import net.cozy.cozysimprovedcats.util.MessageUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * Domestication Innovation's pet bed as a Cozy cat's home, in place of Cozy's own Cat Bed (PET-51). Cozy keeps homes in
 * its world ledger under a bed id; here that id and the bed's owner sit in the pet bed's persistent data. A pet bed has
 * no home until a player claims it: with the Training String, or by opening the home menu beside an own cat. Only
 * loaded with Cozy's Improved Cats and Domestication Innovation.
 */
public final class CatHomes {

	private static final String KEY = "creativecompat:cat_home";
	private static final double REACH = 8.0;

	private CatHomes() {}

	/** The 2x2 mount beds are no cat homes. */
	public static boolean isPetBed(Level level, BlockPos pos) {
		Block block = level.getBlockState(pos).getBlock();
		return block instanceof PetBedBlock && !(block instanceof MountBedBlock);
	}

	/** {@code CatHomeService.validBed} for a pet bed in a loaded chunk. */
	public static Optional<CatWorldState.Home> home(ServerLevel level, PetBedBlockEntity bed) {
		CompoundTag saved = bed.getPersistentData().getCompound(KEY);
		if (!saved.hasUUID("Id") || !saved.hasUUID("Owner")) return Optional.empty();
		GlobalPos at = GlobalPos.of(level.dimension(), bed.getBlockPos());
		return CatWorldState.get(level).home(saved.getUUID("Id"))
				.filter(home -> home.owner().equals(saved.getUUID("Owner")) && home.location().equals(at));
	}

	/** Makes the bed the player's, unless another player's cat lives there. */
	public static void claim(ServerLevel level, BlockPos pos, Player player) {
		if (!ModConfig.INSTANCE.homes.enabled || !isPetBed(level, pos) || !(level.getBlockEntity(pos) instanceof PetBedBlockEntity bed)) return;
		CatWorldState.Home current = home(level, bed).orElse(null);
		if (current != null && (current.owner().equals(player.getUUID()) || current.pet().isPresent())) return;
		if (current != null) CatWorldState.get(level).removeHome(current.id(), current.owner());
		UUID id = UUID.randomUUID();
		CatWorldState.Change added = CatWorldState.get(level).addHome(new CatWorldState.Home(id, player.getUUID(),
				GlobalPos.of(level.dimension(), pos.immutable()), Optional.empty(),
				Math.min(8, ModConfig.INSTANCE.homes.maxRoamingRadius)));
		if (added != CatWorldState.Change.SUCCESS) return;
		CompoundTag saved = new CompoundTag();
		saved.putUUID("Id", id);
		saved.putUUID("Owner", player.getUUID());
		bed.getPersistentData().put(KEY, saved);
		bed.setChanged();
	}

	/** The bed is gone: its cat, when loaded, falls back to Follow. An unloaded one does so as it loads. */
	public static void bedRemoved(ServerLevel level, BlockPos pos) {
		if (!(level.getBlockEntity(pos) instanceof PetBedBlockEntity bed)) return;
		CatWorldState.Home home = home(level, bed).orElse(null);
		if (home == null) return;
		CatWorldState ledger = CatWorldState.get(level);
		if (ledger.removeHome(home.id(), home.owner()) != CatWorldState.Change.SUCCESS) return;
		UUID cat = home.pet().flatMap(ledger::pet).flatMap(CatWorldState.Pet::entity).orElse(null);
		if (cat == null) return;
		for (ServerLevel other : level.getServer().getAllLevels()) {
			if (other.getEntity(cat) instanceof ImprovedCatEntity loaded) {
				CatHomeService.reconcile(loaded);
				return;
			}
		}
	}

	/** Right-click on a pet bed opens Cozy's home menu when the bed is a home or an own cat is near. */
	@SubscribeEvent
	public static void onUseBed(PlayerInteractEvent.RightClickBlock event) {
		Player player = event.getEntity();
		Level level = event.getLevel();
		BlockPos pos = event.getPos();
		if (player.isSecondaryUseActive() || player.isSpectator() || event.getUseBlock() == Event.Result.DENY
				|| !isPetBed(level, pos) || event.getItemStack().is(ModItems.TRAINING_STRING)
				|| !ModConfig.INSTANCE.homes.enabled) {
			return;
		}
		boolean near = !level.getEntitiesOfClass(ImprovedCatEntity.class, new AABB(pos).inflate(REACH),
				cat -> player.getUUID().equals(cat.getOwnerUUID())).isEmpty();
		// the client does not know a bed's home; the swing is all it decides
		if (level.isClientSide) {
			if (near && event.getHand() == InteractionHand.MAIN_HAND) finish(event, InteractionResult.SUCCESS);
			return;
		}
		if (!(level instanceof ServerLevel server) || !(player instanceof ServerPlayer actor)
				|| !(server.getBlockEntity(pos) instanceof PetBedBlockEntity bed)) {
			return;
		}
		if (!near && home(server, bed).isEmpty()) return;
		if (event.getHand() == InteractionHand.MAIN_HAND) {
			if (near) claim(server, pos, player);
			CatBedMenu.provider(actor, pos).ifPresentOrElse(
					menu -> ExtendedMenuProvider.open(actor, menu),
					() -> MessageUtil.send(actor, Component.translatable("home.cozys-improved-cats.not_owner"), true));
		}
		finish(event, InteractionResult.CONSUME);
	}

	private static void finish(PlayerInteractEvent.RightClickBlock event, InteractionResult result) {
		event.setCanceled(true);
		event.setCancellationResult(result);
	}
}
