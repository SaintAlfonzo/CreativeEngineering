// SPDX-License-Identifier: GPL-3.0-only
// Bed rules of the Room For Two fork that need the world (rows room-for-two-fork #4, #5; rulings PFR-12, PFR-15,
// PFR-16 in feature_writeup/plan_performance.md). The numbers and choices are in util/CouplePlan.
//   - tonightsBed: the bed a villager in a couple walks to and sleeps in instead of its HOME (SleepInBedMixin, and
//     MCA's walk task through mcamixin/McaWalkTowardsMixin). Its HOME memory and POI stay its own bed.
//   - blocksPlayer / blocksVillager: whether an occupied bed turns the newcomer away (a player in a bed with a villager
//     that is not their partner kicks that villager out, as vanilla; a villager joins only its partner).
//   - partnersOnly: a bed occupied only by partners does not cost a villager its HOME (ValidateNearbyPoiMixin).
// Without MCA every answer is vanilla's.
package sircow.roomfortwo.sleep;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.BlockState;
import sircow.roomfortwo.SleepDebug;
import sircow.roomfortwo.compat.Relations;
import sircow.roomfortwo.util.BedOccupancyTracker;
import sircow.roomfortwo.util.CouplePlan;
import sircow.roomfortwo.util.JoinRule;

public final class SleepPlanner {
	private static final int RECHECK_TICKS = 20;
	private static final Map<LivingEntity, Planned> CACHE = new WeakHashMap<>();
	// The villager whose MCA walk task is running (set around ExtendedWalkTowardsTask's start, server thread only).
	public static LivingEntity walking;

	private record Planned(GlobalPos home, BlockPos bed, long time) {
	}

	private SleepPlanner() {
	}

	// The HOME a sleep behavior should use: the villager's own, or tonight's shared bed.
	@SuppressWarnings({"unchecked", "rawtypes"})
	public static Optional home(ServerLevel level, LivingEntity entity, Optional own) {
		if (!(entity instanceof Villager) || own.isEmpty() || !Relations.available()) {
			return own;
		}
		GlobalPos home = (GlobalPos)own.get();
		if (home.dimension() != level.dimension()) {
			return own;
		}
		BlockPos bed = tonightsBed(level, entity, home);
		return bed.equals(home.pos()) ? own : Optional.of(GlobalPos.of(home.dimension(), bed));
	}

	static BlockPos tonightsBed(ServerLevel level, LivingEntity villager, GlobalPos home) {
		if (villager.isSleeping()) {
			return villager.getSleepingPos().orElse(home.pos());
		}
		long now = level.getGameTime();
		Planned planned = CACHE.get(villager);
		if (planned != null && planned.home().equals(home) && now - planned.time() < RECHECK_TICKS && now >= planned.time()) {
			return planned.bed();
		}
		BlockPos bed = plan(level, villager, home.pos());
		CACHE.put(villager, new Planned(home, bed, now));
		return bed;
	}

	private static BlockPos plan(ServerLevel level, LivingEntity villager, BlockPos ownBed) {
		Relations.Partner partner = Relations.partnerOf(level, villager.getUUID());
		if (partner == null) {
			return ownBed;
		}
		if (partner.player()) {
			ServerPlayer player = level.getServer().getPlayerList().getPlayer(partner.id());
			if (player == null || player.getRespawnDimension() != level.dimension()) {
				return ownBed;
			}
			BlockPos spawn = player.getRespawnPosition();
			if (spawn == null || !isBed(level, spawn)) {
				spawn = null;
			}
			BlockPos playerBed = player.getLevel() == level && player.isSleeping() ? player.getSleepingPos().orElse(null) : null;
			return notFull(level, villager, CouplePlan.playerSpouseBed(ownBed, spawn, playerBed), ownBed);
		}
		if (!(level.getEntity(partner.id()) instanceof Villager other)) {
			return ownBed;
		}
		BlockPos otherBed = other.getBrain().getMemory(net.minecraft.world.entity.ai.memory.MemoryModuleType.HOME)
			.filter(p -> p.dimension() == level.dimension()).map(GlobalPos::pos).orElse(null);
		if (otherBed == null || !isBed(level, otherBed)) {
			return ownBed;
		}
		return notFull(level, villager, CouplePlan.villagerBed(villager.getUUID(), ownBed, partner.id(), otherBed,
			CouplePlan.night(level.getDayTime())), ownBed);
	}

	// A shared bed that already holds two is not claimed tonight (PFR-19): the villager keeps its own.
	private static BlockPos notFull(ServerLevel level, LivingEntity villager, BlockPos bed, BlockPos ownBed) {
		return !bed.equals(ownBed) && BedOccupancyTracker.isFull(level, bed, villager.getId()) ? ownBed : bed;
	}

	private static boolean isBed(ServerLevel level, BlockPos pos) {
		return level.isLoaded(pos) && level.getBlockState(pos).is(BlockTags.BEDS);
	}

	// Right-click on a sleeping villager (upstream VillagerMixin; MCA villagers through McaVillagerInteractMixin, row #6):
	// on the server it gets up; true = the click is used.
	public static boolean wakeOnClick(LivingEntity villager) {
		if (!villager.isSleeping() || villager.getLevel().isClientSide()) {
			return false;
		}
		villager.stopSleeping();
		return true;
	}

	// BedBlock.use: true turns the player away (vanilla then kicks a sleeping villager out, BedBlockMixin skips the kick
	// for a full bed so the player gets the bed-occupied message). A bed with one player, or the player's partner, in it
	// lets them in (upstream let everyone in); a bed with two is full (PFR-19, row #7).
	public static boolean blocksPlayer(ServerLevel level, BlockState head, BlockPos headPos, Player player) {
		if (!head.getValue(BedBlock.OCCUPIED)) {
			SleepDebug.click(player, headPos, 0, false, "FREE");
			return false;
		}
		List<LivingEntity> sleepers = BedOccupancyTracker.sleepersIn(level, headPos, player.getId());
		boolean unrelatedVillager = false;
		for (LivingEntity sleeper : sleepers) {
			if (!(sleeper instanceof Player) && !Relations.couple(level, player, sleeper)) {
				unrelatedVillager = true;
				break;
			}
		}
		JoinRule.Result result = JoinRule.playerClick(sleepers.size(), unrelatedVillager);
		SleepDebug.click(player, headPos, sleepers.size(), unrelatedVillager, result);
		return result != JoinRule.Result.JOIN;
	}

	// SleepInBed: true keeps a villager out of an occupied bed; it may join one sleeper who is its partner.
	public static boolean blocksVillager(ServerLevel level, BlockState state, BlockPos pos, LivingEntity villager) {
		if (!state.getValue(BedBlock.OCCUPIED)) {
			return false;
		}
		if (!Relations.available()) {
			return true;
		}
		List<LivingEntity> sleepers = BedOccupancyTracker.sleepersIn(level, pos, villager.getId());
		return sleepers.size() != 1 || !Relations.couple(level, villager, sleepers.get(0));
	}

	// ValidateNearbyPoi.bedIsOccupied: a villager's own bed with only its partners asleep in it is still its home.
	public static boolean partnersOnly(ServerLevel level, BlockPos pos, LivingEntity entity) {
		if (!Relations.available()) {
			return false;
		}
		List<LivingEntity> sleepers = BedOccupancyTracker.sleepersIn(level, pos, entity.getId());
		if (sleepers.isEmpty()) {
			return false;
		}
		for (LivingEntity sleeper : sleepers) {
			if (!Relations.couple(level, entity, sleeper)) {
				return false;
			}
		}
		return true;
	}
}
