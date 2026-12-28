package com.SaintAlfonzo.creativeatmosphere.shrapnel;

import com.SaintAlfonzo.creativeatmosphere.AtmosphereConfig;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Spawns one burst of {@link ShrapnelEntity} pieces, evenly spread around the full horizontal
 * circle with a random per-piece pitch and speed. Shared by both TNT-explosion triggers:
 * {@code TntShrapnelHandler} (primed TNT entity) and Creative Compat's {@code itemphysic.ItemBurnTransform} (via util.BurnBursts)
 * (dropped TNT item burning). All tuning comes from {@link AtmosphereConfig.Shrapnel}.
 */
public final class ShrapnelSpawner {

	private ShrapnelSpawner() {}

	/** {@code owner}, if non-null, is credited with the hits; shrapnel hurts it too (tnt_shrapnel.md F1). */
	public static void burst(Level level, Vec3 center, Entity owner) {
		if (level.isClientSide || !AtmosphereConfig.SHRAPNEL.enabled.get()) return;

		int count = AtmosphereConfig.SHRAPNEL.count.get();
		// Chain cap (tnt_shrapnel.md F2, owner ruling: 32): count the pieces still flying near this burst
		int cap = AtmosphereConfig.SHRAPNEL.maxNearby.get();
		if (cap > 0) {
			int flying = level.getEntities(ShrapnelEntities.SHRAPNEL.get(), AABB.ofSize(center, 64, 64, 64), e -> true).size();
			count = Math.min(count, cap - flying);
		}
		if (count <= 0) return;

		double speed = AtmosphereConfig.SHRAPNEL.speed.get();
		double speedVariance = AtmosphereConfig.SHRAPNEL.speedVariance.get();
		double verticalAngle = AtmosphereConfig.SHRAPNEL.verticalAngle.get();
		double maxDistance = AtmosphereConfig.SHRAPNEL.maxDistance.get();
		float damage = (float) (double) AtmosphereConfig.SHRAPNEL.damage.get();

		RandomSource rng = level.random;
		// Evenly spaced around the circle, each with its own random jitter, rather than fully
		// random angles - keeps a fairly uniform ring even at low counts.
		double baseStep = (Math.PI * 2.0) / count;
		double startAngle = rng.nextDouble() * Math.PI * 2.0;
		boolean grounded = onGround(level, center);

		for (int i = 0; i < count; i++) {
			double yaw = startAngle + baseStep * i + (rng.nextDouble() - 0.5) * baseStep * 0.5;
			double pitchDeg = (rng.nextDouble() * 2.0 - 1.0) * verticalAngle;
			double pitch = Math.toRadians(pitchDeg);

			double horiz = Math.cos(pitch);
			double dx = Math.cos(yaw) * horiz;
			double dz = Math.sin(yaw) * horiz;
			double dy = grounded ? Math.abs(Math.sin(pitch)) : Math.sin(pitch);

			double pieceSpeed = speed * (1.0 + (rng.nextDouble() * 2.0 - 1.0) * speedVariance);

			ShrapnelEntity shrapnel = new ShrapnelEntity(
					ShrapnelEntities.SHRAPNEL.get(), center.x, center.y, center.z, level);
			if (owner != null) shrapnel.setOwner(owner);
			shrapnel.setDeltaMovement(dx * pieceSpeed, dy * pieceSpeed, dz * pieceSpeed);
			shrapnel.init(center, maxDistance, damage);
			level.addFreshEntity(shrapnel);
		}
	}

	/**
	 * A block right below the burst: TNT bursts 0.06 above the block it lies on, so every piece aimed down ended in that
	 * block within two ticks (scratch row SQ-BS-26: 6 of 24). Such a burst aims those pieces up by the same angle.
	 */
	private static boolean onGround(Level level, Vec3 center) {
		return !level.noCollision(new AABB(center.x - 0.1, center.y - 0.5, center.z - 0.1, center.x + 0.1, center.y, center.z + 0.1));
	}
}
