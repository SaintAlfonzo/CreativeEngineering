package com.SaintAlfonzo.creativecommon.effect;

import com.SaintAlfonzo.creativecommon.CreativeCommon;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

import org.slf4j.Logger;
import com.mojang.logging.LogUtils;

import java.util.List;

/**
 * The potions Creative Common registers for effects KubeJS cannot build potions for, one table for all of them.
 *
 * Why Java: kubejs/startup_scripts/cooking/potions.js can't build these itself. KubeJS evaluates
 * StartupEvents.registry('potion', ...) scripts in one early pass (to gather everything before real Forge
 * registration begins), well before any RegisterEvent&lt;MobEffect&gt; has fired, including KubeJS's own
 * StartupEvents.registry('mob_effect', ...) (creativecommon:magic_resistance, {@link MagicResistanceEffect}) and
 * better_beacons' DeferredRegister. So ForgeRegistries.MOB_EFFECTS.getValue(...) is always null at that point and the
 * potion silently never gets created. A DeferredRegister&lt;Potion&gt;'s supplier, by contrast, is only invoked at the
 * genuine RegisterEvent&lt;Potion&gt;, which fires after RegisterEvent&lt;MobEffect&gt; completes for every mod, so the
 * lookup below succeeds.
 *
 * This also matters for phantom_bane: better_beacons' PhantomSpawnerMixin checks
 * player.hasEffect(BBEffects.PHANTOM_BANE.get()) by exact object identity to suppress phantom spawns, so the potion
 * must carry the mod's real registered MobEffect object, not a lookalike.
 *
 * potions.js's MoreJSEvents.registerPotionBrewing adds the brewing-stand / mixer mixes once these exist
 * (CB_POTION_MIXES), the same way it does for Alex's Mobs' own potions (AM_POTION_MIXES).
 *
 * Each effect gets the base / long / strong trio (a levelless one only base / long); a row with a {@code needsMod} is skipped when that mod is absent.
 * Toxin and the Antidote ({@link Toxin}, ruling DF23 in plan_dated_fixes.md 4.21) are one potion each, with no long or
 * strong form: creativecommon:toxin and creativecommon:antidote.
 */
public final class CommonPotions {

	private static final Logger LOGGER = LogUtils.getLogger();

	private static final int S = 20; // ticks per second
	private static final int BASE_DURATION = 180 * S;
	private static final int LONG_DURATION = 480 * S;
	private static final int STRONG_DURATION = 90 * S;
	private static final int STRONG_AMPLIFIER = 1;

	/**
	 * One effect: registers {@code <name>}, {@code long_<name>} and, for an effect with levels, {@code strong_<name>}
	 * in creativecommon (plan_cb_polish.md 2).
	 *
	 * @param needsMod mod that must be loaded for the potions to be registered, or null
	 * @param missing  appended to the error when the effect is not found at potion registration
	 * @param levels   false for a levelless effect (no strong potion, like Night Vision)
	 */
	private record Row(String name, ResourceLocation effect, String needsMod, String missing, boolean levels) {
	}

	/** The Better Beacons potions (long_reach, phantom_bane) are Creative Brewing's (potion/BetterBeaconsPotions). */
	private static final List<Row> ROWS = List.of(
			new Row("magic_resistance", new ResourceLocation(CreativeCommon.MODID, "magic_resistance"), null,
					"did magic_resistance.js fail to register it?", true),
			new Row("fleet_footed", new ResourceLocation("alexsmobs", "fleet_footed"), "alexsmobs",
					"was the effect renamed?", false),
			// Vinery's effects (potions/potions #7). The walkers do the same at every level ([effects] levelCaps); Magnet
			// reaches 1 block further and Experience gives another half of every orb per level.
			new Row("water_walker", new ResourceLocation("vinery", "water_walker"), "vinery", "was the effect renamed?", false),
			new Row("lava_walker", new ResourceLocation("vinery", "lava_walker"), "vinery", "was the effect renamed?", false),
			new Row("magnet", new ResourceLocation("vinery", "magnet"), "vinery", "was the effect renamed?", true),
			new Row("experience", new ResourceLocation("vinery", "experience_effect"), "vinery", "was the effect renamed?", true));

	private static final DeferredRegister<Potion> POTIONS =
			DeferredRegister.create(ForgeRegistries.POTIONS, CreativeCommon.MODID);

	/** Potion of Toxin: Toxin I for as long as a raw poisonous fish gives it. */
	private static final int TOXIN_DURATION = Toxin.FOOD_TICKS;

	private CommonPotions() {}

	public static void register(IEventBus modEventBus) {
		for (Row row : ROWS) {
			if (row.needsMod() != null && !ModList.get().isLoaded(row.needsMod())) {
				LOGGER.info("[creativecommon potions] {} not present - skipping the {} potions", row.needsMod(), row.name());
				continue;
			}
			add(row, row.name(), BASE_DURATION, 0);
			add(row, "long_" + row.name(), LONG_DURATION, 0);
			if (row.levels()) add(row, "strong_" + row.name(), STRONG_DURATION, STRONG_AMPLIFIER);
		}
		if (ModList.get().isLoaded("vinery")) {
			POTIONS.register("climbing", () -> climbing(BASE_DURATION));
			POTIONS.register("long_climbing", () -> climbing(LONG_DURATION));
		}
		POTIONS.register("toxin", () -> new Potion(new MobEffectInstance(Toxin.EFFECT.get(), TOXIN_DURATION, 0)));
		POTIONS.register("antidote", () -> new Potion(new MobEffectInstance(Toxin.ANTIDOTE.get(), 1, 0)));
		POTIONS.register("cats_grace", () -> new Potion(new MobEffectInstance(CatsGrace.EFFECT.get(), CATS_GRACE_DURATION, 0)));
		POTIONS.register("long_cats_grace",
				() -> new Potion(new MobEffectInstance(CatsGrace.EFFECT.get(), LONG_CATS_GRACE_DURATION, 0)));
		POTIONS.register(modEventBus);
	}

	/** Climbing (Vinery) keeps the Jump Boost I of the Leaping potion it is brewed from. */
	private static Potion climbing(int duration) {
		MobEffectInstance jump = new MobEffectInstance(MobEffects.JUMP, duration, 0);
		MobEffect effect = ForgeRegistries.MOB_EFFECTS.getValue(CLIMBING);
		if (effect == null) {
			LOGGER.error("[creativecommon potions] {} not found while building creativecommon:climbing", CLIMBING);
			return new Potion(jump);
		}
		return new Potion(new MobEffectInstance(effect, duration, 0), jump);
	}

	private static final ResourceLocation CLIMBING = new ResourceLocation("vinery", "climbing_effect");

	/** Cat's Grace (PET-41): 90 s, 4 min extended, one level. */
	private static final int CATS_GRACE_DURATION = 90 * S;
	private static final int LONG_CATS_GRACE_DURATION = 240 * S;

	private static void add(Row row, String name, int duration, int amplifier) {
		POTIONS.register(name, () -> {
			MobEffect effect = ForgeRegistries.MOB_EFFECTS.getValue(row.effect());
			if (effect == null) {
				LOGGER.error("[creativecommon potions] {} not found while building creativecommon:{} - {}", row.effect(), name, row.missing());
				return new Potion(new MobEffectInstance[0]);
			}
			return new Potion(new MobEffectInstance(effect, duration, amplifier));
		});
	}
}
