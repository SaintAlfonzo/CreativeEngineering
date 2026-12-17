// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeflesh.incubator;

import com.SaintAlfonzo.creativeflesh.CFConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongArrayTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.saveddata.SavedData;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * The incubators of one level (FTH plan 5.1, 5.2, 5.11): per incubator its UUID, position, size, LF, LF spent, subs,
 * claimed chunks and spawned mobs (UUID -> LF paid). Saved as {@code data/creativeflesh_incubators.dat} of the level, so
 * an incubator in an unloaded chunk keeps its claim and tank. The chunk -> claimer and mob -> spawner maps are built
 * from it on load.
 *
 * <p>Only mains hold LF; a sub spends and refunds through its main. Claims never overlap: a new main takes only the free
 * chunks of its square, and an incubator that appears in a claimed chunk becomes a sub of that chunk's claimer.
 */
public final class IncubatorData extends SavedData {

	public static final String NAME = "creativeflesh_incubators";

	/** One incubator. {@code main == null} means it is a main. */
	public static final class Incubator {
		public final UUID id;
		public BlockPos pos;
		public boolean big;
		public long order;
		public double lf;
		public double spent;
		@Nullable public UUID main;
		public final List<UUID> subs = new ArrayList<>();
		public final List<Long> claim = new ArrayList<>();
		public final Map<UUID, Double> spawned = new LinkedHashMap<>();
		/** Where this main last noticed a player ({@link Awareness}), when, and how many players' messages that made. */
		@Nullable public BlockPos spot;
		public long spotTime;
		public int messages;

		Incubator(UUID id, BlockPos pos, boolean big, long order) {
			this.id = id;
			this.pos = pos;
			this.big = big;
			this.order = order;
		}

		public boolean isMain() {
			return main == null;
		}
	}

	private final Map<UUID, Incubator> incubators = new LinkedHashMap<>();
	private final Map<Long, UUID> claims = new HashMap<>();
	private final Map<UUID, UUID> spawnedBy = new HashMap<>();
	/** Player -> the different flesh blocks counted so far ({@link Awareness}). */
	private final Map<UUID, Set<Long>> touched = new HashMap<>();
	private long nextOrder;

	public static IncubatorData get(ServerLevel level) {
		return level.getDataStorage().computeIfAbsent(IncubatorData::load, IncubatorData::new, NAME);
	}

	public List<Incubator> all() {
		return new ArrayList<>(incubators.values());
	}

	public boolean isEmpty() {
		return incubators.isEmpty();
	}

	@Nullable
	public Incubator byId(UUID id) {
		return incubators.get(id);
	}

	/** The main whose claim holds this position, or null. */
	@Nullable
	public Incubator claimerAt(BlockPos pos) {
		UUID id = claims.get(ChunkPos.asLong(pos.getX() >> 4, pos.getZ() >> 4));
		return id == null ? null : incubators.get(id);
	}

	/** The main an incubator draws on (itself for a main). */
	@Nullable
	public Incubator mainOf(Incubator inc) {
		return inc.isMain() ? inc : incubators.get(inc.main);
	}

	// ---- registration, removal, promotion --------------------------------------------------------------------------

	/** A known incubator moves to {@code pos}; an unknown one becomes a sub of the chunk's claimer or a new main. */
	public Incubator register(UUID id, BlockPos pos, boolean big) {
		Incubator known = incubators.get(id);
		if (known != null) {
			if (!known.pos.equals(pos) || known.big != big) {
				known.pos = pos;
				known.big = big;
				setDirty();
			}
			return known;
		}
		Incubator inc = new Incubator(id, pos, big, nextOrder++);
		incubators.put(id, inc);
		attach(inc);
		setDirty();
		return inc;
	}

	/** Sub of the claimer of its chunk, or a main claiming the free chunks of its square. */
	private void attach(Incubator inc) {
		Incubator claimer = claimerAt(inc.pos);
		if (claimer != null && claimer != inc) {
			inc.main = claimer.id;
			claimer.subs.add(inc.id);
			inc.lf = 0;
		} else {
			inc.main = null;
			claim(inc);
		}
	}

	private void claim(Incubator main) {
		int r = main.big ? CFConfig.INCUBATORS.bigClaimRadius.get() : CFConfig.INCUBATORS.smallClaimRadius.get();
		int cx = main.pos.getX() >> 4;
		int cz = main.pos.getZ() >> 4;
		for (int dx = -r; dx <= r; dx++) {
			for (int dz = -r; dz <= r; dz++) {
				long c = ChunkPos.asLong(cx + dx, cz + dz);
				if (!claims.containsKey(c)) {
					claims.put(c, main.id);
					main.claim.add(c);
				}
			}
		}
	}

	private void release(Incubator main) {
		for (long c : main.claim) claims.remove(c, main.id);
		main.claim.clear();
	}

	/**
	 * Removes a dead incubator (5.2). A sub leaves its main's list; a main's oldest sub becomes the new main (its own
	 * size's claim, the old LF when {@code inheritTank}), the other subs re-defer to whoever claims their chunk or become
	 * mains. Mobs it spawned stay, without a spawner (no refund).
	 */
	public void remove(UUID id) {
		Incubator inc = incubators.remove(id);
		if (inc == null) return;
		for (UUID mob : inc.spawned.keySet()) spawnedBy.remove(mob);
		if (!inc.isMain()) {
			Incubator main = incubators.get(inc.main);
			if (main != null) main.subs.remove(id);
			setDirty();
			return;
		}
		release(inc);
		List<Incubator> heirs = new ArrayList<>();
		for (UUID s : inc.subs) {
			Incubator sub = incubators.get(s);
			if (sub != null) heirs.add(sub);
		}
		if (!heirs.isEmpty()) {
			Incubator heir = heirs.get(0);
			heir.main = null;
			claim(heir);
			heir.spent = inc.spent;
			inheritSpot(heir, inc);
			heir.lf = CFConfig.INCUBATORS.inheritTank.get() ? inc.lf : 0;
			for (int i = 1; i < heirs.size(); i++) {
				heirs.get(i).main = null;
				attach(heirs.get(i));
			}
			heir.lf = Math.min(heir.lf, capacity(heir));
		}
		setDirty();
	}

	/**
	 * Promotion (5.8): the new Big Incubator {@code id} becomes the main in {@code old}'s place, its claim grows to the
	 * big radius, its tank starts with old's LF minus {@code cost}; old becomes its first sub, old's subs follow.
	 */
	public Incubator promote(Incubator old, UUID id, BlockPos pos, double cost) {
		Incubator big = new Incubator(id, pos, true, nextOrder++);
		incubators.put(id, big);
		release(old);
		claim(big);
		big.lf = Math.max(0, old.lf - cost);
		big.spent = old.spent + cost;
		inheritSpot(big, old);
		old.lf = 0;
		old.main = id;
		big.subs.add(old.id);
		for (UUID s : old.subs) {
			Incubator sub = incubators.get(s);
			if (sub == null) continue;
			sub.main = id;
			big.subs.add(s);
		}
		old.subs.clear();
		big.lf = Math.min(big.lf, capacity(big));
		setDirty();
		return big;
	}

	// ---- tank, gain, cap (5.3) -------------------------------------------------------------------------------------

	/** The subs that add capacity, gain and cap: the first {@code maxCapacitySubs} in join order. */
	public List<Incubator> countedSubs(Incubator main) {
		CFConfig.Incubators cfg = CFConfig.INCUBATORS;
		int max = main.big ? cfg.bigMaxCapacitySubs.get() : cfg.smallMaxCapacitySubs.get();
		List<Incubator> out = new ArrayList<>();
		for (UUID s : main.subs) {
			if (out.size() >= max) break;
			Incubator sub = incubators.get(s);
			if (sub != null) out.add(sub);
		}
		return out;
	}

	public double capacity(Incubator main) {
		CFConfig.Incubators cfg = CFConfig.INCUBATORS;
		double cap = main.big ? cfg.bigCapacity.get() : cfg.smallCapacity.get();
		for (Incubator sub : countedSubs(main)) cap += sub.big ? cfg.bigSubCapacity.get() : cfg.smallSubCapacity.get();
		return cap;
	}

	public double gainPerMinute(Incubator main) {
		CFConfig.Incubators cfg = CFConfig.INCUBATORS;
		return (main.big ? cfg.bigGain.get() : cfg.smallGain.get()) + countedSubs(main).size() * cfg.subGain.get();
	}

	public int spawnCap(Incubator main) {
		CFConfig.Incubators cfg = CFConfig.INCUBATORS;
		return (main.big ? cfg.bigSpawnCap.get() : cfg.smallSpawnCap.get()) + countedSubs(main).size() * cfg.subSpawnCap.get();
	}

	/** Alive mobs the main and its subs spawned. */
	public int aliveSpawned(Incubator main) {
		int n = main.spawned.size();
		for (UUID s : main.subs) {
			Incubator sub = incubators.get(s);
			if (sub != null) n += sub.spawned.size();
		}
		return n;
	}

	/** Adds LF to a main's tank, capped at its capacity (overflow lost). */
	public void addLf(Incubator main, double amount) {
		if (amount <= 0) return;
		double before = main.lf;
		main.lf = Math.min(capacity(main), main.lf + amount);
		if (main.lf != before) setDirty();
	}

	/** Takes LF from a main's tank for a spawn or a promotion; false (nothing taken) when it has too little. */
	public boolean spend(Incubator main, double amount) {
		if (main.lf < amount) return false;
		main.lf -= amount;
		main.spent += amount;
		setDirty();
		return true;
	}

	public void recordSpawn(Incubator spawner, UUID mob, double cost) {
		spawner.spawned.put(mob, cost);
		spawnedBy.put(mob, spawner.id);
		setDirty();
	}

	/** The spawner of a mob that is gone and the LF it paid, or null; the record is dropped either way. */
	@Nullable
	public Map.Entry<Incubator, Double> forgetSpawn(UUID mob) {
		UUID by = spawnedBy.remove(mob);
		if (by == null) return null;
		Incubator inc = incubators.get(by);
		if (inc == null) return null;
		Double cost = inc.spawned.remove(mob);
		setDirty();
		return cost == null ? null : Map.entry(inc, cost);
	}

	// ---- awareness (mod-integration #200) --------------------------------------------------------------------------

	/** Counts a flesh block a player broke or stepped on; true when that was the {@code needed}th different one. */
	boolean touch(UUID player, long block, int needed) {
		Set<Long> blocks = touched.computeIfAbsent(player, p -> new LinkedHashSet<>());
		int before = blocks.size();
		boolean enough = AwarenessRules.touch(blocks, block, needed);
		if (blocks.size() != before) setDirty();
		return enough;
	}

	void remember(Incubator main, BlockPos spot, long time, boolean told) {
		main.spot = spot.immutable();
		main.spotTime = time;
		if (told) main.messages++;
		setDirty();
	}

	private static void inheritSpot(Incubator heir, Incubator old) {
		heir.spot = old.spot;
		heir.spotTime = old.spotTime;
		heir.messages = old.messages;
	}

	// ---- save, load ------------------------------------------------------------------------------------------------

	@Override
	public CompoundTag save(CompoundTag tag) {
		ListTag list = new ListTag();
		for (Incubator inc : incubators.values()) {
			CompoundTag t = new CompoundTag();
			t.putUUID("Id", inc.id);
			t.put("Pos", NbtUtils.writeBlockPos(inc.pos));
			t.putBoolean("Big", inc.big);
			t.putLong("Order", inc.order);
			t.putDouble("LF", inc.lf);
			t.putDouble("Spent", inc.spent);
			if (inc.main != null) t.putUUID("Main", inc.main);
			ListTag subs = new ListTag();
			for (UUID s : inc.subs) subs.add(NbtUtils.createUUID(s));
			t.put("Subs", subs);
			t.put("Claim", new LongArrayTag(inc.claim));
			ListTag spawned = new ListTag();
			for (Map.Entry<UUID, Double> e : inc.spawned.entrySet()) {
				CompoundTag m = new CompoundTag();
				m.putUUID("Id", e.getKey());
				m.putDouble("Cost", e.getValue());
				spawned.add(m);
			}
			t.put("Spawned", spawned);
			if (inc.spot != null) {
				t.put("Spot", NbtUtils.writeBlockPos(inc.spot));
				t.putLong("SpotTime", inc.spotTime);
				t.putInt("Messages", inc.messages);
			}
			list.add(t);
		}
		tag.put("Incubators", list);
		ListTag players = new ListTag();
		for (Map.Entry<UUID, Set<Long>> e : touched.entrySet()) {
			if (e.getValue().isEmpty()) continue;
			CompoundTag t = new CompoundTag();
			t.putUUID("Id", e.getKey());
			t.put("Blocks", new LongArrayTag(new ArrayList<>(e.getValue())));
			players.add(t);
		}
		tag.put("Touched", players);
		tag.putLong("NextOrder", nextOrder);
		return tag;
	}

	public static IncubatorData load(CompoundTag tag) {
		IncubatorData data = new IncubatorData();
		data.nextOrder = tag.getLong("NextOrder");
		for (Tag raw : tag.getList("Incubators", Tag.TAG_COMPOUND)) {
			CompoundTag t = (CompoundTag) raw;
			Incubator inc = new Incubator(t.getUUID("Id"), NbtUtils.readBlockPos(t.getCompound("Pos")), t.getBoolean("Big"),
					t.getLong("Order"));
			inc.lf = t.getDouble("LF");
			inc.spent = t.getDouble("Spent");
			if (t.hasUUID("Main")) inc.main = t.getUUID("Main");
			for (Tag s : t.getList("Subs", Tag.TAG_INT_ARRAY)) inc.subs.add(NbtUtils.loadUUID(s));
			for (long c : t.getLongArray("Claim")) inc.claim.add(c);
			for (Tag raw2 : t.getList("Spawned", Tag.TAG_COMPOUND)) {
				CompoundTag m = (CompoundTag) raw2;
				inc.spawned.put(m.getUUID("Id"), m.getDouble("Cost"));
			}
			if (t.contains("Spot", Tag.TAG_COMPOUND)) {
				inc.spot = NbtUtils.readBlockPos(t.getCompound("Spot"));
				inc.spotTime = t.getLong("SpotTime");
				inc.messages = t.getInt("Messages");
			}
			data.incubators.put(inc.id, inc);
			data.nextOrder = Math.max(data.nextOrder, inc.order + 1);
		}
		for (Tag raw : tag.getList("Touched", Tag.TAG_COMPOUND)) {
			CompoundTag t = (CompoundTag) raw;
			Set<Long> blocks = data.touched.computeIfAbsent(t.getUUID("Id"), p -> new LinkedHashSet<>());
			for (long b : t.getLongArray("Blocks")) blocks.add(b);
		}
		for (Incubator inc : data.incubators.values()) {
			for (long c : inc.claim) data.claims.putIfAbsent(c, inc.id);
			for (UUID mob : inc.spawned.keySet()) data.spawnedBy.put(mob, inc.id);
		}
		return data;
	}
}
