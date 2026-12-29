// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.farm;

import com.SaintAlfonzo.creativedelight.CDConfig;
import com.SaintAlfonzo.creativedelight.farm.bucket.WoodenBuckets;
import com.electronwill.nightconfig.core.CommentedConfig;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.animal.MushroomCow;
import net.minecraft.world.entity.animal.goat.Goat;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SuspiciousStewItem;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.config.ConfigTracker;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Milking. A cow holds a limited amount ([cow_milk], TODO dairy-fats-and-batter #6): milking takes a bucket or a bottle out
 * of it, and it fills again over time. The amount left and the time of the last milking lie on the cow (Forge's persistent
 * data); how much it holds now is worked out from the game time when asked, so nothing ticks and a cow fills just as
 * well in an unloaded chunk. A cow never milked is full.
 * <p>
 * A cow gives milk, a mooshroom mushroom stew, a moobloom the suspicious stew of its flower ({@link Stews}), all from
 * that store; a goat gives goat milk without limit. Each goes into a bucket, a glass bottle or a Supplementaries jar
 * ({@link MilkJar}, one bottle a click), by a player or a Deployer. The wooden bucket takes milk only. A cow's own
 * milk into a bucket or bottle is left to vanilla, {@code WoodenBucketMilking} and Hearth and Harvest, which also
 * handle the goat's bucket and bottle; a bowl on a mooshroom stays vanilla's.
 * <p>
 * The client does not know the amount, so it leaves the click to the server, which sends the filled container back.
 */
public final class CowMilk {
	private static final String KEY = "creativedelight:milk";
	private static final int BUCKET = 1000, BOTTLE = 250;
	private static final ResourceLocation MOOBLOOM = new ResourceLocation("moremooblooms", "moobloom");
	private static final ResourceLocation MILK_BOTTLE = new ResourceLocation("farmersdelight", "milk_bottle");
	private static final ResourceLocation GOAT_MILK_BOTTLE = new ResourceLocation("hearthandharvest", "goat_milk_bottle");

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

	/** mB this stack takes from an animal, 0 when it does not milk. */
	private static int takes(ItemStack held) {
		if (held.is(Items.BUCKET) || held.is(WoodenBuckets.EMPTY.get())) return BUCKET;
		return held.is(Items.GLASS_BOTTLE) && bottleMilking() || isJar(held) ? BOTTLE : 0;
	}

	private static boolean isJar(ItemStack held) {
		return ModList.get().isLoaded("supplementaries") && MilkJar.is(held);
	}

	/** Hearth and Harvest's own switch, read by path; false without that member. */
	private static boolean bottleMilking() {
		ModConfig config = ConfigTracker.INSTANCE.fileMap().get("hearthandharvest-common.toml");
		CommentedConfig data = config == null ? null : config.getConfigData();
		return data != null && data.get("animals.bottleMilking") instanceof Boolean on && on;
	}

	/** What the animal gives: a cow's milk, or a stew. */
	public enum Gives { MILK, MUSHROOM_STEW, SUSPICIOUS_STEW }

	public static Gives gives(Cow cow) {
		if (cow instanceof MushroomCow) return Gives.MUSHROOM_STEW;
		return MOOBLOOM.equals(EntityType.getKey(cow.getType())) ? Gives.SUSPICIOUS_STEW : Gives.MILK;
	}

	/** A bowl of the stew this cow gives. */
	private static ItemStack bowl(Cow cow, Gives gives) {
		if (gives == Gives.MUSHROOM_STEW) return new ItemStack(Items.MUSHROOM_STEW);
		ItemStack stew = new ItemStack(Items.SUSPICIOUS_STEW);
		if (stewFlower(cow) instanceof FlowerBlock flower) {
			SuspiciousStewItem.saveMobEffect(stew, flower.getSuspiciousStewEffect(), flower.getEffectDuration());
		}
		return stew;
	}

	/** {@code Moobloom.stewFlower()} of the More Mooblooms member, which Creative Delight does not compile against. */
	private static Object stewFlower(Cow moobloom) {
		try {
			return moobloom.getClass().getMethod("stewFlower").invoke(moobloom);
		} catch (ReflectiveOperationException e) {
			return null;   // an older More Mooblooms: a stew with no effect
		}
	}

	private static ItemStack goatMilk() {
		Item bottle = ForgeRegistries.ITEMS.getValue(GOAT_MILK_BOTTLE);
		return new ItemStack(bottle == null || bottle == Items.AIR ? ForgeRegistries.ITEMS.getValue(MILK_BOTTLE) : bottle);
	}

	/** Before the milking itself, which is vanilla's or an event of normal priority. */
	@SubscribeEvent(priority = EventPriority.HIGH)
	public static void onMilk(PlayerInteractEvent.EntityInteract event) {
		ItemStack held = event.getItemStack();
		if (event.getTarget() instanceof Goat goat && !goat.isBaby() && isJar(held)) {
			if (event.getLevel().isClientSide) {
				answer(event, InteractionResult.SUCCESS);
				return;
			}
			ItemStack filled = MilkJar.pour(held, goatMilk());
			if (!filled.isEmpty()) give(event, filled, goat.isScreamingGoat() ? SoundEvents.GOAT_SCREAMING_MILK : SoundEvents.GOAT_MILK);
			else answer(event, InteractionResult.FAIL);
			return;
		}
		if (!(event.getTarget() instanceof Cow cow) || cow.isBaby()) return;
		int need = takes(held);
		if (need == 0) return;
		boolean limited = CDConfig.COW_MILK.enabled.get();
		Gives gives = gives(cow);
		boolean ours = gives != Gives.MILK || isJar(held);   // else the milking is another handler's
		if (!limited && !ours) return;
		if (event.getLevel().isClientSide) {
			answer(event, InteractionResult.SUCCESS);
			return;
		}
		ItemStack filled = ItemStack.EMPTY;
		if (ours) {
			ItemStack portion = gives == Gives.MILK ? new ItemStack(ForgeRegistries.ITEMS.getValue(MILK_BOTTLE)) : bowl(cow, gives);
			filled = fill(held, portion, gives == Gives.SUSPICIOUS_STEW);
			if (filled.isEmpty()) {
				answer(event, InteractionResult.FAIL);
				return;
			}
		}
		if (limited) {
			int have = amount(cow);
			if (have < need) {
				event.getEntity().displayClientMessage(Component.translatable(
						gives == Gives.MILK ? "creativedelight.cow_milk.low" : "creativedelight.cow_milk.low_stew", have, need), true);
				answer(event, InteractionResult.FAIL);
				return;
			}
			set(cow, have - need);
		}
		if (ours) {
			give(event, filled, switch (gives) {
				case MILK -> SoundEvents.COW_MILK;
				case MUSHROOM_STEW -> SoundEvents.MOOSHROOM_MILK;
				case SUSPICIOUS_STEW -> SoundEvents.MOOSHROOM_MILK_SUSPICIOUSLY;
			});
			return;
		}
		// vanilla's sound skips the milking player, whose client did not milk; a bottle's is played for everyone already
		if (need == BUCKET && event.getEntity() instanceof ServerPlayer player) {
			player.playNotifySound(SoundEvents.COW_MILK, SoundSource.PLAYERS, 1.0F, 1.0F);
		}
	}

	/** {@code portion} in the held container; empty when that container does not take it (a wooden bucket, a jar of something else). */
	private static ItemStack fill(ItemStack held, ItemStack portion, boolean suspicious) {
		if (held.is(Items.BUCKET)) return Stews.pour(portion, (suspicious ? Stews.SUSPICIOUS_BUCKET : Stews.MUSHROOM_BUCKET).get());
		if (held.is(Items.GLASS_BOTTLE)) return Stews.pour(portion, (suspicious ? Stews.SUSPICIOUS_BOTTLE : Stews.MUSHROOM_BOTTLE).get());
		return isJar(held) ? MilkJar.pour(held, portion) : ItemStack.EMPTY;
	}

	private static void give(PlayerInteractEvent.EntityInteract event, ItemStack filled, SoundEvent sound) {
		Player player = event.getEntity();
		Entity animal = event.getTarget();
		animal.playSound(sound, 1.0F, 1.0F);
		player.setItemInHand(event.getHand(), ItemUtils.createFilledResult(event.getItemStack(), player, filled));
		answer(event, InteractionResult.CONSUME);
	}

	private static void answer(PlayerInteractEvent.EntityInteract event, InteractionResult result) {
		event.setCancellationResult(result);
		event.setCanceled(true);
	}
}
