// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.frostbittenbackport.entity;

import com.SaintAlfonzo.frostbittenbackport.FBConfig;
import com.SaintAlfonzo.frostbittenbackport.FBRegistry;
import com.SaintAlfonzo.frostbittenbackport.FrostbittenRules;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.animal.Turtle;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.monster.ZombifiedPiglin;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

/**
 * The Frostbitten: Minecraft 26.4's Frostbite zombie, renamed.
 * A zombie with 24 health and 0.21 speed that holds an ice ball 25% of the time and then throws ice balls from up to 16
 * blocks; its melee hits (every 30 ticks) give 3 s of Freezing. It walks on and through powder snow without sinking,
 * does not freeze, and turns into a plain zombie after drowning. Not in 26.4: some spawn holding a sharp icicle.
 */
public class Frostbitten extends Zombie implements RangedAttackMob {

	/** 26.4's "isRanged": a throw run is going on (the stop distance shrinks from 5 to 3 blocks). */
	boolean throwing;

	public Frostbitten(EntityType<? extends Frostbitten> type, Level level) {
		super(type, level);
		setPathfindingMalus(BlockPathTypes.POWDER_SNOW, 0.0F);
		setPathfindingMalus(BlockPathTypes.DANGER_POWDER_SNOW, 0.0F);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Zombie.createAttributes()
				.add(Attributes.MAX_HEALTH, FrostbittenRules.MAX_HEALTH)
				.add(Attributes.MOVEMENT_SPEED, FrostbittenRules.MOVEMENT_SPEED);
	}

	@Override
	protected void addBehaviourGoals() {
		goalSelector.addGoal(1, new FrostbittenGoals.Throw(this));
		goalSelector.addGoal(2, new FrostbittenGoals.Melee(this));
		goalSelector.addGoal(3, new RandomStrollGoal(this, 1.0));
		targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers(ZombifiedPiglin.class));
		targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true, false));
		targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, AbstractVillager.class, false));
		targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, IronGolem.class, true));
		targetSelector.addGoal(5, new NearestAttackableTargetGoal<>(this, Turtle.class, 10, true, false, Turtle.BABY_ON_LAND_SELECTOR));
	}

	// ------------------------------------------------------------------------------------------------ sounds

	@Override
	protected SoundEvent getAmbientSound() {
		return FBRegistry.FROSTBITTEN_AMBIENT.get();
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return FBRegistry.FROSTBITTEN_HURT.get();
	}

	@Override
	protected SoundEvent getDeathSound() {
		return FBRegistry.FROSTBITTEN_DEATH.get();
	}

	@Override
	protected SoundEvent getStepSound() {
		return FBRegistry.FROSTBITTEN_STEP.get();
	}

	// ------------------------------------------------------------------------------------------------ equipment

	/** No armor or tools as zombies get: an ice ball (26.4, 25%), else sometimes a sharp icicle (not in 26.4). */
	@Override
	protected void populateDefaultEquipmentSlots(RandomSource random, DifficultyInstance difficulty) {
		if (random.nextFloat() < FBConfig.ICE_BALL_CHANCE.get()) {
			setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(FBRegistry.ICE_BALL.get()));
		} else if (random.nextFloat() < FBConfig.ICICLE_CHANCE.get()) {
			ItemStack icicle = new ItemStack(heldIcicle());
			if (!icicle.isEmpty()) setItemSlot(EquipmentSlot.MAINHAND, icicle);
		}
	}

	/**
	 * {@code icicleItem} of the config (another mod's icicle may be named); the sharp icicle when unknown, Immersive
	 * Weathering's icicle when the sharp icicle is not registered (CS-168); air when neither exists.
	 */
	public static net.minecraft.world.item.Item heldIcicle() {
		var item = item(FBConfig.ICICLE_ITEM.get());
		if (item != null) return item;
		if (FBRegistry.SHARP_ICICLE != null) return FBRegistry.SHARP_ICICLE.get();
		item = item("immersive_weathering:icicle");
		return item == null ? net.minecraft.world.item.Items.AIR : item;
	}

	@org.jetbrains.annotations.Nullable
	private static net.minecraft.world.item.Item item(String s) {
		var id = net.minecraft.resources.ResourceLocation.tryParse(s);
		var item = id == null ? null : net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(id);
		return item == null || item == net.minecraft.world.item.Items.AIR ? null : item;
	}

	/** Ice balls are its preferred weapon (26.4 tag frostbite_preferred_weapons): it takes one over anything else. */
	@Override
	protected boolean canReplaceCurrentItem(ItemStack candidate, ItemStack existing) {
		boolean newBall = candidate.is(FBRegistry.ICE_BALL.get());
		boolean oldBall = existing.is(FBRegistry.ICE_BALL.get());
		if (newBall != oldBall) return newBall;
		return super.canReplaceCurrentItem(candidate, existing);
	}

	// ------------------------------------------------------------------------------------------------ combat

	@Override
	public boolean doHurtTarget(Entity target) {
		boolean hit = super.doHurtTarget(target);
		if (hit && target instanceof LivingEntity living) {
			living.addEffect(new MobEffectInstance(FBRegistry.FREEZING.get(), FrostbittenRules.FREEZING_ON_HIT), this);
		}
		return hit;
	}

	@Override
	public boolean canBeAffected(MobEffectInstance effect) {
		if (effect.getEffect() == FBRegistry.FREEZING.get()) return false;
		return super.canBeAffected(effect);
	}

	@Override
	public void performRangedAttack(LivingEntity target, float power) {
		ItemStack held = getMainHandItem();
		ItemStack stack = held.is(FBRegistry.ICE_BALL.get()) ? held.copy() : new ItemStack(FBRegistry.ICE_BALL.get());
		IceBall ball = new IceBall(level, this);
		ball.setItem(stack);
		double dx = target.getX() - getX();
		double dy = target.getY(1.0 / 3.0) - ball.getY();
		double dz = target.getZ() - getZ();
		double flat = Math.sqrt(dx * dx + dz * dz);
		// 26.4 aims up by the projectile's trajectory correction: 4 x gravity (0.03)
		ball.shoot(dx, dy + flat * 0.12, dz, FrostbittenRules.MOB_THROW_SPEED,
				FrostbittenRules.throwSpread(level.getDifficulty().getId()));
		playSound(FBRegistry.FROSTBITTEN_THROW.get(), 1.0F, 0.4F / (getRandom().nextFloat() * 0.4F + 0.8F));
		level.addFreshEntity(ball);
		swing(InteractionHand.MAIN_HAND);
	}

	/** {@link FrostbittenRules#throwMode}, read from this mob. */
	boolean shouldThrow() {
		LivingEntity target = getTarget();
		boolean live = target != null && target.isAlive();
		boolean holds = getMainHandItem().is(FBRegistry.ICE_BALL.get());
		if (!holds || !live) return false;
		double dist = distanceToSqr(target);
		double reach = getBbWidth() * 2.0F * getBbWidth() * 2.0F + target.getBbWidth();
		boolean inReach = distanceToSqr(target.getX(), target.getY(), target.getZ()) <= reach;
		boolean stuck = false;
		if (dist < 25.0 && !inReach) {
			Path path = getNavigation().getPath() != null ? getNavigation().getPath() : getNavigation().createPath(target, 0);
			stuck = path != null && path.getTarget().equals(target.blockPosition()) && !path.canReach();
		}
		return FrostbittenRules.throwMode(true, true, dist, throwing, inReach, stuck);
	}

	int throwIntervalMin() {
		return FrostbittenRules.throwIntervalMin(level.getDifficulty().getId());
	}

	int throwIntervalMax() {
		return FrostbittenRules.throwIntervalMax(level.getDifficulty().getId());
	}

	// ------------------------------------------------------------------------------------------------ snow and water

	/** Powder snow does not hold it back (it walks on it too: #minecraft:powder_snow_walkable_mobs). */
	@Override
	public void makeStuckInBlock(BlockState state, Vec3 motionMultiplier) {
		if (!state.is(Blocks.POWDER_SNOW)) super.makeStuckInBlock(state, motionMultiplier);
	}

	/** Drowned, it turns back into a zombie (26.4), not into a drowned. */
	@Override
	protected void doUnderWaterConversion() {
		convertToZombieType(EntityType.ZOMBIE);
		if (!isSilent()) {
			level.playSound(null, blockPosition(), FBRegistry.FROSTBITTEN_TO_ZOMBIE.get(), getSoundSource(), 2.0F,
					(random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F);
		}
	}
}
