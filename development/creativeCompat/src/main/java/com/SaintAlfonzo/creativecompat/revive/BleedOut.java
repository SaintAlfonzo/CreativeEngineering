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

	private BleedOut() {
	}

	public static void downed(Player player, DamageSource source) {
		DOWNED_BY.put(player, source);
	}

	/** Kills the player as the downing hit would have; the mod's own kill() when that is unknown or does not kill. */
	public static void finish(Player player) {
		DamageSource source = DOWNED_BY.remove(player);
		Entity attacker = source == null ? null : source.getEntity();
		if (attacker != null) player.hurt(new Death(source.getMsgId(), attacker, source.getDirectEntity()), Float.MAX_VALUE);
		if (!player.isDeadOrDying()) player.kill();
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
