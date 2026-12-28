package com.SaintAlfonzo.creativeequipment.item;

import com.SaintAlfonzo.creativeequipment.CEQConfig;
import com.SaintAlfonzo.creativeequipment.CreativeEquipment;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * Bottled Air port. Right-clicking a glass bottle while in water refills {@code airPerBottle} air (150 of 300); vanilla
 * then fills the bottle with water as usual. With a fire source ({@code #creativeequipment:bottled_air/fire_sources}:
 * campfires, fire charge, lava bucket, magma block) in the other hand, the water just filled evaporates: the bottle stays
 * a glass bottle, unless it breaks ({@code bottleBreakChance}). Water bottles in the inventory are not touched. Drinking a
 * water bottle while under water is blocked ({@code noDrinkingUnderwater}), so the bottle can't be an endless air
 * supply. Server and client both run the event; only the server changes anything.
 */
public final class BottledAir {
	public static final TagKey<Item> FIRE_SOURCES =
			ItemTags.create(new ResourceLocation(CreativeEquipment.NS, "bottled_air/fire_sources"));

	private BottledAir() {}

	@SubscribeEvent
	public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
		CEQConfig.BottledAir cfg = CEQConfig.BOTTLED_AIR;
		if (!cfg.enabled.get()) return;
		Player player = event.getEntity();
		if (!player.isInWater()) return;
		ItemStack stack = event.getItemStack();
		if (isWaterBottle(stack)) {
			if (cfg.noDrinkingUnderwater.get() && player.isUnderWater()) event.setCanceled(true);
			return;
		}
		if (!stack.is(Items.GLASS_BOTTLE)) return;
		int max = player.getMaxAirSupply();
		int air = player.getAirSupply();
		if (air >= max) return;
		InteractionHand other = event.getHand() == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
		boolean evaporates = cfg.fireEvaporates.get() && player.getItemInHand(other).is(FIRE_SOURCES);
		if (evaporates) {
			// The water filled now is gone at once, so the glass bottle never turns into a water bottle.
			event.setCanceled(true);
			event.setCancellationResult(InteractionResult.SUCCESS);
		}
		if (!(player instanceof ServerPlayer server)) return;
		player.setAirSupply(Math.min(max, air + cfg.airPerBottle.get()));
		if (!evaporates) return;
		player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
		player.level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BOTTLE_FILL, SoundSource.NEUTRAL, 1.0F, 1.0F);
		if (!player.getAbilities().instabuild && player.getRandom().nextDouble() <= cfg.bottleBreakChance.get()) stack.shrink(1);
		// The client may have filled the bottle in advance (its air or config differs for a moment).
		server.containerMenu.sendAllDataToRemote();
	}

	private static boolean isWaterBottle(ItemStack stack) {
		return stack.is(Items.POTION) && PotionUtils.getPotion(stack) == Potions.WATER;
	}
}
