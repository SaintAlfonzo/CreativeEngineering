// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.SaintAlfonzo.creativeatmosphere.AtmosphereConfig;
import com.SaintAlfonzo.creativeatmosphere.temperature.TempScale.Level;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;

/**
 * One body temperature level as a mob effect (plan_cold_sweat.md 2.6, row temperature #6): freezing, cold, chilly,
 * warm, hot or burning. The effect is the source of truth for what the player feels: {@link TempEffects} sets it from
 * the body temperature, and every penalty reads the active effect, so it works the same on the client and the
 * server. Its attribute changes (slowness, slower or weaker attacks, the speed trade-off) are worked out from
 * {@code [temperature.effects]} when the effect is applied, not fixed at registration; like vanilla effects they are
 * saved with the player's attributes, so a rejoin keeps them. Milk does not remove it.
 * Its JEI description is the JEED one (lang {@code effect.creativeatmosphere.<level>.description}); the vanilla effect
 * lists do not draw it (row temperature #53).
 */
public final class LevelEffect extends MobEffect {

	private static final UUID SLOW = UUID.fromString("6f0b6a4e-2a0f-4c87-9b2c-1d7c2a3e5101");
	private static final UUID FAST = UUID.fromString("6f0b6a4e-2a0f-4c87-9b2c-1d7c2a3e5102");
	private static final UUID ATTACK_SPEED = UUID.fromString("6f0b6a4e-2a0f-4c87-9b2c-1d7c2a3e5103");
	private static final UUID ATTACK_DAMAGE = UUID.fromString("6f0b6a4e-2a0f-4c87-9b2c-1d7c2a3e5104");

	public final Level level;

	public LevelEffect(Level level, int color) {
		super(MobEffectCategory.HARMFUL, color);
		this.level = level;
	}

	@Override
	public void addAttributeModifiers(LivingEntity entity, AttributeMap map, int amplifier) {
		removeOwn(map);
		EffectParams e = AtmosphereConfig.TEMPERATURE.effects.params();
		// spicy food cancels the heat penalties (2.13, row temperature #19); FoodTemp's Spicy calls refresh when it changes
		boolean spicy = FoodTemp.spicy(entity);
		// cold and freezing only: the heat levels never slow (CS-217)
		if (EffectRules.slowness(level, spicy) && e.slowness > 0) {
			add(map, Attributes.MOVEMENT_SPEED, SLOW, "temperature slowness", -e.slowness);
		}
		double fast = EffectRules.speedBonus(level, e);
		if (fast > 0) add(map, Attributes.MOVEMENT_SPEED, FAST, "temperature speed", fast);
		if (EffectRules.has(level, EffectRules.Feature.SLOW_ATTACK) && e.coldAttackSpeed > 0) {
			add(map, Attributes.ATTACK_SPEED, ATTACK_SPEED, "temperature attack speed", -e.coldAttackSpeed);
		}
		if (EffectRules.active(level, EffectRules.Feature.WEAK_ATTACK, spicy) && e.hotAttackDamage > 0) {
			add(map, Attributes.ATTACK_DAMAGE, ATTACK_DAMAGE, "temperature attack damage", -e.hotAttackDamage);
		}
	}

	/** Re-applies the active level effect's attribute changes (Spicy came or went). */
	static void refresh(LivingEntity entity, AttributeMap map) {
		TempScale.Level active = TempEffects.activeLevel(entity);
		LevelEffect effect = TempEffects.effect(active);
		if (effect != null) effect.addAttributeModifiers(entity, map, 0);
	}

	@Override
	public void removeAttributeModifiers(LivingEntity entity, AttributeMap map, int amplifier) {
		removeOwn(map);
	}

	private static void add(AttributeMap map, Attribute attribute, UUID id, String name, double amount) {
		AttributeInstance inst = map.getInstance(attribute);
		if (inst == null) return;
		inst.removeModifier(id);
		inst.addPermanentModifier(new AttributeModifier(id, name, amount, AttributeModifier.Operation.MULTIPLY_TOTAL));
	}

	private static void removeOwn(AttributeMap map) {
		remove(map, Attributes.MOVEMENT_SPEED, SLOW);
		remove(map, Attributes.MOVEMENT_SPEED, FAST);
		remove(map, Attributes.ATTACK_SPEED, ATTACK_SPEED);
		remove(map, Attributes.ATTACK_DAMAGE, ATTACK_DAMAGE);
	}

	private static void remove(AttributeMap map, Attribute attribute, UUID id) {
		AttributeInstance inst = map.getInstance(attribute);
		if (inst != null) inst.removeModifier(id);
	}

	/**
	 * Not drawn in the vanilla effect lists (row temperature #53, CS-106): the pack's own HUD icon and the inventory
	 * widget show it, and hovering the widget lists what affects the temperature (client TempHud).
	 */
	@Override
	public void initializeClient(java.util.function.Consumer<net.minecraftforge.client.extensions.common.IClientMobEffectExtensions> consumer) {
		consumer.accept(new net.minecraftforge.client.extensions.common.IClientMobEffectExtensions() {
			@Override
			public boolean isVisibleInInventory(net.minecraft.world.effect.MobEffectInstance instance) {
				return false;
			}

			@Override
			public boolean isVisibleInGui(net.minecraft.world.effect.MobEffectInstance instance) {
				return false;
			}
		});
	}

	/** Milk and other cures do not remove it: the body temperature sets it. */
	@Override
	public List<ItemStack> getCurativeItems() {
		return new ArrayList<>();
	}
}
