package com.SaintAlfonzo.cdevperfbot;

import com.mojang.authlib.GameProfile;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;

/**
 * A player with no client. A real client's packets drive {@code doTick()} (movement, base tick) and the chunk
 * tracker; here {@link #tick()} does the first and {@link Bots} the second, every server tick. The level ticks an
 * entity only in entity-ticking chunks, so a bot teleported away from its tickets would never tick and its tickets
 * would never follow it if the chunk tracker were driven from here. Bots are invulnerable by default; if one dies
 * anyway (/kill, void) it is logged in again at the same spot by {@link Bots}.
 */
final class BotPlayer extends ServerPlayer {

	private final Bots bots;

	BotPlayer(MinecraftServer server, ServerLevel level, GameProfile profile, Bots bots) {
		super(server, level, profile, null);
		this.bots = bots;
	}

	@Override
	public void tick() {
		connection.resetPosition();
		super.tick();
		doTick();
	}

	/** A fully charged swing, as after a player waits out the attack cooldown (the ticker is LivingEntity's). */
	void chargeAttack() {
		attackStrengthTicker = 1000;
	}

	@Override
	public void die(DamageSource source) {
		super.die(source);
		MinecraftServer server = getServer();
		// a canceled death (NCS Revive's bleed-out) leaves the player alive: no relog, it would drop the mod's state
		if (server != null && isDeadOrDying()) server.tell(new TickTask(server.getTickCount(), () -> bots.respawn(this)));
	}
}
