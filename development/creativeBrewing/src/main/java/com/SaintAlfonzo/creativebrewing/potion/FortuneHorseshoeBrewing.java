// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativebrewing.potion;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import com.mojang.logging.LogUtils;

import java.util.stream.Stream;

import javax.annotation.Nullable;

import net.minecraft.core.Registry;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraftforge.common.brewing.BrewingRecipe;
import net.minecraftforge.common.brewing.BrewingRecipeRegistry;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.common.crafting.IIngredientSerializer;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegisterEvent;

import org.slf4j.Logger;

/**
 * Luck -> strong Luck takes a Hearth and Harvest horseshoe enchanted with Fortune, any level (plan_serious_fixes.md
 * DF7, potions/potions #5; it replaces glowstone, removed in kubejs_startup/creativebrewing/potions.js). The reagent
 * test reads the enchantment, so no plain or NBT-exact ingredient fits: each bottle type gets a Forge BrewingRecipe with
 * predicate ingredients. They list Fortune I to III horseshoes and Luck bottles for JEI, and the brewing stand tests the
 * predicates. Registered from FMLCommonSetupEvent only with Hearth and Harvest and Buzzier Bees (owner of strong Luck)
 * loaded; the horseshoe is Creative Loot chest loot.
 *
 * <p>The ingredients have a registered serializer ({@link #ID}): Immersive Engineering copies every Forge BrewingRecipe
 * into a Mixer recipe that a dedicated server syncs to each client, and an unregistered custom Ingredient drops the
 * client at login (creative-brewing #4). The wire form is the kind plus, for a Luck bottle, the bottle item; the
 * receiving side rebuilds the same predicate.
 */
public final class FortuneHorseshoeBrewing {
	private static final Logger LOGGER = LogUtils.getLogger();
	public static final ResourceLocation ID = new ResourceLocation("creativebrewing", "fortune_horseshoe_brewing");
	private static final ResourceLocation HORSESHOE = new ResourceLocation("hearthandharvest", "horseshoe");
	private static final ResourceLocation STRONG_LUCK = new ResourceLocation("buzzier_bees", "strong_luck");

	private FortuneHorseshoeBrewing() {
	}

	/** Mod bus: registers the ingredient serializer with the recipe serializers (as Creative Oxidation's StagedIngredient). */
	public static void onRegister(RegisterEvent event) {
		if (event.getRegistryKey().equals(Registry.RECIPE_SERIALIZER_REGISTRY)) {
			CraftingHelper.register(ID, Serializer.INSTANCE);
		}
	}

	@Nullable
	private static Item horseshoe() {
		Item item = ForgeRegistries.ITEMS.containsKey(HORSESHOE) ? ForgeRegistries.ITEMS.getValue(HORSESHOE) : null;
		return item == Items.AIR ? null : item;
	}

	public static void register() {
		ModList mods = ModList.get();
		if (!mods.isLoaded("hearthandharvest") || !mods.isLoaded("buzzier_bees")) return;
		Item horseshoe = horseshoe();
		Potion strongLuck = ForgeRegistries.POTIONS.containsKey(STRONG_LUCK) ? ForgeRegistries.POTIONS.getValue(STRONG_LUCK) : null;
		if (horseshoe == null || strongLuck == null) {
			LOGGER.warn("[creativebrewing] {} or {} missing: Fortune horseshoe Luck brewing off", HORSESHOE, STRONG_LUCK);
			return;
		}
		Ingredient reagent = PredicateIngredient.reagent(horseshoe);
		for (Item bottle : new Item[] {Items.POTION, Items.SPLASH_POTION, Items.LINGERING_POTION}) {
			BrewingRecipeRegistry.addRecipe(new BrewingRecipe(PredicateIngredient.luck(bottle), reagent,
				PotionUtils.setPotion(new ItemStack(bottle), strongLuck)));
		}
		LOGGER.info("[creativebrewing] Fortune horseshoe brews Luck -> strong Luck");
	}

	/**
	 * Matches by predicate; the shown stacks are only for display (JEI). {@code bottle} is null for the reagent (a
	 * horseshoe with Fortune, any level), else the Luck bottle item it matches.
	 */
	private static final class PredicateIngredient extends Ingredient {
		private final Item item;
		@Nullable private final Item bottle;

		private PredicateIngredient(Stream<ItemStack> shown, Item item, @Nullable Item bottle) {
			super(shown.map(Ingredient.ItemValue::new));
			this.item = item;
			this.bottle = bottle;
		}

		static PredicateIngredient reagent(Item horseshoe) {
			return new PredicateIngredient(Stream.of(1, 2, 3).map(level -> {
				ItemStack shown = new ItemStack(horseshoe);
				shown.enchant(Enchantments.BLOCK_FORTUNE, level);
				return shown;
			}), horseshoe, null);
		}

		static PredicateIngredient luck(Item bottle) {
			return new PredicateIngredient(Stream.of(PotionUtils.setPotion(new ItemStack(bottle), Potions.LUCK)), bottle, bottle);
		}

		@Override
		public boolean test(@Nullable ItemStack stack) {
			if (stack == null || stack.isEmpty() || !stack.is(item)) return false;
			return bottle == null
				? EnchantmentHelper.getItemEnchantmentLevel(Enchantments.BLOCK_FORTUNE, stack) > 0
				: PotionUtils.getPotion(stack) == Potions.LUCK;
		}

		@Override
		public boolean isSimple() {
			return false;
		}

		@Override
		public IIngredientSerializer<? extends Ingredient> getSerializer() {
			return Serializer.INSTANCE;
		}

		@Override
		public JsonElement toJson() {
			JsonObject json = new JsonObject();
			json.addProperty("type", ID.toString());
			if (bottle != null) json.addProperty("luck_bottle", Registry.ITEM.getKey(bottle).toString());
			return json;
		}
	}

	/** Wire: a boolean (Luck bottle?) and then the bottle's item id. A missing horseshoe parses as an empty ingredient. */
	private static final class Serializer implements IIngredientSerializer<Ingredient> {
		static final Serializer INSTANCE = new Serializer();

		private Serializer() {
		}

		private static Ingredient build(@Nullable Item bottle) {
			if (bottle != null) return PredicateIngredient.luck(bottle);
			Item horseshoe = horseshoe();
			return horseshoe == null ? Ingredient.EMPTY : PredicateIngredient.reagent(horseshoe);
		}

		@Override
		public Ingredient parse(JsonObject json) {
			if (!json.has("luck_bottle")) return build(null);
			String id = GsonHelper.getAsString(json, "luck_bottle");
			Item bottle = Registry.ITEM.getOptional(new ResourceLocation(id))
				.orElseThrow(() -> new JsonSyntaxException("Unknown item '" + id + "'"));
			return build(bottle);
		}

		@Override
		public Ingredient parse(FriendlyByteBuf buffer) {
			return build(buffer.readBoolean() ? Registry.ITEM.byId(buffer.readVarInt()) : null);
		}

		@Override
		public void write(FriendlyByteBuf buffer, Ingredient ingredient) {
			Item bottle = ((PredicateIngredient) ingredient).bottle;
			buffer.writeBoolean(bottle != null);
			if (bottle != null) buffer.writeVarInt(Registry.ITEM.getId(bottle));
		}
	}
}
