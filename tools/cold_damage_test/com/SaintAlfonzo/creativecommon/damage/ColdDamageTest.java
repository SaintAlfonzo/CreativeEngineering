// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.damage;

import com.SaintAlfonzo.creativeatmosphere.temperature.EffectRules;
import com.google.gson.JsonParser;
import net.minecraft.SharedConstants;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.damagesource.DamageSource;

import java.io.Reader;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Stream;

/**
 * Which damage cold lowers (temperature #191): the shipped {@code cold_lowers} tag with the pack's other damage tags,
 * against every constant of vanilla's DamageSource and the message ids of the mods. Arguments: the damage_tags folders,
 * each {@code namespace=path}.
 */
public final class ColdDamageTest {
	private static final ResourceLocation COLD_LOWERS = new ResourceLocation("creativeatmosphere", "cold_lowers");
	private static final Set<String> LOWERED = Set.of("inFire", "onFire", "lava", "hotFloor", "cactus", "fall", "flyIntoWall",
			"anvil", "fallingBlock", "fallingStalactite", "stalagmite");
	private static int fails, checks;

	private static void check(String what, boolean want, boolean got) {
		checks++;
		if (want != got) {
			fails++;
			System.out.println("FAIL " + what + ": lowered " + got + ", expected " + want);
		}
	}

	private static boolean lowers(DamageTagSnapshot tags, String id, int mask, boolean magic, boolean ignoresResistance) {
		return EffectRules.coldLowers(ignoresResistance, magic, "thorns".equals(id), tags.tagsFor(id, mask).contains(COLD_LOWERS),
				(mask & bit(DamageFlag.MELEE)) != 0);
	}

	private static int bit(DamageFlag flag) {
		return 1 << flag.ordinal();
	}

	public static void main(String[] args) throws Exception {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		Map<ResourceLocation, List<DamageTagSnapshot.Raw>> raw = new TreeMap<>();
		for (String arg : args) {
			String ns = arg.substring(0, arg.indexOf('='));
			try (Stream<Path> files = Files.list(Path.of(arg.substring(arg.indexOf('=') + 1)))) {
				for (Path f : files.filter(p -> p.toString().endsWith(".json")).toList()) {
					ResourceLocation id = new ResourceLocation(ns, f.getFileName().toString().replace(".json", ""));
					try (Reader reader = Files.newBufferedReader(f)) {
						raw.put(id, List.of(DamageTagLoader.parse("test", id, JsonParser.parseReader(reader))));
					}
				}
			}
		}
		check("the tag file is there", true, raw.containsKey(COLD_LOWERS));
		DamageTagSnapshot tags = DamageTagSnapshot.build(raw, msg -> {
			fails++;
			System.out.println("FAIL " + msg);
		});

		int constants = 0;
		for (Field f : DamageSource.class.getFields()) {
			if (!Modifier.isStatic(f.getModifiers()) || f.getType() != DamageSource.class) continue;
			DamageSource s = (DamageSource) f.get(null);
			constants++;
			check(s.getMsgId(), LOWERED.contains(s.getMsgId()), lowers(tags, s.getMsgId(), DamageFlag.mask(s), s.isMagic(), s.isBypassMagic()));
		}
		check("vanilla's constants were read", true, constants >= 24);
		check("explosion", true, lowers(tags, "explosion", bit(DamageFlag.EXPLOSION), false, false));
		check("bed in the Nether", true, lowers(tags, "badRespawnPoint", bit(DamageFlag.EXPLOSION), false, false));

		int melee = bit(DamageFlag.MELEE), shot = bit(DamageFlag.PROJECTILE);
		for (String id : List.of("mob", "player", "sting", "clay_golem", "creativeflesh.slash")) check(id, true, lowers(tags, id, melee, false, false));
		check("thorns", true, lowers(tags, "thorns", melee, true, false));
		check("sonic boom", false, lowers(tags, "sonic_boom", melee, true, false));
		check("Guardian beam", false, lowers(tags, "indirectMagic", melee, true, false));
		check("Evoker fangs, Harming", false, lowers(tags, "indirectMagic", 0, true, false));
		for (String id : List.of("arrow", "trident", "thrown", "fireball", "witherSkull", "archer")) check(id, true, lowers(tags, id, shot, false, false));
		// Immersive Engineering's shots set no projectile flag, a turret's not even an attacker
		for (String id : List.of("ieRevolver_casull", "ieRevolver_silver", "ieRailgun", "ieSawblade", "create.potato_cannon"))
			check(id, true, lowers(tags, id, 0, false, false));
		for (String id : List.of("farmersdelight.stove", "endersdelight.endstone_stove", "create.fan_fire", "create.fan_lava", "ipFlarestack"))
			check(id, true, lowers(tags, id, 0, false, false));
		for (String id : List.of("ieCrushed", "ieSawmill", "ieTesla", "create.crush", "create.mechanical_saw", "barbed_wire", "everythingcopper.copper_poisoning",
				"creativeatmosphere.hypothermia", "creativeatmosphere.heatstroke", "creativeatmosphere.spicy_burn", "creativeatmosphere.void_air"))
			check(id, false, lowers(tags, id, 0, false, false));
		check("Cold Sweat's heat ignores Resistance", false, lowers(tags, "cold_sweat:hot", bit(DamageFlag.FIRE), false, true));
		System.out.println(fails == 0 ? "ALL " + checks + " OK" : fails + " FAILED of " + checks);
	}
}
