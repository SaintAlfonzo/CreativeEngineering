// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.gravity;

import com.SaintAlfonzo.creativeatmosphere.AtmosphereConfig;
import com.SaintAlfonzo.creativeatmosphere.CreativeAtmosphere;
import com.SaintAlfonzo.creativecompat.compat.HookFaults;
import java.util.UUID;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.event.entity.living.LivingEvent.LivingTickEvent;

/**
 * Gravity in the End, one number for everything (row {@code misc-gameplay #14}, ruling CA-31): {@code [gravity] end},
 * the share of Overworld gravity.
 *
 * <ul>
 * <li><b>Acceleration and top speed:</b> the gravity attribute of every living thing is multiplied by it. Drag stays the
 * same, so the highest fall speed shrinks by the same share. Items, projectiles, boats and the like follow through
 * {@link LowGravity#pullScale}.</li>
 * <li><b>Fall damage:</b> a falling block counts as that share of a block ({@link #fallen}, mixin {@code EndFallMixin},
 * where the fall distance is added up). At 50% the height before damage and the height per point are doubled, for every
 * mob with a fall rule of its own too (horses, goats, foxes) and for riders.</li>
 * <li><b>Jumps:</b> higher by the lower gravity alone; a crouching player jumps at the Overworld height.</li>
 * </ul>
 *
 * Whoever wears diving boots ({@code #creativeatmosphere:diving/boots}, Create's two) keeps Overworld gravity and
 * Overworld falls. Gliding on an elytra keeps Overworld gravity. The Create: Gravity mod has rules of its own for all of
 * this and for the air there ({@code voidair.VoidAir}), so this mod does not start next to it: mods.toml accepts no
 * version of it (ruling L45, plan_1.4.0_leftovers.md).
 */
public final class EndGravity {

	private static final UUID ID = UUID.fromString("0f0f6a0e-6b7c-4a39-9d0c-5b7e3c2a1d31");
	private static final TagKey<Item> BOOTS = TagKey.create(Registry.ITEM_REGISTRY,
			new ResourceLocation(CreativeAtmosphere.MOD_ID, "diving/boots"));
	/** Vanilla's gravity: blocks per tick, per tick. */
	private static final double VANILLA = 0.08;

	private EndGravity() {}

	public static boolean inEnd(Level level) {
		return level.dimension() == Level.END;
	}

	/** The share of Overworld gravity in the End. */
	public static double share() {
		return AtmosphereConfig.SPEC.isLoaded() ? AtmosphereConfig.GRAVITY.end.get() : 1.0;
	}

	/** The share of Overworld gravity that holds for {@code e} where it is: 1.0 outside the End. */
	private static double shareFor(Entity e) {
		if (!inEnd(e.level)) return 1.0;
		return e instanceof LivingEntity l && l.getItemBySlot(EquipmentSlot.FEET).is(BOOTS) ? 1.0 : share();
	}

	/** Server: keeps the modifier on the (synced) gravity attribute in step with where the entity is. */
	public static void onTick(LivingTickEvent event) {
		LivingEntity e = event.getEntity();
		if (e.level.isClientSide) return;
		// only a player keeps its attributes through a portal, so nothing else has a modifier to lose outside the End
		if (!inEnd(e.level) && !(e instanceof Player)) return;
		try {
			AttributeInstance gravity = e.getAttribute(ForgeMod.ENTITY_GRAVITY.get());
			if (gravity == null) return;
			double amount = (e.isFallFlying() ? 1.0 : shareFor(e)) - 1.0;
			AttributeModifier had = gravity.getModifier(ID);
			if (had == null ? amount == 0.0 : had.getAmount() == amount) return;
			if (had != null) gravity.removeModifier(ID);
			if (amount != 0.0) {
				gravity.addTransientModifier(new AttributeModifier(ID, "End gravity", amount, AttributeModifier.Operation.MULTIPLY_TOTAL));
			}
		} catch (Throwable t) {
			HookFaults.once("EndGravity", t);
		}
	}

	/** Mixin {@code EndFallMixin}: the part of a step down ({@code dy} below 0) that counts as fallen. */
	public static double fallen(Entity e, double dy) {
		return dy < 0.0 ? dy * shareFor(e) : dy;
	}

	/**
	 * A crouching player jumps as high in the End as elsewhere. A jump of power v under gravity g reaches about
	 * v (v + g) / 2g, solved here for the power that gives the Overworld's height.
	 */
	public static float crouchJump(LivingEntity e, float power) {
		if (!(e instanceof Player) || !e.isShiftKeyDown() || !inEnd(e.level) || !AtmosphereConfig.GRAVITY.crouchJump.get()) return power;
		return (float) jumpPower(power, shareFor(e));
	}

	static double jumpPower(double power, double share) {
		if (share >= 1.0 || power <= 0.0) return power;
		double g = VANILLA * share;
		return (Math.sqrt(g * g + 4.0 * share * power * (power + VANILLA)) - g) / 2.0;
	}
}
