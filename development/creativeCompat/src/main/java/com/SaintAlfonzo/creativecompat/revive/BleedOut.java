// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.revive;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.EntityDamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Who downed a bleeding player (NCS Revive). The mod cancels the lethal hit and kills the player with {@code kill()}
 * when the bleed-out timer ends, so the death had no attacker: no mob death message, no kill credit. The downing hit is
 * kept here and the bleed-out death repeats its type and attacker.
 */
public final class BleedOut {

	/** Server thread only. Values hold the attacker, so an entry goes at the bleed-out, the next downing or with the player. */
	private static final Map<Player, DamageSource> DOWNED_BY = new WeakHashMap<>();

	/** Saved with the player: the hit that downed them came from an entity. */
	private static final String BY_ENTITY = "creativecompat:downed_by_entity";

	private BleedOut() {
	}

	public static void downed(Player player, DamageSource source) {
		DOWNED_BY.put(player, source);
		player.getPersistentData().putBoolean(BY_ENTITY, source.getEntity() != null);
	}

	/**
	 * Kills the player as the downing hit would have; the mod's own kill() when that is unknown or does not kill.
	 *
	 * <p>The mod heals a downed player to full, and Second Chance turns a mob hit that would kill from high health into one
	 * that leaves 1 health. So the health goes down first, and the immunity left by an earlier hit goes away: the hit kills.
	 */
	public static void finish(Player player) {
		DamageSource source = DOWNED_BY.get(player);
		Entity attacker = source == null ? null : source.getEntity();
		if (attacker != null) {
			lastBreath(player);
			player.hurt(new Death(source.getMsgId(), attacker, source.getDirectEntity()), Float.MAX_VALUE);
		}
		if (!player.isDeadOrDying()) player.kill();
		if (player.isDeadOrDying()) DOWNED_BY.remove(player);
	}

	/**
	 * The bleed-out the mod deals without an attacker. After a relog it only knows the hit's type, and "was slain by" has
	 * no name to show: a hit that came from an entity then reads as a plain death.
	 */
	public static boolean finishUnnamed(Player player, DamageSource source, float amount) {
		lastBreath(player);
		boolean named = player.getPersistentData().getBoolean(BY_ENTITY);
		return player.hurt(named ? DamageSource.GENERIC : source, amount);
	}

	private static void lastBreath(Player player) {
		player.setHealth(Math.min(player.getHealth(), 0.5F));
		player.invulnerableTime = 0;
	}

	private static final class Death extends EntityDamageSource {
		private final Entity direct;

		Death(String msgId, Entity attacker, Entity direct) {
			super(msgId, attacker);
			this.direct = direct;
			bypassArmor();
			bypassMagic();
			bypassInvul();
		}

		@Override
		public Entity getDirectEntity() {
			return direct;
		}

		/** Peaceful and easy would scale a mob's damage down, to nothing on peaceful. */
		@Override
		public boolean scalesWithDifficulty() {
			return false;
		}
	}
}
