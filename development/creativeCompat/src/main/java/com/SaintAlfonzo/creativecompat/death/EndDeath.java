// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.death;

import com.SaintAlfonzo.creativecommon.util.HotbarMessages;
import com.SaintAlfonzo.creativecompat.CompatConfig;
import com.mojang.logging.LogUtils;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.end.EndDragonFight;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.slf4j.Logger;

/**
 * A death in the End before the first Ender Dragon is killed keeps the inventory and the experience (misc-gameplay #5).
 *
 * <p>The gamerule keepInventory reads as on ({@link KeepScope}, {@code mixin.GameRulesKeepScopeMixin}) for that one
 * player while they drop their things ({@code mixin.LivingEntityEndDeathMixin}) and while the new player is filled from
 * the dead one ({@code mixin.ServerPlayerEndDeathMixin}). Vanilla and every mod with slots of its own then do what they do
 * with the gamerule on; nothing is copied here, so nothing can be doubled. In between a mark on the dead player holds
 * the decision. It is saved, so leaving the game on the death screen, or the dragon's death meanwhile, changes nothing.
 */
public final class EndDeath {

	private static final Logger LOGGER = LogUtils.getLogger();
	/** On a dead player: this death keeps everything. Vanilla does not copy it to the new player. */
	private static final String MARK = "creativecompat:end_kept";
	private static final int GATEWAYS = 20;
	/** Ticks after the respawn, so that the line is not hidden by the loading screen. */
	private static final int LINE_AFTER = 40;

	/** Players who came back with their things and have not been told yet. By UUID: a respawn changes the id an entity hashes by. */
	private static final Set<UUID> TO_TELL = new HashSet<>();

	private EndDeath() {}

	/** The rule. {@code gamerule}: keepInventory is really on, so nothing is left to do. */
	static boolean keeps(boolean config, boolean inEnd, boolean hasFight, boolean killed, boolean gamerule, boolean fake) {
		return config && inEnd && hasFight && !killed && !gamerule && !fake;
	}

	/**
	 * Whether a dragon ever died, from the fight's saved data: each kill takes one of the 20 gateways off the list, nothing else
	 * does. {@code hasPreviouslyKilledDragon} cannot tell: it starts as true, and YUNG's Better End Island leaves it so.
	 */
	static boolean killed(CompoundTag fight) {
		return fight.getList("Gateways", Tag.TAG_INT).size() < GATEWAYS;
	}

	private static boolean keeps(ServerPlayer player) {
		if (!CompatConfig.SPEC.isLoaded() || !(player.level instanceof ServerLevel level)) return false;
		EndDragonFight fight = level.dragonFight();
		// the rule itself, not getBoolean, which answers for the player around this one
		boolean gamerule = level.getGameRules().getRule(GameRules.RULE_KEEPINVENTORY).get();
		return keeps(CompatConfig.END_DEATH.keepInventory.get(), level.dimension() == Level.END, fight != null,
				fight != null && killed(fight.saveData()), gamerule, player instanceof FakePlayer);
	}

	/** Before a dead player drops anything. {@link KeepScope#pop} must follow. */
	public static void beforeDrops(ServerPlayer player) {
		boolean keeps = false;
		try {
			keeps = keeps(player);
			if (keeps) {
				player.getPersistentData().putBoolean(MARK, true);
				takeBack(player);
			} else {
				player.getPersistentData().remove(MARK);
			}
		} catch (RuntimeException e) {
			LOGGER.error("[creativecompat] End death of {}", player.getScoreboardName(), e);
			// the mark decides at the respawn, so both halves agree whatever failed
			keeps = marked(player);
		} finally {
			KeepScope.push(keeps);
		}
	}

	/** Before the new player is filled from {@code old}. {@link KeepScope#pop} must follow. */
	public static void beforeRestore(ServerPlayer old) {
		KeepScope.push(marked(old));
	}

	private static boolean marked(Entity player) {
		return player.getPersistentData().getBoolean(MARK);
	}

	/**
	 * The stack on the cursor and those in a crafting grid go back into the inventory. The game throws them on the ground
	 * when their owner is dead, so the player counts as alive for the call. What does not fit is dropped.
	 */
	private static void takeBack(ServerPlayer player) {
		float health = player.getHealth();
		player.setHealth(1.0F);
		try {
			player.doCloseContainer();
			player.inventoryMenu.removed(player);
		} finally {
			player.setHealth(health);
		}
	}

	// ---------------------------------------------------------------- events (Forge bus)

	/** An exception can skip the end of a scope. */
	@SubscribeEvent
	public static void onServerTick(TickEvent.ServerTickEvent event) {
		if (event.phase == TickEvent.Phase.START) KeepScope.clear();
	}

	@SubscribeEvent
	public static void onClone(PlayerEvent.Clone event) {
		if (!(event.getEntity() instanceof ServerPlayer player) || !marked(event.getOriginal())) return;
		// in case a mod copied all data of the dead player
		player.getPersistentData().remove(MARK);
		if (CompatConfig.END_DEATH.message.get()) tellLater(player);
	}

	@SubscribeEvent
	public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
		if (event.getEntity().isAlive()) event.getEntity().getPersistentData().remove(MARK);
	}

	@SubscribeEvent
	public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
		tellNow(event.getEntity());
	}

	@SubscribeEvent
	public static void onStopped(ServerStoppedEvent event) {
		TO_TELL.clear();
	}

	static void tellLater(Entity player) {
		TO_TELL.add(player.getUUID());
	}

	/** True once for each {@link #tellLater}. */
	static boolean tellNow(Entity player) {
		return TO_TELL.remove(player.getUUID());
	}

	@SubscribeEvent
	public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
		if (TO_TELL.isEmpty() || event.phase != TickEvent.Phase.END || event.player.tickCount < LINE_AFTER
				|| !(event.player instanceof ServerPlayer player) || !tellNow(player)) return;
		HotbarMessages.send(player, "end", "return", Component.translatable("creativecompat.end_death.kept"));
	}
}
