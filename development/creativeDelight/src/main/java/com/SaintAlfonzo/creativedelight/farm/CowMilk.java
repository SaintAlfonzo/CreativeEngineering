// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.farm;

import com.SaintAlfonzo.creativedelight.CDConfig;
import com.SaintAlfonzo.creativedelight.farm.bucket.WoodenBuckets;
import com.electronwill.nightconfig.core.CommentedConfig;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.config.ConfigTracker;
import net.minecraftforge.fml.config.ModConfig;

/**
 * A cow holds a limited amount of milk ([cow_milk], TODO dairy-fats-and-batter #6): milking takes a bucket or a bottle out of
 * it, and it fills again over time. The amount left and the time of the last milking lie on the cow (Forge's persistent
 * data); how much it holds now is worked out when asked, so nothing ticks. A cow never milked is full. Covers the bucket,
 * the wooden bucket and Hearth and Harvest's glass bottle, by a player or a Deployer; mooshrooms are cows, goats are not.
 * <p>
 * The client does not know the amount, so it leaves the click to the server, which sends the filled bucket back.
 */
public final class CowMilk {
	private static final String KEY = "creativedelight:milk";
	private static final int BUCKET = 1000, BOTTLE = 250;

	private CowMilk() {}

	/** What a tank with {@code left} mB holds {@code ticks} later. */
	static int filled(int left, long ticks, int perSecond, int capacity) {
		return (int) Math.min(capacity, Math.max(0, left) + Math.max(0, ticks) * perSecond / 20);
	}

	public static int capacity() {
		return CDConfig.COW_MILK.capacity.get();
	}

	/** mB in the cow now; server side only. */
	public static int amount(Cow cow) {
		CompoundTag data = cow.getPersistentData();
		if (!data.contains(KEY)) return capacity();
		CompoundTag milk = data.getCompound(KEY);
		return filled(milk.getInt("mb"), cow.level.getGameTime() - milk.getLong("time"), CDConfig.COW_MILK.perSecond.get(), capacity());
	}

	private static void set(Cow cow, int mb) {
		CompoundTag milk = new CompoundTag();
		milk.putInt("mb", mb);
		milk.putLong("time", cow.level.getGameTime());
		cow.getPersistentData().put(KEY, milk);
	}

	/** mB this stack takes from a cow, 0 when it does not milk. */
	private static int takes(ItemStack held) {
		if (held.is(Items.BUCKET) || held.is(WoodenBuckets.EMPTY.get())) return BUCKET;
		return held.is(Items.GLASS_BOTTLE) && bottleMilking() ? BOTTLE : 0;
	}

	/** Hearth and Harvest's own switch, read by path; false without that member. */
	private static boolean bottleMilking() {
		ModConfig config = ConfigTracker.INSTANCE.fileMap().get("hearthandharvest-common.toml");
		CommentedConfig data = config == null ? null : config.getConfigData();
		return data != null && data.get("animals.bottleMilking") instanceof Boolean on && on;
	}

	/** Before the milking itself, which is vanilla's or an event of normal priority. */
	@SubscribeEvent(priority = EventPriority.HIGH)
	public static void onMilk(PlayerInteractEvent.EntityInteract event) {
		if (!CDConfig.COW_MILK.enabled.get() || !(event.getTarget() instanceof Cow cow) || cow.isBaby()) return;
		int need = takes(event.getItemStack());
		if (need == 0) return;
		if (event.getLevel().isClientSide) {
			event.setCancellationResult(InteractionResult.SUCCESS);
			event.setCanceled(true);
			return;
		}
		int have = amount(cow);
		if (have < need) {
			event.getEntity().displayClientMessage(Component.translatable("creativedelight.cow_milk.low", have, need), true);
			event.setCancellationResult(InteractionResult.FAIL);
			event.setCanceled(true);
			return;
		}
		set(cow, have - need);
		// vanilla's sound skips the milking player, whose client did not milk; a bottle's is played for everyone already
		if (need == BUCKET && event.getEntity() instanceof ServerPlayer player) {
			player.playNotifySound(SoundEvents.COW_MILK, SoundSource.PLAYERS, 1.0F, 1.0F);
		}
	}
}
