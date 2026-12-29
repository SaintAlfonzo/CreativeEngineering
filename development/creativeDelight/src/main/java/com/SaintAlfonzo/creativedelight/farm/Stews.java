// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.farm;

import com.SaintAlfonzo.creativedelight.CreativeDelight;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Mushroom and suspicious stew by the bucket and the bottle: what a mooshroom and a moobloom give ({@link CowMilk}). A
 * bottle is one bowl, a bucket four. The suspicious ones keep the stew's {@code Effects} tag, as the bowl does, so
 * the tag passes through a jar (soft fluid containers, tools/gen_soup_soft_fluids.py) and the bowl recipe (kubejs
 * creativedelight/stews.js) unchanged. Drawn from vanilla's bucket and bottle with the fluid tinted.
 */
public final class Stews {
	/** Moonlight's colors of the two soups, the ones a jar shows. */
	private static final int MUSHROOM_COLOR = 0xFFAD89, SUSPICIOUS_COLOR = 0xBAE85F;

	private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, CreativeDelight.MOD_ID);

	public static final RegistryObject<Item> MUSHROOM_BUCKET = bucket("mushroom_stew_bucket");
	public static final RegistryObject<Item> MUSHROOM_BOTTLE = ITEMS.register("mushroom_stew_bottle", () -> new Bottle(Items.MUSHROOM_STEW));
	public static final RegistryObject<Item> SUSPICIOUS_BUCKET = bucket("suspicious_stew_bucket");
	public static final RegistryObject<Item> SUSPICIOUS_BOTTLE = ITEMS.register("suspicious_stew_bottle", () -> new Bottle(Items.SUSPICIOUS_STEW));

	private Stews() {}

	public static void register(IEventBus modBus) {
		ITEMS.register(modBus);
	}

	private static RegistryObject<Item> bucket(String name) {
		return ITEMS.register(name, () -> new Item(new Item.Properties().tab(CreativeModeTab.TAB_FOOD).stacksTo(1).craftRemainder(Items.BUCKET)));
	}

	/** {@code bowl} (with its effects) in {@code container}, one of the four items above. */
	static ItemStack pour(ItemStack bowl, Item container) {
		ItemStack out = new ItemStack(container);
		if (bowl.hasTag()) out.setTag(bowl.getTag().copy());
		return out;
	}

	/** Client only: the fluid layer is 1 in a bucket, 0 in a bottle (vanilla's potion). */
	public static void onItemColors(RegisterColorHandlersEvent.Item event) {
		event.register((stack, layer) -> layer == 1 ? MUSHROOM_COLOR : -1, MUSHROOM_BUCKET.get());
		event.register((stack, layer) -> layer == 1 ? SUSPICIOUS_COLOR : -1, SUSPICIOUS_BUCKET.get());
		event.register((stack, layer) -> layer == 0 ? MUSHROOM_COLOR : -1, MUSHROOM_BOTTLE.get());
		event.register((stack, layer) -> layer == 0 ? SUSPICIOUS_COLOR : -1, SUSPICIOUS_BOTTLE.get());
	}

	/** One bowl of stew, drunk: the bowl's own food values and effects, and the glass bottle back. */
	private static final class Bottle extends Item {
		private final Item bowl;

		private Bottle(Item bowl) {
			super(new Item.Properties().tab(CreativeModeTab.TAB_FOOD).stacksTo(16).craftRemainder(Items.GLASS_BOTTLE));
			this.bowl = bowl;
		}

		@Override
		public boolean isEdible() {
			return true;
		}

		@Override
		public FoodProperties getFoodProperties() {
			return bowl.getFoodProperties();
		}

		@Override
		public UseAnim getUseAnimation(ItemStack stack) {
			return UseAnim.DRINK;
		}

		@Override
		public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
			return player.canEat(getFoodProperties().canAlwaysEat())
					? ItemUtils.startUsingInstantly(level, player, hand)
					: InteractionResultHolder.fail(player.getItemInHand(hand));
		}

		@Override
		public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
			ItemStack portion = new ItemStack(bowl);
			if (stack.hasTag()) portion.setTag(stack.getTag().copy());
			bowl.finishUsingItem(portion, level, entity);
			if (entity instanceof Player player && player.getAbilities().instabuild) return stack;
			stack.shrink(1);
			ItemStack bottle = new ItemStack(Items.GLASS_BOTTLE);
			if (stack.isEmpty()) return bottle;
			if (entity instanceof Player player && !player.getInventory().add(bottle)) player.drop(bottle, false);
			return stack;
		}
	}
}
