// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.effect;

import com.SaintAlfonzo.creativecommon.CommonConfig;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Movement in lava (TODO items/item-physics #7; item_physics.md 9.6.1 R24 to R26, plan_item_physics_2.md P10), driven by
 * {@code mixin/LivingEntityLavaTravelMixin} on the lava branch of {@code LivingEntity#travel}. Vanilla accelerates
 * 0.02 a tick in lava with drag 0.5 (top speed 0.04, 40% of water's 0.1: accel 0.02, drag 0.8), and Forge's swim
 * speed attribute is read only in the water branch. Speeds are fractions of the water top speed ([lava]):
 * <ul>
 *   <li>Every living entity: the vanilla lava branch with its acceleration scaled ({@code lavaSpeed}, 0.25), so the
 *       top speed drops from 40% to 25% of water's. Up and down movement stays vanilla.</li>
 *   <li>Lava Swimmer ({@code alexsmobs:lava_vision}, shown as Lava Swimmer) and fire-immune mobs: the water branch
 *       instead (drag, depth strider, Dolphin's Grace, swim speed attribute, water gravity; a player sneaks to sink),
 *       so jumping rises as in water. Lava Swimmer also cancels every fire damage source (fire and lava immunity).</li>
 *   <li>Mobs in {@link #LAVA_WALKERS} (blazes, small magma cubes, the Alex's Mobs nether mobs of P21) stand on still lava like a strider: a mixin on
 *       {@code LivingEntity#canStandOnFluid}, and while in lava they float up the way a strider does.</li>
 * </ul>
 */
public final class LavaMovement {

	public static final ResourceLocation LAVA_SWIMMER = new ResourceLocation("alexsmobs", "lava_vision");
	public static final TagKey<EntityType<?>> LAVA_WALKERS =
			TagKey.create(Registry.ENTITY_TYPE_REGISTRY, new ResourceLocation("creativecommon", "lava_walkers"));

	/** Vanilla's lava top speed as a fraction of water's (0.02 / 0.5 against 0.02 / 0.2). */
	private static final double VANILLA_LAVA = 0.4;

	private static MobEffect swimmer;
	private static boolean resolved;

	private LavaMovement() {}

	private static MobEffect swimmer() {
		if (!resolved) {
			swimmer = net.minecraftforge.fml.ModList.get().isLoaded("alexsmobs")
					? ForgeRegistries.MOB_EFFECTS.getValue(LAVA_SWIMMER) : null;
			resolved = true;
		}
		return swimmer;
	}

	public static boolean isSwimmer(LivingEntity entity) {
		MobEffect e = swimmer();
		return e != null && entity.hasEffect(e);
	}

	/**
	 * Lava walkers (P13, P21): in the tag; a sized slime (magma cube) also no wider than {@code lavaWalkerMaxWidth}.
	 */
	public static boolean isLavaWalker(LivingEntity entity) {
		if (!entity.getType().is(LAVA_WALKERS)) return false;
		return !(entity instanceof net.minecraft.world.entity.monster.Slime)
				|| entity.getBbWidth() <= CommonConfig.LAVA.lavaWalkerMaxWidth.get();
	}

	/** Factor for the lava branch's acceleration (0.02F), for entities left on the vanilla branch. */
	public static float baseAccelScale() {
		return (float) (CommonConfig.LAVA.lavaSpeed.get() / VANILLA_LAVA);
	}

	/**
	 * Called where {@code travel} tests {@code isInLava()} (only reached when the water branch was not taken and the
	 * entity moves itself). {@code isAffectedByFluids} and {@code getWaterSlowDown} are protected, so the mixin passes
	 * them. Returns true when it moved the entity, so the mixin skips the rest of the branch chain.
	 */
	public static boolean travel(LivingEntity self, Vec3 input, boolean affectedByFluids, float waterSlowDown) {
		if (!self.isInLava()) return false;
		FluidState fluid = self.level.getFluidState(self.blockPosition());
		if (isLavaWalker(self)) {
			floatUp(self);
			return false;
		}
		if (!affectedByFluids || self.canStandOnFluid(fluid)) return false;
		double speed;
		if (isSwimmer(self)) speed = CommonConfig.LAVA.lavaSwimmerSpeed.get();
		else if (self.fireImmune()) speed = CommonConfig.LAVA.fireImmuneSpeed.get();
		else return false;
		swim(self, input, waterSlowDown, (float) speed);
		return true;
	}

	/** Strider#floatStrider: rest on a still lava surface, otherwise rise. */
	private static void floatUp(LivingEntity self) {
		CollisionContext ctx = CollisionContext.of(self);
		if (ctx.isAbove(LiquidBlock.STABLE_SHAPE, self.blockPosition(), true)
				&& !self.level.getFluidState(self.blockPosition().above()).is(FluidTags.LAVA)) {
			self.setOnGround(true);
		} else {
			self.setDeltaMovement(self.getDeltaMovement().scale(0.5).add(0.0, 0.05, 0.0));
		}
	}

	/** The water branch of {@code LivingEntity#travel} (1.19.2), with its acceleration scaled. */
	private static void swim(LivingEntity self, Vec3 input, float waterSlowDown, float speed) {
		double gravity = self.getAttributeValue(ForgeMod.ENTITY_GRAVITY.get());
		boolean falling = self.getDeltaMovement().y <= 0.0;
		double swimSpeed = self.getAttributeValue(ForgeMod.SWIM_SPEED.get());
		if (self instanceof Player && self.isShiftKeyDown()) {
			self.setDeltaMovement(self.getDeltaMovement().add(0.0, -0.04 * swimSpeed, 0.0));
		}
		double y0 = self.getY();
		float drag = self.isSprinting() ? 0.9F : waterSlowDown;
		float accel = 0.02F;
		float strider = Math.min(3.0F, (float) EnchantmentHelper.getDepthStrider(self));
		if (!self.isOnGround()) strider *= 0.5F;
		if (strider > 0.0F) {
			drag += (0.54600006F - drag) * strider / 3.0F;
			accel += (self.getSpeed() - accel) * strider / 3.0F;
		}
		if (self.hasEffect(MobEffects.DOLPHINS_GRACE)) drag = 0.96F;
		accel *= (float) swimSpeed * speed;
		self.moveRelative(accel, input);
		self.move(MoverType.SELF, self.getDeltaMovement());
		Vec3 v = self.getDeltaMovement();
		if (self.horizontalCollision && self.onClimbable()) v = new Vec3(v.x, 0.2, v.z);
		self.setDeltaMovement(v.multiply(drag, 0.8F, drag));
		Vec3 after = self.getFluidFallingAdjustedMovement(gravity, falling, self.getDeltaMovement());
		self.setDeltaMovement(after);
		if (self.horizontalCollision && self.isFree(after.x, after.y + 0.6F - self.getY() + y0, after.z)) {
			self.setDeltaMovement(after.x, 0.3F, after.z);
		}
	}

	/** Lava Swimmer: fire and lava immunity, any fire damage source (lava, fire, burning, magma blocks). */
	@SubscribeEvent
	public static void onAttack(LivingAttackEvent event) {
		if (event.getSource().isFire() && isSwimmer(event.getEntity())) event.setCanceled(true);
	}
}
