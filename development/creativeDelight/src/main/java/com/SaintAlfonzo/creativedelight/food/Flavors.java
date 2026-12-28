package com.SaintAlfonzo.creativedelight.food;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import org.slf4j.Logger;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import com.SaintAlfonzo.creativedelight.CDConfig;

import javax.annotation.Nullable;

import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Pack flavors: a food carries the flavors put on it as NBT {@code Flavors:["ns:id", ...]} (sorted, so the
 * order they went on doesn't split stacks; only the first and last applied are noted, {@link #FIRST} / {@link #LAST}), and eating it adds each one's bonus on top of the food. Definitions come
 * from KubeJS at startup ({@code development/creativeDelight/src/main/resources/kubejs_startup/creativedelight/flavors.js} -> {@link #define}), on both sides: the
 * server needs them to match {@link FlavorRecipe} and apply the bonus, the client for {@link FlavorTooltip}.
 * Salt's {@code Salted} is its own mechanism, but takes a flavor slot like any other flavor ({@link #canSalt}).
 */
public final class Flavors {

	private static final Logger LOGGER = LogUtils.getLogger();
	public static final String TAG = "Flavors";

	/** One effect a flavor gives, duration in ticks. */
	public record Effect(ResourceLocation effect, int duration, int amplifier) {
	}

	/**
	 * A flavor's bonus: {@code nutrition} hunger points, {@code saturation} saturation points (absolute, capped at
	 * the food level like vanilla), {@code heal} health points, timed effects. {@code combines}: the flavors it may
	 * share a food with (either side listing the other is enough). {@code name}: the display name from the script, used
	 * by the tooltip when the lang key {@code flavor.<ns>.<path>} is missing (empty when the script gave none).
	 */
	public record Definition(ResourceLocation id, int nutrition, float saturation, float heal, List<Effect> effects,
							 Set<ResourceLocation> combines, String name, Kinds kinds, String kind) {
		/** True for a sauce (the Barbeque's Delight sauces, chorus, glowing and ardent sauce, relish); else a seasoning. */
		public boolean sauce() {
			return "sauce".equals(kind);
		}

		/** True if the food's own properties change (eating speed, always edible, effect transform). */
		public boolean changesFood() {
			return kinds.fast() || kinds.alwaysEdible() || !kinds.transform().identity();
		}
	}

	/**
	 * The flavor kinds added by the Barbeque's Delight fold (food/seasoning #11, barbeques_delight.md 4.1):
	 * {@code fast} eating (16 ticks), {@code alwaysEdible} (eat when full), {@code damage} health points on eating of
	 * {@code damageType} ("fire", "magic" or "generic"), an effect {@code transform} that rewrites the food's own effects,
	 * {@code station} (put on by a station such as the Grill, never by a craft; counts toward the cap only if
	 * {@code [food] grilledCountsTowardMax}) and {@code combinesAll} (shares a food with any flavor).
	 */
	public record Kinds(boolean fast, boolean alwaysEdible, float damage, String damageType, Transform transform,
						boolean station, boolean combinesAll, boolean addsSlots) {
		static final Kinds NONE = new Kinds(false, false, 0f, "fire", Transform.IDENTITY, false, false, false);
	}

	/**
	 * A pair of flavors that gives {@code saturation} extra saturation points when both are on a food (owner R3:
	 * garlic + onion, salt + pepper, sugar + ghost pepper, 0.5 a flavor). {@link #SALTED} stands for Salt's
	 * {@code Salted} NBT, which is not a pack flavor.
	 */
	public record FlavorPair(ResourceLocation a, ResourceLocation b, float saturation) {
	}

	/** Pair id that means "the stack carries Salt's {@code Salted} tag". */
	public static final ResourceLocation SALTED = new ResourceLocation("salt", "salted");

	private static final List<FlavorPair> PAIRS = new ArrayList<>();

	/** Each of the food's own effects: chance times {@code chance}, duration times {@code duration}, amplifier plus {@code amplifier}. */
	public record Transform(float chance, float duration, int amplifier) {
		static final Transform IDENTITY = new Transform(1f, 1f, 0);

		public boolean identity() {
			return chance == 1f && duration == 1f && amplifier == 0;
		}
	}

	private static final Map<ResourceLocation, Definition> DEFINITIONS = new LinkedHashMap<>();

	private Flavors() {}

	/** Registers (or replaces) one flavor from its JSON; called by the KubeJS startup script. */
	public static void define(String json) {
		try {
			JsonObject o = JsonParser.parseString(json).getAsJsonObject();
			ResourceLocation id = new ResourceLocation(o.get("id").getAsString());
			List<Effect> effects = new ArrayList<>();
			if (o.has("effects")) {
				for (JsonElement e : o.getAsJsonArray("effects")) {
					JsonObject eo = e.getAsJsonObject();
					effects.add(new Effect(new ResourceLocation(eo.get("effect").getAsString()),
							eo.has("duration") ? eo.get("duration").getAsInt() : 200,
							eo.has("amplifier") ? eo.get("amplifier").getAsInt() : 0));
				}
			}
			Set<ResourceLocation> combines = new HashSet<>();
			if (o.has("combines")) {
				JsonArray arr = o.getAsJsonArray("combines");
				for (JsonElement e : arr) {
					combines.add(new ResourceLocation(e.getAsString()));
				}
			}
			Transform transform = Transform.IDENTITY;
			if (o.has("transform") && o.get("transform").isJsonObject()) {
				JsonObject t = o.getAsJsonObject("transform");
				transform = new Transform(t.has("chance") ? t.get("chance").getAsFloat() : 1f,
						t.has("duration") ? t.get("duration").getAsFloat() : 1f,
						t.has("amplifier") ? t.get("amplifier").getAsInt() : 0);
			}
			Kinds kinds = new Kinds(bool(o, "fast"), bool(o, "alwaysEdible"),
					o.has("damage") ? o.get("damage").getAsFloat() : 0f,
					o.has("damageType") ? o.get("damageType").getAsString() : "fire",
					transform, bool(o, "station"), bool(o, "combinesAll"), bool(o, "addsSlots"));
			Definition def = new Definition(id,
					o.has("nutrition") ? o.get("nutrition").getAsInt() : 0,
					o.has("saturation") ? o.get("saturation").getAsFloat() : 0f,
					o.has("heal") ? o.get("heal").getAsFloat() : 0f,
					List.copyOf(effects), Set.copyOf(combines),
					o.has("name") ? o.get("name").getAsString() : "", kinds,
					o.has("kind") ? o.get("kind").getAsString() : "seasoning");
			DEFINITIONS.put(id, def);
			LOGGER.info("[flavor] defined {}", id);
		} catch (Exception e) {
			LOGGER.error("[flavor] bad definition {}", json, e);
		}
	}

	/** Registers a flavor pair (both ids, extra saturation points); called by the KubeJS startup script. */
	public static void pair(String a, String b, float saturation) {
		PAIRS.removeIf(p -> (p.a().toString().equals(a) && p.b().toString().equals(b))
				|| (p.a().toString().equals(b) && p.b().toString().equals(a)));
		PAIRS.add(new FlavorPair(new ResourceLocation(a), new ResourceLocation(b), saturation));
		LOGGER.info("[flavor] pair {} + {}: +{} saturation", a, b, saturation);
	}

	/** The pairs complete on {@code stack} (both flavors on it; {@link #SALTED} = Salt's Salted tag). */
	public static List<FlavorPair> pairsOn(ItemStack stack) {
		List<ResourceLocation> ids = of(stack);
		if (ids.isEmpty()) {
			return List.of();
		}
		CompoundTag tag = stack.getTag();
		boolean salted = tag != null && tag.contains("Salted");
		List<FlavorPair> out = new ArrayList<>();
		for (FlavorPair p : PAIRS) {
			if (has(ids, salted, p.a()) && has(ids, salted, p.b())) {
				out.add(p);
			}
		}
		return out;
	}

	private static boolean has(List<ResourceLocation> ids, boolean salted, ResourceLocation id) {
		return SALTED.equals(id) ? salted : ids.contains(id);
	}

	/** Extra saturation points from the complete pairs on {@code stack}. */
	public static float pairSaturation(ItemStack stack) {
		float sum = 0f;
		for (FlavorPair p : pairsOn(stack)) {
			sum += p.saturation();
		}
		return sum;
	}

	/** Every defined flavor id, in definition order. */
	public static List<ResourceLocation> ids() {
		return List.copyOf(DEFINITIONS.keySet());
	}

	/**
	 * The tag listing the foods a flavor may go on, {@code #<ns>:flavorable/<path>}: built from food families plus
	 * single adds and removals by Creative Delight's {@code creativedelight/flavor_tags.js}.
	 */
	public static TagKey<Item> flavorableTag(ResourceLocation id) {
		return TagKey.create(Registry.ITEM_REGISTRY, new ResourceLocation(id.getNamespace(), "flavorable/" + id.getPath()));
	}

	/** True if the food is in the flavorable tag of every one of {@code adding}. */
	public static boolean accepts(ItemStack food, List<ResourceLocation> adding) {
		for (ResourceLocation id : adding) {
			if (!food.is(flavorableTag(id))) {
				return false;
			}
		}
		return true;
	}

	public static Definition get(ResourceLocation id) {
		return DEFINITIONS.get(id);
	}

	/** True if both are defined, differ, and at least one lists the other in {@code combines}. */
	public static boolean canCombine(ResourceLocation a, ResourceLocation b) {
		Definition da = DEFINITIONS.get(a);
		Definition db = DEFINITIONS.get(b);
		return da != null && db != null && !a.equals(b) && (da.combines().contains(b) || db.combines().contains(a)
				|| da.kinds().combinesAll() || db.kinds().combinesAll());
	}

	/** {@link #canAdd(List, boolean, List)} for what {@code food} carries now, Salt's salting included. */
	public static boolean canAdd(ItemStack food, List<ResourceLocation> adding) {
		return canAdd(of(food), salted(food), adding);
	}

	/**
	 * True if every one of {@code adding} is defined, new to the food, every pair among the food's flavors plus
	 * {@code adding} combines, and the result is within the cap ({@code [food] maxFlavors}; {@code salted} takes a
	 * slot, station flavors such as {@code grilled} only with {@code [food] grilledCountsTowardMax}). Flavors that are
	 * no longer defined count toward nothing. Food seasoned under a higher cap keeps its flavors; it only takes no
	 * more, except a flavor that needs no slot (Grilled).
	 */
	public static boolean canAdd(List<ResourceLocation> existing, boolean salted, List<ResourceLocation> adding) {
		List<ResourceLocation> all = new ArrayList<>(existing);
		for (ResourceLocation id : adding) {
			if (DEFINITIONS.get(id) == null || all.contains(id)) {
				return false;
			}
			for (ResourceLocation other : all) {
				if (!canCombine(id, other)) {
					return false;
				}
			}
			all.add(id);
		}
		return counted(adding) == 0 || counted(all) + (salted ? 1 : 0) <= cap(all);
	}

	/** True if {@code food} is not salted yet and has a free flavor slot for the salt (Salt's craft asks this). */
	public static boolean canSalt(ItemStack food) {
		List<ResourceLocation> ids = of(food);
		return !salted(food) && counted(ids) + 1 <= cap(ids);
	}

	/** The foods the Grill can make, so the ones that can carry Grilled: cooked skewers and cooked meat. */
	private static final List<TagKey<Item>> GRILLED_FOODS = List.of(
			TagKey.create(Registry.ITEM_REGISTRY, new ResourceLocation("barbequesdelight", "grilled_skewers")),
			TagKey.create(Registry.ITEM_REGISTRY, new ResourceLocation("creativedelight", "food_family/meat/cooked")),
			TagKey.create(Registry.ITEM_REGISTRY, new ResourceLocation("creativedelight", "food_family/meat/cooked_cut")));

	/** True if {@code food} is a cooked skewer or cooked meat ({@link #GRILLED_FOODS}). */
	public static boolean grillFood(ItemStack food) {
		return GRILLED_FOODS.stream().anyMatch(food::is);
	}

	/** The cap for a food carrying {@code ids}: {@code [food] maxFlavors}, plus {@code grilledFlavorSlots} when one of them adds slots (Grilled). */
	public static int cap(List<ResourceLocation> ids) {
		int cap = CDConfig.FOOD.maxFlavors();
		for (ResourceLocation id : ids) {
			Definition def = DEFINITIONS.get(id);
			if (def != null && def.kinds().addsSlots()) {
				return cap + CDConfig.FOOD.grilledFlavorSlots();
			}
		}
		return cap;
	}

	/** How many of {@code ids} count toward the cap. */
	public static int counted(List<ResourceLocation> ids) {
		boolean stations = CDConfig.FOOD.grilledCountsTowardMax();
		int n = 0;
		for (ResourceLocation id : ids) {
			Definition def = DEFINITIONS.get(id);
			if (def != null && (stations || !def.kinds().station())) {
				n++;
			}
		}
		return n;
	}

	/** True if the flavor is defined and put on by a station only (no craft). */
	public static boolean isStation(ResourceLocation id) {
		Definition def = DEFINITIONS.get(id);
		return def != null && def.kinds().station();
	}

	/**
	 * A station (the Barbeque's Delight Grill) puts {@code id} on {@code stack}: added if it is defined and
	 * {@link #canAdd} allows it. Returns whether it was added. Called by members through reflection (they do not
	 * compile against Creative Delight).
	 */
	public static boolean addFromStation(ItemStack stack, ResourceLocation id) {
		if (!canAdd(stack, List.of(id))) {
			return false;
		}
		with(stack, List.of(id));
		return true;
	}

	/** {@code stack} (modified) without {@code id}; the tag is dropped when the list is left empty. */
	public static ItemStack without(ItemStack stack, ResourceLocation id) {
		List<ResourceLocation> ids = new ArrayList<>(of(stack));
		if (!ids.remove(id)) {
			return stack;
		}
		CompoundTag tag = stack.getTag();
		if (tag != null) {
			// a removed flavor is no longer the first or last applied; the model then falls back
			if (id.toString().equals(tag.getString(FIRST))) {
				tag.remove(FIRST);
			}
			if (id.toString().equals(tag.getString(LAST))) {
				tag.remove(LAST);
			}
		}
		if (ids.isEmpty()) {
			if (tag != null) {
				tag.remove(TAG);
				if (tag.isEmpty()) {
					stack.setTag(null);
				}
			}
			return stack;
		}
		ListTag list = new ListTag();
		for (ResourceLocation x : ids) {
			list.add(StringTag.valueOf(x.toString()));
		}
		stack.getOrCreateTag().put(TAG, list);
		return stack;
	}

	/**
	 * The food's properties with its flavors' fast, always-edible and transform kinds applied ({@code base} itself
	 * when none of them changes the food). Every item's {@code getFoodProperties(stack, entity)} asks this
	 * ({@code mixin.minecraft.ItemFlavorFoodMixin}). Transforms apply in NBT order.
	 */
	public static FoodProperties foodProperties(ItemStack stack, @Nullable FoodProperties base) {
		if (base == null) {
			return null;
		}
		List<Definition> defs = new ArrayList<>();
		for (ResourceLocation id : of(stack)) {
			Definition def = DEFINITIONS.get(id);
			if (def != null && def.changesFood()) {
				defs.add(def);
			}
		}
		if (defs.isEmpty()) {
			return base;
		}
		FoodProperties.Builder b = new FoodProperties.Builder().nutrition(base.getNutrition())
				.saturationMod(base.getSaturationModifier());
		if (base.isMeat()) {
			b.meat();
		}
		boolean fast = base.isFastFood();
		boolean always = base.canAlwaysEat();
		for (Definition def : defs) {
			fast |= def.kinds().fast();
			always |= def.kinds().alwaysEdible();
		}
		if (fast) {
			b.fast();
		}
		if (always) {
			b.alwaysEat();
		}
		for (Pair<MobEffectInstance, Float> e : base.getEffects()) {
			MobEffectInstance ins = e.getFirst();
			if (ins == null) {
				continue;
			}
			float chance = e.getSecond();
			float dur = ins.getDuration();
			int amp = ins.getAmplifier();
			for (Definition def : defs) {
				Transform t = def.kinds().transform();
				chance *= t.chance();
				dur *= t.duration();
				amp += t.amplifier();
			}
			MobEffect effect = ins.getEffect();
			int duration = Math.max(1, Math.round(dur));
			int amplifier = Math.max(0, amp);
			b.effect(() -> new MobEffectInstance(effect, duration, amplifier), Math.min(1f, chance));
		}
		return b.build();
	}

	private static boolean bool(JsonObject o, String key) {
		return o.has(key) && o.get(key).getAsBoolean();
	}

	/** The flavors on a stack, in NBT order (empty if none). */
	public static List<ResourceLocation> of(ItemStack stack) {
		CompoundTag tag = stack.getTag();
		if (tag == null || !tag.contains(TAG, Tag.TAG_LIST)) {
			return List.of();
		}
		ListTag list = tag.getList(TAG, Tag.TAG_STRING);
		List<ResourceLocation> out = new ArrayList<>(list.size());
		for (int n = 0; n < list.size(); n++) {
			ResourceLocation id = ResourceLocation.tryParse(list.getString(n));
			if (id != null) {
				out.add(id);
			}
		}
		return out;
	}

	/**
	 * {@code stack} (modified) with {@code adding} added to its flavors, the list kept sorted. The first and last
	 * applied flavor are noted beside it ({@link #recordApplied}).
	 */
	public static ItemStack with(ItemStack stack, Collection<ResourceLocation> adding) {
		List<ResourceLocation> before = of(stack);
		boolean hadAny = !before.isEmpty() || salted(stack);
		List<ResourceLocation> added = new ArrayList<>();
		for (ResourceLocation id : adding) {
			if (!before.contains(id) && !added.contains(id)) {
				added.add(id);
			}
		}
		Set<ResourceLocation> all = new TreeSet<>(Comparator.comparing(ResourceLocation::toString));
		all.addAll(before);
		all.addAll(adding);
		ListTag list = new ListTag();
		for (ResourceLocation id : all) {
			list.add(StringTag.valueOf(id.toString()));
		}
		stack.getOrCreateTag().put(TAG, list);
		recordApplied(stack, hadAny, added);
		return stack;
	}

	/** NBT keys beside the sorted list: the first and the last flavor put on the food (seasoning #36). */
	public static final String FIRST = "FlavorFirst";
	public static final String LAST = "FlavorLast";

	/** True if the stack carries Salt's {@code Salted} tag. */
	public static boolean salted(ItemStack stack) {
		CompoundTag tag = stack.getTag();
		return tag != null && tag.contains("Salted");
	}

	/**
	 * Notes {@code added} (new to the food, in the order they went on; {@link #SALTED} for Salt's salting) as the
	 * last applied flavor, and the first one as the first applied when the food carried none before ({@code hadAny}
	 * false). Food seasoned before these keys existed has no {@link #FIRST}; it stays without one, and
	 * {@code FlavoredItemModel} falls back to every overlay. The same flavors put on in a
	 * different order no longer stack.
	 */
	public static void recordApplied(ItemStack stack, boolean hadAny, List<ResourceLocation> added) {
		if (added.isEmpty()) {
			return;
		}
		CompoundTag tag = stack.getOrCreateTag();
		if (!hadAny) {
			tag.putString(FIRST, added.get(0).toString());
		}
		tag.putString(LAST, added.get(added.size() - 1).toString());
	}

	/** The noted first ({@code first} true) or last applied flavor, or null when not noted. */
	@Nullable
	public static ResourceLocation applied(ItemStack stack, boolean first) {
		CompoundTag tag = stack.getTag();
		String key = first ? FIRST : LAST;
		if (tag == null || !tag.contains(key, Tag.TAG_STRING)) {
			return null;
		}
		return ResourceLocation.tryParse(tag.getString(key));
	}

	/**
	 * Eating a flavored food: each flavor's bonus after the food's own. The event's stack is the copy taken before
	 * the bite, so the NBT is still there.
	 */
	@SubscribeEvent
	public static void onEaten(LivingEntityUseItemEvent.Finish event) {
		if (!(event.getEntity() instanceof Player player) || player.level.isClientSide) {
			return;
		}
		ItemStack stack = event.getItem();
		if (!stack.isEdible()) {
			return;
		}
		applyEaten(player, stack);
	}

	/**
	 * Each flavor's on-eat bonus for {@code stack}. Public for the Barbeque's Delight combos, which run it for every
	 * skewer they hold (through reflection).
	 */
	public static void applyEaten(Player player, ItemStack stack) {
		for (ResourceLocation id : of(stack)) {
			Definition def = DEFINITIONS.get(id);
			if (def != null) {
				apply(player, def);
			}
		}
		float pairs = pairSaturation(stack);
		if (pairs > 0) {
			FoodData food = player.getFoodData();
			food.setSaturation(Math.min(food.getFoodLevel(), food.getSaturationLevel() + pairs));
		}
	}

	private static void apply(Player player, Definition def) {
		// damage before heal, as Barbeque's Delight ran its chili / buffalo burn before cumin's heal
		if (def.kinds().damage() > 0) {
			DamageSource source = switch (def.kinds().damageType()) {
				case "magic" -> DamageSource.MAGIC;
				case "generic" -> DamageSource.GENERIC;
				default -> DamageSource.IN_FIRE;
			};
			player.hurt(source, def.kinds().damage());
		}
		FoodData food = player.getFoodData();
		if (def.nutrition() > 0) {
			food.setFoodLevel(Math.min(20, food.getFoodLevel() + def.nutrition()));
		}
		if (def.saturation() > 0) {
			food.setSaturation(Math.min(food.getFoodLevel(), food.getSaturationLevel() + def.saturation()));
		}
		if (def.heal() > 0) {
			player.heal(def.heal());
		}
		for (Effect e : def.effects()) {
			MobEffect effect = ForgeRegistries.MOB_EFFECTS.getValue(e.effect());
			if (effect != null) {
				player.addEffect(new MobEffectInstance(effect, e.duration(), e.amplifier()));
			}
		}
	}
}
