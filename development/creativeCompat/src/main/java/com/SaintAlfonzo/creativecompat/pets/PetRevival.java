// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.pets;

import com.github.alexthe666.citadel.server.entity.IComandableMob;
import com.github.alexthe668.domesticationinnovation.server.entity.TameableUtils;
import com.github.alexthe668.domesticationinnovation.server.misc.DIWorldData;
import com.github.alexthe668.domesticationinnovation.server.misc.RespawnRequest;
import com.mojang.logging.LogUtils;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;
import org.slf4j.Logger;

/**
 * Domestication Innovation's pet beds bring a pet back whole (feature_writeup/plan_pet_overhaul.md step 1). DI keeps
 * only {@code addAdditionalSaveData}, which drops other mods' data and gives a Cozy cat a new identity. Here the death
 * files the full entity data in {@link PetRecords} ({@code mixin.DiPetDeathMixin}) and the bed's own tick revives from
 * it ({@code mixin.DiPetBedRevivalMixin}). Only loaded with Domestication Innovation.
 */
public final class PetRevival {

	private static final Logger LOGGER = LogUtils.getLogger();
	private static final long DAY = 24000L;
	private static final int IMMUNE_TICKS = 15 * 20;
	private static final String IMMUNE_UNTIL = "creativecompat:pet_immune_until";
	public static final String DEATHS = "creativecompat:pet_deaths";

	private PetRevival() {}

	private static boolean isCozy(Entity entity) {
		return ModList.get().isLoaded("cozys_improved_cats") && CozyRevival.isCat(entity);
	}

	/** Files a dying pet that has slept in a pet bed. False: nothing filed, DI's own request stands. */
	public static boolean recordDeath(LivingEntity pet, BlockPos bed) {
		if (!(pet.level instanceof ServerLevel level)) return false;
		UUID owner = TameableUtils.getOwnerUUIDOf(pet);
		ResourceLocation type = ForgeRegistries.ENTITY_TYPES.getKey(pet.getType());
		if (owner == null || type == null) return false;
		try {
			CompoundTag data = pet.saveWithoutId(new CompoundTag());
			data.remove("Passengers");
			data.remove("Leash");
			PetRecords.get(level.getServer()).put(new PetRecords.Entry(pet.getUUID(), owner, type.toString(), data, bed,
					TameableUtils.getPetBedDimension(pet), level.getDayTime() / DAY, level.getGameTime()));
			return true;
		} catch (RuntimeException e) {
			LOGGER.error("[creativecompat] could not save the data of dead pet {}", pet, e);
			return false;
		}
	}

	/** A death another mod cancels after DI has seen it leaves a living pet, so its record goes. */
	@SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
	public static void onDeath(LivingDeathEvent event) {
		if (event.isCanceled() && event.getEntity().level instanceof ServerLevel level && TameableUtils.isTamed(event.getEntity())) {
			PetRecords.get(level.getServer()).remove(event.getEntity().getUUID());
		}
	}

	@SubscribeEvent
	public static void onAttack(LivingAttackEvent event) {
		LivingEntity pet = event.getEntity();
		if (!pet.level.isClientSide && !event.getSource().isBypassInvul() && pet.getPersistentData().contains(IMMUNE_UNTIL)
				&& pet.level.getGameTime() < pet.getPersistentData().getLong(IMMUNE_UNTIL)) {
			event.setCanceled(true);
		}
	}

	/** Every tick of a loaded pet bed; looks once a second. */
	public static void bedTick(ServerLevel level, BlockPos bed, BlockState state) {
		if (level.getDayTime() % DAY == 1L) dropOldCatRequests(level, bed);
		if ((level.getGameTime() + bed.asLong()) % 20 != 0) return;
		PetRecords records = PetRecords.get(level.getServer());
		for (PetRecords.Entry entry : records.atBed(level.dimension().toString(), bed)) {
			if (isDue(level, entry) && ownerReady(level, entry.owner()) && revive(level, bed, state, entry)) {
				records.remove(entry.pet());
			}
		}
	}

	/**
	 * DI requests of Cozy cats from before this class: that death gave a Cat Collar too, and DI's copy would be a second
	 * cat with a new identity. Runs ahead of DI's own revival in the same tick.
	 */
	private static void dropOldCatRequests(ServerLevel level, BlockPos bed) {
		DIWorldData data = DIWorldData.get(level);
		if (data == null) return;
		for (RespawnRequest request : data.getRespawnRequestsFor(level, bed)) {
			if ("cozys-improved-cats:improved_cat".equals(request.getEntityTypeLoc())) data.removeRespawnRequest(request);
		}
	}

	/** The morning after the death; a day's worth of ticks where the clock stands still or was set back. */
	private static boolean isDue(Level level, PetRecords.Entry entry) {
		return level.getDayTime() / DAY > entry.diedDay() || level.getGameTime() - entry.diedAt() >= DAY;
	}

	/** Online, alive and in the bed's dimension (PET-50). */
	private static boolean ownerReady(ServerLevel level, UUID id) {
		ServerPlayer owner = level.getServer().getPlayerList().getPlayer(id);
		return owner != null && owner.isAlive() && owner.level == level;
	}

	/** True when the record is done with: the pet is in the world. */
	private static boolean revive(ServerLevel level, BlockPos bed, BlockState state, PetRecords.Entry entry) {
		for (ServerLevel other : level.getServer().getAllLevels()) {
			if (other.getEntity(entry.pet()) instanceof LivingEntity living && living.isAlive()) return true;
		}
		EntityType<?> type = ForgeRegistries.ENTITY_TYPES.getValue(ResourceLocation.tryParse(entry.type()));
		if (type == null || !EntityType.getKey(type).toString().equals(entry.type())) return false;
		try {
			if (!(type.create(level) instanceof LivingEntity pet)) return false;
			pet.load(entry.data().copy());
			Direction facing = state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)
					? state.getValue(BlockStateProperties.HORIZONTAL_FACING) : Direction.SOUTH;
			Vec3 at = Vec3.upFromBottomCenterOf(bed, 0.5);
			pet.moveTo(at.x, at.y, at.z, facing.toYRot(), 0.0F);
			if (!level.noCollision(pet)) return false;
			restore(pet);
			boolean added;
			if (isCozy(pet)) {
				CozyRevival.Outcome outcome = CozyRevival.add(pet, level);
				if (outcome == CozyRevival.Outcome.ALREADY_ALIVE) return true;
				added = outcome == CozyRevival.Outcome.ADDED;
			} else {
				CompoundTag kept = pet.getPersistentData();
				kept.putInt(DEATHS, kept.getInt(DEATHS) + 1);
				added = level.addFreshEntity(pet);
			}
			if (added) feedback(level, pet);
			return added;
		} catch (RuntimeException e) {
			LOGGER.error("[creativecompat] pet {} could not return to its bed at {}; its record is kept", entry.pet(), bed, e);
			return false;
		}
	}

	private static void restore(LivingEntity pet) {
		pet.removeAllEffects();
		pet.setHealth(pet.getMaxHealth());
		pet.deathTime = 0;
		pet.hurtTime = 0;
		pet.fallDistance = 0.0F;
		pet.clearFire();
		pet.setTicksFrozen(0);
		pet.setAirSupply(pet.getMaxAirSupply());
		pet.setDeltaMovement(Vec3.ZERO);
		if (pet instanceof TamableAnimal tamable) {
			tamable.setOrderedToSit(true);
			tamable.setInSittingPose(true);
		}
		// 1 is DI's "stay"; Cozy cats have their own modes
		if (pet instanceof IComandableMob commandable && !isCozy(pet)) commandable.setCommand(1);
		pet.getPersistentData().putLong(IMMUNE_UNTIL, pet.level.getGameTime() + IMMUNE_TICKS);
	}

	private static void feedback(ServerLevel level, Entity pet) {
		level.sendParticles(ParticleTypes.SOUL, pet.getX(), pet.getY() + 0.5, pet.getZ(), 30, 0.5, 0.5, 0.5, 0.05);
		level.playSound(null, pet.getX(), pet.getY(), pet.getZ(), SoundEvents.SOUL_ESCAPE, SoundSource.NEUTRAL, 1.8F, 1.0F);
	}
}
