// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.pets;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraftforge.event.entity.living.LivingConversionEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** The end of a pet's bond with its bed by a Poisonous Potato (PET-38), and its move to what the pet turns into (PET-39). */
public final class PetBonds {

	private PetBonds() {}

	/** Ahead of the pet's own clicks (sit, modes). On a baby the click goes on, for Quark's growth stop. */
	@SubscribeEvent(priority = EventPriority.HIGH)
	public static void onFeed(PlayerInteractEvent.EntityInteract event) {
		Player player = event.getEntity();
		if (!event.getItemStack().is(Items.POISONOUS_POTATO) || !(event.getTarget() instanceof LivingEntity pet)
				|| !pet.isAlive() || !Pets.isPet(pet) || !player.getUUID().equals(Pets.owner(pet)) || !Pets.slept(pet)) {
			return;
		}
		if (pet.level instanceof ServerLevel level) {
			Pets.forgetBed(pet);
			PetRecords.get(level.getServer()).remove(pet.getUUID());
			PetLines.send(level.getServer(), player.getUUID(), PetLines.Line.RELEASED, pet.getName());
			level.playSound(null, pet.getX(), pet.getY(), pet.getZ(), SoundEvents.GENERIC_EAT, SoundSource.NEUTRAL, 0.8F, 1.0F);
			if (!pet.isBaby() && !player.getAbilities().instabuild) event.getItemStack().shrink(1);
		}
		if (!pet.isBaby()) {
			event.setCanceled(true);
			event.setCancellationResult(InteractionResult.sidedSuccess(pet.level.isClientSide));
		}
	}

	/** Rotten Apple, Sinister Carrot: the new mob takes over the bed and the death count; the old one never comes back. */
	@SubscribeEvent
	public static void onConvert(LivingConversionEvent.Post event) {
		LivingEntity old = event.getEntity();
		LivingEntity now = event.getOutcome();
		if (!(old.level instanceof ServerLevel level) || old == now || !Pets.isPet(old)) return;
		PetRecords records = PetRecords.get(level.getServer());
		if (Pets.slept(old)) Pets.copyBed(old, now);
		int deaths = old.getPersistentData().getInt(PetRevival.DEATHS);
		if (deaths > 0) now.getPersistentData().putInt(PetRevival.DEATHS, deaths);
		records.remove(old.getUUID());
		records.copy(old.getUUID(), Integer.MAX_VALUE);
	}
}
