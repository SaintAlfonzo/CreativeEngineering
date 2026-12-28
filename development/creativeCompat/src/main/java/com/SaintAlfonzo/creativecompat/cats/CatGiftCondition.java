// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.cats;

import com.SaintAlfonzo.creativecompat.CreativeCompat;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import java.util.Set;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/**
 * Loot condition {@code creativecompat:cat_gift} on the giving cat's bed ({@link CatGifts}): {@code "biome"} and
 * {@code "water"} take a biome tag, {@code "any_water"} and {@code "underground"} true. Every key given must hold.
 * Registered without Domestication Innovation too, or the gift table would not parse; the cat then has no bed.
 */
public final class CatGiftCondition implements LootItemCondition {

	private static final DeferredRegister<LootItemConditionType> CONDITIONS =
			DeferredRegister.create(Registry.LOOT_ITEM_REGISTRY, CreativeCompat.MOD_ID);
	private static final RegistryObject<LootItemConditionType> TYPE =
			CONDITIONS.register("cat_gift", () -> new LootItemConditionType(new Serializer()));

	private final TagKey<Biome> biome;
	private final TagKey<Biome> water;
	private final boolean anyWater;
	private final boolean underground;

	private CatGiftCondition(TagKey<Biome> biome, TagKey<Biome> water, boolean anyWater, boolean underground) {
		this.biome = biome;
		this.water = water;
		this.anyWater = anyWater;
		this.underground = underground;
	}

	public static void register(IEventBus modBus) {
		CONDITIONS.register(modBus);
	}

	@Override
	public LootItemConditionType getType() {
		return TYPE.get();
	}

	@Override
	public Set<LootContextParam<?>> getReferencedContextParams() {
		return Set.of(LootContextParams.THIS_ENTITY);
	}

	@Override
	public boolean test(LootContext context) {
		Entity cat = context.getParamOrNull(LootContextParams.THIS_ENTITY);
		return cat != null && (biome == null || CatGifts.biome(context.getLevel(), cat, biome))
				&& (water == null && !anyWater || CatGifts.water(context.getLevel(), cat, water))
				&& (!underground || CatGifts.underground(context.getLevel(), cat));
	}

	private static final class Serializer implements net.minecraft.world.level.storage.loot.Serializer<CatGiftCondition> {

		@Override
		public void serialize(JsonObject json, CatGiftCondition condition, JsonSerializationContext context) {
			if (condition.biome != null) json.addProperty("biome", condition.biome.location().toString());
			if (condition.water != null) json.addProperty("water", condition.water.location().toString());
			if (condition.anyWater) json.addProperty("any_water", true);
			if (condition.underground) json.addProperty("underground", true);
		}

		@Override
		public CatGiftCondition deserialize(JsonObject json, JsonDeserializationContext context) {
			return new CatGiftCondition(tag(json, "biome"), tag(json, "water"), GsonHelper.getAsBoolean(json, "any_water", false),
					GsonHelper.getAsBoolean(json, "underground", false));
		}

		private static TagKey<Biome> tag(JsonObject json, String key) {
			return json.has(key) ? TagKey.create(Registry.BIOME_REGISTRY, new ResourceLocation(GsonHelper.getAsString(json, key))) : null;
		}
	}
}
