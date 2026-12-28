package com.SaintAlfonzo.cdevperfbot;

import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.block.state.BlockState;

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

	/**
	 * Falls as a packet-driven player does. ServerPlayer's override is empty: a real player's fall distance is counted
	 * from its move packets ({@code doCheckFallDamage}), which a bot never sends, so a bot never took fall damage
	 * (BR-100's fall half). Its own movement in {@code doTick()} lands here instead.
	 */
	@Override
	protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
		doCheckFallDamage(y, onGround);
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
