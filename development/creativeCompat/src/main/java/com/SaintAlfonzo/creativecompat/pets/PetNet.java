// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.pets;

import com.SaintAlfonzo.creativecompat.pets.PetRecords.Entry;
import com.SaintAlfonzo.creativecompat.pets.PetRecords.State;
import com.github.alexthe668.domesticationinnovation.server.block.DIBlockRegistry;
import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import org.slf4j.Logger;
import top.theillusivec4.curios.api.CuriosApi;

/**
 * The Wayward Lantern's safety net (feature_writeup/plan_pet_overhaul.md step 2). A following pet left in an unloaded
 * chunk, and a dead one whose bed is gone, wait in {@link PetRecords} and walk in to a lantern their owner is near, wears
 * or holds. The pet is rebuilt from its record in the lantern's dimension; the old copy of a lost pet, still in its
 * chunk, has a lower copy number and is dropped as it loads. Domestication Innovation moved the living pet instead, which
 * only worked inside one dimension.
 */
public final class PetNet {

	private static final Logger LOGGER = LogUtils.getLogger();
	/** Blocks between a placed lantern and an owner it serves, DI's value. */
	private static final double REACH = 64.0;
	private static final int PER_RETURN = 3;
	private static final int COOLDOWN = 15 * 20;
	private static final int COMBAT = 15 * 20;
	/** After a try that brought nobody back. */
	private static final int RETRY = 100;
	private static final int BED_CHECK = 1200;

	private static final Map<UUID, Long> NEXT_RETURN = new HashMap<>();
	private static final Map<UUID, Long> LAST_FIGHT = new HashMap<>();
	private static final Map<UUID, Long> NEXT_BED_CHECK = new HashMap<>();
	/** Living pets taken out of the world, looked at two ticks later. */
	private static final List<Taken> TAKEN = new ArrayList<>();
	private static long saveSeen = -1;

	private record Taken(Entry entry, int at) {}

	private PetNet() {}

	// ---------------------------------------------------------------- leaving and joining the world

	@SubscribeEvent
	public static void onLeave(EntityLeaveLevelEvent event) {
		if (!(event.getLevel() instanceof ServerLevel level) || !(event.getEntity() instanceof LivingEntity pet)
				|| !pet.isAlive() || !Pets.isPet(pet)) {
			return;
		}
		MinecraftServer server = level.getServer();
		Entity.RemovalReason reason = pet.getRemovalReason();
		if (reason == null || reason == Entity.RemovalReason.UNLOADED_TO_CHUNK) {
			lose(server, level, pet);
		} else if (reason == Entity.RemovalReason.DISCARDED && Pets.slept(pet) && !swappedByCozy(pet)) {
			Entry entry = PetRevival.snapshot(pet, level);
			if (entry != null) TAKEN.add(new Taken(entry, server.getTickCount() + 2));
		}
	}

	/** Its chunk unloads. Lost only when the owner is online and it was following: not at a logout or a stop. */
	private static void lose(MinecraftServer server, ServerLevel level, LivingEntity pet) {
		UUID owner = Pets.owner(pet);
		if (owner == null || !server.isRunning() || server.getPlayerList().getPlayer(owner) == null || !Pets.following(pet)) return;
		Entry entry = PetRevival.snapshot(pet, level);
		if (entry == null) return;
		PetRecords records = PetRecords.get(server);
		Entry old = records.find(pet.getUUID());
		entry.state = State.LOST;
		if (old != null && old.state == State.LOST && !old.returned) entry.since = old.since;
		records.put(entry);
		if (old == null || old.state != State.LOST || old.returned) {
			PetLines.send(server, owner, PetLines.Line.LOST, pet.getName());
		}
	}

	/** Cozy replaces a vanilla cat by its own, with a new identity; that cat is not gone. */
	private static boolean swappedByCozy(LivingEntity pet) {
		return pet.getType() == net.minecraft.world.entity.EntityType.CAT && ModList.get().isLoaded("cozys_improved_cats");
	}

	@SubscribeEvent(priority = EventPriority.HIGHEST)
	public static void onJoin(EntityJoinLevelEvent event) {
		if (!(event.getLevel() instanceof ServerLevel level) || !(event.getEntity() instanceof LivingEntity pet)
				|| pet.getUUID().equals(PetRevival.arriving)) {
			return;
		}
		PetRecords records = PetRecords.get(level.getServer());
		if (Pets.copy(pet) < records.copy(pet.getUUID())) {
			LOGGER.info("[creativecompat] dropped an old copy of pet {} ({}), which came back elsewhere", pet.getUUID(), pet.getName().getString());
			pet.stopRiding();
			event.setCanceled(true);
			return;
		}
		Entry entry = records.find(pet.getUUID());
		// alive and here: nothing to bring back. A returned pet's record waits for the world save, unless it came from one
		if (entry != null && pet.isAlive() && (!entry.returned || event.loadedFromDisk())) records.remove(pet.getUUID());
	}

	/** Where a pet went that was taken out of the world alive: a player carries it, or nobody has it (PET-27). */
	private static void settleTaken(MinecraftServer server) {
		if (TAKEN.isEmpty()) return;
		PetRecords records = PetRecords.get(server);
		for (Taken taken : List.copyOf(TAKEN)) {
			if (server.getTickCount() < taken.at()) continue;
			TAKEN.remove(taken);
			Entry entry = taken.entry();
			if (records.copy(entry.pet) == Integer.MAX_VALUE || PetRevival.inWorld(server, entry.pet)
					|| records.find(entry.pet) != null) {
				continue;
			}
			Carrier carrier = carrier(server, entry.pet);
			if (carrier == Carrier.NOBODY) {
				entry.state = State.LOST;
				records.put(entry);
				PetLines.send(server, entry.owner, PetLines.Line.LOST, PetLines.name(entry));
			} else {
				entry.state = State.CARRIED;
				// an item may be put into any chest, so only a pet carried by the player itself can be missed later
				entry.bedFailed = carrier == Carrier.ITEM;
				records.put(entry);
			}
		}
	}

	/** Carried pets that are neither with a player nor in the world any more. */
	private static void checkCarried(MinecraftServer server) {
		PetRecords records = PetRecords.get(server);
		for (Entry entry : records.all(entry -> entry.state == State.CARRIED && !entry.bedFailed)) {
			if (server.getPlayerList().getPlayer(entry.owner) == null) continue;
			if (PetRevival.inWorld(server, entry.pet)) {
				records.remove(entry.pet);
				continue;
			}
			Carrier carrier = carrier(server, entry.pet);
			if (carrier == Carrier.PLAYER) continue;
			if (carrier == Carrier.ITEM) {
				entry.bedFailed = true;
				records.touch();
				continue;
			}
			entry.state = State.LOST;
			entry.since = server.overworld().getGameTime();
			records.trim(entry.owner);
			PetLines.send(server, entry.owner, PetLines.Line.LOST, PetLines.name(entry));
		}
	}

	private enum Carrier { PLAYER, ITEM, NOBODY }

	private static Carrier carrier(MinecraftServer server, UUID pet) {
		Carrier found = Carrier.NOBODY;
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			CompoundTag tag = player.saveWithoutId(new CompoundTag());
			Tag items = tag.get("Inventory");
			Tag ender = tag.get("EnderItems");
			tag.remove("Inventory");
			tag.remove("EnderItems");
			if (holds(tag, pet)) return Carrier.PLAYER;
			if (holds(items, pet) || holds(ender, pet)) found = Carrier.ITEM;
		}
		return found;
	}

	private static boolean holds(Tag tag, UUID pet) {
		if (tag instanceof CompoundTag compound) {
			for (String key : compound.getAllKeys()) if (holds(compound.get(key), pet)) return true;
		} else if (tag instanceof ListTag list) {
			for (Tag inner : list) if (holds(inner, pet)) return true;
		} else if (tag instanceof IntArrayTag ints && ints.size() == 4) {
			return NbtUtils.loadUUID(ints).equals(pet);
		}
		return false;
	}

	// ---------------------------------------------------------------- ticking and saving

	@SubscribeEvent
	public static void onTick(TickEvent.ServerTickEvent event) {
		if (event.phase != TickEvent.Phase.END) return;
		MinecraftServer server = event.getServer();
		int now = server.getTickCount();
		settleTaken(server);
		PetArrivals.tick(server);
		PetLines.tick(server);
		PetRecords records = PetRecords.get(server);
		if (saveSeen >= 0 && now > saveSeen) {
			saveSeen = -1;
			records.confirm(entry -> PetRevival.inWorld(server, entry.pet));
		}
		if (now % 20 == 7) {
			// a chunk that only dropped out of sight comes back without a join event
			for (Entry entry : records.all(entry -> entry.state == State.LOST && !entry.returned)) {
				if (PetRevival.inWorld(server, entry.pet)) records.remove(entry.pet);
			}
			for (ServerPlayer player : server.getPlayerList().getPlayers()) {
				if (carriesLantern(player)) bringBack(player.getLevel(), player, null);
			}
		}
		if (now % 100 == 13) checkCarried(server);
		records.write(server);
	}

	/** A world save stores the returned pets; their records go one tick later. */
	@SubscribeEvent
	public static void onSave(LevelEvent.Save event) {
		if (event.getLevel() instanceof ServerLevel level) saveSeen = level.getServer().getTickCount();
	}

	/** After the last save of a clean stop every returned pet is stored. */
	@SubscribeEvent
	public static void onStopped(ServerStoppedEvent event) {
		PetRecords records = PetRecords.get(event.getServer());
		records.confirm(entry -> true);
		records.write(event.getServer());
		NEXT_RETURN.clear();
		LAST_FIGHT.clear();
		NEXT_BED_CHECK.clear();
		TAKEN.clear();
		saveSeen = -1;
		PetArrivals.clear();
		PetLines.clear();
	}

	@SubscribeEvent
	public static void onDamage(LivingDamageEvent event) {
		if (event.getEntity().level.isClientSide || event.getAmount() <= 0) return;
		if (event.getEntity() instanceof ServerPlayer hurt) LAST_FIGHT.put(hurt.getUUID(), hurt.level.getGameTime());
		if (event.getSource().getEntity() instanceof ServerPlayer fighter && fighter != event.getEntity()) {
			LAST_FIGHT.put(fighter.getUUID(), fighter.level.getGameTime());
		}
	}

	// ---------------------------------------------------------------- lanterns

	/** Every tick of a placed lantern; looks once a second, for every owner near it. */
	public static void lanternTick(ServerLevel level, BlockPos lantern) {
		if ((level.getGameTime() + lantern.asLong()) % 20 != 0) return;
		for (ServerPlayer player : List.copyOf(level.players())) {
			if (player.distanceToSqr(Vec3.atCenterOf(lantern)) < REACH * REACH) bringBack(level, player, lantern);
		}
	}

	/** Held in either hand or worn in a Curios slot (PET-20, PET-35). */
	private static boolean carriesLantern(ServerPlayer player) {
		Item lantern = DIBlockRegistry.WAYWARD_LANTERN.get().asItem();
		return player.getMainHandItem().is(lantern) || player.getOffhandItem().is(lantern)
				|| ModList.get().isLoaded("curios") && Worn.has(player, lantern);
	}

	private static final class Worn {
		static boolean has(ServerPlayer player, Item item) {
			return CuriosApi.getCuriosHelper().findFirstCurio(player, item).isPresent();
		}
	}

	/** @param lantern a placed lantern, or null for the one the owner carries */
	private static void bringBack(ServerLevel level, ServerPlayer owner, BlockPos lantern) {
		long now = level.getGameTime();
		if (now < NEXT_RETURN.getOrDefault(owner.getUUID(), 0L) || !owner.isAlive() || owner.isSpectator()) return;
		checkBeds(level, owner.getUUID());
		List<Entry> due = PetRecords.get(level.getServer()).pool(owner.getUUID()).stream()
				.filter(entry -> entry.state == State.LOST || PetRevival.isDue(level, entry)).toList();
		if (due.isEmpty()) return;
		BlockPos target = lantern != null ? lantern : owner.blockPosition();
		if (!dayAndSky(level, target) || now - LAST_FIGHT.getOrDefault(owner.getUUID(), -(long) COMBAT) < COMBAT
				|| monstersNear(level, owner, owner.blockPosition())) {
			return;
		}
		int back = 0;
		for (Entry entry : due) {
			if (back == PER_RETURN) break;
			if (arrive(level, owner, entry, target, lantern)) back++;
		}
		NEXT_RETURN.put(owner.getUUID(), now + (back > 0 ? COOLDOWN : RETRY));
	}

	private static boolean arrive(ServerLevel level, ServerPlayer owner, Entry entry, BlockPos target, BlockPos lantern) {
		LivingEntity pet = PetRevival.build(level, entry);
		if (pet == null) return false;
		List<BlockPos> way = findWay(level, pet, target);
		if (way.isEmpty() || monstersNear(level, owner, way.get(0))) return false;
		place(pet, way.get(0), target);
		boolean bedGone = entry.state == State.POOL;
		if (PetRevival.add(level, pet, entry) != PetRevival.Result.BACK) return false;
		if (bedGone) com.github.alexthe668.domesticationinnovation.server.entity.TameableUtils.removePetBedPos(pet);
		PetArrivals.start(pet, owner.getUUID(), lantern, way);
		PetLines.send(level.getServer(), owner.getUUID(), PetLines.Line.LANTERN_BACK, pet.getName());
		return true;
	}

	/**
	 * A dead pet due at a bed in a chunk nobody loads: the bed may have gone without its block being removed (a deleted
	 * region, a removed dimension). Loads that one chunk at most once a minute.
	 */
	private static void checkBeds(ServerLevel level, UUID owner) {
		long now = level.getGameTime();
		if (now < NEXT_BED_CHECK.getOrDefault(owner, 0L)) return;
		NEXT_BED_CHECK.put(owner, now + BED_CHECK);
		MinecraftServer server = level.getServer();
		PetRecords.get(server)
				.all(entry -> entry.state == State.BED && !entry.returned && entry.owner.equals(owner) && PetRevival.isDue(level, entry))
				.stream().limit(PER_RETURN)
				.filter(entry -> PetRevival.bedMissing(server, entry.bedLevel, entry.bed, true))
				.forEach(entry -> PetRevival.bedLost(server, entry));
	}

	/** Daylight and open sky (PET-22); neither counts where the sun never moves. Rain and storms are day. */
	private static boolean dayAndSky(ServerLevel level, BlockPos pos) {
		if (level.dimensionType().hasFixedTime()) return true;
		long time = level.getDayTime() % PetRevival.DAY;
		return (time < 12542 || time >= 23460) && level.canSeeSky(pos.above());
	}

	/** The bed's "there are monsters nearby". */
	private static boolean monstersNear(Level level, ServerPlayer owner, BlockPos pos) {
		Vec3 at = Vec3.atBottomCenterOf(pos);
		return !level.getEntitiesOfClass(Monster.class, new AABB(at.x - 8, at.y - 5, at.z - 8, at.x + 8, at.y + 5, at.z + 8),
				monster -> monster.isPreventingPlayerRest(owner)).isEmpty();
	}

	// ---------------------------------------------------------------- the way in

	/** Blocks from the arrival spot to the target: 16 to 24 blocks off, else closer, else beside it; empty when all is blocked. */
	private static List<BlockPos> findWay(ServerLevel level, LivingEntity pet, BlockPos target) {
		RandomSource random = level.random;
		int[][] rings = {{16, 24}, {9, 15}, {4, 8}};
		for (int[] ring : rings) {
			double start = random.nextDouble() * Math.PI * 2;
			for (int i = 0; i < 12; i++) {
				double angle = start + i * Math.PI / 6;
				int distance = ring[0] + random.nextInt(ring[1] - ring[0] + 1);
				List<BlockPos> way = walk(level, pet, target, target.getX() + (int) Math.round(Math.cos(angle) * distance),
						target.getZ() + (int) Math.round(Math.sin(angle) * distance));
				if (!way.isEmpty()) return way;
			}
		}
		for (int dy : new int[]{0, 1, -1, 2}) {
			for (BlockPos near : BlockPos.betweenClosed(target.offset(-2, dy, -2), target.offset(2, dy, 2))) {
				if (!near.equals(target) && walkable(level, near) && fits(level, pet, near)) return List.of(near.immutable());
			}
		}
		// water pets and odd places: anywhere it fits, the owner's own block last
		for (BlockPos near : BlockPos.betweenClosed(target.offset(-2, 0, -2), target.offset(2, 2, 2))) {
			if (fits(level, pet, near) && !level.getFluidState(near).is(net.minecraft.tags.FluidTags.LAVA)
					&& !level.getBlockState(near.below()).isAir()) {
				return List.of(near.immutable());
			}
		}
		return List.of();
	}

	/** The straight way out from the target, one block up or down per step, turned around; empty when something is in it. */
	private static List<BlockPos> walk(ServerLevel level, LivingEntity pet, BlockPos target, int x, int z) {
		int steps = Math.max(Math.abs(x - target.getX()), Math.abs(z - target.getZ()));
		List<BlockPos> way = new ArrayList<>();
		int y = target.getY();
		for (int step = 1; step <= steps; step++) {
			int px = target.getX() + Math.round((x - target.getX()) * (float) step / steps);
			int pz = target.getZ() + Math.round((z - target.getZ()) * (float) step / steps);
			BlockPos next = null;
			for (int dy : new int[]{0, -1, 1}) {
				BlockPos pos = new BlockPos(px, y + dy, pz);
				if (!level.isLoaded(pos)) return List.of();
				if (walkable(level, pos) && fits(level, pet, pos)) {
					next = pos;
					break;
				}
			}
			// a lantern may hang or stand on a post
			if (next == null && step == 1) {
				for (int down = 2; down <= 4 && next == null; down++) {
					BlockPos pos = new BlockPos(px, y - down, pz);
					if (walkable(level, pos) && fits(level, pet, pos)) next = pos;
				}
			}
			if (next == null) return List.of();
			y = next.getY();
			way.add(0, next);
		}
		return level.isPositionEntityTicking(way.get(0)) ? way : List.of();
	}

	private static boolean walkable(ServerLevel level, BlockPos pos) {
		return WalkNodeEvaluator.getBlockPathTypeStatic(level, pos.mutable()) == BlockPathTypes.WALKABLE;
	}

	private static boolean fits(ServerLevel level, LivingEntity pet, BlockPos pos) {
		return level.noCollision(pet.getType().getAABB(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5).deflate(0.01));
	}

	private static void place(LivingEntity pet, BlockPos at, BlockPos facing) {
		double dx = facing.getX() - at.getX();
		double dz = facing.getZ() - at.getZ();
		pet.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, (float) Math.toDegrees(Math.atan2(-dx, dz)), 0.0F);
	}
}
