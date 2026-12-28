package com.SaintAlfonzo.creativeequipment.shield;

import com.SaintAlfonzo.creativecommon.shield.EffectTickContext;

import java.util.Set;
import java.util.function.Supplier;

import javax.annotation.Nullable;

import com.SaintAlfonzo.creativecommon.damage.DamageFlag;
import com.SaintAlfonzo.creativecommon.damage.DamageTags;
import com.SaintAlfonzo.creativeequipment.CreativeEquipment;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * "Can this raised tier shield block this hit at all?" - the replacement for vanilla's
 * {@code LivingEntity#isDamageSourceBlocked}, called from {@code mixin/LivingEntityShieldMixin}
 * for tier shields only.
 *
 * <p>Every decision here about what KIND of damage a hit is goes through
 * {@link DamageTags} - never a direct {@code source.isX()} call - so the whole classification
 * is visible and editable as damage tags. Three exceptions, none a kind of damage: touching lava
 * ({@link HitOrigin}; other hits share its source), piercing arrows (a structural vanilla rule - they ignore every shield) and damage dealt by a
 * ticking potion effect ({@link EffectTickContext}; poison ticks share the {@code magic} source with
 * Instant Damage, so no tag can tell them apart).
 *
 * <p>Vanilla's rule is: not bypassArmor, the holder {@code isBlocking()}, not a piercing arrow, and
 * the source has a position inside the front 180 degrees. That rule can never say yes to fire,
 * poison or any other armor-piercing / positionless damage, which is exactly what tier shields
 * must be able to block, so this re-derives it per {@link ShieldCategory}. With every category at
 * its {@code REQUIRED} default and 100% reduction it reduces to the vanilla rule for physical hits,
 * except that hits without a position (falling blocks, landing on spikes, machines) can be blocked by
 * looking at them, armor-piercing or not.
 */
public final class ShieldBlocking {

	/** Blocks whose hits carry no position ({@code kubejs/tags/equipmenttags.js}); the holder must face them. */
	private static final TagKey<Block> MACHINES =
			TagKey.create(Registry.BLOCK_REGISTRY, new ResourceLocation(CreativeEquipment.NS, "shield_machines"));
	private static final ResourceLocation FROM_ABOVE = DamageTags.id("from_above");
	private static final ResourceLocation FROM_BELOW = DamageTags.id("from_below");
	private static final ResourceLocation MACHINE_HIT = DamageTags.id("machine_hit");
	/** Blocks around the holder's box searched for the machine that hit. */
	private static final double MACHINE_REACH = 1.5D;
	/** Horizontal distance to a machine's center under which the holder stands on it and no direction counts. */
	private static final double ON_MACHINE = 0.5D;

	private ShieldBlocking() {}

	/**
	 * @return {@code null} when the raised item isn't a tier shield (or the feature is switched
	 *         off) - the caller must fall through to vanilla; otherwise the final verdict.
	 */
	@Nullable
	public static Boolean verdict(LivingEntity holder, DamageSource source) {
		ItemStack shield = holder.getUseItem();
		ShieldTier tier = ShieldTier.of(shield);
		if (tier == null || !ShieldConfig.enabled()) {
			return null;
		}
		// isBlocking() is vanilla's "shield is up and past its raise delay" (5 ticks; Responsive
		// Shields shortens that globally), so both still apply to tier shields.
		if (!holder.isBlocking() || DamageTags.is(source, DamageFlag.BYPASSES_INVULNERABILITY.tag())) {
			return false; // void / /kill: nothing may block those
		}
		if (source.getDirectEntity() instanceof AbstractArrow arrow && arrow.getPierceLevel() > 0) {
			return false; // vanilla: piercing arrows go through shields - a structural exception, not a damage kind
		}
		MobEffect ticking = EffectTickContext.tickingOn(holder);
		if (ticking != null && ShieldConfig.unblockableEffectTick(ticking)) {
			return false; // poison / wither ticks: never blocked, not even attempted
		}
		Vec3 pos = holder.position();
		return blocks(tier, DamageTags.tagsOf(source), HitOrigin.inRealLava(), pos, holder.getViewVector(1.0F),
				holder.getXRot(), HitOrigin.of(source), () -> nearestMachine(holder));
	}

	/**
	 * The part of the verdict that needs no level: what the hit is (its tags), where the holder looks and where the hit
	 * comes from.
	 *
	 * @param realLava touching lava, as opposed to other hits with the same source ({@link HitOrigin})
	 * @param xRot     the holder's pitch, positive looking down
	 * @param origin   where the hit comes from, null when it has no position
	 * @param machine  center of the machine that hits, null when none is found; asked only for machine hits
	 */
	static boolean blocks(ShieldTier tier, Set<ResourceLocation> tags, boolean realLava, Vec3 pos, Vec3 view, float xRot,
						  @Nullable Vec3 origin, Supplier<Vec3> machine) {
		if (realLava) {
			return false; // lava itself: never blocked, no wear
		}
		ShieldTickGate gate = ShieldTickGate.of(tags);
		if (gate != null && !ShieldConfig.blocksTicks(tier, gate)) {
			return false; // burning below netherite, thorns below diamond, freezing below echo (defaults): not even attempted
		}

		ShieldCategory category = ShieldCategory.classify(tags);
		if (ShieldConfig.reduction(tier, category, tags) <= 0) {
			return false;
		}
		if (gate != null) {
			return true; // an allowed tick: no direction, and armor-piercing (barbed pane) doesn't matter
		}
		ShieldGroup group = category.group();
		ShieldGroup.Facing mode = ShieldConfig.facing(group);
		if (group == ShieldGroup.PHYSICAL) {
			// Hits without a position. Most of them pierce armor; a shield held the right way stops them all the same.
			if (tags.contains(FROM_ABOVE)) {
				return mode == ShieldGroup.Facing.NONE || xRot <= -ShieldConfig.lookAngle();
			}
			if (tags.contains(FROM_BELOW)) {
				return mode == ShieldGroup.Facing.NONE || xRot >= ShieldConfig.lookAngle();
			}
			if (tags.contains(MACHINE_HIT)) {
				return mode == ShieldGroup.Facing.NONE || facesMachine(pos, view, machine.get());
			}
		}
		if (group.honorsArmorBypass() && tags.contains(DamageFlag.ARMOR_PIERCING.tag())) {
			return false;
		}
		if (mode == ShieldGroup.Facing.NONE) {
			return true;
		}
		return origin == null ? mode == ShieldGroup.Facing.IF_POSITIONED : inFront(pos, view, origin);
	}

	/** Vanilla's arc test: XZ-plane dot product of view vs. direction-to-source < 0. */
	private static boolean inFront(Vec3 pos, Vec3 view, Vec3 origin) {
		Vec3 toHolder = origin.vectorTo(pos).normalize();
		toHolder = new Vec3(toHolder.x, 0.0D, toHolder.z);
		return toHolder.dot(view) < 0.0D;
	}

	/** Any side when the machine is unknown (a moving contraption) or right above or below the holder. */
	private static boolean facesMachine(Vec3 pos, Vec3 view, @Nullable Vec3 machine) {
		return machine == null || Math.hypot(machine.x - pos.x, machine.z - pos.z) <= ON_MACHINE || inFront(pos, view, machine);
	}

	/** Center of the closest {@link #MACHINES} block that can reach the holder, or null. */
	@Nullable
	private static Vec3 nearestMachine(LivingEntity holder) {
		AABB box = holder.getBoundingBox().inflate(MACHINE_REACH);
		Vec3 body = holder.getBoundingBox().getCenter();
		Vec3 best = null;
		for (BlockPos p : BlockPos.betweenClosed(Mth.floor(box.minX), Mth.floor(box.minY), Mth.floor(box.minZ),
				Mth.floor(box.maxX), Mth.floor(box.maxY), Mth.floor(box.maxZ))) {
			if (!holder.level.isLoaded(p) || !holder.level.getBlockState(p).is(MACHINES)) {
				continue;
			}
			Vec3 center = Vec3.atCenterOf(p);
			if (best == null || center.distanceToSqr(body) < best.distanceToSqr(body)) {
				best = center;
			}
		}
		return best;
	}
}
