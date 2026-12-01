// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeflesh.conversion;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingEvent;

/**
 * Posted on the Forge bus for every server-side death that does not become a flesh conversion (FTH plan 4.2 last line,
 * 5.4): any victim anywhere, flesh mobs and players included, after {@link DeathConversion} has decided. Not posted for
 * a canceled {@code LivingDeathEvent}. Incubator lifeforce (phase D7) listens here and filters by the chunk's claim.
 * Not cancelable; the death goes on as usual.
 */
public class UnconvertedDeathEvent extends LivingEvent {

	private final DamageSource source;

	public UnconvertedDeathEvent(LivingEntity entity, DamageSource source) {
		super(entity);
		this.source = source;
	}

	public DamageSource getSource() {
		return source;
	}
}
