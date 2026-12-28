// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.cats;

import com.SaintAlfonzo.creativecompat.CreativeCompat;
import com.SaintAlfonzo.creativecompat.mixin.CozyRecoveryInvoker;
import com.mojang.logging.LogUtils;
import java.lang.reflect.Field;
import net.cozy.cozysimprovedcats.entity.behavior.CatBowlSeeking;
import net.cozy.cozysimprovedcats.entity.custom.ImprovedCatEntity;
import net.cozy.cozysimprovedcats.entity.state.HomeRoutine;
import net.cozy.cozysimprovedcats.util.CatFoodTags;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.ModList;
import org.slf4j.Logger;

/**
 * Fixes of Cozy's food, forgiveness and Yarn Ball (feature_writeup/cozy_cats.md 10), called from the Cozy* mixins. Only
 * loaded with Cozy's Improved Cats.
 */
public final class CatCare {

	/** What calms a cat a player hit by accident: wheat in Cozy, here wheat, feathers and cat food. */
	public static final TagKey<Item> PEACE = TagKey.create(Registry.ITEM_REGISTRY,
			new ResourceLocation(CreativeCompat.MOD_ID, "cat_peace"));

	private static final Logger LOGGER = LogUtils.getLogger();
	private static final String FISH = "cozys-improved-cats:ancient_";
	private static final double THROW_REACH = 16;
	/** Private, and of a private type: no accessor mixin can name it. */
	private static final Field FOOD_TARGET = foodTarget();

	private CatCare() {}

	private static Field foodTarget() {
		try {
			Field field = CatBowlSeeking.class.getDeclaredField("target");
			field.setAccessible(true);
			return field;
		} catch (ReflectiveOperationException | RuntimeException e) {
			LOGGER.warn("[creativecompat] hungry cats will not fetch a Yarn Ball", e);
			return null;
		}
	}

	/** Creative Delight merges Cozy's two ancient fish into cod and salmon: nobody can feed one. */
	private static boolean fishMerged() {
		return ModList.get().isLoaded("creativedelight");
	}

	public static boolean findable(Item food) {
		return !fishMerged() || !Registry.ITEM.getKey(food).toString().startsWith(FISH);
	}

	/** A favorite from before the merge, or picked before {@link #findable}, read as the vanilla fish. */
	public static String favorite(String food) {
		return food.startsWith(FISH) && fishMerged() ? "minecraft:" + food.substring(FISH.length()) : food;
	}

	/**
	 * Whether a sneaking click with this item asks the cat's forgiveness. Cat food does so only when there is something
	 * to forgive; otherwise it is eaten. The client does not know, and lets food pass: it swings the arm either way.
	 */
	public static boolean asksPeace(ImprovedCatEntity cat, Player player, ItemStack stack) {
		if (!stack.is(PEACE)) return false;
		return !stack.is(CatFoodTags.FOOD)
				|| !cat.level.isClientSide && ((CozyRecoveryInvoker) (Object) cat.attackRecovery()).creativecompat$matches(player);
	}

	/** A cat looking for food that has found some; one that is only hungry still plays. */
	public static boolean goesToEat(CatBowlSeeking seeking) {
		if (!seeking.wantsFood()) return false;
		try {
			return FOOD_TARGET == null || FOOD_TARGET.get(seeking) != null;
		} catch (IllegalAccessException e) {
			return true;
		}
	}

	/** A thrown Yarn Ball wakes the thrower's napping cats; a cat told to sit sleeps on. */
	public static void thrown(ServerLevel level, Player thrower) {
		for (ImprovedCatEntity cat : level.getEntitiesOfClass(ImprovedCatEntity.class,
				thrower.getBoundingBox().inflate(THROW_REACH),
				cat -> thrower.getUUID().equals(cat.getOwnerUUID()) && cat.hasReadableData() && !cat.isOrderedToSit())) {
			CatSleepGoal.wake(cat);
			HomeRoutine routine = cat.featureState().homeRoutine();
			// asleep in its bed, or on the way there
			if (routine.napTicks() > 0 || routine.activeTicks() >= 5999) {
				cat.restoreFeatureState(cat.featureState().withRoutine(HomeRoutine.INITIAL));
			}
		}
	}
}
