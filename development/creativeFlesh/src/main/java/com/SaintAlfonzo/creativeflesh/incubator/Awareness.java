// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeflesh.incubator;

import com.SaintAlfonzo.creativecommon.util.HotbarMessages;
import com.SaintAlfonzo.creativeflesh.CFConfig;
import com.SaintAlfonzo.creativeflesh.CreativeFlesh;
import com.SaintAlfonzo.creativeflesh.conversion.FleshConversions;
import com.SaintAlfonzo.creativeflesh.mob.FleshMobs;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/**
 * Colony awareness (row mod-integration #200; plan_flesh_2.md section 7): a player who breaks or walks over 10 different flesh
 * blocks, or hits a flesh mob once, is noticed by one main incubator ({@link AwarenessRules#noticer}). It remembers the spot
 * for 3 days; mobs without a target go and look ({@code mob/InvestigateGoal}) and spawns come nearer to it and more often
 * ({@link IncubatorSummons#trySpawn}). The player is told once per new 32-block cube.
 *
 * <p>Spots and counted blocks are saved in {@link IncubatorData}. Creative, spectator and machine players do not count, nor
 * does flesh out of every main's reach.
 */
@Mod.EventBusSubscriber(modid = CreativeFlesh.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class Awareness {

	private static final int STEP_CHECK = 10;

	private Awareness() {}

	static boolean on() {
		return IncubatorEvents.on() && CFConfig.AWARENESS.enabled.get();
	}

	// ---- triggers --------------------------------------------------------------------------------------------------

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public static void onBreak(BlockEvent.BreakEvent event) {
		if (event.getPlayer() instanceof ServerPlayer player && event.getState().is(FleshConversions.GROUND)) {
			touch(player, event.getPos());
		}
	}

	@SubscribeEvent
	public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
		if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
		if (player.tickCount % STEP_CHECK != 0 || !player.isOnGround()) return;
		BlockPos ground = new BlockPos(player.getX(), player.getY() - 0.2, player.getZ());
		if (player.level.getBlockState(ground).is(FleshConversions.GROUND)) touch(player, ground);
	}

	/** Lowest: a hit another handler cancels (an emerging mob) is none. */
	@SubscribeEvent(priority = EventPriority.LOWEST)
	public static void onAttack(LivingAttackEvent event) {
		if (event.getSource().getEntity() instanceof ServerPlayer player && FleshMobs.isFlesh(event.getEntity()) && counts(player)) {
			notice(player, event.getEntity().blockPosition());
		}
	}

	private static boolean counts(ServerPlayer player) {
		return on() && !player.isCreative() && !player.isSpectator() && !(player instanceof FakePlayer);
	}

	private static void touch(ServerPlayer player, BlockPos pos) {
		if (!counts(player)) return;
		IncubatorData data = IncubatorData.get(player.getLevel());
		if (data.isEmpty() || noticer(data, pos) == null) return;
		if (data.touch(player.getUUID(), pos.asLong(), CFConfig.AWARENESS.fleshTouches.get())) notice(player, pos);
	}

	private static void notice(ServerPlayer player, BlockPos pos) {
		ServerLevel level = player.getLevel();
		IncubatorData data = IncubatorData.get(level);
		IncubatorData.Incubator main = noticer(data, pos);
		if (main == null) return;
		BlockPos old = spot(level, main);
		boolean known = old != null && AwarenessRules.sameCube(old.getX(), old.getY(), old.getZ(), pos.getX(), pos.getY(), pos.getZ());
		data.remember(main, known ? old : pos, level.getGameTime(), !known);
		if (!known) HotbarMessages.send(player, "flesh", "noticed", Component.translatable("message.creativeflesh.noticed"));
	}

	// ---- what the colony knows -------------------------------------------------------------------------------------

	/** The main that notices something at {@code pos}, or null. */
	@Nullable
	public static IncubatorData.Incubator noticer(IncubatorData data, BlockPos pos) {
		IncubatorData.Incubator claimer = data.claimerAt(pos);
		List<AwarenessRules.Main<IncubatorData.Incubator>> mains = new ArrayList<>();
		for (IncubatorData.Incubator inc : data.all()) {
			if (inc.isMain()) mains.add(new AwarenessRules.Main<>(inc, inc.big, inc.pos.distSqr(pos), inc == claimer));
		}
		return AwarenessRules.noticer(mains, CFConfig.AWARENESS.smallRange.get(), CFConfig.AWARENESS.bigRange.get());
	}

	/** The spot a main remembers, or null when there is none or it is forgotten. */
	@Nullable
	public static BlockPos spot(ServerLevel level, IncubatorData.Incubator main) {
		if (main.spot == null || !on()) return null;
		return level.getGameTime() - main.spotTime < CFConfig.AWARENESS.forgetTicks.get() ? main.spot : null;
	}

	/** Where an idle flesh mob at {@code entity}'s place should go and look; with the time the spot was last renewed. */
	public record Alert(BlockPos spot, long time) {}

	@Nullable
	public static Alert alertFor(Entity entity) {
		if (!(entity.level instanceof ServerLevel level) || !on() || !CFConfig.AWARENESS.mobsInvestigate.get()) return null;
		IncubatorData data = IncubatorData.get(level);
		if (data.isEmpty()) return null;
		IncubatorData.Incubator main = noticer(data, entity.blockPosition());
		BlockPos spot = main == null ? null : spot(level, main);
		return spot == null ? null : new Alert(spot, main.spotTime);
	}

	/** {@code x,y,z} or {@code none}, for the commands. */
	static String spotText(ServerLevel level, IncubatorData.Incubator main) {
		BlockPos spot = spot(level, main);
		return spot == null ? "none" : spot.getX() + "," + spot.getY() + "," + spot.getZ();
	}
}
