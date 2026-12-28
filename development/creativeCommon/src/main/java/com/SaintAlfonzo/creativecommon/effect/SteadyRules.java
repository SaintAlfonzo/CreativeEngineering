package com.SaintAlfonzo.creativecommon.effect;

import java.util.List;
import java.util.UUID;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Steady, Fruits Delight's Astringent under its pack name ({@code food-tuning #51}, raspberry_pie.md 12.13). Fruits
 * Delight already caps block friction at 0.6 while it lasts (no sliding on ice, soap blocks or slime). The pack adds:
 * <ul>
 *   <li>immunity to the slip effects (Immersive Engineering's Slippery, Neapolitan's Slipping): refused while Steady
 *       lasts and cleared when Steady is added;</li>
 *   <li>a light step: pressure plates (both kinds), tripwires and big dripleaf ignore the holder
 *       ({@code mixin/SteadyBlockTriggersMixin}, {@code SteadyWeightedPlateMixin}, {@code SteadyDripleafMixin}).</li>
 *   <li>nothing slows the holder but the Slowness effect, speed gains stay ({@code food-tuning #68}): speed and jump
 *       factors, {@code stepOn} brakes, {@code makeStuckInBlock}, every run speed modifier that takes speed away
 *       ({@link #runSpeed}) and jumps the jump event weakens ({@code mixin/SteadyBlockSpeedMixin}, {@code SteadyMoveMixin}).
 *       Slowdowns that act on the motion itself (wading, falling, climbing and jumping in walk-through blocks, sticky
 *       fluids) are canceled where they are made, in Creative Atmosphere.</li>
 * </ul>
 * Effects are looked up lazily by id; without Fruits Delight nothing changes.
 */
public final class SteadyRules {

	private static final ResourceLocation STEADY_ID = new ResourceLocation("fruitsdelight", "astringent");
	private static final List<ResourceLocation> SLIP_IDS = List.of(
			new ResourceLocation("immersiveengineering", "slippery"),
			new ResourceLocation("neapolitan", "slipping"));

	/** The Slowness effect's own modifier ({@code MobEffects.MOVEMENT_SLOWDOWN}), the one slowdown that stays. */
	private static final UUID SLOWNESS = UUID.fromString("7107DE5E-7CE8-4030-940E-514C1F160890");

	private static MobEffect steady;
	private static List<MobEffect> slips = List.of();
	private static boolean lookedUp;

	private SteadyRules() {}

	private static void lookUp() {
		if (lookedUp) return;
		steady = ForgeRegistries.MOB_EFFECTS.getValue(STEADY_ID);
		slips = SLIP_IDS.stream().map(ForgeRegistries.MOB_EFFECTS::getValue).filter(e -> e != null).toList();
		lookedUp = true;
	}

	/** True when {@code entity} is a living entity with Steady. */
	public static boolean isSteady(Entity entity) {
		if (!(entity instanceof LivingEntity living)) return false;
		lookUp();
		return steady != null && living.hasEffect(steady);
	}

	/** True when {@code modifier} changes a steady holder's run speed ({@link SteadyMath#counts}). */
	public static boolean counts(AttributeModifier modifier) {
		return SteadyMath.counts(modifier.getAmount(), modifier.getOperation() != AttributeModifier.Operation.ADDITION,
				SLOWNESS.equals(modifier.getId()));
	}

	/**
	 * The run speed attribute as {@code entity} moves with it: {@code value} (the game's own), or for a steady holder
	 * the value without the modifiers that do not count. The modifiers stay on the attribute, so nothing has to be put
	 * back or refreshed when the effect starts or ends.
	 */
	public static double runSpeed(LivingEntity entity, double value) {
		if (!isSteady(entity)) return value;
		AttributeInstance speed = entity.getAttribute(Attributes.MOVEMENT_SPEED);
		if (speed == null) return value;
		double sum = speed.getBaseValue();
		boolean left = false;
		for (AttributeModifier m : speed.getModifiers(AttributeModifier.Operation.ADDITION)) {
			if (counts(m)) sum += m.getAmount();
			else left = true;
		}
		double out = sum;
		for (AttributeModifier m : speed.getModifiers(AttributeModifier.Operation.MULTIPLY_BASE)) {
			if (counts(m)) out += sum * m.getAmount();
			else left = true;
		}
		for (AttributeModifier m : speed.getModifiers(AttributeModifier.Operation.MULTIPLY_TOTAL)) {
			if (counts(m)) out *= 1.0 + m.getAmount();
			else left = true;
		}
		return left ? speed.getAttribute().sanitizeValue(out) : value;
	}

	@SubscribeEvent
	public static void onApplicable(MobEffectEvent.Applicable event) {
		lookUp();
		if (steady == null || slips.isEmpty()) return;
		if (slips.contains(event.getEffectInstance().getEffect()) && event.getEntity().hasEffect(steady)) {
			event.setResult(Event.Result.DENY);
		}
	}

	@SubscribeEvent
	public static void onAdded(MobEffectEvent.Added event) {
		lookUp();
		if (steady == null || event.getEffectInstance().getEffect() != steady) return;
		LivingEntity entity = event.getEntity();
		if (entity.level.isClientSide) return;
		for (MobEffect slip : slips) {
			if (entity.hasEffect(slip)) entity.removeEffect(slip);
		}
	}
}
