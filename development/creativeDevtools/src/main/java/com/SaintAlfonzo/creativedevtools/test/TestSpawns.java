package com.SaintAlfonzo.creativedevtools.test;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * {@code /cdevtest natspawn X Z CATEGORY [calls=1000] [keep] [dim=]}: runs vanilla's own natural spawner
 * ({@code NaturalSpawner.spawnCategoryForChunk}, the call {@code ServerChunkCache.tickChunks} makes) CALLS times on the
 * loaded chunk holding X Z, without the mob cap: the category's mob cap and the spawn-state energy check are left out,
 * everything else (biome spawn list, spawn rules, Forge CheckSpawn and SpecialSpawn, the player and world spawn
 * distances, the shared SpawnGroupData of a pack through {@code Mob.finalizeSpawn}) is the real path. A player or bot
 * must stand 24 to 128 blocks from the spawn positions, and vanilla refuses every position within 24 blocks of the
 * world spawn point ({@code spawn_dist} on the summary line; r1130pubr3: an ocean at spawn gave 64 mobs in 50000 calls). Spawned mobs are discarded after each
 * call unless {@code keep}. Prints one line per entity type ({@code type n baby pct first first_baby}, {@link SpawnTally}), then
 * {@code calls mobs chunk category biome nearest_player spawn_dist ms}. Added for r1130pub SQ-PSM-09 (baby squid, glow squid and
 * dolphin share from natural spawns: the water mob caps of 5 never let 60 gather in a world).
 */
final class TestSpawns {

	private TestSpawns() {
	}

	static void register() {
		TestCommand.add("natspawn", TestSpawns::natspawn, "keep");
	}

	static MobCategory category(String name) {
		for (MobCategory m : MobCategory.values()) if (m.getName().equals(name)) return m;
		StringBuilder known = new StringBuilder();
		for (MobCategory m : MobCategory.values()) known.append(known.length() == 0 ? "" : ",").append(m.getName());
		throw new TestArgs.Bad("unknown category " + name + " (" + known + ")");
	}

	private static void natspawn(TestCtx c) {
		ServerLevel level = c.level();
		int x = c.args.integer("x"), z = c.args.integer("z");
		MobCategory category = category(c.args.word("category"));
		c.args.end();
		c.args.checkOpts("dim", "calls", "keep");
		int calls = c.args.optInt("calls", 1000, 1, 50000);
		boolean keep = c.args.flag("keep");
		LevelChunk chunk = level.getChunkSource().getChunkNow(x >> 4, z >> 4);
		if (chunk == null) throw new TestArgs.Bad("unloaded chunk " + (x >> 4) + "," + (z >> 4) + " (forceload add first)");

		BlockPos center = chunk.getPos().getMiddleBlockPosition(chunk.getHeight(Heightmap.Types.WORLD_SURFACE, 8, 8));
		Player near = level.getNearestPlayer(center.getX() + 0.5, center.getY(), center.getZ() + 0.5, -1.0, false);
		SpawnTally tally = new SpawnTally();
		List<Mob> made = new ArrayList<>();
		long t0 = System.nanoTime();
		for (int i = 0; i < calls; i++) {
			made.clear();
			NaturalSpawner.spawnCategoryForChunk(category, level, chunk, (type, pos, ch) -> true, (mob, ch) -> made.add(mob));
			for (int k = 0; k < made.size(); k++) {
				Mob m = made.get(k);
				tally.add(String.valueOf(ForgeRegistries.ENTITY_TYPES.getKey(m.getType())), m.isBaby(), k == 0);
				if (!keep) m.discard();
			}
		}
		long ms = (System.nanoTime() - t0) / 1_000_000L;
		for (Map.Entry<String, SpawnTally.Row> e : tally.rows().entrySet()) {
			SpawnTally.Row r = e.getValue();
			c.emit(c.line().kv("type", e.getKey()).kv("n", r.n).kv("baby", r.baby).kv("pct", r.pct())
					.kv("first", r.first).kv("first_baby", r.firstBaby));
		}
		c.emit(c.line().kv("calls", calls).kv("mobs", tally.mobs())
				.kv("chunk", chunk.getPos().x + "," + chunk.getPos().z).kv("category", category.getName())
				.kv("biome", level.getBiome(center).unwrapKey().map(k -> k.location().toString()).orElse("?"))
				.kv("nearest_player", near == null ? "none" : String.valueOf(Math.round(Math.sqrt(near.distanceToSqr(center.getX(), center.getY(), center.getZ())))))
				.kv("spawn_dist", Math.round(Math.sqrt(level.getSharedSpawnPos().distSqr(center))))
				.kv("ms", ms));
	}
}
