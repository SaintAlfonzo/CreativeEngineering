// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import com.SaintAlfonzo.creativeatmosphere.surface.PassTier;
import com.SaintAlfonzo.creativeatmosphere.surface.PassValues;
import com.SaintAlfonzo.creativeatmosphere.surface.SurfaceTier;

import net.minecraftforge.common.ForgeConfigSpec;

/**
 * Creative Atmosphere's COMMON config, {@code config/creativeatmosphere-common.toml}. Its sections moved here from
 * creativecompat-common.toml with the code that reads them (row creative-split #1, plan_cold_sweat.md
 * section 5); {@link MovedKeys} copies a player's values over once. Section order and keys are unchanged.
 */
public final class AtmosphereConfig {

	public static final ForgeConfigSpec SPEC;
	public static final FleetFooted FLEET_FOOTED;
	public static final BoatFriction BOAT_FRICTION;
	public static final Shrapnel SHRAPNEL;
	public static final ItemPhysics ITEM_PHYSICS;
	public static final Surface SURFACE;
	public static final Weather WEATHER;
	public static final Gravity GRAVITY;
	public static final VoidAir VOID_AIR;
	public static final MeltingConfig MELTING;
	public static final Snow SNOW;
	public static final com.SaintAlfonzo.creativeatmosphere.temperature.TempConfig TEMPERATURE;
	public static final Debug DEBUG;
	public static final Mixins MIXINS;

	static {
		// the calendar first ([seasons], [crop_seasons], [time], [perf], [wthit]; CalendarConfig)
		ForgeConfigSpec.Builder builder = CalendarConfig.BUILDER;
		// Alex's Mobs Fleet-Footed field of view, from Raspberry Pie (plan_wave2_publish.md W2-3)
		FLEET_FOOTED = new FleetFooted(builder);
		// boat ice friction (plan_small_fixes_1116.md R3)
		BOAT_FRICTION = new BoatFriction(builder);
		SHRAPNEL = new Shrapnel(builder);
		// dropped items on water and lava surfaces (feature_writeup/item_physics.md 10, rulings R4, R16, R17, R23)
		ITEM_PHYSICS = new ItemPhysics(builder);
		SURFACE = new Surface(builder);
		WEATHER = new Weather(builder);
		// gravity and falls in the End (ruling CA-31)
		GRAVITY = new Gravity(builder);
		// no air in the void (row misc-gameplay #7)
		VOID_AIR = new VoidAir(builder);
		// melting, from Creative Common (plan_wave2_publish.md W2-8; melting/, feature_writeup/melting.md)
		MELTING = new MeltingConfig(builder);
		// snowfall and deep snow (plan_cold_sweat.md 6)
		SNOW = new Snow(builder);
		// temperature: scale, world temperature, height, underground, body drift (plan_cold_sweat.md 2.1 to 2.5)
		TEMPERATURE = new com.SaintAlfonzo.creativeatmosphere.temperature.TempConfig(builder);
		// developer switches (plan_passthrough.md 7.3)
		DEBUG = new Debug(builder);
		// enable keys of the vanilla-changing mixins (compat/AtmosphereMixinSwitches; publish_readiness.md PR-CP-04)
		MIXINS = new Mixins(builder);
		SPEC = builder.build();
	}

	private AtmosphereConfig() {}

	/** How the WTHIT Run Speed line writes a multiplier: 1.50x or +50%. */
	public enum SpeedFormat { MULTIPLIER, PERCENT }

	/** Alex's Mobs Fleet-Footed ({@code mobs/FleetFootedFov}; the fix is {@code mixin/FleetFootedMixin}). Client side. */
	public static final class FleetFooted {
		public final ForgeConfigSpec.DoubleValue fov;

		private FleetFooted(ForgeConfigSpec.Builder b) {
			b.comment("Alex's Mobs Fleet-Footed effect (client side).").push("fleet_footed");
			fov = b.comment("Share of the field-of-view widening that Fleet-Footed's speed bonus causes while it applies:",
							"1.0 = unchanged, 0.0 = none. Other speed changes widen the view as usual.")
					.defineInRange("fov", 0.125, 0.0, 1.0);
			b.pop(); // fleet_footed
		}
	}

	/** {@code [weather]}: balloon wind (weather/BalloonWind) and the sand of sandstorms (weather/StormSand). */
	public static final class Weather {
		public final ForgeConfigSpec.IntValue windRain, windThunder, sandMaxLayers, sandErodeTicks;
		public final ForgeConfigSpec.BooleanValue sandPiles;

		private Weather(ForgeConfigSpec.Builder b) {
			b.comment("Wind and sandstorms.").push("weather");
			b.comment("Breezy's wind: balloon speed, how often the direction shifts and the wind particles, times this much.").push("wind");
			windRain = b.comment("In rain.").defineInRange("rain", 2, 1, 10);
			windThunder = b.comment("In thunder.").defineInRange("thunder", 3, 1, 10);
			b.pop();
			b.comment("Sand layers laid by thunderstorms on open sand in arid biomes near players.").push("sand_piles");
			sandPiles = b.comment("Sandstorms lay sand.").define("enabled", true);
			sandMaxLayers = b.comment("Most layers a storm piles up (8 = a full block).").defineInRange("maxLayers", 4, 1, 8);
			sandErodeTicks = b.comment("Ticks one storm layer lasts on average after the storm.").defineInRange("erodeTicks", 12000, 600, 1000000);
			b.pop();
			b.pop();
		}
	}

	/** {@code [gravity]}: gravity in the End (gravity/EndGravity). */
	public static final class Gravity {
		public final ForgeConfigSpec.DoubleValue end;
		public final ForgeConfigSpec.BooleanValue crouchJump;

		private Gravity(ForgeConfigSpec.Builder b) {
			b.comment("Gravity in the End.").push("gravity");
			end = b.comment("Gravity in the End as a share of the Overworld's (1.0 = the same). Fall acceleration and the highest",
							"fall speed follow it. Fall damage too: at 0.5 a fall starts to hurt from twice the height and each",
							"point of damage takes twice the blocks. Replaces Create: Gravity's value there; its oxygen rule: [void_air].")
					.defineInRange("end", 0.5, 0.05, 1.0);
			crouchJump = b.comment("A crouching player jumps no higher in the End than elsewhere.").define("crouchJump", true);
			b.pop();
		}
	}

	/** {@code [void_air]}: no air in the void (voidair/VoidAir, feature_writeup/void_air.md). */
	public static final class VoidAir {
		public final ForgeConfigSpec.BooleanValue enabled;
		public final ForgeConfigSpec.ConfigValue<List<? extends String>> rules;
		public final ForgeConfigSpec.IntValue endVoidY;

		private VoidAir(ForgeConfigSpec.Builder b) {
			b.comment("No air in the void: survival players run out of air there, then take damage. A diving helmet and a",
					"backtank with air, or PneumaticCraft's scuba upgrade with pressure, supply air; potions do not.").push("void_air");
			enabled = b.comment("Off: no void air, the End's void damage where vanilla has it, Create: Gravity's oxygen rule on.")
					.define("enabled", true);
			rules = b.comment("Where there is no air: \"dimension; where; seconds of air; damage; seconds between damage\".",
							"where: all, above Y, below Y or below bottom (the lowest block). Damage in half hearts. The first line",
							"that covers the player counts. Water: 15 seconds of air, then 2 damage a second. Wither: 1 every 2 seconds.",
							"Create: Gravity's oxygen rule is off in every dimension listed here.")
					.defineList("rules", com.SaintAlfonzo.creativeatmosphere.voidair.VoidRules.DEFAULTS,
							com.SaintAlfonzo.creativeatmosphere.voidair.VoidRules::valid);
			endVoidY = b.comment("The End: void damage starts below this height (vanilla: -64). -64 or lower = vanilla.")
					.defineInRange("endVoidY", 0, -2048, 2048);
			b.pop(); // void_air
		}
	}

	/** {@code [surface.falls]}: fall damage by the block landed on (surface/SoftLanding). */
	public static final class Falls {
		public final ForgeConfigSpec.DoubleValue soft, dust, spongy, leafPiles;

		private Falls(ForgeConfigSpec.Builder b) {
			b.comment("Fall damage: share taken by the block landed on (1.0 = all of it). Blocks with a fall rule of their own",
					"(hay, beds, honey) keep it. Snow takes off by its depth instead.").push("falls");
			soft = b.comment("Soft blocks (wool, moss, sponge).").defineInRange("soft", 0.5, 0.0, 1.0);
			dust = b.comment("Dust blocks (sand, concrete powder, sawdust).").defineInRange("dust", 0.65, 0.0, 1.0);
			spongy = b.comment("Spongy blocks (mud, clay, wet sponge).").defineInRange("spongy", 0.75, 0.0, 1.0);
			leafPiles = b.comment("Leaf piles: share taken per 8 layers landed in.").defineInRange("leafPiles", 0.5, 0.0, 1.0);
			b.pop();
		}
	}

	/**
	 * Dropped items on water and lava surfaces ({@code itemphysic.ItemSurfaceFloat}, feature_writeup/item_physics.md 10).
	 * Both sides read it: item motion is simulated on the client too.
	 */
	public static final class ItemPhysics {
		public final ForgeConfigSpec.BooleanValue surfaceFloat;
		public final ForgeConfigSpec.BooleanValue damping;
		public final ForgeConfigSpec.BooleanValue skimOnLayers;
		public final Motion skim;
		public final Motion floating;
		public final Motion lava;
		public final ForgeConfigSpec.DoubleValue maxPush;

		private ItemPhysics(ForgeConfigSpec.Builder b) {
			b.comment("Dropped items on water and lava surfaces (both sides; needs ItemPhysic). Which items skim, float or sink",
					"comes from the item tags creativeatmosphere:physics/skims, floats, sinks, lavaproof and lava_sinks.").push("item_physics");

			surfaceFloat = b.comment("Light items (physics/skims) rest on the water surface, and lavaproof items other than heavy",
					"blocks (physics/lava_sinks) rest on the lava surface, instead of diving and bobbing.").define("surfaceFloat", true);
			damping = b.comment("Other floating items dip once and then rest at the surface instead of bobbing for good.")
					.define("damping", true);
			skimOnLayers = b.comment("Items that skim on water or lava also rest on top of snow layers and the other layers items",
					"can sink into (pass-through layers, surface layers) instead of sinking in.").define("skimOnLayers", true);
			skim = new Motion(b, "skim", "Light items on water.", 0.45, 0.12, 0.05);
			floating = new Motion(b, "float", "Other floating items on water (with damping on).", 0.75, 0.06, 0.15);
			lava = new Motion(b, "lava", "Lavaproof items on lava.", 0.35, 0.10, 0.08);
			maxPush = b.comment("Most vertical speed the surface spring adds in one tick (blocks per tick).")
					.defineInRange("maxPush", 0.06, 0.0, 1.0);
			lavaRise = new Motion(b, "lavaRise", "Heavy blocks that survive lava (physics/lava_sinks): sink a short way, then rise and rest.",
					0.8, 0.03, 0.10);
			skimSurfaces = b.comment("Blocks with a low collision top that items skimming on water or lava rest on (with skimOnLayers):",
					"block ids or #block tags.").defineList("skimSurfaces",
					List.of("minecraft:soul_sand", "minecraft:mud", "minecraft:honey_block"), o -> o instanceof String);

			// timed burns, drinks, glass, tool salvage, glint (item_physics.md 4 "Drinks and glass in fire", 9.6.1;
			// plan_item_physics_2.md P1 to P5, P9)
			timedBurn = b.comment("Items with a fire transform (drinks, glass, wood, bowl foods, tools, coral) stay in fire until",
					"their delay passes, then turn into their products in place. Off: the old instant burn.").define("timedBurn", true);
			woodDelay = b.comment("Seconds in fire before wood (burn/to_ash), wooden tools, wooden containers and bowl foods burn.")
					.defineInRange("woodDelay", 1.0, 0.0, 600.0);
			drinkDelay = b.comment("Seconds in fire before a drink burns to its empty container (or a can pops, or a potion bursts).")
					.defineInRange("drinkDelay", 3.0, 0.0, 600.0);
			glassDelay = b.comment("Seconds in fire before glass (blocks, panes, shards, glass containers) takes its next step.")
					.defineInRange("glassDelay", 5.0, 0.0, 600.0);
			fireDelays = b.comment("Per item or #item tag fire delays, \"id=seconds\"; win over the defaults above and the startup",
					"API (global.itemPhysics.burnDelay).").defineList("fireDelays", List.of(), o -> o instanceof String);
			woodenContainers = b.comment("Wooden containers: burn after woodDelay (their product comes from their own rule).")
					.defineList("woodenContainers", List.of("minecraft:bowl", "brewinandchewin:tankard"), o -> o instanceof String);
			glassContainers = b.comment("Empty glass containers: burn to 0 to 2 clear shards after glassDelay; lava destroys them.")
					.defineList("glassContainers", List.of("minecraft:glass_bottle", "vintagedelight:empty_mason_jar"),
							o -> o instanceof String);
			endProducts = b.comment("Last products of a burn: survive fire, lava destroys them (P1).")
					.defineList("endProducts", List.of("supplementaries:ash", "quark:dirty_shard"), o -> o instanceof String);
			glassDirtyChance = b.comment("Chance a burning glass block or pane takes the dirty glass path (else it breaks into clear",
					"or colored shards). Both paths end in dirty shards.").defineInRange("glassDirtyChance", 0.5, 0.0, 1.0);
			drinksSink = b.comment("Drinks (drink use animation, potions) sink in water.").define("drinksSink", true);
			glintLavaproof = b.comment("Items with the enchanted glint (not potions) survive fire and lava and skim on lava (P4).")
					.define("glintLavaproof", true);
			renamedFireproof = b.comment("Items renamed in an anvil survive fire (lava still burns them).")
					.define("renamedFireproof", true);
			toolSalvage = b.comment("Pickaxes, axes, shovels, hoes, swords and knives below netherite: fire salvages tools below",
					"diamond into their material by durability, lava destroys them; diamond tools survive fire and lava salvages",
					"them (R28, P5). Wooden tools leave ash only.").define("toolSalvage", true);
			salvageAshChance = b.comment("Chance of one ash per salvaged tool.").defineInRange("salvageAshChance", 0.1, 0.0, 1.0);
			woodToolAshChance = b.comment("Chance of one ash per burned wooden tool.").defineInRange("woodToolAshChance", 0.25, 0.0, 1.0);
			salvageExempt = b.comment("Tools never salvaged (ids, #tags or namespace:*); lavaproof and fire-resistant tools are exempt anyway.")
					.defineList("salvageExempt", List.of("botania:*", "delightful:manasteel_knife", "delightful:elementium_knife",
							"delightful:terra_knife"), o -> o instanceof String);
			onlyHazardDamage = b.comment("Dropped items take damage only from fire, lava, explosions, lightning and the void;",
					"cactus and every other source are ignored (P22).").define("onlyHazardDamage", true);
			fanShardFactor = b.comment("Create fan blasting: dirty shards = this x the input's shard content (glass block 4, pane",
					"1.5, shard 1), rounded at random, at least 1 (furnaces give 1; P24).").defineInRange("fanShardFactor", 0.75, 0.0, 4.0);

			weights = b.comment("Dropped items bounce and slide by their weight; sticky and very light items stay where they land,",
					"and very light ones (paper, feathers, maps) fall slowly, rocking. The weights are in the jar",
					"(creativeatmosphere/item_weights.csv).").define("weights", true);
			weightOverrides = b.comment("More weight rows, \"key,weight,sticky,bounce\": key an item id (* allowed), #item:tag or family:name;",
					"weight very_light, light, medium, heavy or very_heavy; sticky yes or empty; bounce a factor or empty.")
					.defineList("weightOverrides", List.of(), o -> o instanceof String);

			b.pop(); // item_physics
		}

		public final ForgeConfigSpec.BooleanValue weights;
		public final ForgeConfigSpec.ConfigValue<List<? extends String>> weightOverrides;
		public final Motion lavaRise;
		public final ForgeConfigSpec.ConfigValue<List<? extends String>> skimSurfaces;
		public final ForgeConfigSpec.BooleanValue timedBurn;
		public final ForgeConfigSpec.DoubleValue woodDelay;
		public final ForgeConfigSpec.DoubleValue drinkDelay;
		public final ForgeConfigSpec.DoubleValue glassDelay;
		public final ForgeConfigSpec.ConfigValue<List<? extends String>> fireDelays;
		public final ForgeConfigSpec.ConfigValue<List<? extends String>> woodenContainers;
		public final ForgeConfigSpec.ConfigValue<List<? extends String>> glassContainers;
		public final ForgeConfigSpec.ConfigValue<List<? extends String>> endProducts;
		public final ForgeConfigSpec.DoubleValue glassDirtyChance;
		public final ForgeConfigSpec.BooleanValue drinksSink;
		public final ForgeConfigSpec.BooleanValue glintLavaproof;
		public final ForgeConfigSpec.BooleanValue renamedFireproof;
		public final ForgeConfigSpec.BooleanValue toolSalvage;
		public final ForgeConfigSpec.DoubleValue salvageAshChance;
		public final ForgeConfigSpec.DoubleValue woodToolAshChance;
		public final ForgeConfigSpec.ConfigValue<List<? extends String>> salvageExempt;
		public final ForgeConfigSpec.BooleanValue onlyHazardDamage;
		public final ForgeConfigSpec.DoubleValue fanShardFactor;

		/** One surface spring: vertical speed = speed x drag + (rest height - height) x spring. */
		public static final class Motion {
			public final ForgeConfigSpec.DoubleValue drag;
			public final ForgeConfigSpec.DoubleValue spring;
			public final ForgeConfigSpec.DoubleValue depth;

			private Motion(ForgeConfigSpec.Builder b, String key, String what, double drag, double spring, double depth) {
				b.comment(what).push(key);
				this.drag = b.comment("Share of the vertical speed kept each tick (lower settles faster).")
						.defineInRange("drag", drag, 0.0, 1.0);
				this.spring = b.comment("Pull toward the rest height, per block of distance.")
						.defineInRange("spring", spring, 0.0, 1.0);
				this.depth = b.comment("How far below the surface the item's bottom rests (blocks).")
						.defineInRange("depth", depth, 0.0, 1.0);
				b.pop();
			}
		}
	}

	/**
	 * Boat-only block friction ({@code surface.BoatFriction}, mixin {@code BoatIceFrictionMixin}; R3, plan_small_fixes_1116.md).
	 * Vanilla: ice and packed ice 0.98, blue ice 0.989. Other slippery blocks can join the list (gameplay/blockrunner #4).
	 */
	public static final class BoatFriction {
		public final ForgeConfigSpec.BooleanValue enabled;
		public final ForgeConfigSpec.ConfigValue<List<? extends String>> blocks;

		private BoatFriction(ForgeConfigSpec.Builder b) {
			b.comment("Block friction for boats only (both sides: the rider's client moves the boat). Players, mobs and items keep",
					"the block's own slipperiness.").push("boat_friction");

			enabled = b.comment("Use the list below for boats.").define("enabled", true);
			blocks = b.comment("\"block id=friction\" rows. Higher is slipperier; vanilla ice and packed ice 0.98, blue ice 0.989,",
					"other blocks 0.6.").defineList("blocks",
					List.of("minecraft:blue_ice=0.98", "minecraft:packed_ice=0.96", "minecraft:ice=0.94"), o -> o instanceof String);

			b.pop(); // boat_friction
		}
	}

	/**
	 * Dials for TNT shrapnel ({@code shrapnel.ShrapnelEntity} / {@code ShrapnelSpawner}) -
	 * fired both when a primed TNT entity detonates ({@code shrapnel.TntShrapnelHandler}, a
	 * plain Forge {@code ExplosionEvent.Detonate} listener) and when a dropped TNT item is
	 * consumed by Creative Compat's {@code itemphysic.ItemBurnTransform} EXPLODE rule (through {@code util.BurnBursts})
	 * ({@code global.itemPhysics.burnExplode('minecraft:tnt', ..., true)} in
	 * {@code kubejs_startup/creativeatmosphere/item_physics.js} opts a rule into shrapnel).
	 */
	public static final class Shrapnel {
		public final ForgeConfigSpec.BooleanValue enabled;
		public final ForgeConfigSpec.IntValue count;
		public final ForgeConfigSpec.DoubleValue speed;
		public final ForgeConfigSpec.DoubleValue speedVariance;
		public final ForgeConfigSpec.DoubleValue verticalAngle;
		public final ForgeConfigSpec.DoubleValue maxDistance;
		public final ForgeConfigSpec.DoubleValue damage;
		public final ForgeConfigSpec.ConfigValue<String> item;
		public final ForgeConfigSpec.IntValue maxNearby;
		public final ForgeConfigSpec.BooleanValue hitsNonLiving;
		public final ForgeConfigSpec.DoubleValue itemBlastDamageFactor;

		private Shrapnel(ForgeConfigSpec.Builder b) {
			b.comment(
					"TNT shrapnel: when a primed TNT entity or a burning TNT item explodes, it also",
					"flings out a burst of fast, gravity-immune projectiles mostly along the horizontal",
					"plane (with some vertical variation) that despawn once they've traveled far enough."
			).push("shrapnel");

			enabled = b.comment("Master on/off switch for TNT shrapnel.")
					.define("enabled", true);

			count = b.comment("Number of shrapnel projectiles spawned per TNT explosion, spread evenly around the full circle.")
					.defineInRange("count", 24, 0, 512);

			speed = b.comment("Base shrapnel speed, in blocks/tick.")
					.defineInRange("speed", 1.4, 0.0, 10.0);

			speedVariance = b.comment(
					"Random speed variation as a fraction of the base speed (e.g. 0.25 = each piece",
					"gets a random speed between 75% and 125% of speed)."
			).defineInRange("speedVariance", 0.25, 0.0, 1.0);

			verticalAngle = b.comment(
					"Max vertical launch angle in degrees, either side of dead-level (0 = perfectly",
					"horizontal, 90 = could fire straight up/down). Each piece rolls an independent",
					"random angle in [-verticalAngle, +verticalAngle]."
			).defineInRange("verticalAngle", 15.0, 0.0, 90.0);

			maxDistance = b.comment("Distance in blocks a shrapnel piece travels before it despawns.")
					.defineInRange("maxDistance", 12.0, 0.5, 128.0);

			damage = b.comment("Damage dealt to whatever a shrapnel piece hits.")
					.defineInRange("damage", 3.0, 0.0, 100.0);

			item = b.comment("Item id rendered as the flying shrapnel piece.")
					.define("item", "minecraft:iron_nugget");

			maxNearby = b.comment(
					"Chain cap: most shrapnel pieces in flight within 32 blocks of a new burst. A burst",
					"fires only the pieces left under the cap, so a chain of TNT does not flood the level.",
					"0 = no cap."
			).defineInRange("maxNearby", 64, 0, 4096);

			hitsNonLiving = b.comment(
					"Shrapnel also hits minecarts, boats, item frames and armor stands (false: living",
					"things only, so a burst no longer breaks nearby carts or turns TNT minecarts into items)."
			).define("hitsNonLiving", false);

			itemBlastDamageFactor = b.comment(
					"Damage factor of the explosion of a burning TNT item (fire or lava); its knockback is unchanged."
			).defineInRange("itemBlastDamageFactor", 0.5, 0.0, 1.0);

			b.pop(); // shrapnel
		}
	}

	/**
	 * Everything about walking on blocks ({@code surface/} package): BlockRunner's tier speeds,
	 * sticky facing, camouflage and visual sinking, all under one {@code [surface]} section (one
	 * folder in Create's Configs screen). {@code [surface.speed]} is generated from
	 * {@link SurfaceTier}, so a new tier shows up here with no edits to this class.
	 */
	public static final class Surface {
		public final Map<SurfaceTier, ForgeConfigSpec.DoubleValue> speed = new EnumMap<>(SurfaceTier.class);
		public final Sticky sticky;
		public final Camouflage camouflage;
		public final Sinking sinking;
		public final Wthit wthit;
		public final Passthrough passthrough;
		public final Falls falls;

		private Surface(ForgeConfigSpec.Builder b) {
			b.comment(
					"Walking on blocks: speed per surface tier (BlockRunner), sticky pistons, framed / copycat",
					"blocks and visual sinking. Tier contents are the blockrunner:surface/* block tags",
					"(kubejs blocktags.js). Keep this section the same on server and client, apart from",
					"[surface.sinking], which is client-side only."
			).push("surface");

			b.comment(
					"Walk-speed multiplier per surface tier. 1.0 = normal speed, 1.5 = 50% faster, 0.5 = half.",
					"These replace the tier entries in config/blockrunner.json, which now only holds one-off",
					"block overrides. The server's values are sent to players. Saving the file re-applies",
					"them straight away; you feel a change after stepping onto a new block."
			).push("speed");
			for (SurfaceTier t : SurfaceTier.values()) {
				speed.put(t, b.comment(t.description()).defineInRange(t.key(), t.defaultSpeed(), 0.05, 4.0));
			}
			b.pop(); // speed

			sticky = new Sticky(b);
			camouflage = new Camouflage(b);
			sinking = new Sinking(b);
			wthit = new Wthit(b);
			passthrough = new Passthrough(b);
			falls = new Falls(b);

			b.pop(); // surface
		}

		/** Dials for {@code surface.StickyFacing}. */
		public static final class Sticky {
			public final ForgeConfigSpec.BooleanValue faceUpOnly;

			private Sticky(ForgeConfigSpec.Builder b) {
				b.comment("The sticky tier (sticky pistons, piston heads, sticky launchers).").push("sticky");

				faceUpOnly = b.comment(
						"true: a sticky piston only slows you while its sticky face points up (a piston head",
						"only while it's a sticky head). false: every block in the tier slows you whichever way it faces."
				).define("faceUpOnly", true);

				b.pop(); // sticky
			}
		}

		/** Dials for {@code surface.CamoSpeed}. */
		public static final class Camouflage {
			public final ForgeConfigSpec.BooleanValue copyCamo;

			private Camouflage(ForgeConfigSpec.Builder b) {
				b.comment("Walk speed on framed / copycat blocks (FramedBlocks, Copycats+, Create copycats).")
						.push("camouflage");

				copyCamo = b.comment(
						"true: walk like the camo block (its own tier speed). Hybrid blocks holding several",
						"materials use the one inserted most recently. false: the camouflage tier's flat speed.",
						"Independent of [surface.sinking] copyCamo."
				).define("copyCamo", true);

				b.pop(); // camouflage
			}
		}

		/** Dials for {@code surface.SinkingRender} (client-side, visual only). */
		public static final class Sinking {
			public final ForgeConfigSpec.IntValue depthPixels;
			public final ForgeConfigSpec.BooleanValue copyCamo;

			private Sinking(ForgeConfigSpec.Builder b) {
				b.comment(
						"Visual soul-sand-style sinking: entities standing on a full block in the soft, dust,",
						"spongy or very_sticky tier (#creativeatmosphere:sinking) are drawn lower, and so is the",
						"camera. Collision, hitboxes, movement, mob AI and shadows are untouched."
				).push("sinking");

				depthPixels = b.comment("How far the camera and entities appear to sink, in 1/16-block pixels (soul sand's real sink is 2). 0 = off.")
						.defineInRange("depthPixels", 2, 0, 8);

				copyCamo = b.comment(
						"true: full framed / copycat blocks (cubes, hybrid double slabs, anything with a full",
						"block shape) sink like their camo, the newest one in a hybrid. Frames that aren't a",
						"full block never sink, same as any other block. false: frames never sink.",
						"Independent of [surface.camouflage] copyCamo."
				).define("copyCamo", true);

				b.pop(); // sinking
			}
		}

		/**
		 * Pass-through blocks ({@code surface.PassThrough}, feature_writeup/plan_passthrough.md): how fast you walk and
		 * fall through blocks you stand in (crops, grass, ropes, vines, cobwebs, leaf piles). One table per
		 * {@link PassTier}, generated from the enum, so a new tier shows up here with no edits to this class. The
		 * server sends its values to players ({@code surface.PassSync}); a client uses them while connected.
		 */
		public static final class Passthrough {
			public final ForgeConfigSpec.BooleanValue enabled;
			public final ForgeConfigSpec.IntValue arrowLifeTicks;
			public final ForgeConfigSpec.IntValue arrowLongLifeCap;
			public final ForgeConfigSpec.IntValue breakStallTicks;
			public final Map<PassTier, Tier> tiers = new EnumMap<>(PassTier.class);
			/** {@code [surface.passthrough.layers] snowWalkThrough} (set by the layer tier's table). */
			public ForgeConfigSpec.BooleanValue snowWalkThrough;
			/** {@code [surface.passthrough.layers] snowFullBecomesBlock} (set by the layer tier's table). */
			public ForgeConfigSpec.BooleanValue snowFullBecomesBlock;
			/** {@code [surface.passthrough.layers] snowFullEnterLayers} (set by the layer tier's table). */
			public ForgeConfigSpec.IntValue snowFullEnterLayers;
			// [surface.passthrough.layers] jump and fall (synced, surface.LayerMotion; plan_post_scratch_1115.md G7.13)
			public ForgeConfigSpec.IntValue snowJumpLayers;
			public ForgeConfigSpec.DoubleValue snowJumpFactor;
			public ForgeConfigSpec.DoubleValue snowFallSpeed;
			public ForgeConfigSpec.IntValue leafJumpLayers;
			public ForgeConfigSpec.DoubleValue leafJumpFactor;
			public ForgeConfigSpec.DoubleValue leafFallSpeed;
			// [surface.passthrough.layers] server side: falling layers (surface.FallingLayers, G7.5), leaf thorns and mob
			// pathing (surface.LeafThorns, G7.13/G7.14), bamboo leaf drops (surface.BambooLeafDrops, G7.9)
			public ForgeConfigSpec.BooleanValue layersFall;
			// layers a placed block may replace (surface.SurfaceLayers.replaceable)
			public ForgeConfigSpec.IntValue replaceMaxLayers;
			public ForgeConfigSpec.DoubleValue thornChance;
			public ForgeConfigSpec.IntValue thornLayers;
			public ForgeConfigSpec.DoubleValue thornMinSpeed;
			public ForgeConfigSpec.DoubleValue thornPartialMinSpeed;
			public ForgeConfigSpec.IntValue thornCooldownTicks;
			public ForgeConfigSpec.IntValue pathBlockLayers;
			// [surface.passthrough.layers] mobs in snow layers (surface.SnowLayers, G11): who stands on top, climbing out
			public ForgeConfigSpec.DoubleValue snowLightVolume;
			public ForgeConfigSpec.BooleanValue snowMobClimb;
			public ForgeConfigSpec.BooleanValue snowSunkPathing;
			public ForgeConfigSpec.DoubleValue bambooLeafChance;
			public ForgeConfigSpec.IntValue bambooLeafMaxLayers;
			// [surface.passthrough.layers] client side: leaf pile models (surface.LeafPileModels, plan_owner_notes_1119.md)
			public ForgeConfigSpec.BooleanValue leafInsideFaces, leafCross;
			public ForgeConfigSpec.EnumValue<com.SaintAlfonzo.creativeatmosphere.surface.LeafPileModels.TallTexture> leafTallTexture;
			// [surface.passthrough.layers] dust particles (surface.DustParticles, plan_owner_notes_1119.md)
			public ForgeConfigSpec.BooleanValue dustParticles;

			/** The synced jump and fall values ({@link com.SaintAlfonzo.creativeatmosphere.surface.LayerMotion}). */
			public com.SaintAlfonzo.creativeatmosphere.surface.LayerMotion motion() {
				return new com.SaintAlfonzo.creativeatmosphere.surface.LayerMotion(snowJumpLayers.get(), snowJumpFactor.get(),
						snowFallSpeed.get(), leafJumpLayers.get(), leafJumpFactor.get(), leafFallSpeed.get());
			}

			private Passthrough(ForgeConfigSpec.Builder b) {
				b.comment(
						"Walking and falling through blocks you stand in rather than on: crops, grass, ropes, vines,",
						"cobwebs, barbed wire, berry bushes, layered blocks (snow, leaf piles). Tier contents are the",
						"creativeatmosphere:passthrough/<tier> block tags (layers: creativeatmosphere:passthrough_layers; kubejs",
						"passthrough_tags.js); a block slows you while your box touches its outline. Several at once: the",
						"lowest walk and the lowest fall win. Soil speed (the surface tiers) multiplies with the walk value.",
						"Spectators, flying players, elytra gliding and swimming are never slowed. The server's values are",
						"sent to players on join and on save. A saved edit applies when Forge's file watcher sees it; an",
						"editor that saves by replacing the file is missed: then run /cdevreload elements (Creative",
						"Devtools) or restart."
				).push("passthrough");

				enabled = b.comment("Master switch. false = every pass-through block behaves as before this system (its",
								"own vanilla or mod slowdown).")
						.define("enabled", true);
				arrowLifeTicks = b.comment(
						"Ticks a pickable arrow stuck in a block or a web lasts before it despawns (vanilla 1200 = 1",
						"minute). Unpickable arrows (skeletons, Infinity, multishot) keep vanilla's minute.")
						.defineInRange("arrowLifeTicks", 12000, 1200, 1728000);
				arrowLongLifeCap = b.comment(
						"Long-life arrows per chunk. When one more sticks, the oldest drops to vanilla's minute (and",
						"despawns at once if it is already past it).")
						.defineInRange("arrowLongLifeCap", 128, 0, 4096);
				breakStallTicks = b.comment(
						"Snowballs, ender pearls, fireballs and the other projectiles that break on impact: ticks one",
						"must stay stopped (under 0.05 blocks per tick) inside a web before it breaks where it stopped",
						"(an ender pearl teleports there). 0 = off (they break only in a web enclosed on every side).")
						.defineInRange("breakStallTicks", PassValues.DEFAULT_STALL_TICKS, 0, 100);

				for (PassTier t : PassTier.values()) {
					tiers.put(t, new Tier(b, t, this));
				}

				b.pop(); // passthrough
			}

			/**
			 * One {@code [surface.passthrough.<tier>]} table. The layer tier's table holds only the keys its rule uses
			 * (fall, depthStriderPasses, the layer keys); the others keep their defaults there and are null.
			 */
			public static final class Tier {
				public final ForgeConfigSpec.DoubleValue walk;
				public final ForgeConfigSpec.DoubleValue fall;
				public final ForgeConfigSpec.EnumValue<PassTier.Growth> growth;
				public final ForgeConfigSpec.EnumValue<PassTier.Neighbours> neighbours;
				public final ForgeConfigSpec.IntValue denseFrom;
				public final ForgeConfigSpec.DoubleValue denseWalk;
				public final ForgeConfigSpec.DoubleValue denseFall;
				public final ForgeConfigSpec.BooleanValue denseResetsFall;
				public final ForgeConfigSpec.EnumValue<PassTier.Surround> surrounded;
				public final ForgeConfigSpec.IntValue surroundedAt;
				public final ForgeConfigSpec.IntValue minLayers;
				public final ForgeConfigSpec.BooleanValue walkOnlyMoving;
				public final ForgeConfigSpec.EnumValue<PassTier.ItemRule> items;
				public final ForgeConfigSpec.DoubleValue itemStickChance;
				public final ForgeConfigSpec.BooleanValue projectiles;
				public final ForgeConfigSpec.BooleanValue depthStriderPasses;
				public final ForgeConfigSpec.DoubleValue snowMaxSlow;
				public final ForgeConfigSpec.DoubleValue leafMaxSlow;
				private final PassTier.Values defaults;

				private Tier(ForgeConfigSpec.Builder b, PassTier t, Passthrough parent) {
					PassTier.Values d = t.defaults();
					defaults = d;
					b.comment(t.description()).push(t.key());
					if (t.layered()) {
						walk = null;
						growth = null;
						neighbours = null;
						denseFrom = null;
						denseWalk = null;
						denseFall = null;
						denseResetsFall = null;
						surrounded = null;
						surroundedAt = null;
						walkOnlyMoving = null;
						items = null;
						itemStickChance = null;
						projectiles = null;
						snowMaxSlow = b.comment(
								"Walk multiplier at the highest walk-through height of layer blocks that are neither snow nor leaf",
								"layers. One layer does not slow; from 2 layers the value falls in equal steps to this one.",
								"Snow does not read it: snow slows by the depth of the pile, 1.00x down to 0.25x at 2 blocks deep.")
								.defineInRange("snowMaxSlow", d.snowMaxSlow(), 0.05, 1.0);
						leafMaxSlow = b.comment(
								"Walk multiplier inside leaf layers (Immersive Weathering leaf piles, Twigs bamboo leaves;",
								"tag creativeatmosphere:passthrough_layers_open) at full height. Leaf layers are walk-through",
								"at every height and never act as a solid block.")
								.defineInRange("leafMaxSlow", d.leafMaxSlow(), 0.05, 1.0);
						minLayers = b.comment(
								"Layer blocks with fewer layers than this are ignored (one layer never slows). Snow does not",
								"read it: snow slows by the depth of the pile.")
								.defineInRange("minLayers", d.minLayers(), 1, 16);
						parent.snowWalkThrough = b.comment(
								"Snow layers have no collision for mobs and players above where a pile holds them: half the pile without",
								"warm footwear (at most 3 blocks under its top), slowed by depth down to 0.25x at 2 blocks deep. Warm",
								"footwear, cold-adapted and light mobs (snowLightVolume, entity tag creativeatmosphere:snow_layer_light) stand",
								"on top at the snow surface speed; sneaking sinks in.",
								"Off: vanilla snow collision.")
								.define("snowWalkThrough", true);
						parent.snowFullBecomesBlock = b.comment(
								"A snow layer that reaches 8 layers (placed, or found on a random tick) becomes a snow block.",
								"Off by default: 8 layers stay a layer, part of a deep snow pile (plan_cold_sweat.md SN-1).")
								.define("snowFullBecomesBlock", false);
						parent.snowFullEnterLayers = b.comment(
								"Above 0: layer blocks that are neither snow nor leaf layers walk through at full height too, with",
								"snowMaxSlow at the full height. 0: a full layer acts as a solid block, snowMaxSlow one layer below.",
								"Snow does not read it: snow slows by the depth of the pile (snowWalkThrough).")
								.defineInRange("snowFullEnterLayers",
										com.SaintAlfonzo.creativeatmosphere.surface.PassValues.DEFAULT_FULL_ENTER, 0, 8);
						com.SaintAlfonzo.creativeatmosphere.surface.LayerMotion m =
								com.SaintAlfonzo.creativeatmosphere.surface.LayerMotion.DEFAULTS;
						parent.snowJumpLayers = b.comment(
								"From this many snow layers up, jumping from inside the snow is as weak as in powder snow.")
								.defineInRange("snowJumpLayers", m.snowJumpLayers(), 1, 8);
						parent.snowJumpFactor = b.comment(
								"Jump power multiplier in snow from snowJumpLayers up (0.67: a hop of about 0.63 blocks, like",
								"powder snow; 1.0 = normal jump).")
								.defineInRange("snowJumpFactor", m.snowJumpFactor(), 0.1, 1.0);
						parent.snowFallSpeed = b.comment(
								"Fastest fall inside snow layers, blocks per tick (powder snow's is 0.12; 0 = no limit).")
								.defineInRange("snowFallSpeed", m.snowFallSpeed(), 0.0, 4.0);
						parent.leafJumpLayers = b.comment("From this many leaf layers up, jumping from inside the pile is weaker.")
								.defineInRange("leafJumpLayers", m.leafJumpLayers(), 1, 8);
						parent.leafJumpFactor = b.comment(
								"Jump power multiplier in leaf layers from leafJumpLayers up (0.9: about 1.05 blocks, still",
								"enough to jump onto a block beside the pile; 1.0 = normal jump).")
								.defineInRange("leafJumpFactor", m.leafJumpFactor(), 0.1, 1.0);
						parent.leafFallSpeed = b.comment(
								"Fastest fall inside leaf layers, blocks per tick (0 = no limit).")
								.defineInRange("leafFallSpeed", m.leafFallSpeed(), 0.0, 4.0);
						parent.layersFall = b.comment(
								"Snow layers, salt layers, Twigs bamboo leaves (and the full bamboo leaves), Immersive",
								"Engineering sawdust and Supplementaries fodder fall when the block below is gone and stack",
								"on landing (capped at the most layers, the rest lands on top; items drop when it cannot",
								"land). Tag creativeatmosphere:falling_layers. Immersive Weathering's layers and Supplementaries",
								"ash fall by their own code either way. Off: those blocks stay as before (server side).")
								.define("layersFall", true);
						parent.replaceMaxLayers = b.comment(
								"Snow layers, leaf piles and Twigs bamboo leaves up to this many layers are replaced by a",
								"block placed into them, like grass. Every other layer (sand, ash, salt, sawdust, fodder) is",
								"never replaced; it only takes more of its own layers. 0 = nothing is replaced. Set the same",
								"value on server and client.")
								.defineInRange("replaceMaxLayers", 3, 0, 8);
						parent.thornChance = b.comment(
								"Chance per check that a player moving through a leaf pile is pricked (half a heart, sweet",
								"berry bush damage). Lowered by a quarter for each armor piece worn; full armor never pricks.",
								"0 = off (server side).")
								.defineInRange("thornChance", 0.25, 0.0, 1.0);
						parent.thornLayers = b.comment("Leaf piles of at least this many layers prick.")
								.defineInRange("thornLayers", 6, 1, 8);
						parent.thornMinSpeed = b.comment(
								"In a full leaf pile, pricks only while moving at least this fast (1.0 = walking),",
								"measured against the pile's own slowdown.")
								.defineInRange("thornMinSpeed", 1.0, 0.0, 4.0);
						parent.thornPartialMinSpeed = b.comment(
								"In a partial leaf pile (thornLayers up to one below full), pricks only while moving at",
								"least this fast (1.3 = sprinting), measured against the pile's own slowdown. A sprinting",
								"player also counts from thornMinSpeed up.")
								.defineInRange("thornPartialMinSpeed", 1.3, 0.0, 4.0);
						parent.thornCooldownTicks = b.comment("Ticks between prick checks.")
								.defineInRange("thornCooldownTicks", 20, 1, 1200);
						parent.pathBlockLayers = b.comment(
								"Mobs do not path through leaf piles of at least this many layers (9 = off; server side).")
								.defineInRange("pathBlockLayers", 6, 1, 9);
						parent.snowLightVolume = b.comment(
								"Mobs whose hitbox (width x width x height, in blocks) is at most this stand on top of",
								"snow layers; bigger mobs sink in. Entity tag creativeatmosphere:snow_layer_light adds mobs",
								"of any size. Players stand on top only in leather boots. 0 = by tag only (server side).")
								.defineInRange("snowLightVolume", 0.3, 0.0, 8.0);
						parent.snowMobClimb = b.comment(
								"A mob sunk into snow layers climbs out when it walks into a block, like a ladder, and a mob",
								"sunk under the stand height of a deep pile climbs back up to it. Off: a sunk mob stays",
								"sunk (server side).")
								.define("snowMobClimb", true);
						parent.snowSunkPathing = b.comment(
								"Mobs path over the top of snow layers; a mob already sunk in paths through them at the",
								"ground below, and drops a path that still runs over the top. Off: vanilla snow pathing",
								"for every mob (server side).")
								.define("snowSunkPathing", true);
						parent.bambooLeafChance = b.comment(
								"Grown bamboo with leaves drops Twigs bamboo leaves beside it: chance per random tick for",
								"each free side (Immersive Weathering's leaf pile chance is 0.0005). 0 = off (server side).")
								.defineInRange("bambooLeafChance", 0.0005, 0.0, 1.0);
						parent.bambooLeafMaxLayers = b.comment(
								"Dropped bamboo leaves pile up to this many layers (5 to 8 are the full bamboo leaves block).")
								.defineInRange("bambooLeafMaxLayers", 4, 1, 8);
						parent.leafInsideFaces = b.comment(
								"Client: leaf piles (Immersive Weathering piles, Twigs and full bamboo leaves) also draw their",
								"faces from the inside, so a head inside a pile sees its leaves. Applied at the next resource reload.")
								.define("leafInsideFaces", true);
						parent.leafCross = b.comment(
								"Client: the leaf piles you are standing in are filled with crossed planes of their own leaves,",
								"so they are hard to see through from inside.")
								.define("leafCross", true);
						parent.leafTallTexture = b.comment(
								"Client: texture of the tall Immersive Weathering piles, whose own 'heavy' texture has no",
								"see-through pixels. MEDIUM = the pile's own medium texture, TREE = the leaves block's texture,",
								"HEAVY = unchanged. Applied at the next resource reload.")
								.defineEnum("leafTallTexture", com.SaintAlfonzo.creativeatmosphere.surface.LeafPileModels.TallTexture.MEDIUM);
						parent.dustParticles = b.comment(
								"Client: blocks in the tag creativeatmosphere:dust_particles puff dust colored like the block when",
								"walked in or on, and burst when landed on (Supplementaries ash's rule).")
								.define("dustParticles", true);
						fall = b.comment("Multiplier on downward speed each tick inside a walk-through pile, and on fall",
										"distance per block passed.")
								.defineInRange("fall", d.fall(), 0.0, 1.0);
						depthStriderPasses = b.comment("Depth Strider boots walk through unslowed.")
								.define("depthStriderPasses", d.depthStriderPasses());
						b.pop();
						return;
					}
					snowMaxSlow = null;
					leafMaxSlow = null;
					minLayers = null;
					walk = b.comment("Horizontal speed multiplier while inside (1.0 = normal).")
							.defineInRange("walk", d.walk(), 0.05, 1.5);
					fall = b.comment("Multiplier on downward speed each tick, and on fall distance per block passed.")
							.defineInRange("fall", d.fall(), 0.0, 1.0);
					growth = b.comment("ANY: always. HALF: own growth at least half. TALL_HALF: a tall crop's lower block decides for both.")
							.defineEnum("growth", d.growth());
					neighbours = b.comment(
									"Density count: NONE, SIDES (the 4 side-adjacent blocks, same layer) or FACES (the 6",
									"face-adjacent blocks). Same-tier blocks count, grown or not.")
							.defineEnum("neighbours", d.neighbours(), PassTier.Neighbours.CONFIG);
					denseFrom = b.comment("Neighbor count at which the dense values apply (above the shape's max: never).")
							.defineInRange("denseFrom", d.denseFrom(), 1, 6);
					denseWalk = b.comment("Walk multiplier once dense.")
							.defineInRange("denseWalk", d.denseWalk(), 0.05, 1.5);
					denseFall = b.comment("Fall multiplier once dense.")
							.defineInRange("denseFall", d.denseFall(), 0.0, 1.0);
					denseResetsFall = b.comment("Fall damage resets every tick while dense.")
							.define("denseResetsFall", d.denseResetsFall());
					surrounded = b.comment("What a count of surroundedAt does: NONE, or WEB (falling stops; hang, climb and sink at web speed).")
							.defineEnum("surrounded", d.surrounded());
					surroundedAt = b.comment("Neighbor count that makes a block surrounded (clamped to the shape's max: 4 or 6).")
							.defineInRange("surroundedAt", d.surroundedAt(), 1, 6);
					walkOnlyMoving = b.comment("Walk slowdown only while moving horizontally through the block (vines).")
							.define("walkOnlyMoving", d.walkOnlyMoving());
					items = b.comment("Dropped items and experience orbs: NONE, or STICK (they stop inside the block).")
							.defineEnum("items", d.items());
					itemStickChance = b.comment("With items = STICK: chance per tick that an item inside stops where it is.")
							.defineInRange("itemStickChance", d.itemStickChance(), 0.0, 1.0);
					projectiles = b.comment("Projectiles are slowed in every direction (modded bullets never are).")
							.define("projectiles", d.projectiles());
					depthStriderPasses = b.comment("Depth Strider boots walk through unslowed.")
							.define("depthStriderPasses", d.depthStriderPasses());
					b.pop();
				}

				private static <T> T or(ForgeConfigSpec.ConfigValue<T> v, T d) {
					return v == null ? d : v.get();
				}

				/** The live values as one snapshot. */
				public PassTier.Values values() {
					PassTier.Values d = defaults;
					return new PassTier.Values(or(walk, d.walk()), fall.get(), or(growth, d.growth()),
							or(neighbours, d.neighbours()).canonical(), or(denseFrom, d.denseFrom()),
							or(denseWalk, d.denseWalk()), or(denseFall, d.denseFall()),
							or(denseResetsFall, d.denseResetsFall()), or(surrounded, d.surrounded()),
							or(surroundedAt, d.surroundedAt()), or(minLayers, d.minLayers()),
							or(walkOnlyMoving, d.walkOnlyMoving()), or(items, d.items()),
							or(itemStickChance, d.itemStickChance()), or(projectiles, d.projectiles()),
							depthStriderPasses.get(), or(snowMaxSlow, d.snowMaxSlow()),
							or(leafMaxSlow, d.leafMaxSlow()));
				}
			}
		}

		/** Dials for {@code surface.WthitRunSpeed} (client-side, display only). */
		public static final class Wthit {
			public final ForgeConfigSpec.BooleanValue enabled;
			public final ForgeConfigSpec.BooleanValue hideUntyped;
			public final ForgeConfigSpec.BooleanValue hideNormal;
			public final ForgeConfigSpec.BooleanValue showTier;
			public final ForgeConfigSpec.EnumValue<SpeedFormat> format;
			public final ForgeConfigSpec.BooleanValue passThrough;

			private Wthit(ForgeConfigSpec.Builder b) {
				b.comment(
						"A 'Run Speed' line in WTHIT's look-at overlay: the speed you'd walk at on that block, by",
						"the same rules as movement (camo and sticky facing included). Blocks you pass through",
						"get no Run Speed line: pass-through blocks get the passThrough lines below, and the few",
						"others that slow you from inside (powder snow, bamboo spikes) a 'walking through' line;",
						"thin layers (carpet, 1-2 snow layers) show the block beneath, which is the one you walk on.",
						"Client-side only; it reads BlockRunner's own speed table, no server traffic."
				).push("wthit");

				enabled = b.comment("Master on/off switch for the line.")
						.define("enabled", true);

				hideUntyped = b.comment(
						"true: no line on blocks nothing gives a speed to: no surface tier, no blockrunner.json",
						"entry, no speed of their own, and they don't slow you from inside. Those are always 1.0,",
						"so this only matters with hideNormal = false: tiered 1.0 blocks (Glass, Dirt) still show."
				).define("hideUntyped", true);

				hideNormal = b.comment("true: no line on any block at normal speed (1.0), tiered or not.")
						.define("hideNormal", true);

				showTier = b.comment(
						"true: name the surface tier after the value, e.g. 'Run Speed: 1.50\u00d7 (Asphalt)', and add",
						"notes: 'from camo', 'sticky face not up', 'block below' (thin layers), 'own speed'",
						"(soul sand), 'walking through' (cobwebs and other blocks that slow you from inside)."
				).define("showTier", true);

				format = b.comment("MULTIPLIER: 1.50\u00d7 / 0.88\u00d7. PERCENT: +50% / -12%.")
						.defineEnum("format", SpeedFormat.MULTIPLIER);

				passThrough = b.comment(
						"Pass-through blocks ([surface.passthrough]: crops, ropes, vines, cobwebs, layered blocks):",
						"'Walk Through: 0.50\u00d7 (Dense neighbors) on Farmland (Tilled)' (the block's walk value times",
						"the soil's speed; the soil is named only when its speed is not 1.00; layered blocks add '3 of 8",
						"layers'), 'Fall Through: 0.20\u00d7' or 'Fall Through: stopped' (a surrounded web), and",
						"'Neighbors: 3 of 4' for tiers that count them. A pile high enough to act whole gets the Run Speed line.",
						"hideNormal hides a 1.00 walk or fall line. No line for a crop below its growth rule or when",
						"you are exempt (Depth Strider on a leaf pile). Uses the server's values. false = no lines.",
						"Read on every overlay refresh, so a saved change applies at once (see [surface.passthrough])."
				).define("passThrough", true);

				b.pop(); // wthit
			}
		}
	}

	/**
	 * Melting ({@code melting/} package, feature_writeup/melting.md): salt, fire and lava melt ice and snow; packed and
	 * blue ice step down one tier at a low chance. Sources and targets are the {@code creativeatmosphere:melting/*} block
	 * tags. Every value but {@code extraRandomTickBlocks} is read live.
	 */
	public static final class MeltingConfig {
		public final ForgeConfigSpec.BooleanValue enabled;
		public final ForgeConfigSpec.IntValue saltRange;
		public final ForgeConfigSpec.IntValue fireRange;
		public final ForgeConfigSpec.IntValue lavaRange;
		public final ForgeConfigSpec.IntValue slowLavaRange;
		public final ForgeConfigSpec.IntValue slowMagmaRange;
		public final ForgeConfigSpec.DoubleValue meltChance;
		public final ForgeConfigSpec.DoubleValue slowMeltChance;
		public final ForgeConfigSpec.BooleanValue placeWater;
		public final ForgeConfigSpec.BooleanValue vanillaLightMelting;
		public final ForgeConfigSpec.BooleanValue ultraWarmInstantMelt;
		public final ForgeConfigSpec.ConfigValue<List<? extends String>> slowSteps;
		public final ForgeConfigSpec.ConfigValue<List<? extends String>> extraRandomTickBlocks;
		public final ForgeConfigSpec.DoubleValue snowLayerMeltChance;
		public final ForgeConfigSpec.IntValue meltTickInterval;
		public final ForgeConfigSpec.IntValue magmaInstantRange;
		public final ForgeConfigSpec.BooleanValue magmaStopsFreezing;
		public final ForgeConfigSpec.IntValue saltMeltSnowLayers;
		public final ForgeConfigSpec.ConfigValue<List<? extends Integer>> saltSourceSnowLayerOdds;
		public final ForgeConfigSpec.ConfigValue<List<? extends String>> saltProducts;
		public final ForgeConfigSpec.ConfigValue<List<? extends String>> meltProducts;
		public final ForgeConfigSpec.DoubleValue sluggishMeltFactor;
		public final ForgeConfigSpec.IntValue hotMeltTickInterval;
		public final ForgeConfigSpec.BooleanValue endContactOnly;
		public final ForgeConfigSpec.BooleanValue endNoFire;

		private MeltingConfig(ForgeConfigSpec.Builder b) {
			b.comment(
					"Melting: salt, fire and lava melt ice and snow (server side). Sources are the block tags",
					"creativeatmosphere:melting/salt, /fire (a block with a lit property counts only while lit) and /lava (plus any",
					"block holding lava fluid); targets are /meltable (ice and frosted ice become water, snow loses a layer, frozen",
					"decor becomes its meltProducts row, the rest air) and /meltable_slow (packed and blue ice, IW cryosol and",
					"permafrost, one tier down; only lava and magma heat them, /lava_only ones only by touching lava). Salt melts",
					"only /saltable blocks. A pair is found by the target's random tick or by a source's own random tick",
					"(magma, lava, salt blocks); the target then gets a melt tick every meltTickInterval while a source stays in",
					"reach, rolling its chance each time. Ranges are spheres measured through any blocks: 1 = the 6 touching",
					"blocks, 0 = this source never melts that kind. A target looks past its 6 neighbors for fire and lava only",
					"when block light reaches it, so a fire behind a sealed wall melts nothing. feature_writeup/melting.md."
			).push("melting");

			enabled = b.comment("Master switch for salt, fire and lava melting. The Salt item click is The Salt's own and not covered.")
					.define("enabled", true);
			saltRange = b.comment("Salt: reach for every target (meltable and meltable_slow). 1 = touching. Above 1 every",
							"target scans a sphere on each roll (salt gives no light to gate it), so keep it at 1 on big glaciers.")
					.defineInRange("saltRange", 1, 0, 4);
			fireRange = b.comment("Fire, torches, lanterns, glowstone, magma: reach for meltable targets.")
					.defineInRange("fireRange", 3, 0, 8);
			lavaRange = b.comment("Lava: reach for meltable targets.")
					.defineInRange("lavaRange", 4, 0, 8);
			slowLavaRange = b.comment("Lava: reach for meltable_slow targets (packed ice, cryosol). Blue ice and permafrost",
							"(creativeatmosphere:melting/lava_only) melt only touching lava, whatever this says. Other fire never melts them.")
					.defineInRange("slowLavaRange", 2, 0, 8);
			slowMagmaRange = b.comment("Magma (creativeatmosphere:melting/magma): reach for meltable_slow targets that are not lava_only.")
					.defineInRange("slowMagmaRange", 2, 0, 8);
			meltChance = b.comment(
					"Chance per tick (its random tick and each melt tick) that a meltable target with a source in reach",
					"melts. Snow layers use snowLayerMeltChance."
			).defineInRange("meltChance", 0.4, 0.0, 1.0);
			slowMeltChance = b.comment("The same for meltable_slow targets, one tier per success.")
					.defineInRange("slowMeltChance", 0.05, 0.0, 1.0);
			placeWater = b.comment("Melted ice (#minecraft:ice) leaves a water source; false leaves air. Ultra-warm dimensions",
							"(the Nether) always leave air.")
					.define("placeWater", true);
			vanillaLightMelting = b.comment(
					"Vanilla melts ice above block light 11 and snow layers above 11, from any light (sea lanterns,",
					"shroomlights, redstone lamps). false: only the sources above melt anything (torches, lanterns and",
					"glowstone through the fire rule). true: vanilla's light melting runs as well. Serene Seasons' seasonal",
					"melt and Immersive Weathering's ice melt are their own and not touched by this."
			).define("vanillaLightMelting", false);
			ultraWarmInstantMelt = b.comment(
					"Blocks in creativeatmosphere:melting/ultrawarm_instant (snow layers, snow blocks, powder snow) become air the",
					"moment they are placed in an ultra-warm dimension (the Nether): by hand, dispenser, /setblock or a mod."
			).define("ultraWarmInstantMelt", true);
			slowSteps = b.comment(
					"\"from=to\" block ids: what a meltable_slow target becomes when it melts. A meltable_slow block with no",
					"row here melts fully, like a meltable one."
			).defineList("slowSteps", List.of(
					"minecraft:blue_ice=minecraft:packed_ice",
					"minecraft:packed_ice=minecraft:ice",
					"immersive_weathering:permafrost=immersive_weathering:cryosol",
					"immersive_weathering:cryosol=minecraft:dirt",
					"architects_palette:polished_packed_ice=minecraft:ice",
					"architects_palette:chiseled_packed_ice=minecraft:ice",
					"architects_palette:packed_ice_pillar=minecraft:ice"
			), o -> o instanceof String str && str.matches("[a-z0-9_.-]+:[a-z0-9_/.-]+=[a-z0-9_.-]+:[a-z0-9_/.-]+"));
			extraRandomTickBlocks = b.comment(
					"Blocks that get random ticks so they can find a fire or lava by themselves (vanilla gives none to these).",
					"Ice, frosted ice, snow layers and Immersive Weathering's snowy and frosty blocks tick already. A target left",
					"out (packed and blue ice, cryosol, permafrost) is found only by a source's own tick (magma, lava, salt",
					"blocks). Sources listed here (Molten Nether Bricks, The Salt's Salt Block)",
					"scan from their own tick like magma; without it they melt only targets that tick themselves. Read once at",
					"startup: a change needs a restart."
			).defineList("extraRandomTickBlocks", List.of(
					"minecraft:snow_block",
					"minecraft:powder_snow",
					"immersive_weathering:thin_ice",
					"immersive_weathering:snow_bricks",
					"immersive_weathering:snow_brick_slab",
					"immersive_weathering:snow_brick_stairs",
					"immersive_weathering:snow_brick_wall",
					"immersive_weathering:snow_brick_vertical_slab",
					"architects_palette:coarse_snow",
					"architects_palette:molten_nether_bricks",
					// salt sources that do not random tick by themselves (SQ-MELT-11): without this, packed ice beside them never melts
					"salt:salt_block"
			), o -> o instanceof String str && str.matches("[a-z0-9_.-]+:[a-z0-9_/.-]+"));
			snowLayerMeltChance = b.comment("Chance per tick that a snow layer with a source in reach loses one layer.")
					.defineInRange("snowLayerMeltChance", 0.8, 0.0, 1.0);
			meltTickInterval = b.comment(
					"Ticks between melt ticks of a target with a source in reach (75 to 125 percent of this, vanilla scheduled",
					"ticks saved with the chunk). 100 = 5 s. 0 = off: targets melt only on random ticks, as before 2026-11-17."
			).defineInRange("meltTickInterval", 100, 0, 12000);
			magmaInstantRange = b.comment(
					"Snow (layers, blocks, powder snow) within this reach of a block in creativeatmosphere:melting/magma melts at",
					"once: when placed, on magma's own tick, or on its melt tick. 0 = off."
			).defineInRange("magmaInstantRange", 2, 0, 4);
			magmaStopsFreezing = b.comment(
					"No snow forms from snowfall and no water freezes into ice within fireRange of a creativeatmosphere:melting/magma",
					"block (the weather's snow and ice placement, server only; world generation is not checked)."
			).define("magmaStopsFreezing", true);
			saltMeltSnowLayers = b.comment(
					"Snow layers one Salt Melt use or one salt dispense removes; a Snow Block counts as 8 layers. A salt block",
					"melting by its tick removes as saltSourceSnowLayerOdds says."
			).defineInRange("saltMeltSnowLayers", 4, 1, 8);
			saltSourceSnowLayerOdds = b.comment(
					"Snow layers one melt by a salt block (or another salt source) removes: weights for 1, 2, 3, ... layers.",
					"Default: 1 layer 55%, 2 layers 35%, 3 layers 10%. An empty list removes 1."
			).defineListAllowEmpty(List.of("saltSourceSnowLayerOdds"), () -> List.of(55, 35, 10),
					o -> o instanceof Integer i && i >= 0 && i <= 1000);
			saltProducts = b.comment(
					"\"from=to\" block ids: what a saltable block becomes when salt melts it (shared properties copied). Not",
					"listed: ice (#minecraft:ice) becomes water as placeWater says, anything else air. Snow loses layers instead."
			).defineList("saltProducts", List.of(
					"minecraft:packed_ice=minecraft:ice",
					"immersive_weathering:cryosol=minecraft:dirt"
			), o -> o instanceof String str && str.matches("[a-z0-9_.-]+:[a-z0-9_/.-]+=[a-z0-9_.-]+:[a-z0-9_/.-]+"));
			meltProducts = b.comment(
					"\"from=to\" block ids: what a meltable target becomes when heat melts it (and salt, when saltProducts has",
					"no row), every property the two share copied by name (facing, half, slab type, wall sides, waterlogged).",
					"minecraft:water becomes air in ultra-warm dimensions or with placeWater off. Not listed: water for",
					"#minecraft:ice, else air. A row whose product is missing (mod not loaded) is skipped."
			).defineList("meltProducts", List.of(
					"immersive_weathering:snowy_stone=minecraft:stone",
					"immersive_weathering:snowy_stone_slab=minecraft:stone_slab",
					"immersive_weathering:snowy_stone_stairs=minecraft:stone_stairs",
					"immersive_weathering:snowy_stone_wall=immersive_weathering:stone_wall",
					"immersive_weathering:snowy_stone_vertical_slab=quark:stone_vertical_slab",
					"immersive_weathering:snowy_cobblestone=minecraft:cobblestone",
					"immersive_weathering:snowy_cobblestone_slab=minecraft:cobblestone_slab",
					"immersive_weathering:snowy_cobblestone_stairs=minecraft:cobblestone_stairs",
					"immersive_weathering:snowy_cobblestone_wall=minecraft:cobblestone_wall",
					"immersive_weathering:snowy_cobblestone_vertical_slab=quark:cobblestone_vertical_slab",
					"immersive_weathering:snowy_stone_bricks=minecraft:stone_bricks",
					"immersive_weathering:snowy_stone_brick_slab=minecraft:stone_brick_slab",
					"immersive_weathering:snowy_stone_brick_stairs=minecraft:stone_brick_stairs",
					"immersive_weathering:snowy_stone_brick_wall=minecraft:stone_brick_wall",
					"immersive_weathering:snowy_stone_brick_vertical_slab=quark:stone_brick_vertical_slab",
					"immersive_weathering:snowy_chiseled_stone_bricks=minecraft:chiseled_stone_bricks",
					"immersive_weathering:frosty_glass=minecraft:glass",
					"immersive_weathering:frosty_glass_pane=minecraft:glass_pane",
					"immersive_weathering:frosty_grass=minecraft:grass",
					"immersive_weathering:frosty_fern=minecraft:fern",
					"immersive_weathering:thin_ice=minecraft:water",
					"architects_palette:coarse_snow=minecraft:gravel"
			), o -> o instanceof String str && str.matches("[a-z0-9_.-]+:[a-z0-9_/.-]+=[a-z0-9_.-]+:[a-z0-9_/.-]+"));
			sluggishMeltFactor = b.comment("Chance multiplier for creativeatmosphere:melting/sluggish targets (snow bricks).")
					.defineInRange("sluggishMeltFactor", 0.25, 0.0, 1.0);
			hotMeltTickInterval = b.comment(
					"Hot places: in an ultra-warm dimension (the Nether) every target but the lava_only ones (blue ice,",
					"permafrost), and in a creativeatmosphere:melting/hot biome (arid, dry and tropical) ice, snow and frozen decor, take a",
					"melt tick this often with no source needed, rolling meltChance each time (the slow tier too). 0 = off."
			).defineInRange("hotMeltTickInterval", 20, 0, 12000);
			endContactOnly = b.comment(
					"The End: every source (salt, fire, magma, lava) melts only the blocks touching it; no reach, no magma",
					"instant zone past the touching blocks.")
					.define("endContactOnly", true);
			endNoFire = b.comment(
					"No minecraft:fire in the End: any placement of it is refused (flint and steel, fire charges, lava, End",
					"crystals, commands) and fire already there goes out on its next tick. Soul fire is not affected.")
					.define("endNoFire", true);

			b.pop(); // melting
		}
	}

	/**
	 * {@code [snow]}: snowfall and storm piling (plan_cold_sweat.md 6.2, 6.5; {@code compat.SrmSnowfall}). Server side.
	 */
	public static final class Snow {
		public final ForgeConfigSpec.BooleanValue ownSnowfall;
		public final ForgeConfigSpec.ConfigValue<List<? extends Integer>> naturalWinterOnly, naturalHalfYear,
				naturalCold, naturalFrozen;
		public final ForgeConfigSpec.IntValue noiseScale, stormPeak, stormNoise, stormMeltDelaySeconds, stormMeltTicks;
		public final ForgeConfigSpec.BooleanValue deepSnowFrost, winterThunder;
		public final ForgeConfigSpec.IntValue deepSnowFrostLayers;

		private Snow(ForgeConfigSpec.Builder b) {
			b.comment("Snowfall and snow storms (with Snow! Real Magic).").push("snow");
			ownSnowfall = b.comment(
					"true: Snow! Real Magic's weather tick is replaced by the pack's: rain on a cold column adds a layer up",
					"to the column's natural height, thunder up to the storm peak plus Snow! Real Magic's falling snow",
					"(only where it is cold enough to snow), never near magma. false: Snow! Real Magic's own tick."
			).define("ownSnowfall", true);
			b.comment("Natural snow height (plan_cold_sweat.md 6.2): ordinary snowfall builds a column up to it. Per biome as",
					"[lowest, highest] layers; inside the range it varies in a smooth noise pattern. Biomes come from",
					"Creative Atmosphere's season types; the frozen range is for the biome tag creativeatmosphere:snow_height/frozen.");
			naturalWinterOnly = intPair(b, "naturalWinterOnly", "Biomes that snow only in winter (temperate).", 1, 3);
			naturalHalfYear = intPair(b, "naturalHalfYear", "Biomes that snow half the year (cold).", 3, 6);
			naturalCold = intPair(b, "naturalCold", "Biomes that snow all year (frozen season type).", 6, 10);
			naturalFrozen = intPair(b, "naturalFrozen", "The extreme ice and snow biomes (cold mountains, ice spikes).", 12, 18);
			noiseScale = b.comment("Blocks between the noise pattern's points (natural height and storm peak).")
					.defineInRange("noiseScale", 16, 1, 512);
			stormPeak = b.comment("Thunder storms pile snow up to this many layers (32 = 4 blocks), varied by stormNoise.")
					.defineInRange("stormPeak", 32, 1, 128);
			stormNoise = b.comment("Plus or minus this many layers on stormPeak, in the noise pattern.")
					.defineInRange("stormNoise", 4, 0, 64);
			stormMeltDelaySeconds = b.comment("Snow a storm piled above the natural height starts melting this long after the",
					"storm ends, whatever the temperature (player-placed and worldgen snow is never touched).")
					.defineInRange("stormMeltDelaySeconds", 300, 0, 86400);
			stormMeltTicks = b.comment("Game ticks in which every storm column melts back to its natural height, deeper excess in bigger steps (24000 = one in-game day).")
					.defineInRange("stormMeltTicks", 24000, 20, 1_000_000);
			winterThunder = b.comment("Thunder in winter (mod-integration #128): Serene Seasons ends every thunder storm in winter",
					"(its change_weather_frequency); true keeps them, so winter storms pile snow and drop falling snow.",
					"Its other weather changes (longer rain in winter) stay.")
					.define("winterThunder", true);
			deepSnowFrost = b.comment("Deep snow frost (blockrunner #29, SN-7 to SN-9): full vanilla freezing for anyone whose feet are",
					"under the top of a pile of deepSnowFrostLayers or more. Players need warm clothing by depth (boots from depth 4,",
					"leggings 8, chestplate 12, all four 16; powder snow: boots and leggings at 1 block, all four at 2); mobs are",
					"kept warm by any one warm piece; cold-adapted mobs never freeze; pets are slowed but never hurt by it.")
					.define("deepSnowFrost", true);
			deepSnowFrostLayers = b.comment("Layers a pile needs for deep snow frost (8 = one block).")
					.defineInRange("deepSnowFrostLayers", 8, 1, 256);
			b.pop(); // snow
		}
	}

	private static ForgeConfigSpec.ConfigValue<List<? extends Integer>> intPair(ForgeConfigSpec.Builder b, String key,
			String comment, int lo, int hi) {
		return b.comment(comment).defineList(key, List.of(lo, hi), o -> o instanceof Integer i && i >= 0 && i <= 256);
	}

	/** Developer switches; all off by default. */
	public static final class Debug {
		public final ForgeConfigSpec.BooleanValue passthroughTiming;

		private Debug(ForgeConfigSpec.Builder b) {
			b.comment("Developer switches (all off by default).").push("debug");
			b.comment("Pass-through blocks ([surface.passthrough], plan_passthrough.md 7.3).").push("passthrough");
			passthroughTiming = b.comment(
					"true: time the pass-through hook and log one '[passthrough-timing]' line every 200 ticks, for",
					"the server and the client separately: hook calls, total and longest time, entity-ticks inside a",
					"pass-through block, neighbor counts, and the tick time they share. Read them with",
					"python3 tools/perf/passthrough_timing.py logs/latest.log. Read every tick, so it applies as soon",
					"as the file is reloaded (an editor that saves by replacing the file is missed by Forge's watcher:",
					"run /cdevreload elements or restart)."
			).define("timing", false);
			b.pop(); // passthrough
			b.pop(); // debug
		}
	}

	/**
	 * {@code [mixins]}: one enable key per mixin that changes vanilla with no mod to gate it
	 * ({@code compat.AtmosphereMixinSwitches}). Declared here so Forge writes them; the mixin plugin reads the file itself
	 * at start, so a change needs a restart.
	 */
	public static final class Mixins {
		public final Map<String, ForgeConfigSpec.BooleanValue> enabled = new java.util.LinkedHashMap<>();

		private Mixins(ForgeConfigSpec.Builder b) {
			b.comment("Changes to vanilla that need no other mod, one switch each (all on by default).",
					"Read at game start: restart the game after changing one.").push("mixins");
			com.SaintAlfonzo.creativeatmosphere.compat.AtmosphereMixinSwitches.MIXINS.forEach((mixin, comment) ->
					enabled.put(mixin, b.comment(comment).define(com.SaintAlfonzo.creativeatmosphere.compat.AtmosphereMixinSwitches.key(mixin), true)));
			b.pop(); // mixins
		}
	}
}
