// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.create6;

import java.util.Map;
import java.util.UUID;

import javax.annotation.Nullable;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Sneaking in a full set of cardboard armor hides from mobs (#224), on Dustrial Decor's armor. From Create 6's
 * CardboardArmorHandler (MIT, NOTICE-thirdparty-create6.txt). Registered only with that mod.
 */
public final class CardboardStealth {
	private static final float WIDTH = 0.6F;
	private static final float HEIGHT = 0.8F;
	private static final float EYES = 0.6F;

	@Nullable private static Map<EquipmentSlot, Item> armor;

	private CardboardStealth() {
	}

	private static Map<EquipmentSlot, Item> armor() {
		if (armor == null) {
			armor = Map.of(EquipmentSlot.HEAD, item("helmet"), EquipmentSlot.CHEST, item("chestplate"),
					EquipmentSlot.LEGS, item("leggings"), EquipmentSlot.FEET, item("boots"));
		}
		return armor;
	}

	private static Item item(String piece) {
		return ForgeRegistries.ITEMS.getValue(new ResourceLocation("dustrial_decor", "cardboard_" + piece));
	}

	/** Crouching, not flying, all four pieces on. */
	static boolean hides(@Nullable Entity entity) {
		if (!(entity instanceof LivingEntity living) || living.getPose() != Pose.CROUCHING || !Create6Config.CARDBOARD_STEALTH.get()) return false;
		if (living instanceof Player player && player.getAbilities().flying) return false;
		for (Map.Entry<EquipmentSlot, Item> piece : armor().entrySet()) {
			if (!living.getItemBySlot(piece.getKey()).is(piece.getValue())) return false;
		}
		return true;
	}

	@SubscribeEvent
	public static void onSize(EntityEvent.Size event) {
		// the event first comes from the entity's constructor, before it has armor slots
		if (!event.getEntity().isAddedToWorld() || !hides(event.getEntity())) return;
		event.setNewSize(EntityDimensions.fixed(WIDTH, HEIGHT));
		event.setNewEyeHeight(EYES);
	}

	/** Armor put on or taken off, and flight, while sneaking: the pose stays, so the size has to be asked for again. */
	@SubscribeEvent
	public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
		if (event.phase != TickEvent.Phase.END || event.player.getPose() != Pose.CROUCHING) return;
		boolean box = event.player.getEyeHeight() == EYES && event.player.getBbHeight() == HEIGHT;
		if (box != hides(event.player)) event.player.refreshDimensions();
	}

	@SubscribeEvent
	public static void onVisibility(LivingEvent.LivingVisibilityEvent event) {
		if (hides(event.getEntity())) event.modifyVisibility(0);
	}

	@SubscribeEvent
	public static void onMobTick(LivingEvent.LivingTickEvent event) {
		if (!(event.getEntity() instanceof Mob mob) || mob.tickCount % 16 != 0 || !(mob.level instanceof ServerLevel level)) return;
		if (hides(mob.getTarget())) {
			mob.setTarget(null);
			for (WrappedGoal goal : mob.targetSelector.getAvailableGoals()) {
				if (goal.isRunning() && goal.getGoal() instanceof TargetGoal) goal.stop();
			}
		}
		if (mob instanceof NeutralMob neutral) {
			UUID target = neutral.getPersistentAngerTarget();
			if (target != null && hides(level.getEntity(target))) neutral.stopBeingAngry();
		}
		if (hides(mob.getLastHurtByMob())) {
			mob.setLastHurtByMob(null);
			mob.setLastHurtByPlayer(null);
		}
	}
}
