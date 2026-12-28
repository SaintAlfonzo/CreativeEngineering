package com.SaintAlfonzo.creativeequipment.shield;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

import javax.annotation.Nullable;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * Where a hit comes from when its {@link DamageSource} does not say, for {@link ShieldBlocking}'s facing test:
 * <ul>
 *   <li>explosions: the center of the blast, also in place of the position of the player who lit the TNT;</li>
 *   <li>Immersive Engineering turret bullets and Chemthrower lava: the bullet's place ({@code mixin/ShotOriginMixin}).</li>
 * </ul>
 * Also tells touching lava ({@code mixin/LavaHurtMixin}) from other hits that use the one static lava source.
 * The scopes are cleared at the start of every server tick, in case an exception skipped the end of one.
 */
public final class HitOrigin {

	private static final String REVOLVER = "ieRevolver_";

	/** By identity: {@link DamageSource} has no equals of its own. */
	private static final Map<DamageSource, Vec3> BLASTS = Collections.synchronizedMap(new WeakHashMap<>());
	private static final ThreadLocal<Vec3> SHOT = new ThreadLocal<>();
	private static final ThreadLocal<Boolean> LAVA = new ThreadLocal<>();

	private HitOrigin() {}

	@Nullable
	public static Vec3 of(DamageSource source) {
		Vec3 blast = BLASTS.get(source);
		if (blast != null) {
			return blast;
		}
		Vec3 own = source.getSourcePosition();
		return own == null ? shotOrigin(source.getMsgId()) : own;
	}

	/** The running shot's place for the hits that lack one: turret bullets and Chemthrower lava. */
	@Nullable
	static Vec3 shotOrigin(String msgId) {
		return msgId.startsWith(REVOLVER) || msgId.equals(DamageSource.LAVA.getMsgId()) ? SHOT.get() : null;
	}

	/** Holds the place of the projectile that is hitting something now; null ends it. */
	public static void shot(@Nullable Vec3 origin) {
		if (origin == null) {
			SHOT.remove();
		} else {
			SHOT.set(origin);
		}
	}

	public static void realLava(boolean inside) {
		if (inside) {
			LAVA.set(Boolean.TRUE);
		} else {
			LAVA.remove();
		}
	}

	public static boolean inRealLava() {
		return LAVA.get() != null;
	}

	static void blast(DamageSource source, Vec3 center) {
		BLASTS.put(source, center);
	}

	/** Posted before the explosion hurts anyone. */
	@SubscribeEvent(priority = EventPriority.HIGHEST)
	public static void onDetonate(ExplosionEvent.Detonate event) {
		DamageSource source = event.getExplosion().getDamageSource();
		if (source != null && !event.getLevel().isClientSide) {
			blast(source, event.getExplosion().getPosition());
		}
	}

	@SubscribeEvent
	public static void onServerTick(TickEvent.ServerTickEvent event) {
		if (event.phase == TickEvent.Phase.START) {
			shot(null);
			realLava(false);
		}
	}
}
