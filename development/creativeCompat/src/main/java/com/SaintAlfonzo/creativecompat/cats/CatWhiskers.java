// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.cats;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.HashSet;

import com.SaintAlfonzo.creativecompat.CompatConfig;
import com.SaintAlfonzo.creativecompat.CreativeCompat;
import com.github.alexthe666.citadel.server.entity.IComandableMob;
import com.github.alexthe668.domesticationinnovation.DomesticationMod;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Cat Whiskers ({@code mobs/tweaks #16}, ruling PET-40 in plan_pet_overhaul.md). A tamed cat in wander mode drops one
 * after {@code [cats] whiskerWanderDays} of wandering on average, and one that plays with its owner's Feather on a Stick
 * (reaches the feather, or hits the mob it holds; one roll per cast) at {@code whiskerFeatherChance}. A drop starts a
 * {@link #COOLDOWN} for that cat. Sitting cats and wild cats drop none. Only loaded with Domestication Innovation.
 */
public final class CatWhiskers {

	private static final int DAY = 24000;
	private static final int COOLDOWN = DAY;
	private static final int CHECK_EVERY = 100;
	/** Persistent data of a cat: game time its next whisker may drop. */
	private static final String NEXT = "creativecompat:next_whisker";

	private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, CreativeCompat.MOD_ID);
	public static final RegistryObject<Item> WHISKER =
			ITEMS.register("cat_whisker", () -> new Item(new Item.Properties().tab(CreativeModeTab.TAB_BREWING)));

	/** Feather -> cats that had their roll on this cast. */
	private static final Map<Entity, Set<UUID>> PLAYED = new WeakHashMap<>();

	private CatWhiskers() {}

	public static void register(IEventBus modBus) {
		ITEMS.register(modBus);
	}

	/** Forge bus. */
	public static void onTick(LivingEvent.LivingTickEvent event) {
		if (!(event.getEntity() instanceof Cat cat) || cat.level.isClientSide || (cat.tickCount + cat.getId()) % CHECK_EVERY != 0
				|| !wandering(cat) || coolingDown(cat)) return;
		double days = CompatConfig.CATS.whiskerWanderDays.get();
		if (days <= 0) return;
		// the cooldown is the first part of the wait, the rest is chance
		double wait = Math.max(CHECK_EVERY, days * DAY - COOLDOWN);
		if (cat.getRandom().nextDouble() < CHECK_EVERY / wait) drop(cat);
	}

	/** A cat reached its owner's feather, or hit the mob the feather holds. */
	static void played(Entity feather, Cat cat) {
		if (cat.isOrderedToSit() || !cat.isTame() || coolingDown(cat)
				|| !PLAYED.computeIfAbsent(feather, f -> new HashSet<>()).add(cat.getUUID())) return;
		if (cat.getRandom().nextDouble() < CompatConfig.CATS.whiskerFeatherChance.get()) drop(cat);
	}

	/** Cozy's Wander mode on its cats, Domestication Innovation's wander command on others. */
	private static boolean wandering(Cat cat) {
		if (!cat.isTame() || cat.isOrderedToSit() || cat.isPassenger() || cat.isBaby()) return false;
		if (ModList.get().isLoaded("cozys_improved_cats") && CozyCats.isCozy(cat)) return CozyCats.inWander(cat);
		return DomesticationMod.CONFIG.trinaryCommandSystem.get() && cat instanceof IComandableMob commandable
				&& commandable.getCommand() == 0;
	}

	private static boolean coolingDown(Cat cat) {
		return cat.level.getGameTime() < cat.getPersistentData().getLong(NEXT);
	}

	private static void drop(Cat cat) {
		CompoundTag data = cat.getPersistentData();
		data.putLong(NEXT, cat.level.getGameTime() + COOLDOWN);
		cat.spawnAtLocation(new ItemStack(WHISKER.get()));
		cat.playSound(SoundEvents.CHICKEN_EGG, 0.4F, 1.6F);
	}
}
