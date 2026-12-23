package com.SaintAlfonzo.creativedevtools.test;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * {@code /cdevtest natspawn X Z CATEGORY [calls=1000] [keep] [y=A..B] [list=TYPE,..|all] [nbt=KEY] [dim=]}: runs vanilla's own natural spawner
 * ({@code NaturalSpawner.spawnCategoryForChunk}, the call {@code ServerChunkCache.tickChunks} makes) CALLS times on the
 * loaded chunk holding X Z, without the mob cap: the category's mob cap and the spawn-state energy check are left out,
 * everything else (biome spawn list, spawn rules, Forge CheckSpawn and SpecialSpawn, the player and world spawn
 * distances, the shared SpawnGroupData of a pack through {@code Mob.finalizeSpawn}) is the real path. A player or bot
 * must stand 24 to 128 blocks from the spawn positions, and vanilla refuses every position within 24 blocks of the
 * world spawn point ({@code spawn_dist} on the summary line; r1130pubr3: an ocean at spawn gave 64 mobs in 50000 calls). Spawned mobs are discarded after each
 * call unless {@code keep}. Prints one line per entity type ({@code type n baby pct first first_baby}, {@link SpawnTally}), then
 * {@code calls mobs chunk category biome nearest_player spawn_dist ms}. Added for r1130pub SQ-PSM-09 (baby squid, glow squid and
 * dolphin share from natural spawns: the water mob caps of 5 never let 60 gather in a world).
 *
 * Counted is what joined the level ({@code EntityJoinLevelEvent}), not the mob the spawner made: a swap at the add call
 * (cows that become mooblooms) leaves the spawner's callback with the cow it threw away, and that one must not
 * count (MB-97). {@code replaced} and {@code refused} on the summary line count swapped and refused mobs.
 * {@code y=A..B} draws the start positions from those layers instead of the whole column (caves, islands);
 * {@code list=} prints each such mob ({@code mob pos biome on was}, up to 200), with one of its NBT values ({@code nbt=}).
 */
final class TestSpawns {

	private TestSpawns() {
	}

	static void register() {
		TestCommand.add("natspawn", TestSpawns::natspawn, "keep");
		MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, false, EntityJoinLevelEvent.class, TestSpawns::onJoin);
	}

	/** What joined the level since the spawner's last mob, null outside a natspawn call. */
	private static List<Mob> joined;

	private static void onJoin(EntityJoinLevelEvent event) {
		if (joined != null && !event.getLevel().isClientSide() && event.getEntity() instanceof Mob m) joined.add(m);
	}

	/** The mob that entered the world for {@code asked}: itself, or the one a spawn swap put in its place; null when refused. */
	private static Mob arrived(Mob asked) {
		Mob other = null;
		for (Mob m : joined) {
			if (m == asked) return asked;
			if (other == null && !m.isPassenger()) other = m;
		}
		return other;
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
		c.args.checkOpts("dim", "calls", "keep", "y", "list", "nbt");
		int calls = c.args.optInt("calls", 1000, 1, 50000);
		boolean keep = c.args.flag("keep");
		int[] y = c.args.has("y") ? GroundJudge.range("y", c.args.opt("y", "")) : null;
		if (y != null && (y[0] <= level.getMinBuildHeight() || y[1] >= level.getMaxBuildHeight())) throw new TestArgs.Bad("y outside the level");
		Set<String> list = c.args.has("list") ? new HashSet<>(GroundJudge.list(c.args.opt("list", ""))) : Set.of();
		String nbtKey = c.args.opt("nbt", null);
		LevelChunk chunk = level.getChunkSource().getChunkNow(x >> 4, z >> 4);
		if (chunk == null) throw new TestArgs.Bad("unloaded chunk " + (x >> 4) + "," + (z >> 4) + " (forceload add first)");

		BlockPos center = chunk.getPos().getMiddleBlockPosition(chunk.getHeight(Heightmap.Types.WORLD_SURFACE, 8, 8));
		if (y != null) center = center.atY((y[0] + y[1]) / 2);
		Player near = level.getNearestPlayer(center.getX() + 0.5, center.getY(), center.getZ() + 0.5, -1.0, false);
		SpawnTally tally = new SpawnTally();
		int[] made = {0}, replaced = {0}, refused = {0}, listed = {0};
		long t0 = System.nanoTime();
		try {
			for (int i = 0; i < calls; i++) {
				made[0] = 0;
				joined = new ArrayList<>();
				List<Mob> drop = new ArrayList<>();
				// the callback hands over the mob the spawner made, not what a swap (mooblooms) added in its place
				NaturalSpawner.AfterSpawnCallback after = (mob, ch) -> {
					Mob got = arrived(mob);
					if (got == null) refused[0]++;
					else {
						if (got != mob) replaced[0]++;
						String type = String.valueOf(ForgeRegistries.ENTITY_TYPES.getKey(got.getType()));
						tally.add(type, got.isBaby(), made[0]++ == 0);
						if ((list.contains(type) || list.contains("all")) && listed[0]++ < MAX_LIST) c.emit(mobLine(c, level, type, got, got == mob ? null : mob, nbtKey));
					}
					if (!keep) drop.addAll(joined);
					joined.clear();
				};
				if (y == null) {
					NaturalSpawner.spawnCategoryForChunk(category, level, chunk, (type, pos, ch) -> true, after);
				} else {
					BlockPos at = new BlockPos(chunk.getPos().getMinBlockX() + level.random.nextInt(16), Mth.randomBetweenInclusive(level.random, y[0], y[1]),
							chunk.getPos().getMinBlockZ() + level.random.nextInt(16));
					NaturalSpawner.spawnCategoryForPosition(category, level, chunk, at, (type, pos, ch) -> true, after);
				}
				for (Mob m : drop) m.discard();
			}
		} finally {
			joined = null;
		}
		long ms = (System.nanoTime() - t0) / 1_000_000L;
		for (Map.Entry<String, SpawnTally.Row> e : tally.rows().entrySet()) {
			SpawnTally.Row r = e.getValue();
			c.emit(c.line().kv("type", e.getKey()).kv("n", r.n).kv("baby", r.baby).kv("pct", r.pct())
					.kv("first", r.first).kv("first_baby", r.firstBaby));
		}
		c.emit(c.line().kv("calls", calls).kv("mobs", tally.mobs())
				.kv("chunk", chunk.getPos().x + "," + chunk.getPos().z).kv("category", category.getName())
				.kv("biome", TestSpots.biomeId(level.getBiome(center)))
				.kv("nearest_player", near == null ? "none" : String.valueOf(Math.round(Math.sqrt(near.distanceToSqr(center.getX(), center.getY(), center.getZ())))))
				.kv("spawn_dist", Math.round(Math.sqrt(level.getSharedSpawnPos().distSqr(center))))
				.kv("ms", ms).kv("replaced", replaced[0]).kv("refused", refused[0]).kv("listed", Math.min(listed[0], MAX_LIST)));
	}

	private static final int MAX_LIST = 200;

	/** One listed mob: where it stands, the biome and block under it, and the type it replaced ("-": none). */
	private static TestLine mobLine(TestCtx c, ServerLevel level, String type, Mob got, Mob asked, String nbtKey) {
		BlockPos at = got.blockPosition();
		TestLine l = c.line().kv("mob", type).kv("pos", at.getX() + "," + at.getY() + "," + at.getZ())
				.kv("biome", TestSpots.biomeId(level.getBiome(at))).kv("on", TestWorld.blockId(level.getBlockState(at.below())))
				.kv("was", asked == null ? "-" : String.valueOf(ForgeRegistries.ENTITY_TYPES.getKey(asked.getType())));
		if (nbtKey != null) {
			var v = got.saveWithoutId(new CompoundTag()).get(nbtKey);
			l.kv("nbt", v == null ? "-" : v.getAsString());
		}
		return l;
	}
}
