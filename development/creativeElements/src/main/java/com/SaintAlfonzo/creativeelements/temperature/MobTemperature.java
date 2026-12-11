// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeelements.temperature;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.WeakHashMap;

import javax.annotation.Nullable;

import com.SaintAlfonzo.creativecalendar.seasons.SeasonTypes;
import com.SaintAlfonzo.creativeelements.CreativeElements;
import com.SaintAlfonzo.creativeelements.ElementsConfig;
import com.SaintAlfonzo.creativeelements.temperature.MobRules.Kind;
import com.SaintAlfonzo.creativeelements.temperature.MobRules.Outcome;
import com.SaintAlfonzo.creativeelements.temperature.MobRules.Profile;
import com.SaintAlfonzo.creativeelements.temperature.TempCurves.Climate;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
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
 * {@link MobRules}; the kinds and ranges come from the table shipped in the jar (creativeelements/mob_temperature.csv)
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
	public static final String INIT_KEY = "creativeelements:mob_temp_init";
	private static final String TABLE = "/creativeelements/mob_temperature.csv";

	/** Per mob between readings (lost on unload, rebuilt at the next reading). */
	public static final class State {
		public TempScale.Level level = TempScale.Level.COMFORTABLE;
		double jump = 1, knockback = 1;
		boolean worseAim;
		int damageTicks;
		/** Game time of the last reading and of the next one (CS-78). */
		long last, next;
		/** A source, heated water or snow changed the last reading. */
		boolean nearSource;
		/** Conversion progress (0 to 1) and its side: 1 cold, -1 hot (CS-76). */
		double convert;
		int convertSide;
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
		double total, time, height, base, water = Double.NaN;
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
		return ElementsConfig.TEMPERATURE.mobs.params();
	}

	static boolean on() {
		try {
			return WorldTemperature.enabled() && ElementsConfig.TEMPERATURE.mobs.enabled.get();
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
			if (in == null) CreativeElements.LOGGER.warn("[creativeelements] {} missing from the jar: mobs use class defaults", TABLE);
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
			CreativeElements.LOGGER.warn("[creativeelements] reading {}: {}", TABLE, e.toString());
		}
		for (String s : ElementsConfig.TEMPERATURE.mobs.overrides.get()) {
			int eq = s.indexOf('=');
			if (eq < 0) continue;
			String[] f = s.substring(eq + 1).split(",", -1);
			ResourceLocation id = ResourceLocation.tryParse(s.substring(0, eq).trim());
			Profile p = f.length >= 1 ? Profile.parse(f[0], f.length > 1 ? f[1] : "", f.length > 2 ? f[2] : "") : null;
			if (id == null || p == null) CreativeElements.LOGGER.warn("[creativeelements] [temperature.mobs] overrides: skipped {}", s);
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
		boolean villager = mob instanceof AbstractVillager;
		double cap = MobRules.acclimationCap(pr, villager, mp);
		if (cap <= 0 && pr.kind() != Kind.VILLAGER) return;
		Level level = mob.level;
		BlockPos pos = mob.blockPosition();
		TempParams p = WorldTemperature.params();
		double min, max;
		Climate climate = null;
		if (level.dimension() == Level.NETHER) min = max = p.nether;
		else if (level.dimension() == Level.END) min = max = p.end;
		else {
			Holder<Biome> biome = SeasonTypes.resolve(level, level.getBiome(pos), pos);
			climate = WorldTemperature.climate(biome);
			min = TempCurves.minBase(climate, p);
			max = MobRules.maxBase(climate, p);
		}
		int pieces = 0, cool = 0;
		if (pr.kind() == Kind.VILLAGER && villager && climate != null && MobRules.coldClimate(climate)) {
			boolean[] wear = MobRules.villagerLeather(mob.getRandom().nextDouble(), mob.getRandom().nextDouble(), mp);
			pieces += wear(mob, EquipmentSlot.FEET, wear[0] ? new ItemStack(Items.LEATHER_BOOTS) : ItemStack.EMPTY);
			pieces += wear(mob, EquipmentSlot.CHEST, wear[1] ? new ItemStack(Items.LEATHER_CHESTPLATE) : ItemStack.EMPTY);
			pieces += wear(mob, EquipmentSlot.LEGS, wear[2] ? new ItemStack(Items.LEATHER_LEGGINGS) : ItemStack.EMPTY);
		}
		if (pr.kind() == Kind.VILLAGER && !villager && climate != null) {
			// pillagers, illagers and witches: cold-biome clothes (CS-75, row temperature #80)
			var id = ForgeRegistries.ENTITY_TYPES.getKey(mob.getType());
			for (MobRules.GearPiece g : MobRules.raiderGear(String.valueOf(id), MobRules.coldClimate(climate))) {
				pieces += wear(mob, EquipmentSlot.byName(g.slot()), gearStack(g));
			}
		}
		String hot = climate == null ? null : MobRules.hotClothes(climate);
		if (pr.kind() == Kind.VILLAGER && villager && hot != null) {
			// Wardrobe desert or savanna clothes in hot biomes, same slot rolls as the cold leather (CS-75, row temperature #79)
			boolean[] wear = MobRules.villagerLeather(mob.getRandom().nextDouble(), mob.getRandom().nextDouble(), mp);
			cool += wear(mob, EquipmentSlot.FEET, wear[0] ? wardrobe(hot + "_boots") : ItemStack.EMPTY);
			cool += wear(mob, EquipmentSlot.CHEST, wear[1] ? wardrobe(hot + "_chestplate") : ItemStack.EMPTY);
			cool += wear(mob, EquipmentSlot.LEGS, wear[2] ? wardrobe(hot + "_leggings") : ItemStack.EMPTY);
		}
		if (cap > 0) {
			Acclimation.setMax(mob, cap);
			Acclimation.set(mob, MobRules.spawnShift(pr, min, max, cap, pieces * mp.gearPoints, cool * mp.gearPoints, p));
		}
	}

	/** A cold-gear piece, leather dyed its color; empty when its mod is not loaded. */
	private static ItemStack gearStack(MobRules.GearPiece g) {
		var item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(g.item()));
		if (item == null || item == Items.AIR) return ItemStack.EMPTY;
		ItemStack stack = new ItemStack(item);
		if (g.color() >= 0 && item instanceof net.minecraft.world.item.DyeableLeatherItem dye) dye.setColor(stack, g.color());
		return stack;
	}

	/** A Wardrobe clothing piece; empty when Wardrobe is not loaded. */
	private static ItemStack wardrobe(String path) {
		var item = ForgeRegistries.ITEMS.getValue(new ResourceLocation("wardrobe", path));
		return item == null || item == Items.AIR ? ItemStack.EMPTY : new ItemStack(item);
	}

	private static int wear(Mob mob, EquipmentSlot slot, ItemStack stack) {
		if (stack.isEmpty() || !mob.getItemBySlot(slot).isEmpty()) return 0;
		mob.setItemSlot(slot, stack);
		return 1;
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
		for (ItemStack st : mob.getArmorSlots()) {
			ClothingRules.Family f = Clothing.familyOf(st);
			if (f.warming()) warm++;
			if (f == ClothingRules.Family.CLOTHING_WARM || f == ClothingRules.Family.SUN_HAT) cool++;
		}
		double felt = MobRules.felt(reading, Acclimation.get(mob), warm, cool, mp, p);
		TempScale.Level lv = TempScale.levelOf(felt, p);
		int size = mob instanceof Slime slime ? slime.getSize() : 0;
		boolean pet = pet(mob);
		Outcome o = MobRules.outcome(pr, lv, pet, size, mp);
		if ((pr.kind() == Kind.SLIME || pr.kind() == Kind.MAGMA_CUBE) && o.jump <= 0) o.slow = Math.max(o.slow, 6);
		int next = MobRules.nextInterval(o, s.nearSource, mp);
		s.next = now + next;

		s.level = lv;
		s.jump = o.jump;
		s.knockback = o.knockback;
		s.worseAim = o.worseAim;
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
				boolean blocked = o.cold ? iceResistant(mob) : mob.hasEffect(MobEffects.FIRE_RESISTANCE);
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

	private static boolean iceResistant(LivingEntity e) {
		var ice = ForgeRegistries.MOB_EFFECTS.getValue(new ResourceLocation("cold_sweat", "ice_resistance"));
		return ice != null && e.hasEffect(ice);
	}

	/** The world temperature this mob reads (2.8: animals and bugs fewer factors, water mobs only their water). */
	static double reading(Mob mob, Profile pr, MobParams mp, Level level, State s) {
		BlockPos pos = mob.blockPosition();
		boolean inWater = mob.isInWater();
		boolean sky = level.canSeeSky(pos);
		Cell c = cell(level, pos, sky, inWater, mp);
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
			// water mobs ignore their water's own (biome) temperature but feel heated water (CS-74, row temperature #76)
			if (pr.kind() == Kind.WATER) {
				double home = TempScale.comfortableCenter(WorldTemperature.params()) + pr.range().shift * WorldTemperature.params().levelPoints;
				return Double.isNaN(hw) ? home : Math.max(home, hw);
			}
		}
		double t = MobRules.reading(pr, c.total, c.time, c.height, c.base, c.depth);
		if (inWater) t = HeatRules.inFluid(t, water, mob.isUnderWater() ? 1 : 0.5);
		return t;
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
			key = BlockPos.asLong(pos.getX() >> 3, pos.getY() >> 3, pos.getZ() >> 3) * 4 + (sky ? 1 : 0) + (water ? 2 : 0);
			Cell c = map.get(key);
			if (c != null && now - c.tick < mp.intervalNear && now >= c.tick) return c;
		}
		Cell c = new Cell();
		c.tick = now;
		TempCurves.Breakdown b = WorldTemperature.explain(level, pos).breakdown;
		c.total = mp.sources ? BlockHeat.withSources(level, pos, b.total, false) : b.total;
		c.sourced = Math.abs(c.total - b.total) >= 1;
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

	/** Slime and magma cube jumps (SlimeJumpMixin, RETURN of jumpFromGround): the up speed times the level's multiplier. */
	public static void jump(Mob mob) {
		if (mob.level.isClientSide) return;
		State s = STATES.get(mob);
		if (s == null || s.jump == 1) return;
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
		if (s == null || !s.worseAim) return inaccuracy;
		MobParams mp = params();
		return (float) (inaccuracy * mp.aimMultiplier + mp.aimAdd);
	}
}
