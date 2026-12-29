package com.SaintAlfonzo.creativedelight.golden.content;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.stats.Stats;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CakeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;
import java.util.function.Supplier;

/**
 * Golden and enchanted golden cake (feature_writeup/golden_food.md 3.2). A cake (7 slices, the vanilla {@code bites}
 * property) whose slice feeds and gives effects like the golden foods, even when the eater is not hungry. As upstream,
 * a candle on an uneaten cake makes a vanilla candle cake (the golden cake is gone).
 */
public class GoldenCakeBlock extends CakeBlock {
	/**
	 * What one slice gives: twice and four times the hunger of a cake slice (2) at the cake's saturation modifier, and the
	 * golden and gilded effects of the sweets. The golden food items take the same set from food_tuning.json
	 * ({@code golden.sets.sweet}): change both. Golden: Regeneration II 5 s, Speed II 15 s, Nourishment 30 s.
	 */
	public enum Slice {
		GOLDEN(4, 0.1F, List.of(() -> new MobEffectInstance(MobEffects.REGENERATION, 100, 1),
				() -> new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 300, 1),
				() -> nourishment(600))),
		/** Regeneration III 20 s, Speed III 60 s, Nourishment 60 s. */
		ENCHANTED(8, 0.1F, List.of(() -> new MobEffectInstance(MobEffects.REGENERATION, 400, 2),
				() -> new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 1200, 2),
				() -> nourishment(1200)));

		final int hunger;
		/** The saturation modifier, as a food's */
		final float saturation;
		final List<Supplier<MobEffectInstance>> effects;

		Slice(int hunger, float saturation, List<Supplier<MobEffectInstance>> effects) {
			this.hunger = hunger;
			this.saturation = saturation;
			this.effects = effects;
		}

		/** The same as a food, for the slice items. The effects stay suppliers: items register before mob effects. */
		public FoodProperties food() {
			FoodProperties.Builder food = new FoodProperties.Builder().nutrition(hunger).saturationMod(saturation).alwaysEat();
			effects.forEach(effect -> food.effect(effect, 1.0F));
			return food.build();
		}

		/** Farmer's Delight's Nourishment, or null without that mod (this member has no compile dependency on it). */
		private static MobEffectInstance nourishment(int ticks) {
			MobEffect effect = ForgeRegistries.MOB_EFFECTS.getValue(new ResourceLocation("farmersdelight", "nourishment"));
			return effect == null ? null : new MobEffectInstance(effect, ticks);
		}
	}

	private final Slice slice;

	public GoldenCakeBlock(Properties properties, Slice slice) {
		super(properties);
		this.slice = slice;
	}

	@Override
	public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		ItemStack held = player.getItemInHand(hand);
		// No candle cake for the golden cakes until the pack's cake candle feature (TODO baking/baked-goods #38): a candle
		// did turn it into a plain vanilla candle cake (SQ-GLD-05). The candle is kept and the cake is left as it is.
		if (held.is(ItemTags.CANDLES)) return InteractionResult.PASS;
		if (level.isClientSide) {
			if (takeSlice(level, pos, state, player).consumesAction()) return InteractionResult.SUCCESS;
			if (held.isEmpty()) return InteractionResult.CONSUME;
		}
		return takeSlice(level, pos, state, player);
	}

	/** One slice: always eaten (no hunger check), then the next bite state or, after the seventh, the block is gone. */
	protected InteractionResult takeSlice(LevelAccessor level, BlockPos pos, BlockState state, Player player) {
		player.awardStat(Stats.EAT_CAKE_SLICE);
		player.getFoodData().eat(slice.hunger, slice.saturation);
		slice.effects.forEach(effect -> {
			MobEffectInstance given = effect.get();
			if (given != null) player.addEffect(given);
		});
		int bites = state.getValue(BITES);
		level.gameEvent(player, GameEvent.EAT, pos);
		if (bites < MAX_BITES) {
			level.setBlock(pos, state.setValue(BITES, bites + 1), Block.UPDATE_ALL);
		} else {
			level.removeBlock(pos, false);
			level.gameEvent(player, GameEvent.BLOCK_DESTROY, pos);
		}
		return InteractionResult.SUCCESS;
	}
}
