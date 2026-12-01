// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeflesh.harvest;

import com.SaintAlfonzo.creativeflesh.CreativeFlesh;
import com.github.elenterius.biomancy.init.ModEnchantments;
import com.github.elenterius.biomancy.init.ModItems;
import com.github.elenterius.biomancy.init.ModMobEffects;
import com.mojang.serialization.Codec;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryType;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import javax.annotation.Nullable;

/**
 * Harvesting (Biomancy's Despoil, renamed; plan_creative_flesh.md section 7, R13 to R17, R34 to R37; creative_flesh.md 8).
 *
 * <p>The killer's Harvesting level is the highest of: the {@code biomancy:despoil} enchantment on the main or off hand
 * item (the Harvesting Sickle adds 1 through its own {@code getEnchantmentLevel}), and the {@code biomancy:despoil}
 * effect (amplifier + 1). Loot data reads it through the types registered here:
 *
 * <ul>
 *   <li>condition {@code creativeflesh:harvesting} {@code {"min": 1}}: the level is at least {@code min};</li>
 *   <li>condition {@code creativeflesh:harvesting_chance} {@code {"chance": 0.25}}: passes with
 *   {@code chance x max(1, level)}, capped at 1 (R36, R37; with no Harvesting the chance applies once, A11);</li>
 *   <li>function {@code creativeflesh:harvesting_looting} {@code {"count": 1}}: adds 0 to {@code count x (Looting +
 *   Harvesting)} to the stack, so each level of either raises the maximum by {@code count} (R34);</li>
 *   <li>entry {@code creativeflesh:optional_item}: an item entry that drops out of its pool when the item's mod is
 *   absent (Philip's Ruins bones in the bone roll);</li>
 *   <li>loot modifier {@code creativeflesh:harvesting} ({@link HarvestingModifier}): on a player kill of a non-baby mob
 *   with Harvesting, rolls the mob's table {@code creativeflesh:harvesting/<namespace>/<path>} (tools/gen_cf_harvesting.py
 *   from harvest_matrix.csv); mobs without a table get nothing.</li>
 * </ul>
 */
public final class Harvesting {

	/** Prefix of the per-mob tables: {@code creativeflesh:harvesting/<namespace>/<path>}. */
	public static final String TABLES = "harvesting/";

	private static final DeferredRegister<LootItemConditionType> CONDITIONS =
			DeferredRegister.create(Registry.LOOT_ITEM_REGISTRY, CreativeFlesh.MOD_ID);
	private static final DeferredRegister<LootItemFunctionType> FUNCTIONS =
			DeferredRegister.create(Registry.LOOT_FUNCTION_REGISTRY, CreativeFlesh.MOD_ID);
	private static final DeferredRegister<LootPoolEntryType> ENTRIES =
			DeferredRegister.create(Registry.LOOT_ENTRY_REGISTRY, CreativeFlesh.MOD_ID);
	private static final DeferredRegister<Codec<? extends IGlobalLootModifier>> MODIFIERS =
			DeferredRegister.create(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, CreativeFlesh.MOD_ID);

	public static final RegistryObject<LootItemConditionType> LEVEL_CONDITION = CONDITIONS.register("harvesting",
			() -> new LootItemConditionType(new HarvestingCondition.Serializer()));
	public static final RegistryObject<LootItemConditionType> CHANCE_CONDITION = CONDITIONS.register("harvesting_chance",
			() -> new LootItemConditionType(new HarvestingChanceCondition.Serializer()));
	public static final RegistryObject<LootItemFunctionType> LOOTING_FUNCTION = FUNCTIONS.register("harvesting_looting",
			() -> new LootItemFunctionType(new HarvestingLootingFunction.Serializer()));

	/** Entry {@code creativeflesh:optional_item}: an item of a mod that may be absent ({@link OptionalItemEntry}). */
	public static final RegistryObject<LootPoolEntryType> OPTIONAL_ITEM = ENTRIES.register("optional_item",
			() -> new LootPoolEntryType(new OptionalItemEntry.Serializer()));

	static {
		MODIFIERS.register("harvesting", HarvestingModifier.CODEC);
	}

	private Harvesting() {}

	public static void register(IEventBus modBus) {
		CONDITIONS.register(modBus);
		FUNCTIONS.register(modBus);
		ENTRIES.register(modBus);
		MODIFIERS.register(modBus);
	}

	/** The Harvesting level of a loot context's killer ({@code killer_entity}), 0 without one. */
	public static int level(LootContext context) {
		return level(context.getParamOrNull(LootContextParams.KILLER_ENTITY));
	}

	/** The Harvesting level of an entity: enchantment on either hand (sickle included) or the effect, whichever is higher. */
	public static int level(@Nullable Entity entity) {
		if (!(entity instanceof LivingEntity living)) return 0;
		Enchantment enchantment = ModEnchantments.DESPOIL.get();
		int item = Math.max(living.getMainHandItem().getEnchantmentLevel(enchantment),
				living.getOffhandItem().getEnchantmentLevel(enchantment));
		MobEffectInstance effect = living.getEffect(ModMobEffects.DESPOIL.get());
		return Math.max(item, effect == null ? 0 : effect.getAmplifier() + 1);
	}

	/** The per-mob Harvesting table of an entity type id. */
	public static ResourceLocation table(ResourceLocation entityType) {
		return new ResourceLocation(CreativeFlesh.MOD_ID, TABLES + entityType.getNamespace() + "/" + entityType.getPath());
	}

	/** Upstream: a harvest costs a held Harvesting Sickle 1 durability (its tooltip says so). */
	static void wearSickle(@Nullable Entity entity) {
		if (!(entity instanceof LivingEntity living)) return;
		for (EquipmentSlot slot : new EquipmentSlot[] {EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND}) {
			ItemStack stack = living.getItemBySlot(slot);
			if (stack.is(ModItems.DESPOIL_SICKLE.get())) {
				stack.hurtAndBreak(1, living, user -> user.broadcastBreakEvent(slot));
				return;
			}
		}
	}
}
