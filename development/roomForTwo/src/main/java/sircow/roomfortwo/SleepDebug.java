// SPDX-License-Identifier: GPL-3.0-only
// Scratch-run diagnostics for the Room For Two fork (row room-for-two-fork #8: sleepers woken in SQ-RFT-09). Off unless
// the server JVM runs with -Droomfortwo.debugSleep=true (scratch servers only: the section's @@prep in
// tools/scratch_query/batches/r1206pr/gen_rft.py adds it to user_jvm_args.txt); a shipped server logs nothing.
// Lines start with "[rft-debug]":
//   click     a player's click on an occupied-or-free bed: sleepers, unrelated villager, JoinRule result, day time,
//             playersSleepingPercentage
//   sleepevent  Forge's PlayerSleepInBedEvent after every listener (lowest priority): a result set by a mod, such as
//             Creative Atmosphere's too hot / too cold refusal (OTHER_PROBLEM), or none
//   start     an entity lay down: bed, slot given, refused (third sleeper)
//   stop      an entity got up (LivingEntity.stopSleeping): bed, and the calling frames (java.* left out)
package sircow.roomfortwo;

import java.util.Arrays;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.player.PlayerSleepInBedEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "roomfortwo")
public final class SleepDebug {
	public static final boolean ON = Boolean.getBoolean("roomfortwo.debugSleep");
	private static final int FRAMES = 10;

	private SleepDebug() {
	}

	private static String who(LivingEntity e) {
		return e.getType().builtInRegistryHolder().key().location() + " id=" + e.getId() + " name=" + e.getName().getString();
	}

	private static String world(Level level) {
		return "daytime=" + level.getDayTime() + " pct=" + level.getGameRules().getInt(GameRules.RULE_PLAYERS_SLEEPING_PERCENTAGE);
	}

	public static void click(LivingEntity player, BlockPos bed, int sleepers, boolean unrelatedVillager, Object result) {
		if (ON) {
			Constants.LOG.info("[rft-debug] click {} bed={} sleepers={} unrelatedVillager={} result={} {}", who(player), bed.toShortString(),
				sleepers, unrelatedVillager, result, world(player.getLevel()));
		}
	}

	public static void start(LivingEntity e, BlockPos bed, int slot, boolean entered) {
		if (ON) {
			Constants.LOG.info("[rft-debug] start {} bed={} slot={} entered={} {}", who(e), bed.toShortString(), slot, entered, world(e.getLevel()));
		}
	}

	public static void stop(LivingEntity e) {
		if (ON && !e.getLevel().isClientSide()) {
			String bed = e.getSleepingPos().map(BlockPos::toShortString).orElse("none");
			String by = Arrays.stream(new Throwable().getStackTrace())
				.filter(f -> !f.getClassName().startsWith("java.") && !f.getClassName().startsWith("jdk.")
					&& !f.getClassName().equals(SleepDebug.class.getName()))
				.limit(FRAMES)
				.map(f -> f.getClassName().substring(f.getClassName().lastIndexOf('.') + 1) + "." + f.getMethodName() + ":" + f.getLineNumber())
				.collect(Collectors.joining(" < "));
			Constants.LOG.info("[rft-debug] stop {} bed={} {} by={}", who(e), bed, world(e.getLevel()), by);
		}
	}

	@SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
	public static void onSleepEvent(PlayerSleepInBedEvent event) {
		if (ON && !event.getEntity().getLevel().isClientSide()) {
			Constants.LOG.info("[rft-debug] sleepevent {} bed={} result={} {}", who(event.getEntity()),
				event.getOptionalPos().map(BlockPos::toShortString).orElse("none"), event.getResultStatus(), world(event.getEntity().getLevel()));
		}
	}
}
