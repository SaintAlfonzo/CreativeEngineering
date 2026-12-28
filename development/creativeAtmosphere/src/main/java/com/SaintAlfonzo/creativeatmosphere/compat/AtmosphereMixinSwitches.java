// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.compat;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The {@code [mixins]} table of creativeatmosphere-common.toml: one enable key, default on, for each mixin that changes
 * vanilla behavior with no third-party mod to gate it (publish_readiness.md PR-CP-04; owner ruling P3). These keys were
 * in creativecompat-common.toml until the mixins moved here (creative-split #1); same names and comments.
 * Read twice: {@link AtmosphereMixinPlugin} parses the file as text at mixin time (before Forge loads any config) and
 * skips a mixin whose key is false; {@code AtmosphereConfig} declares the same keys so Forge writes them with their
 * comments. A change applies on the next game start. Plain Java only: the plugin loads this class before the game does.
 */
public final class AtmosphereMixinSwitches {

	/** Mixin simple name -> what it does (the key's comment). Order is the file's order. */
	public static final Map<String, String> MIXINS = new LinkedHashMap<>();

	static {
		put("BoatIceFrictionMixin", "Boat-only block friction ([boat_friction]).");
		put("FrozenMobGripMixin", "Frozen mobs do not slip on ice.");
		put("InsideBlocksMixin", "Pass-through blocks: each entity's pass-through state and the movement hook "
				+ "([surface.passthrough]). Off: entities walk through as vanilla.");
		put("BlockStatePassMixin", "Pass-through blocks: the tier cached on each block state (off: looked up each time).");
		put("SnowLayerPassMixin", "Snow layers can be walked through.");
		put("SnowLayerFallMixin", "Snow and salt layers fall like sand.");
		put("SnowLayerReplaceMixin", "A placed block replaces snow layers up to [surface] replaceMaxLayers deep.");
		put("LeafPilePathMixin", "Mobs do not path through deep leaf piles.");
		put("LayerJumpMixin", "Weaker jumps inside deep snow and leaf layers.");
		put("SnowMobMixin", "Mobs sunk in snow layers climb out when they walk into a block.");
		put("MobLayerHopMixin", "Mobs walking sunk in snow layers do not hop.");
		put("SnowPathMixin", "Path searches of mobs sunk in snow layers start from the layer.");
		put("LevelChunkPassMixin", "Pass-through neighbor counts stored in chunks (off: counted each time).");
		put("MakeStuckInBlockMixin", "Pass-through blocks set their own slowdown instead of the cobweb one.");
		put("SnowFallDamageMixin", "Deep snow: a fall into a snow pile hurts less the deeper it sinks, none from 1 block.");
		put("PowderSnowWalkMixin", "Warm footwear walks on powder snow and catches at half blocks after a crouch.");
		put("CameraSnowFogMixin", "Eyes under a snow pile see the powder snow view (client).");
		put("EntityPassMixin", "Pass-through state saved with entities; items stuck in webs picked up on touch.");
		put("LivingClimbMixin", "Climbing and hanging in surrounded webs.");
		put("ArrowPassMixin", "Arrows hang in pass-through webs and despawn on their own timer.");
		put("FireworkPassMixin", "Fireworks slowed in webs.");
		put("ProjectilePassMixin", "Projectiles in surrounded webs hit the web block.");
		put("FallingBlockWaterSplashMixin", "Falling blocks splash when they enter water (client).");
		put("EntitySinkRenderMixin", "Entities standing on sinking blocks drawn lower (client).");
		put("CameraSinkMixin", "The camera lowered on sinking blocks (client).");
		put("PassFovMixin", "Field of view ignores block walking speeds (client).");
		put("MeltingBlockStateMixin", "Melting: salt, fire and lava melt ice and snow ([melting]).");
		put("BiomeMeltMixin", "Melting: no snow or ice forms near magma ([melting]).");
		put("VanillaLightMeltMixin", "Melting: vanilla light melting of ice and snow follows [melting] vanillaLightMelting.");
		put("EndFireMixin", "No ordinary fire in the End ([melting] endNoFire).");
		put("ChunkGeneratorSurfaceMixin", "Temperature: each new chunk saves its surface height before features "
				+ "generate (off: worked out on first use, trees and builds included).");
		put("NoSprintMixin", "Temperature: no sprinting at freezing and burning body temperature.");
		put("FrozenHeartsMixin", "Temperature: frozen hearts at freezing body temperature (client).");
		put("SoulFireOverlayMixin", "Temperature: a lowered soul fire overlay while standing in soul fire (client).");
		put("DeepSnowFrostMixin", "Deep snow frost: vanilla freezing in 8+ layer snow piles, warm clothing needed by depth "
				+ "([snow] deepSnowFrost).");
		put("MobJumpMixin", "Temperature: slime and magma cube jump height by temperature ([temperature.mobs]).");
		put("CreeperKnockbackMixin", "Temperature: creeper explosion knockback by the creeper's temperature ([temperature.mobs]).");
		put("SkeletonAimMixin", "Temperature: cold skeletons aim worse ([temperature.mobs]).");
		put("WaterFreezeBlockStateMixin", "Water freezing: ice touching water thaws above its edge ([temperature.freezing]).");
		put("WaterRandomTickMixin", "Water freezing: water sources random tick and freeze below their edge ([temperature.freezing]).");
		put("ItemEntityRestMixin", "Loot piles: dropped items remember their last checks ([perf.loot_piles] restingChecks, "
				+ "restingFluids, cachedRules).");
		put("ServerLevelItemCollisionMixin", "Loot piles: dropped items look only for entities that can stop them "
				+ "([perf.loot_piles] collidableOnly).");
		put("FrozenOceanPatchMixin", "Water freezing: frozen ocean warm patches freeze slowly ([temperature.freezing]).");
	}

	private AtmosphereMixinSwitches() {}

	private static void put(String mixin, String comment) {
		MIXINS.put(mixin, comment);
	}

	/** The toml key of a mixin: its simple name without {@code Mixin}, first letter lower case. */
	public static String key(String mixin) {
		String base = mixin.endsWith("Mixin") ? mixin.substring(0, mixin.length() - 5) : mixin;
		return Character.toLowerCase(base.charAt(0)) + base.substring(1);
	}

	/**
	 * The mixins whose key is {@code false} in the {@code [mixins]} table of {@code file}; empty when the file or the
	 * table is missing (first start: every key is on). A minimal reader: {@code key = true|false} lines only.
	 */
	public static Set<String> off(Path file) {
		Set<String> off = new HashSet<>();
		List<String> lines;
		try {
			if (!Files.isRegularFile(file)) return off;
			lines = Files.readAllLines(file, StandardCharsets.UTF_8);
		} catch (IOException e) {
			return off;
		}
		Map<String, String> byKey = new LinkedHashMap<>();
		MIXINS.keySet().forEach(m -> byKey.put(key(m), m));
		boolean in = false;
		for (String raw : lines) {
			String line = raw.strip();
			if (line.startsWith("[")) {
				in = line.equals("[mixins]");
				continue;
			}
			if (!in || line.isEmpty() || line.startsWith("#")) continue;
			int eq = line.indexOf('=');
			if (eq < 0) continue;
			String k = line.substring(0, eq).strip();
			String v = line.substring(eq + 1).strip();
			int hash = v.indexOf('#');
			if (hash >= 0) v = v.substring(0, hash).strip();
			String mixin = byKey.get(k);
			if (mixin != null && v.equals("false")) off.add(mixin);
		}
		return off;
	}
}
