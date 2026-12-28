// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.pets;

import com.SaintAlfonzo.creativecompat.cats.CatHomes;
import com.SaintAlfonzo.creativecompat.pets.PetRecords.Entry;
import com.SaintAlfonzo.creativecompat.pets.PetRecords.State;
import com.github.alexthe668.domesticationinnovation.server.block.PetBedBlock;
import com.github.alexthe666.citadel.server.entity.IComandableMob;
import com.github.alexthe668.domesticationinnovation.server.entity.TameableUtils;
import com.github.alexthe668.domesticationinnovation.server.misc.DIWorldData;
import com.github.alexthe668.domesticationinnovation.server.misc.RespawnRequest;
import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;
import org.slf4j.Logger;

/**
 * Domestication Innovation's pet beds bring a pet back whole (feature_writeup/plan_pet_overhaul.md step 1). DI keeps
 * only {@code addAdditionalSaveData}, which drops other mods' data and gives a Cozy cat a new identity. Here the death
 * files the full entity data in {@link PetRecords} ({@code mixin.DiPetDeathMixin}) and the bed's own tick revives from
 * it ({@code mixin.DiPetBedRevivalMixin}). A pet whose bed is gone or blocked goes to {@link PetNet}. Only loaded with
 * Domestication Innovation.
 */
public final class PetRevival {

	private static final Logger LOGGER = LogUtils.getLogger();
	static final long DAY = 24000L;
	private static final int IMMUNE_TICKS = 15 * 20;
	private static final String IMMUNE_UNTIL = "creativecompat:pet_immune_until";
	public static final String DEATHS = "creativecompat:pet_deaths";
	/** The pet being added right now; its own join event must not end its record. */
	static UUID arriving;

	enum Result { BACK, ALREADY_THERE, REFUSED }

	private PetRevival() {}

	// ---------------------------------------------------------------- death

	/** Files a dying pet that has slept in a pet bed. False: nothing filed, DI's own request stands. */
	public static boolean recordDeath(LivingEntity pet) {
		if (!(pet.level instanceof ServerLevel level) || !Pets.slept(pet)) return false;
		Entry entry = snapshot(pet, level);
		if (entry == null) return false;
		BlockPos bed = TameableUtils.getPetBedPos(pet);
		entry.state = bed == null || bedMissing(level.getServer(), TameableUtils.getPetBedDimension(pet), bed, false)
				? State.POOL : State.BED;
		if (entry.state == State.BED) {
			entry.bed = bed;
			entry.bedLevel = TameableUtils.getPetBedDimension(pet);
		}
		PetRecords.get(level.getServer()).put(entry);
		return true;
	}

	/** A dying cat whose items stay with it, as its record holds them. */
	public static boolean keepsItems(LivingEntity pet) {
		return Pets.slept(pet);
	}

	/** A new record with the pet's whole data, or null when that cannot be saved. The caller sets the state. */
	static Entry snapshot(LivingEntity pet, ServerLevel level) {
		UUID owner = Pets.owner(pet);
		ResourceLocation type = ForgeRegistries.ENTITY_TYPES.getKey(pet.getType());
		if (owner == null || type == null) return null;
		try {
			Entry entry = new Entry();
			entry.pet = pet.getUUID();
			entry.owner = owner;
			entry.type = type.toString();
			entry.name = Component.Serializer.toJson(pet.getName());
			entry.data = pet.saveWithoutId(new CompoundTag());
			entry.data.remove("Passengers");
			entry.data.remove("Leash");
			entry.level = level.dimension().location().toString();
			entry.day = level.getDayTime() / DAY;
			entry.since = level.getGameTime();
			return entry;
		} catch (RuntimeException e) {
			LOGGER.error("[creativecompat] could not save the data of pet {}", pet, e);
			return null;
		}
	}

	/** After every other mod: a canceled death leaves a living pet, so its record goes; a real one is announced. */
	@SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
	public static void onDeath(LivingDeathEvent event) {
		LivingEntity pet = event.getEntity();
		if (!(pet.level instanceof ServerLevel level) || !Pets.isPet(pet)) return;
		PetRecords records = PetRecords.get(level.getServer());
		if (event.isCanceled()) {
			records.remove(pet.getUUID());
			return;
		}
		Entry entry = records.find(pet.getUUID());
		if (entry != null && entry.returned) {
			// back, not saved yet, and dead again without a bed
			records.remove(pet.getUUID());
			entry = null;
		}
		UUID owner = Pets.owner(pet);
		PetLines.Line line = entry == null ? PetLines.Line.DEATH
				: entry.state == State.BED ? PetLines.Line.DEATH_BED : PetLines.Line.BED_LOST;
		PetLines.send(level.getServer(), owner, line, pet.getName());
		// the owner gets the death message from the game or DI; everyone sees it (PET-6)
		if (level.getGameRules().getBoolean(GameRules.RULE_SHOWDEATHMESSAGES)) {
			Component message = pet.getCombatTracker().getDeathMessage();
			for (ServerPlayer player : level.getServer().getPlayerList().getPlayers()) {
				if (!player.getUUID().equals(owner)) player.sendSystemMessage(message);
			}
		}
	}

	/** What a pet wears stays in its record; DI does this only while the pet's bed stands. */
	@SubscribeEvent
	public static void onDrops(LivingDropsEvent event) {
		if (event.getEntity().level instanceof ServerLevel level
				&& PetRecords.get(level.getServer()).find(event.getEntity().getUUID()) != null) {
			event.setCanceled(true);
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

	// ---------------------------------------------------------------- beds

	/** A pet bed block is gone, however that happened; its block entity is still there. */
	public static void bedRemoved(ServerLevel level, BlockPos bed) {
		if (ModList.get().isLoaded("cozys_improved_cats")) CatHomes.bedRemoved(level, bed);
		String dimension = level.dimension().toString();
		for (Entry entry : PetRecords.get(level.getServer()).atBed(dimension, bed)) bedLost(level.getServer(), entry);
		for (ServerLevel other : level.getServer().getAllLevels()) {
			List<LivingEntity> linked = new ArrayList<>();
			for (Entity entity : other.getAllEntities()) {
				if (entity instanceof LivingEntity pet && Pets.isPet(pet) && Pets.linkedTo(pet, dimension, bed)) linked.add(pet);
			}
			linked.forEach(TameableUtils::removePetBedPos);
		}
	}

	/** A dead pet's bed is gone: a lantern brings it back instead (PET-10). */
	static void bedLost(MinecraftServer server, Entry entry) {
		boolean told = entry.bedFailed;
		entry.state = State.POOL;
		entry.bed = null;
		PetRecords.get(server).trim(entry.owner);
		if (!told) PetLines.send(server, entry.owner, PetLines.Line.BED_LOST, PetLines.name(entry));
	}

	/** Whether no pet bed stands there. In an unloaded chunk that is unknown, so false, unless {@code load}. */
	static boolean bedMissing(MinecraftServer server, String dimension, BlockPos bed, boolean load) {
		for (ServerLevel level : server.getAllLevels()) {
			if (!level.dimension().toString().equals(dimension)) continue;
			if (!load && !level.isLoaded(bed)) return false;
			return !isBed(level.getBlockState(bed));
		}
		return true;
	}

	static boolean isBed(BlockState state) {
		return state.getBlock() instanceof PetBedBlock;
	}

	/** Every tick of a loaded pet bed; looks once a second. */
	public static void bedTick(ServerLevel level, BlockPos bed, BlockState state) {
		if (level.getDayTime() % DAY == 1L) dropOldCatRequests(level, bed);
		if ((level.getGameTime() + bed.asLong()) % 20 != 0) return;
		for (Entry entry : PetRecords.get(level.getServer()).atBed(level.dimension().toString(), bed)) {
			if (isDue(level, entry) && ownerReady(level, entry.owner)) revive(level, bed, state, entry);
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
	static boolean isDue(Level level, Entry entry) {
		return level.getDayTime() / DAY > entry.day || level.getGameTime() - entry.since >= DAY;
	}

	/** Online, alive and in the bed's dimension (PET-50). */
	private static boolean ownerReady(ServerLevel level, UUID id) {
		ServerPlayer owner = level.getServer().getPlayerList().getPlayer(id);
		return owner != null && owner.isAlive() && owner.level == level;
	}

	private static void revive(ServerLevel level, BlockPos bed, BlockState state, Entry entry) {
		LivingEntity pet = build(level, entry);
		if (pet == null) return;
		Direction facing = state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)
				? state.getValue(BlockStateProperties.HORIZONTAL_FACING) : Direction.SOUTH;
		Vec3 at = MountBedBlock.center(bed, state);
		pet.moveTo(at.x, at.y, at.z, facing.toYRot(), 0.0F);
		if (!level.noCollision(pet)) {
			// the bed keeps trying, and from now on a lantern may be first (PET-10, PET-15)
			if (!entry.bedFailed) {
				entry.bedFailed = true;
				PetRecords.get(level.getServer()).trim(entry.owner);
				PetLines.send(level.getServer(), entry.owner, PetLines.Line.BED_LOST, PetLines.name(entry));
			}
			return;
		}
		sit(pet);
		if (add(level, pet, entry) == Result.BACK) {
			PetLines.send(level.getServer(), entry.owner, PetLines.Line.BED_BACK, pet.getName());
		}
	}

	// ---------------------------------------------------------------- coming back, at a bed or a lantern

	/** The pet from its record, not in the world yet; null when its mod is gone or its data does not load. */
	static LivingEntity build(ServerLevel level, Entry entry) {
		ResourceLocation id = ResourceLocation.tryParse(entry.type);
		if (id == null || !ForgeRegistries.ENTITY_TYPES.containsKey(id)) return null;
		EntityType<?> type = ForgeRegistries.ENTITY_TYPES.getValue(id);
		try {
			if (!(type.create(level) instanceof LivingEntity pet)) return null;
			pet.load(entry.data.copy());
			return pet;
		} catch (RuntimeException e) {
			LOGGER.error("[creativecompat] pet {} could not be rebuilt; its record is kept", entry.pet, e);
			return null;
		}
	}

	/** Puts a placed pet into the world. Its record stays until the world is saved ({@link PetRecords#returned}). */
	static Result add(ServerLevel level, LivingEntity pet, Entry entry) {
		PetRecords records = PetRecords.get(level.getServer());
		if (inWorld(level.getServer(), entry.pet)) {
			records.remove(entry.pet);
			return Result.ALREADY_THERE;
		}
		boolean died = entry.state == State.BED || entry.state == State.POOL;
		int copy = Math.max(records.copy(entry.pet), Pets.copy(pet)) + 1;
		Pets.copy(pet, copy);
		restore(pet, died);
		arriving = entry.pet;
		try {
			if (Pets.isCozy(pet)) {
				CozyRevival.Outcome outcome = CozyRevival.add(pet, level, died);
				if (outcome == CozyRevival.Outcome.ALREADY_ALIVE) {
					records.remove(entry.pet);
					return Result.ALREADY_THERE;
				}
				if (outcome != CozyRevival.Outcome.ADDED) return Result.REFUSED;
			} else {
				if (died) pet.getPersistentData().putInt(DEATHS, pet.getPersistentData().getInt(DEATHS) + 1);
				if (!level.addFreshEntity(pet)) return Result.REFUSED;
			}
		} catch (RuntimeException e) {
			LOGGER.error("[creativecompat] pet {} could not come back; its record is kept", entry.pet, e);
			return Result.REFUSED;
		} finally {
			arriving = null;
		}
		records.copy(entry.pet, copy);
		records.returned(entry);
		if (died) {
			level.sendParticles(ParticleTypes.SOUL, pet.getX(), pet.getY() + 0.5, pet.getZ(), 30, 0.5, 0.5, 0.5, 0.05);
			level.playSound(null, pet.getX(), pet.getY(), pet.getZ(), SoundEvents.SOUL_ESCAPE, SoundSource.NEUTRAL, 1.8F, 1.0F);
		}
		return Result.BACK;
	}

	static boolean inWorld(MinecraftServer server, UUID pet) {
		for (ServerLevel level : server.getAllLevels()) {
			if (level.getEntity(pet) instanceof LivingEntity living && living.isAlive()) return true;
		}
		return false;
	}

	private static void restore(LivingEntity pet, boolean died) {
		if (died) {
			pet.removeAllEffects();
			pet.setHealth(pet.getMaxHealth());
			pet.deathTime = 0;
			pet.hurtTime = 0;
		}
		pet.fallDistance = 0.0F;
		pet.clearFire();
		pet.setTicksFrozen(0);
		pet.setAirSupply(pet.getMaxAirSupply());
		pet.setDeltaMovement(Vec3.ZERO);
		pet.getPersistentData().putLong(IMMUNE_UNTIL, pet.level.getGameTime() + IMMUNE_TICKS);
	}

	private static void sit(LivingEntity pet) {
		if (pet instanceof TamableAnimal tamable) {
			tamable.setOrderedToSit(true);
			tamable.setInSittingPose(true);
		}
		command(pet, 1);
	}

	/** DI's command: 0 wander, 1 stay, 2 follow. Cozy cats have their own modes. */
	static void command(LivingEntity pet, int command) {
		PetGuard.stop(pet);
		if (pet instanceof IComandableMob commandable && !Pets.isCozy(pet)) commandable.setCommand(command);
	}
}
