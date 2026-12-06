// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.frostbittenbackport.conversion;

import com.SaintAlfonzo.frostbittenbackport.FBConfig;
import com.SaintAlfonzo.frostbittenbackport.FBRegistry;
import com.SaintAlfonzo.frostbittenbackport.FrostbittenRules;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Minecraft 26.4's powder snow conversions (row {@code temperature #30}, plan_cold_sweat.md 2.8): after 140 ticks in
 * powder snow a conversion starts, and 300 ticks later a zombie turns Frostbitten, a husk or a drowned turns into a
 * zombie. Leaving the snow cancels it; any armor piece in {@code #minecraft:freeze_immune_wearables} (leather, the
 * pack's warm clothing) stops it. Zombie villagers, zombified piglins, the Frostbitten and other mods' zombies do not
 * turn. Skeletons turning into strays is vanilla; {@code mixin/SkeletonFreezeMixin} adds the armor rule there. The
 * temperature conversions of Creative Elements run beside these. A Frostbitten drowning back into a zombie is
 * {@code entity/Frostbitten#doUnderWaterConversion}.
 *
 * <p>Timers live in a server-side map and in the mob's persistent data ({@code frostbittenbackport:freeze}) so they
 * survive a save.
 */
public final class PowderSnowConversion {
	private PowderSnowConversion() {}

	private static final Logger LOG = LoggerFactory.getLogger("frostbittenbackport");
	private static final String NBT = "frostbittenbackport:freeze";
	private static final Map<Zombie, FrostbittenRules.FreezeTimer> TIMERS = new WeakHashMap<>();
	private static Method convertToZombieType;
	private static boolean reflectFailed;

	/** What this zombie turns into in powder snow, or null. Exact types: subclasses of other mods keep their kind. */
	static EntityType<? extends Zombie> target(Zombie z) {
		EntityType<?> t = z.getType();
		if (t == EntityType.ZOMBIE) return FBRegistry.FROSTBITTEN.get();
		if (t == EntityType.HUSK || t == EntityType.DROWNED) return EntityType.ZOMBIE;
		return null;
	}

	/** 26.4's isWearingFreezeImmuneWearables: any armor slot. */
	public static boolean freezeImmuneArmor(LivingEntity e) {
		for (EquipmentSlot slot : EquipmentSlot.values()) {
			if (slot.getType() == EquipmentSlot.Type.ARMOR && e.getItemBySlot(slot).is(ItemTags.FREEZE_IMMUNE_WEARABLES)) return true;
		}
		return false;
	}

	@SubscribeEvent
	public static void tick(LivingEvent.LivingTickEvent e) {
		if (!(e.getEntity() instanceof Zombie z) || z.level.isClientSide || !z.isAlive() || z.isNoAi()) return;
		FrostbittenRules.FreezeTimer timer = TIMERS.get(z);
		// isInPowderSnow here is last tick's (this tick's baseTick has not cleared it yet)
		boolean afflicted = z.isInPowderSnow && !freezeImmuneArmor(z);
		if (timer == null) {
			if (!afflicted) return;
			EntityType<? extends Zombie> to = target(z);
			if (to == null || !FBConfig.POWDER_SNOW_CONVERSIONS.get()) return;
			timer = load(z);
			TIMERS.put(z, timer);
		}
		FrostbittenRules.FreezeTimer.Step step = timer.tick(afflicted);
		if (!afflicted) {
			// out of the snow (or armored): the count and any running conversion reset
			TIMERS.remove(z);
			z.getPersistentData().remove(NBT);
			return;
		}
		switch (step) {
			case NONE, STARTED, STOPPED -> save(z, timer);
			case CONVERT -> {
				final FrostbittenRules.FreezeTimer held = timer;
				EntityType<? extends Zombie> to = target(z);
				if (to == null || !ForgeEventFactory.canLivingConvert(z, to, ticks -> held.conversion = ticks)) {
					save(z, timer);
					return;
				}
				TIMERS.remove(z);
				z.getPersistentData().remove(NBT);
				convert(z, to);
			}
		}
	}

	private static void convert(Zombie z, EntityType<? extends Zombie> to) {
		boolean silent = z.isSilent();
		try {
			if (convertToZombieType == null && !reflectFailed) {
				convertToZombieType = ObfuscationReflectionHelper.findMethod(Zombie.class, "m_34310_", EntityType.class);
			}
			if (convertToZombieType == null) return;
			convertToZombieType.invoke(z, to);
		} catch (Throwable t) {
			if (!reflectFailed) LOG.error("powder snow conversion failed ({} -> {})", z.getType(), to, t);
			reflectFailed = true;
			return;
		}
		if (silent) return;
		SoundEvent sound = z.getType() == EntityType.ZOMBIE ? FBRegistry.ZOMBIE_TO_FROSTBITTEN.get()
				: z.getType() == EntityType.HUSK ? SoundEvents.HUSK_CONVERTED_TO_ZOMBIE : FBRegistry.DROWNED_TO_ZOMBIE.get();
		z.level.playSound(null, z.blockPosition(), sound, z.getSoundSource(), 2.0F,
				(z.getRandom().nextFloat() - z.getRandom().nextFloat()) * 0.2F + 1.0F);
	}

	private static FrostbittenRules.FreezeTimer load(Zombie z) {
		FrostbittenRules.FreezeTimer t = new FrostbittenRules.FreezeTimer();
		CompoundTag tag = z.getPersistentData().getCompound(NBT);
		if (tag.contains("FreezingTime")) {
			t.affliction = tag.getInt("FreezingTime");
			t.conversion = tag.getInt("ConversionTime");
		}
		return t;
	}

	private static void save(Zombie z, FrostbittenRules.FreezeTimer t) {
		CompoundTag tag = new CompoundTag();
		tag.putInt("FreezingTime", t.affliction);
		tag.putInt("ConversionTime", t.conversion);
		z.getPersistentData().put(NBT, tag);
	}
}
