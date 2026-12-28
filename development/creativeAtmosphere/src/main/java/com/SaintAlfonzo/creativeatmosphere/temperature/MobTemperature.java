// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature;

import com.SaintAlfonzo.creativecommon.effect.SteadyRules;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.WeakHashMap;

import javax.annotation.Nullable;

import com.SaintAlfonzo.creativeatmosphere.seasons.SeasonTypes;
import com.SaintAlfonzo.creativeatmosphere.CreativeAtmosphere;
import com.SaintAlfonzo.creativeatmosphere.AtmosphereConfig;
import com.SaintAlfonzo.creativeatmosphere.temperature.MobRules.Kind;
import com.SaintAlfonzo.creativeatmosphere.temperature.MobRules.Outcome;
import com.SaintAlfonzo.creativeatmosphere.temperature.MobRules.Profile;
import com.SaintAlfonzo.creativeatmosphere.temperature.TempCurves.Climate;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.event.entity.living.BabyEntitySpawnEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Mobs and temperature, game side (plan_cold_sweat.md 2.8; rows temperature #9, #21 to #25). The rules are
 * {@link MobRules}; the kinds and ranges come from the table shipped in the jar (creativeatmosphere/mob_temperature.csv)
 * plus [temperature.mobs] overrides.
 *
 * Cost (CS-78, row temperature #83): a mob is read every {@code intervalCalm} ticks (300) in calm places and every
 * {@code intervalNear} ticks (60) near extreme temperatures; the first reading is staggered by entity id, other ticks
 * cost one map lookup in the living tick listener. A reading is {@link WorldTemperature#explain} plus
 * {@link BlockHeat#withSources} (skipped when no source could change it); mobs in the same 8x8x8 cell, sky and water state
 * share one reading for intervalNear ticks. Effects (the player level effect, row temperature #78) last until the next
 * reading + 10 ticks, so they fall off by themselves.
 *
 * Hooks for later phases and Frostbitten Backport: {@link #profile} (a mob's kind and range), {@link #lastLevel} (its
 * felt level at the last reading), {@link #jump}, {@link #knockback}, {@link #worseAim}.
 */
public final class MobTemperature {

	private MobTemperature() {}

	/** Persistent data flag: spawn acclimation and leather done once. */
	public static final String INIT_KEY = "creativeatmosphere:mob_temp_init";
	/**
	 * Persistent data: the biome of a water mob's spawn water (row temperature #110, R18), set at its first reading in
	 * water; a fish bucket carries it (FishBucketWaterMixin).
	 */
	public static final String SPAWN_WATER_KEY = "creativeatmosphere:spawn_water";
	private static final String TABLE = "/creativeatmosphere/mob_temperature.csv";

	/** Per mob between readings (lost on unload, rebuilt at the next reading). */
	public static final class State {
		public TempScale.Level level = TempScale.Level.COMFORTABLE;
		double jump = 1, knockback = 1;
		double aim;
		/** The last reading for the interact screen and WTHIT (rows temperature #123, wthit #22): surroundings, felt, shift. */
		float world = 50, felt = 50, shift;
		byte warm, cool;
		boolean read;
		int damageTicks;
		/** Game time of the last reading and of the next one (CS-78). */
		long last, next;
		/** A source, heated water or snow changed the last reading. */
		boolean nearSource;
		/** Conversion progress (0 to 1) and its side: 1 cold, -1 hot (CS-76). */
		double convert;
		int convertSide;
		/** Game time an MCA villager last looked at its clothes (VillagerDressing). */
		long dressed;
	}

	private static final Map<Mob, State> STATES = new WeakHashMap<>();
	private static final Map<EntityType<?>, Profile> BY_TYPE = new IdentityHashMap<>();
	@Nullable private static Map<ResourceLocation, Profile> table;
	@Nullable private static EntityType<?> frostbitten;
	private static boolean frostbittenLooked;
	@Nullable private static EntityType<?> parched;
	private static boolean parchedLooked;

	private static final class Cell {
		long tick;
		double total, raw, time, height, base, water = Double.NaN;
		boolean depth, sourced;
	}

	private static final Map<ResourceKey<Level>, Long2ObjectOpenHashMap<Cell>> CELLS = new HashMap<>();
	private static final Map<ResourceKey<Level>, Long> SWEPT = new HashMap<>();

	static void onConfig() {
		synchronized (BY_TYPE) {
			BY_TYPE.clear();
			table = null;
		}
		frostbittenLooked = false;
		frostbitten = null;
		parchedLooked = false;
		parched = null;
	}

	static MobParams params() {
		return AtmosphereConfig.TEMPERATURE.mobs.params();
	}

	static boolean on() {
		try {
			return WorldTemperature.enabled() && AtmosphereConfig.TEMPERATURE.mobs.enabled.get();
		} catch (IllegalStateException notLoaded) {
			return false;
		}
	}

	// ── table ───────────────────────────────────────────────────────────

	private static Map<ResourceLocation, Profile> table() {
		Map<ResourceLocation, Profile> t = table;
		if (t != null) return t;
		t = new HashMap<>();
		try (InputStream in = MobTemperature.class.getResourceAsStream(TABLE)) {
			if (in == null) CreativeAtmosphere.LOGGER.warn("[creativeatmosphere] {} missing from the jar: mobs use class defaults", TABLE);
			else {
				BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
				String line = r.readLine(); // header: entity,kind,range,size,...
				while ((line = r.readLine()) != null) {
					String[] f = line.split(",", -1);
					if (f.length < 4) continue;
					ResourceLocation id = ResourceLocation.tryParse(f[0].trim());
					Profile p = Profile.parse(f[1], f[2], f[3]);
					if (id != null && p != null) t.put(id, p);
				}
			}
		} catch (Exception e) {
			CreativeAtmosphere.LOGGER.warn("[creativeatmosphere] reading {}: {}", TABLE, e.toString());
		}
		for (String s : AtmosphereConfig.TEMPERATURE.mobs.overrides.get()) {
			int eq = s.indexOf('=');
			if (eq < 0) continue;
			String[] f = s.substring(eq + 1).split(",", -1);
			ResourceLocation id = ResourceLocation.tryParse(s.substring(0, eq).trim());
			Profile p = f.length >= 1 ? Profile.parse(f[0], f.length > 1 ? f[1] : "", f.length > 2 ? f[2] : "") : null;
			if (id == null || p == null) CreativeAtmosphere.LOGGER.warn("[creativeatmosphere] [temperature.mobs] overrides: skipped {}", s);
			else t.put(id, p);
		}
		table = t;
		return t;
	}

	/** A mob type's kind and range: the table row, else one from its class (unlisted modded mobs). */
	public static Profile profile(Mob mob) {
		EntityType<?> type = mob.getType();
		synchronized (BY_TYPE) {
			Profile p = BY_TYPE.get(type);
			if (p != null) return p;
			ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(type);
			p = id == null ? null : table().get(id);
			if (p == null) p = fallback(mob);
			BY_TYPE.put(type, p);
			return p;
		}
	}

	private static Profile fallback(Mob mob) {
		if (mob instanceof WaterAnimal) return new Profile(Kind.WATER, MobRules.Range.TEMPERATE, false);
		if (mob instanceof Animal || mob instanceof AbstractHorse) {
			return new Profile(Kind.ANIMAL, MobRules.Range.TEMPERATE, mob.getBbWidth() < 0.8F);
		}
		if (mob instanceof AbstractVillager) return new Profile(Kind.VILLAGER, MobRules.Range.TEMPERATE, false);
		if (mob instanceof Enemy) return new Profile(Kind.GENERIC, MobRules.Range.TEMPERATE, false);
		return Profile.NONE;
	}

	/** Felt level at the mob's last reading (comfortable before the first). */
	public static TempScale.Level lastLevel(Mob mob) {
		State s = STATES.get(mob);
		return s == null ? TempScale.Level.COMFORTABLE : s.level;
	}

	// ── events ──────────────────────────────────────────────────────────

	/** Forge bus: one reading every interval ticks per mob, staggered. */
	public static void onLivingTick(LivingEvent.LivingTickEvent event) {
		if (!(event.getEntity() instanceof Mob mob) || mob.level.isClientSide || !mob.isAlive()) return;
		MobParams mp = params();
		State st = STATES.get(mob);
		long now = mob.level.getGameTime();
		if (st == null) {
			if ((mob.tickCount + mob.getId()) % mp.intervalNear != 0) return;
		} else if (now < st.next && now >= st.last) {
			return;
		}
		if (!on()) {
			STATES.remove(mob);
			TempCues.set(mob, 0);
			return;
		}
		Profile pr = profile(mob);
		if (pr.immune()) return;
		if (!mob.getPersistentData().getBoolean(INIT_KEY)) init(mob, pr, mp);
		update(mob, pr, mp);
	}

	/**
	 * A mob's first reading (new and already saved mobs alike, once): spawn acclimation and, in cold biomes, villagers'
	 * leather (EX-10). Done at the first reading, not on join, so it never reads biomes while its chunk is loading.
	 */
	static void init(Mob mob, Profile pr, MobParams mp) {
		mob.getPersistentData().putBoolean(INIT_KEY, true);
		boolean trader = mob instanceof net.minecraft.world.entity.npc.WanderingTrader;
		boolean villager = mob instanceof AbstractVillager && !trader;
		if (pr.depthAcclimated()) {
			// the cave centipede (CS-144): acclimated to the depth it spawns at, never drifting after
			Acclimation.setMax(mob, mp.depthAcclimation);
			Acclimation.set(mob, MobRules.depthShift(reading(mob, pr, mp, mob.level, STATES.computeIfAbsent(mob, m -> new State())),
					mp.depthAcclimation, WorldTemperature.params()));
			return;
		}
		double cap = MobRules.acclimationCap(pr, villager, trader, mp);
		if (cap <= 0 && pr.kind() != Kind.VILLAGER) return;
		Level level = mob.level;
		BlockPos pos = mob.blockPosition();
		TempParams p = WorldTemperature.params();
		double min, max;
		Climate climate = null;
		Holder<Biome> spawnBiome = null;
		if (level.dimension() == Level.NETHER) min = max = p.nether;
		else if (level.dimension() == Level.END) min = max = p.end;
		else {
			Holder<Biome> biome = SeasonTypes.resolve(level, level.getBiome(pos), pos);
			spawnBiome = level.getBiome(pos);
			climate = WorldTemperature.climate(biome);
			min = TempCurves.minBase(climate, p);
			max = MobRules.maxBase(climate, p);
			if (pr.kind() == Kind.ANIMAL) {
				// animals feel height (R8, row temperature #132): spawn acclimation covers the spawn height
				BlockPos head = head(mob);
				double h = cell(level, head, level.canSeeSky(head), mob.isInWater(), mp).height;
				if (!Double.isNaN(h)) {
					min += h;
					max += h;
				}
			}
		}
		int pieces = 0, cool = 0;
		if (pr.kind() == Kind.VILLAGER && villager && climate != null && spawnBiome != null) {
			// biome outfit (rows temperature #95, #98): pieces cover the biome's cold or heat, acclimation the rest
			// cold-biome villagers keep their full acclimation: their warm clothes cover the extremes on top of it
			int[] worn = dressVillager(mob, spawnBiome, climate, pr, min, max, p, mp);
			cool += worn[1];
		}
		if (pr.kind() == Kind.VILLAGER && !villager && climate != null) {
			// pillagers, illagers, witches and the wandering trader: every piece they can drop, worn from spawn in every
			// climate and never drawn (rows temperature #80, #93 to #95)
			String id = String.valueOf(ForgeRegistries.ENTITY_TYPES.getKey(mob.getType()));
			for (MobRules.GearPiece g : MobRules.humanoidGear(id)) {
				EquipmentSlot slot = EquipmentSlot.byName(g.slot());
				String upgraded = MobRules.upgradedRobe(id, g.item(), mob.getRandom().nextDouble());
				ItemStack stack = gearStack(upgraded.equals(g.item()) ? g : new MobRules.GearPiece(g.slot(), upgraded, g.color()));
				if (stack.isEmpty()) stack = gearStack(g);
				int worn = wear(mob, slot, stack);
				if (worn > 0 && g.item().endsWith("witch_hat")) mob.setDropChance(slot, MobRules.WITCH_HAT_DROP_CHANCE);
				if (Clothing.familyOf(mob.getItemBySlot(slot)).warming()) pieces += worn;
			}
			if (MobRules.hostileHumanoid(id)) offsetArmor(mob);
		}
		if (cap > 0) {
			Acclimation.setMax(mob, cap);
			Acclimation.set(mob, MobRules.spawnShift(pr, min, max, cap, pieces * mp.gearPoints, cool * mp.gearPoints, p));
		}
	}

	/** A gear piece dyed its color (leather and Immersive Armors robes keep it in display.color); empty when its mod is absent. */
	private static ItemStack gearStack(MobRules.GearPiece g) {
		var item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(g.item()));
		if (item == null || item == Items.AIR) return ItemStack.EMPTY;
		ItemStack stack = new ItemStack(item);
		if (g.color() >= 0) stack.getOrCreateTagElement("display").putInt("color", g.color());
		return stack;
	}

	/** A villager piece in its slot's colors (MobRules.villagerColor); plain when the roll says so. */
	private static ItemStack villagerDyed(Mob mob, ItemStack stack, String slot) {
		var r = mob.getRandom();
		boolean robe = stack.getItem() instanceof net.minecraft.world.item.ArmorItem a
				&& ForgeRegistries.ITEMS.getKey(a).getPath().startsWith("robe_");
		int rgb = MobRules.villagerColor(slot, robe, r.nextDouble(), r.nextDouble(), r.nextDouble(), r.nextDouble(), r.nextDouble());
		if (rgb >= 0 && !stack.isEmpty()) stack.getOrCreateTagElement("display").putInt("color", rgb);
		return stack;
	}

	static final String ROBED_KEY = "creativeatmosphere:cleric_robed";
	static final String FIRST_JOB_KEY = "creativeatmosphere:first_job";

	/**
	 * Profession gear (row temperature #95) goes on only with a villager's first job: the first reading that sees a
	 * profession marks it, and later job changes leave the armor alone. Clerics get their robe then.
	 */
	static void firstJob(Mob mob) {
		if (!(mob instanceof net.minecraft.world.entity.npc.Villager v)) return;
		var data = mob.getPersistentData();
		if (data.getBoolean(FIRST_JOB_KEY)) return;
		var prof = v.getVillagerData().getProfession();
		if (prof == net.minecraft.world.entity.npc.VillagerProfession.NONE) return;
		data.putBoolean(FIRST_JOB_KEY, true);
		jobGear(mob, prof.toString());
		if (prof == net.minecraft.world.entity.npc.VillagerProfession.CLERIC && !data.getBoolean(ROBED_KEY)) robeCleric(mob);
	}

	/** Job hats, aprons, the fletcher's belt, winemaker pieces (MobRules.JOB_GEAR): into empty or leather slots. */
	static void jobGear(Mob mob, String profession) {
		var r = mob.getRandom();
		java.util.Set<EquipmentSlot> done = java.util.EnumSet.noneOf(EquipmentSlot.class);
		for (MobRules.Pick pick : MobRules.jobGear(profession)) {
			EquipmentSlot slot = EquipmentSlot.byName(pick.slot());
			if (done.contains(slot) || r.nextDouble() >= pick.chance() || !freeOrLeather(mob, slot)) continue;
			String id = pick.item().equals(MobRules.ANY_FLOWER_CROWN)
					? MobRules.FLOWER_CROWNS[r.nextInt(MobRules.FLOWER_CROWNS.length)] : pick.item();
			ItemStack st = item(id);
			if (st.isEmpty()) continue;
			VillagerOutfit.set(mob, slot, st);
			done.add(slot);
		}
	}

	private static boolean freeOrLeather(Mob mob, EquipmentSlot slot) {
		ItemStack old = VillagerOutfit.get(mob, slot);
		return old.isEmpty() || old.getItem() instanceof net.minecraft.world.item.DyeableLeatherItem;
	}

	/**
	 * A cleric's robe: one or two vibrant colors (MobRules.clericColors), the hood only sometimes, and each piece a
	 * small chance to be the Divine piece instead (the chestplate rarer), dyed the same colors. Pieces replace leather
	 * or fill empty slots.
	 */
	static void robeCleric(Mob mob) {
		mob.getPersistentData().putBoolean(ROBED_KEY, true);
		var r = mob.getRandom();
		int[] colors = MobRules.clericColors(r.nextDouble(), r.nextDouble(), r.nextDouble(), r.nextDouble(), r.nextDouble());
		boolean hood = r.nextDouble() < MobRules.CLERIC_HOOD_CHANCE;
		for (String piece : MobRules.CLERIC_ROBE) {
			if (piece.equals("helmet") && !hood) continue;
			boolean divine = r.nextDouble() < MobRules.divineChance(piece);
			var item = ForgeRegistries.ITEMS.getValue(new ResourceLocation("immersive_armors", (divine ? "divine_" : "robe_") + piece));
			if (item == null || item == Items.AIR) return;
			EquipmentSlot slot = ((net.minecraft.world.item.ArmorItem) item).getSlot();
			if (!freeOrLeather(mob, slot)) continue;
			ItemStack stack = new ItemStack(item);
			int c = colors[switch (slot) { case HEAD -> 0; case CHEST -> 1; case LEGS -> 2; default -> 3; }];
			stack.getOrCreateTagElement("display").putInt("color", c);
			VillagerOutfit.set(mob, slot, stack);
		}
	}

	private static final java.util.UUID ARMOR_OFFSET = java.util.UUID.fromString("5c0e7a52-1b8e-4c1f-9b0e-ce12a0a0f121");

	/**
	 * Hostile humanoids keep their vanilla defense (row temperature #94): the armor points of the worn pieces are taken
	 * back by a permanent armor modifier, so the gear only changes temperature and drops.
	 */
	private static void offsetArmor(Mob mob) {
		var attr = mob.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR);
		if (attr == null || attr.getModifier(ARMOR_OFFSET) != null) return;
		int points = 0;
		for (ItemStack st : mob.getArmorSlots()) {
			if (st.getItem() instanceof net.minecraft.world.item.ArmorItem armor) points += armor.getDefense();
		}
		if (points > 0) attr.addPermanentModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(ARMOR_OFFSET,
				"creativeatmosphere humanoid gear offset", -points, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADDITION));
	}

	/**
	 * A villager's outfit (row temperature #98). First boot rolls: leather in always-cold biomes, then prismarine near
	 * the ocean; the normal boots only when both miss. Then as many pieces as the biome needs (cold side: down to the
	 * year's coldest base, MobRules.coldNeed; hot side: the middle), boots first: the biome's Wardrobe set, else on the
	 * cold side the cold pool (goat fur, hats, wool vest, palette leather). Then sun hats and roadrunner boots in dry
	 * biomes, emu leggings in dry and tropical ones, a flower crown outside the cold, and prismarine in empty slots
	 * near the ocean, rolled last. Returns {warm pieces, cool pieces}.
	 */
	static int[] dressVillager(Mob mob, Holder<Biome> biome, Climate climate, Profile pr, double min, double max,
			TempParams p, MobParams mp) {
		var r = mob.getRandom();
		double want = MobRules.spawnWant(pr, min, max, p);
		boolean cold = want < 0;
		boolean ocean = nearOcean(mob);
		String set = MobRules.biomeSet(biome.is(net.minecraftforge.common.Tags.Biomes.IS_SNOWY),
				biome.is(net.minecraft.tags.BiomeTags.IS_TAIGA), biome.is(net.minecraft.tags.BiomeTags.IS_JUNGLE), climate);
		String coldSetName = set;
		if (set != null && MobRules.coldSet(set) != cold) set = null;
		int[] n = {0, 0};
		if (MobRules.alwaysCold(climate) && r.nextDouble() < MobRules.COLD_LEATHER_BOOTS) {
			add(n, replace(mob, EquipmentSlot.FEET, villagerDyed(mob, new ItemStack(Items.LEATHER_BOOTS), "feet"), cold));
		} else if (ocean && r.nextDouble() < MobRules.PRISMARINE_BOOTS) {
			add(n, replace(mob, EquipmentSlot.FEET, item("immersive_armors:prismarine_boots"), cold));
		}
		double need = cold ? Math.max(-want, MobRules.coldNeed(pr, min, p)) : want;
		int k = Math.max(MobRules.villagerPieceCount(need, mp.gearPoints, r.nextDouble()),
				MobRules.villagerLeastPieces(want, mp.villagerAcclimation, mp.gearPoints));
		if (!VillagerOutfit.get(mob, EquipmentSlot.FEET).isEmpty()) k--;
		for (String slot : MobRules.villagerSlots(4, r.nextDouble())) {
			if (k <= 0) break;
			EquipmentSlot es = EquipmentSlot.byName(slot);
			if (!VillagerOutfit.get(mob, es).isEmpty()) continue;
			ItemStack st = ItemStack.EMPTY;
			if (!cold && slot.equals("chest") && r.nextDouble() < MobRules.CHITON_CHANCE) {
				st = wardrobe("chiton");
			} else if (cold && slot.equals("head")) {
				// ruling R2 (row temperature #118): an armor helmet on 20% of dressed heads, else a hat or hood
				String pick = MobRules.coldHead(coldSetName, set != null && MobRules.setHas(set, slot),
						r.nextDouble(), r.nextDouble(), r.nextDouble());
				if (pick.equals("set")) st = wardrobe(set + "_" + MobRules.piece(slot));
				else if (!pick.equals("leather")) st = item(pick);
				if (st.isEmpty() && !pick.equals("set")) st = villagerDyed(mob, item("minecraft:leather_helmet"), slot);
			} else if (set != null && MobRules.setHas(set, slot) && (!cold || r.nextDouble() < MobRules.BIOME_SET_SHARE)) {
				st = wardrobe(set + "_" + MobRules.piece(slot));
			} else if (cold) {
				String pick = MobRules.coldPick(coldSetName, slot, r.nextDouble(), r.nextDouble());
				st = pick.equals("leather") ? ItemStack.EMPTY : item(pick);
				if (st.isEmpty()) st = villagerDyed(mob, item("minecraft:leather_" + MobRules.piece(slot)), slot);
			}
			int w = wear(mob, es, st);
			if (cold) n[0] += w;
			else n[1] += w;
			k--;
		}
		boolean dry = climate == Climate.DRY || climate == Climate.ARID;
		if (dry) {
			for (String hat : MobRules.SUN_HATS) {
				if (r.nextDouble() < MobRules.SOMBRERO_CHANCE && add(n, replace(mob, EquipmentSlot.HEAD, item(hat), cold))) break;
			}
			if (r.nextDouble() < MobRules.ROADRUNNER_CHANCE) add(n, replace(mob, EquipmentSlot.FEET, item("alexsmobs:roadrunner_boots"), cold));
		}
		if ((dry || climate == Climate.TROPICAL) && r.nextDouble() < MobRules.EMU_CHANCE) {
			add(n, replace(mob, EquipmentSlot.LEGS, item("alexsmobs:emu_leggings"), cold));
		}
		if (!cold && VillagerOutfit.get(mob, EquipmentSlot.HEAD).isEmpty() && r.nextDouble() < MobRules.FLOWER_CROWN_CHANCE) {
			String crown = MobRules.FLOWER_CROWNS[r.nextInt(MobRules.FLOWER_CROWNS.length)];
			add(n, replace(mob, EquipmentSlot.HEAD, item(crown), cold));
		}
		if (ocean) {
			// prismarine in the other slots: only into empty ones, rolled last
			for (String slot : new String[] {"legs", "chest", "head"}) {
				EquipmentSlot es = EquipmentSlot.byName(slot);
				if (!VillagerOutfit.get(mob, es).isEmpty() || r.nextDouble() >= MobRules.PRISMARINE_OTHER) continue;
				add(n, replace(mob, es, item("immersive_armors:prismarine_" + MobRules.piece(slot)), cold));
			}
		}
		return n;
	}

	/** Adds a {warm, cool} change to the running counts; true when something was put on. */
	private static boolean add(int[] n, int[] d) {
		n[0] += d[0];
		n[1] += d[1];
		return d[2] == 1;
	}

	private static ItemStack item(String id) {
		var it = ForgeRegistries.ITEMS.getValue(new ResourceLocation(id));
		return it == null || it == Items.AIR ? ItemStack.EMPTY : new ItemStack(it);
	}

	/** Puts {@code stack} in the slot over whatever is there; returns the change to {warm, cool} piece counts and 1 when it was put on. */
	private static int[] replace(Mob mob, EquipmentSlot slot, ItemStack stack, boolean cold) {
		if (stack.isEmpty()) return new int[] {0, 0, 0};
		boolean had = !VillagerOutfit.get(mob, slot).isEmpty();
		VillagerOutfit.set(mob, slot, stack);
		boolean warming = Clothing.familyOf(stack).warming();
		int w = (warming ? 1 : 0) - (had && cold ? 1 : 0);
		int c = (!warming ? 1 : 0) - (had && !cold ? 1 : 0);
		return new int[] {w, c, 1};
	}

	/** Ocean or beach biome within MobRules.OCEAN_RADIUS blocks of the mob (16-block grid at sea level). */
	private static boolean nearOcean(Mob mob) {
		Level level = mob.level;
		BlockPos at = mob.blockPosition();
		int rad = MobRules.OCEAN_RADIUS;
		for (int dx = -rad; dx <= rad; dx += 16) {
			for (int dz = -rad; dz <= rad; dz += 16) {
				Holder<Biome> b = level.getBiome(new BlockPos(at.getX() + dx, level.getSeaLevel(), at.getZ() + dz));
				if (b.is(net.minecraft.tags.BiomeTags.IS_OCEAN) || b.is(net.minecraft.tags.BiomeTags.IS_BEACH)) return true;
			}
		}
		return false;
	}

	/** A Wardrobe clothing piece; empty when Wardrobe is not loaded. */
	private static ItemStack wardrobe(String path) {
		var item = ForgeRegistries.ITEMS.getValue(new ResourceLocation("wardrobe", path));
		return item == null || item == Items.AIR ? ItemStack.EMPTY : new ItemStack(item);
	}

	private static int wear(Mob mob, EquipmentSlot slot, ItemStack stack) {
		if (stack.isEmpty() || !VillagerOutfit.get(mob, slot).isEmpty()) return 0;
		VillagerOutfit.set(mob, slot, stack);
		return 1;
	}

	/**
	 * Forge bus: warm bugs do not spawn naturally below chilly on their scale (CS-202; row temperature #103). Natural
	 * spawns only (loaded chunks, never chunk generation, which must not read the world); spawners, eggs and the cave
	 * centipede are exempt.
	 */
	public static void onCheckSpawn(net.minecraftforge.event.entity.living.LivingSpawnEvent.CheckSpawn event) {
		if (event.getSpawnReason() != net.minecraft.world.entity.MobSpawnType.NATURAL || !on()) return;
		Mob mob = event.getEntity();
		if (mob.level.isClientSide) return;
		Profile pr = profile(mob);
		if (pr.kind() != Kind.BUG || pr.depthAcclimated() || pr.immune()) return;
		MobParams mp = params();
		TempParams p = WorldTemperature.params();
		double felt = MobRules.felt(reading(mob, pr, mp, mob.level, new State()), 0, 0, mp, p);
		if (!MobRules.bugSpawns(pr, MobRules.bugLevel(pr, felt, p))) event.setResult(net.minecraftforge.eventbus.api.Event.Result.DENY);
	}

	/** Forge bus: no young from a parent that is too cold or hot to breed (backs up the age hold in {@link #update}). */
	public static void onBaby(BabyEntitySpawnEvent event) {
		if (!on()) return;
		if (noBreed(event.getParentA()) || noBreed(event.getParentB())) event.setCanceled(true);
	}

	private static boolean noBreed(@Nullable Mob mob) {
		if (mob == null) return false;
		Profile pr = profile(mob);
		if (pr.immune()) return false;
		State s = STATES.get(mob);
		if (s == null) return false;
		return MobRules.outcome(pr, s.level, pet(mob), 0, params()).noBreed;
	}

	// ── one reading ─────────────────────────────────────────────────────

	static void update(Mob mob, Profile pr, MobParams mp) {
		Level level = mob.level;
		TempParams p = WorldTemperature.params();
		long now = level.getGameTime();
		State s = STATES.computeIfAbsent(mob, m -> new State());
		int elapsed = s.last <= 0 || now <= s.last ? mp.intervalNear : (int) Math.min(now - s.last, 2L * mp.intervalCalm);
		s.last = now;
		double reading = reading(mob, pr, mp, level, s);
		int warm = 0, cool = 0;
		// one family per slot: an MCA villager's clothing counts over its armor (mob-and-block-tweaks #11)
		for (ClothingRules.Family f : Clothing.worn(mob)) {
			if (f.warming()) warm++;
			if (f == ClothingRules.Family.COOL || f == ClothingRules.Family.SUN_HAT || f == ClothingRules.Family.COMFORTABLE) cool++;
		}
		firstJob(mob);
		if (mob instanceof net.minecraft.world.entity.npc.WanderingTrader && Acclimation.max(mob) > 0) {
			// the wandering trader's acclimation keeps pulling toward comfortable (row temperature #94)
			Acclimation.set(mob, MobRules.traderPull(Acclimation.get(mob), reading, mp.traderAcclimation, mp.traderPullStep, p));
		}
		// water mobs: no acclimation (row temperature #110), also for ones saved with a spawn shift before the fix
		double shift = pr.kind() == Kind.WATER ? 0 : Acclimation.get(mob);
		if (mob instanceof AbstractVillager && !(mob instanceof net.minecraft.world.entity.npc.WanderingTrader)
				&& Acclimation.max(mob) > mp.villagerAcclimation) {
			// villagers saved under a higher cap (CA-22)
			Acclimation.setMax(mob, mp.villagerAcclimation);
			Acclimation.set(mob, shift);
			shift = Acclimation.get(mob);
		}
		if (MobRules.soaked(pr, mob.isInWater(), reading, p)) {
			shift = Math.max(0, shift);
			warm = 0;
		}
		double felt = MobRules.felt(reading, shift, warm, cool, mp, p);
		// warm bugs read their own point scale (CS-202); every other mob the plain level
		TempScale.Level lv = pr.kind() == Kind.BUG && !pr.depthAcclimated() ? MobRules.bugLevel(pr, felt, p) : TempScale.levelOf(felt, p);
		int size = mob instanceof Slime slime ? slime.getSize() : 0;
		boolean pet = pet(mob);
		Outcome o = MobRules.outcome(pr, lv, pet, size, mp);
		// animal frost damage only in a frozen biome or a frost block (R11, row temperature #132)
		if (pr.kind() == Kind.ANIMAL && o.cold && o.damageEvery > 0 && !AnimalFrost.hurtsHere(mob)) o.damageEvery = 0;
		if ((pr.kind() == Kind.SLIME || pr.kind() == Kind.MAGMA_CUBE) && o.jump <= 0) o.slow = Math.max(o.slow, 6);
		int next = MobRules.nextInterval(o, s.nearSource, mp);
		s.next = now + next;

		s.level = lv;
		if (lv != TempScale.Level.COMFORTABLE && now - s.dressed >= VillagerDressing.EVERY && VillagerOutfit.slotted(mob)) {
			// an MCA villager dresses for the weather from its storage and home chests (mob-and-block-tweaks #11)
			s.dressed = now;
			VillagerDressing.adjust(mob, lv.steps() < 0);
		}
		TempCues.mob(mob, pr.kind(), MobRules.cueLevel(pr, lv, mp)); // breath and sweat (row temperature #96), comfort span (CS-144)
		s.jump = o.jump;
		s.knockback = o.knockback;
		s.aim = o.aim;
		s.world = (float) reading;
		s.felt = (float) felt;
		s.shift = (float) shift;
		s.warm = (byte) warm;
		s.cool = (byte) cool;
		s.read = true;
		int keep = next + 10;
		if (o.slow >= 0) mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, keep, o.slow, true, false));
		if (o.weak >= 0) mob.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, keep, o.weak, true, false));
		levelEffect(mob, o.effect, keep);
		if (o.noBreed && mob instanceof AgeableMob a && a.getAge() >= 0) {
			if (a.getAge() < keep) a.setAge(keep);
			if (a instanceof Animal animal && animal.isInLove()) animal.resetLove();
		}
		// damage: "1 heart every 10 s" counted across readings; never pets (SN-H19), never on peaceful (EX-9)
		if (o.damageEvery > 0 && !pet && level.getDifficulty() != Difficulty.PEACEFUL) {
			s.damageTicks += elapsed;
			if (s.damageTicks >= o.damageEvery) {
				int hits = Math.min(2, s.damageTicks / o.damageEvery);
				s.damageTicks -= hits * o.damageEvery;
				boolean blocked = o.cold ? FrostImmunity.has(mob) : mob.hasEffect(MobEffects.FIRE_RESISTANCE);
				if (!blocked) mob.hurt(o.cold ? TempEffects.HYPOTHERMIA : TempEffects.HEATSTROKE, (float) (o.damage * hits));
			}
		} else {
			s.damageTicks = 0;
		}
		if (!mob.isAlive()) return;
		// conversions by felt level (CS-76): 1 minute cold or hot, 10 s freezing or burning
		if (o.convert != 0) {
			if (s.convertSide != o.convert) {
				s.convert = 0;
				s.convertSide = o.convert;
			}
			s.convert = MobRules.convertProgress(s.convert, elapsed, o.extreme, mp);
			if (s.convert >= 1) convert(mob, o.convert > 0, mp);
		} else {
			s.convert = 0;
			s.convertSide = 0;
		}
		if (o.split > 0 && size > 1 && mob instanceof Slime slime
				&& mob.getRandom().nextDouble() < MobParams.perReading(o.split, elapsed)) {
			split(slime);
		}
	}

	/** The player level effect on a mob (row temperature #78): the others first come off (they share modifier ids). */
	private static void levelEffect(Mob mob, @Nullable TempScale.Level want, int ticks) {
		LevelEffect effect = want == null ? null : TempEffects.effect(want);
		for (TempScale.Level l : TempScale.Level.values()) {
			LevelEffect other = TempEffects.effect(l);
			if (other != null && other != effect && mob.hasEffect(other)) mob.removeEffect(other);
		}
		if (effect != null) mob.addEffect(new MobEffectInstance(effect, ticks, 0, true, false, false));
	}

	private static boolean pet(Mob mob) {
		return mob instanceof TamableAnimal t && t.isTame() || mob instanceof AbstractHorse h && h.isTamed();
	}

	/** The world temperature this mob reads (2.8: animals and bugs fewer factors, water mobs only their water). */
	static double reading(Mob mob, Profile pr, MobParams mp, Level level, State s) {
		BlockPos pos = mob.blockPosition();
		boolean inWater = mob.isInWater();
		BlockPos head = head(mob);
		Cell c = cell(level, head, level.canSeeSky(head), inWater, mp);
		s.nearSource = c.sourced || level.getBlockState(pos).is(BlockTags.SNOW) || level.getBlockState(pos.below()).is(BlockTags.SNOW);
		if (inWater && Double.isNaN(c.water)) {
			double w = WaterTemp.base(level, pos);
			c.water = mp.sources ? BlockHeat.withSources(level, pos, w, true) : w;
		}
		double water = c.water;
		if (inWater) {
			// heated water (CS-74, row temperature #77): per mob, not shared by the cell
			double hw = WaterTemp.heatedWater(level, pos);
			if (!Double.isNaN(hw) && hw > water) water = hw;
			if (!Double.isNaN(hw)) s.nearSource = true;
			// water mobs read their water against their spawn water (R18, row temperature #110) and feel heated water
			// (CS-74, row temperature #76): in its own water a fish reads its range's home value
			if (pr.kind() == Kind.WATER) {
				double home = TempScale.comfortableCenter(WorldTemperature.params()) + pr.range().shift * WorldTemperature.params().levelPoints;
				return HeatRules.heatedOverride(home + spawnWaterDelta(mob, level, pos), hw);
			}
			// heated water (CS-163): the step value, not a blend with the surroundings
			if (!Double.isNaN(hw)) return hw;
		}
		double t = MobRules.reading(pr, c.total, c.raw, c.time, c.height, c.base, c.depth);
		if (inWater) t = HeatRules.inFluid(t, water, mob.isUnderWater() ? 1 : 0.5);
		// magma and heated floors (rows temperature #120, #158); Nether mobs live on magma
		if (mp.sources && level.dimension() != Level.NETHER) {
			TempParams p = WorldTemperature.params();
			MagmaHeat.Feel magma = MagmaHeat.feel(mob, inWater, p, BlockHeat.heat());
			if (!Double.isNaN(magma.touch()) || !Double.isNaN(magma.near())) {
				t = HeatRules.atLeast(HeatRules.atLeast(t, magma.touch()), magma.near());
				s.nearSource = true;
			}
		}
		return t;
	}

	/**
	 * This water's temperature minus the spawn water's, both read here and now (row temperature #110, R18): 0 in its own
	 * water in every season. The first reading in water without a saved spawn water (new mobs, and ones saved before the
	 * row) saves this water's biome.
	 */
	static double spawnWaterDelta(Mob mob, Level level, BlockPos pos) {
		CompoundTag data = mob.getPersistentData();
		Holder<Biome> here = level.getBiome(pos);
		if (!data.contains(SPAWN_WATER_KEY, Tag.TAG_STRING)) {
			here.unwrapKey().ifPresent(k -> data.putString(SPAWN_WATER_KEY, k.location().toString()));
			return 0;
		}
		ResourceLocation id = ResourceLocation.tryParse(data.getString(SPAWN_WATER_KEY));
		if (id == null || here.is(id)) return 0;
		var spawn = level.registryAccess().registryOrThrow(Registry.BIOME_REGISTRY)
				.getHolder(ResourceKey.create(Registry.BIOME_REGISTRY, id));
		if (spawn.isEmpty()) return 0;
		return WaterTemp.base(level, pos, here) - WaterTemp.base(level, pos, spawn.get());
	}

	/**
	 * Where the mob's head is: the block its air is read at. The feet are inside the ground on soul sand, mud or snow,
	 * which would read as roofed under the open sky (temperature #169).
	 */
	private static BlockPos head(Mob mob) {
		return new BlockPos(mob.getX(), mob.getEyeY(), mob.getZ());
	}

	private static Cell cell(Level level, BlockPos pos, boolean sky, boolean water, MobParams mp) {
		long now = level.getGameTime();
		Long2ObjectOpenHashMap<Cell> map = null;
		long key = 0;
		if (mp.shareCells) {
			map = CELLS.computeIfAbsent(level.dimension(), k -> new Long2ObjectOpenHashMap<>());
			Long last = SWEPT.get(level.dimension());
			if (last == null || now - last >= 200 || now < last) {
				map.values().removeIf(x -> now - x.tick >= mp.intervalNear || now < x.tick);
				SWEPT.put(level.dimension(), now);
			}
			key = BlockPos.asLong(pos.getX() >> 3, pos.getY() >> 3, pos.getZ() >> 3) * 8 + (sky ? 1 : 0) + (water ? 2 : 0)
					+ (!sky && Rooms.at(level, pos, false) != null ? 4 : 0);
			Cell c = map.get(key);
			if (c != null && now - c.tick < mp.intervalNear && now >= c.tick) return c;
		}
		Cell c = new Cell();
		c.tick = now;
		WorldTemperature.Reading felt = WorldTemperature.felt(level, pos, false);
		TempCurves.Breakdown b = felt.breakdown;
		c.total = mp.sources && felt.room == null ? BlockHeat.withSources(level, pos, b.total, false) : b.total;
		c.sourced = Math.abs(c.total - b.total) >= 1 || Math.abs(b.heat) >= 1;
		// unclamped total plus the same source shift (CSW-54: animals in extreme cold read the clamped 0 plus time and height back)
		c.raw = Double.isNaN(b.raw) ? c.total : b.raw + (c.total - b.total);
		c.time = b.time;
		c.height = b.height;
		c.base = b.base;
		c.depth = "depth".equals(b.source);
		if (map != null) map.put(key, c);
		return c;
	}

	// ── conversions and splits ──────────────────────────────────────────

	/**
	 * Skeleton -> stray cold, Parched hot (CS-120, when registered); zombie -> Frostbitten (when Frostbitten Backport is
	 * loaded) cold, husk hot.
	 */
	private static void convert(Mob mob, boolean cold, MobParams mp) {
		EntityType<?> type = mob.getType();
		EntityType<? extends Mob> to = null;
		if (type == EntityType.SKELETON) to = cold ? EntityType.STRAY : parched(mp);
		else if (type == EntityType.ZOMBIE) to = cold ? frostbitten(mp) : EntityType.HUSK;
		if (to == null || !ForgeEventFactory.canLivingConvert(mob, to, t -> {})) return;
		Mob out;
		try {
			out = mob.convertTo(to, true);
		} catch (ClassCastException notAMob) {
			return;
		}
		if (out == null) return;
		ForgeEventFactory.onLivingConvert(mob, out);
		if (!cold) out.clearFire(); // turning puts a burning zombie out (2.8)
		if (!mob.isSilent()) mob.level.levelEvent(null, cold ? 1048 : 1041, mob.blockPosition(), 0);
		STATES.remove(mob);
	}

	@Nullable
	@SuppressWarnings("unchecked")
	private static EntityType<? extends Mob> parched(MobParams mp) {
		if (!parchedLooked) {
			parchedLooked = true;
			ResourceLocation id = ResourceLocation.tryParse(mp.parchedId);
			parched = id != null && ForgeRegistries.ENTITY_TYPES.containsKey(id) ? ForgeRegistries.ENTITY_TYPES.getValue(id) : null;
		}
		return (EntityType<? extends Mob>) parched;
	}

	@Nullable
	@SuppressWarnings("unchecked")
	private static EntityType<? extends Mob> frostbitten(MobParams mp) {
		if (!frostbittenLooked) {
			frostbittenLooked = true;
			ResourceLocation id = ResourceLocation.tryParse(mp.frostbittenId);
			frostbitten = id != null && ForgeRegistries.ENTITY_TYPES.containsKey(id) ? ForgeRegistries.ENTITY_TYPES.getValue(id) : null;
		}
		return (EntityType<? extends Mob>) frostbitten;
	}

	/** A hot slime splits into two of half its size, no death animation or particles (2.8). */
	private static void split(Slime slime) {
		int half = slime.getSize() / 2;
		Level level = slime.level;
		for (int i = 0; i < 2; i++) {
			Slime child = slime.getType().create(level);
			if (child == null) return;
			if (slime.isPersistenceRequired()) child.setPersistenceRequired();
			child.setCustomName(slime.getCustomName());
			child.setNoAi(slime.isNoAi());
			child.setInvulnerable(slime.isInvulnerable());
			child.setSize(half, true);
			child.getPersistentData().putBoolean(INIT_KEY, true);
			double off = (i - 0.5) * slime.getSize() / 4.0;
			child.moveTo(slime.getX() + off, slime.getY() + 0.5, slime.getZ() + off, level.random.nextFloat() * 360F, 0);
			level.addFreshEntity(child);
		}
		STATES.remove(slime);
		slime.discard();
	}

	// ── mixin hooks ─────────────────────────────────────────────────────

	/** Slime and magma cube jumps (SlimeJumpMixin, RETURN of jumpFromGround): the up speed times the level's multiplier (Steady: never less). */
	public static void jump(Mob mob) {
		if (mob.level.isClientSide) return;
		State s = STATES.get(mob);
		if (s == null || s.jump == 1 || s.jump > 0 && s.jump < 1 && SteadyRules.isSteady(mob)) return;
		Vec3 v = mob.getDeltaMovement();
		if (s.jump <= 0) mob.setDeltaMovement(0, Math.min(v.y, 0), 0);
		else mob.setDeltaMovement(v.x, v.y * s.jump, v.z);
	}

	/** Explosion knockback multiplier of the mob that caused it (CreeperKnockbackMixin); 1 for anything else. */
	public static double knockback(@Nullable LivingEntity source) {
		if (!(source instanceof Mob mob) || mob.level.isClientSide) return 1;
		State s = STATES.get(mob);
		return s == null ? 1 : s.knockback;
	}

	/** Arrow inaccuracy of a skeleton (SkeletonAimMixin): worse when it is cold. */
	public static float aim(Mob mob, float inaccuracy) {
		if (mob.level.isClientSide) return inaccuracy;
		State s = STATES.get(mob);
		if (s == null || s.aim <= 0) return inaccuracy;
		MobParams mp = params();
		return (float) (inaccuracy * (1 + (mp.aimMultiplier - 1) * s.aim) + mp.aimAdd * s.aim);
	}

	/** What a client may know about a mob's temperature, or null before its first reading (TempSync messages 7 and 8). */
	@Nullable
	static TempSync.MobInfo info(Mob mob) {
		State s = STATES.get(mob);
		if (s == null || !s.read || !on()) return null;
		return new TempSync.MobInfo(mob.getId(), (byte) s.level.ordinal(), s.felt, s.world, s.shift, s.warm, s.cool);
	}

	/** A frozen mob the sun would burn now (MobSunBurnFrozenMixin; row temperature #151). */
	public static boolean noSunburn(Mob mob) {
		if (mob.level.isClientSide || !on()) return false;
		Profile pr = profile(mob);
		if (pr.kind() != Kind.FROZEN) return false;
		Level level = mob.level;
		BlockPos pos = mob.blockPosition();
		Holder<Biome> biome = level.getBiome(pos);
		Climate climate = WorldTemperature.climate(SeasonTypes.resolve(level, biome, pos));
		boolean winter = sereneseasons.api.season.SeasonHelper.getSeasonState(level).getSeason() == sereneseasons.api.season.Season.WINTER;
		boolean snowing = level.isRaining() && Boolean.TRUE.equals(Precipitation.snows(level, biome, pos));
		return MobRules.noSunburn(pr.kind(), climate, winter, snowing);
	}
}
