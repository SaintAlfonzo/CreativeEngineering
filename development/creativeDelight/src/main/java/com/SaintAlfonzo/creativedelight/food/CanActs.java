// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.food;

import com.SaintAlfonzo.creativecommon.effect.EffectRules;
import com.mojang.logging.LogUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringUtil;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.event.entity.EntityTeleportEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.IntUnaryOperator;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;

/**
 * What a serving of a can does besides its food effects (cans/canning #20): the part of a food that lives in its item's
 * code, such as the chorus fruit's teleport. The acts of each can come from {@code tools/gen_can_types.py} through
 * {@code cans.js}; plain effects are food properties, so JEED and the tooltip read them from there. Canned Goods' own
 * effect code is off ({@code CannedGoodsEffectsMixin}).
 */
public final class CanActs {

	private static final Logger LOGGER = LogUtils.getLogger();

	/** Length of each effect of {@link Kind#RANDOM_EFFECTS}, ticks. */
	static final int RANDOM_TICKS = 100;

	enum Kind { TELEPORT, CURE, CURE_ALL, HEAL, EXP, AIR, RANDOM_EFFECTS }

	/** {@code amount}: health points, experience points, ticks of air or effects; {@code effect}: the one a cure ends. */
	record Act(Kind kind, int amount, @Nullable ResourceLocation effect) {}

	private static final Map<ResourceLocation, List<Act>> ACTS = new ConcurrentHashMap<>();

	private CanActs() {}

	/** Called by cans.js. A line that cannot be read is logged and left out. */
	public static void set(String item, List<?> lines) {
		List<Act> acts = new ArrayList<>();
		for (Object line : lines) {
			Act act = parse(String.valueOf(line));
			if (act == null) LOGGER.warn("[cans] {}: unknown act '{}'", item, line);
			else acts.add(act);
		}
		ACTS.put(new ResourceLocation(item), List.copyOf(acts));
	}

	@Nullable
	static Act parse(String line) {
		String[] words = line.trim().split(" ");
		try {
			Kind kind = Kind.valueOf(words[0].toUpperCase(Locale.ROOT));
			return switch (kind) {
				case TELEPORT, CURE_ALL -> words.length == 1 ? new Act(kind, 0, null) : null;
				case CURE -> {
					ResourceLocation id = words.length == 2 ? ResourceLocation.tryParse(words[1]) : null;
					yield id == null ? null : new Act(kind, 0, id);
				}
				default -> {
					int amount = words.length == 2 ? Integer.parseInt(words[1]) : 0;
					yield amount > 0 ? new Act(kind, amount, null) : null;
				}
			};
		} catch (IllegalArgumentException unknown) {
			return null;
		}
	}

	static List<Act> of(Item item) {
		if (ACTS.isEmpty()) return List.of();
		ResourceLocation id = ForgeRegistries.ITEMS.getKey(item);
		return id == null ? List.of() : ACTS.getOrDefault(id, List.of());
	}

	/** The event's stack is the copy taken before the bite. Runs after the food's own effects. */
	@SubscribeEvent
	public static void onEaten(LivingEntityUseItemEvent.Finish event) {
		if (!(event.getEntity().level instanceof ServerLevel level)) return;
		ItemStack can = event.getItem();
		for (Act act : of(can.getItem())) run(act, can, level, event.getEntity());
	}

	private static void run(Act act, ItemStack can, ServerLevel level, LivingEntity eater) {
		switch (act.kind()) {
			case TELEPORT -> teleport(can, level, eater);
			case CURE -> {
				MobEffect effect = ForgeRegistries.MOB_EFFECTS.getValue(act.effect());
				if (effect != null) eater.removeEffect(effect);
			}
			case CURE_ALL -> eater.removeAllEffects();
			case HEAL -> eater.heal(act.amount());
			case EXP -> {
				if (eater instanceof Player player) player.giveExperiencePoints(act.amount());
			}
			case AIR -> eater.setAirSupply(Math.min(eater.getAirSupply() + act.amount(), eater.getMaxAirSupply()));
			case RANDOM_EFFECTS -> {
				RandomSource random = eater.getRandom();
				randomEffects(brewable(ForgeRegistries.POTIONS, CanActs::applied, EffectRules::isRemoved), act.amount(), random::nextInt)
						.forEach(eater::addEffect);
			}
		}
	}

	/** {@code ChorusFruitItem#finishUsingItem} without the meal: up to 16 tries within 8 blocks, then a short cooldown. */
	private static void teleport(ItemStack can, ServerLevel level, LivingEntity eater) {
		double x = eater.getX(), y = eater.getY(), z = eater.getZ();
		RandomSource random = eater.getRandom();
		int floor = level.getMinBuildHeight();
		for (int attempt = 0; attempt < 16; attempt++) {
			double toX = x + (random.nextDouble() - 0.5D) * 16.0D;
			double toY = Mth.clamp(y + (random.nextInt(16) - 8), floor, floor + level.getLogicalHeight() - 1);
			double toZ = z + (random.nextDouble() - 0.5D) * 16.0D;
			if (eater.isPassenger()) eater.stopRiding();
			level.gameEvent(GameEvent.TELEPORT, eater.position(), GameEvent.Context.of(eater));
			EntityTeleportEvent.ChorusFruit event = ForgeEventFactory.onChorusFruitTeleport(eater, toX, toY, toZ);
			if (event.isCanceled()) return;
			if (eater.randomTeleport(event.getTargetX(), event.getTargetY(), event.getTargetZ(), true)) {
				level.playSound(null, x, y, z, SoundEvents.CHORUS_FRUIT_TELEPORT, SoundSource.PLAYERS, 1.0F, 1.0F);
				eater.playSound(SoundEvents.CHORUS_FRUIT_TELEPORT, 1.0F, 1.0F);
				break;
			}
		}
		if (eater instanceof Player player) player.getCooldowns().addCooldown(can.getItem(), 20);
	}

	/** The effect the pack gives for this one ({@code [effects] remap}). */
	private static MobEffect applied(MobEffect effect) {
		MobEffect to = EffectRules.target(effect);
		return to == null ? effect : to;
	}

	/**
	 * Every effect some potion carries -> the highest amplifier a potion has it at. Instant effects are left out (a
	 * length means nothing to them), and those the pack never applies. Harmful ones stay in.
	 */
	static Map<MobEffect, Integer> brewable(Iterable<Potion> potions, UnaryOperator<MobEffect> applied, Predicate<MobEffect> removed) {
		Map<MobEffect, Integer> pool = new LinkedHashMap<>();
		for (Potion potion : potions) {
			for (MobEffectInstance instance : potion.getEffects()) {
				MobEffect effect = applied.apply(instance.getEffect());
				if (!effect.isInstantenous() && !removed.test(effect)) pool.merge(effect, instance.getAmplifier(), Math::max);
			}
		}
		return pool;
	}

	/** {@code count} different effects of the pool, 5 seconds each: level II, or level I when no potion has a level II. */
	static List<MobEffectInstance> randomEffects(Map<MobEffect, Integer> pool, int count, IntUnaryOperator random) {
		List<MobEffect> left = new ArrayList<>(pool.keySet());
		List<MobEffectInstance> out = new ArrayList<>();
		while (out.size() < count && !left.isEmpty()) {
			MobEffect effect = left.remove(random.applyAsInt(left.size()));
			out.add(new MobEffectInstance(effect, RANDOM_TICKS, pool.get(effect) > 0 ? 1 : 0));
		}
		return out;
	}

	/** Tooltip lines of a can's acts, one each. */
	static List<Component> lines(Item can) {
		List<Component> out = new ArrayList<>();
		for (Act act : of(can)) {
			String key = "tooltip.creativedelight.can." + act.kind().name().toLowerCase(Locale.ROOT);
			MutableComponent line = switch (act.kind()) {
				case CURE -> {
					MobEffect effect = ForgeRegistries.MOB_EFFECTS.getValue(act.effect());
					yield effect == null ? null : Component.translatable(key, effect.getDisplayName());
				}
				case HEAL -> Component.translatable(key, trim(act.amount() / 2.0));
				case AIR -> Component.translatable(key, trim(act.amount() / 20.0));
				case RANDOM_EFFECTS -> Component.translatable(key, act.amount(), StringUtil.formatTickDuration(RANDOM_TICKS));
				default -> Component.translatable(key, act.amount());
			};
			if (line != null) out.add(line.withStyle(ChatFormatting.BLUE));
		}
		return out;
	}

	private static String trim(double number) {
		return number == Math.rint(number) ? String.valueOf((long) number) : String.valueOf(number);
	}
}
