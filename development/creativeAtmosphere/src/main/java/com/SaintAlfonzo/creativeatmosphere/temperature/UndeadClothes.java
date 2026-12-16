// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature;

import com.SaintAlfonzo.creativeatmosphere.seasons.SeasonTypes;
import com.SaintAlfonzo.creativeatmosphere.temperature.TempCurves.Climate;
import net.minecraft.core.BlockPos;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Clothes on fresh zombies and skeletons, the Frostbitten and the Parched included (row temperature #97; rates in MobRules): a cosmetic hat and chest piece by
 * climate, which drop often, and now and then a clothing armor piece in an empty slot, which drops at the vanilla rate.
 * A new mob joining the world (after vanilla's own armor) is only marked and queued; it is dressed at the end of the
 * next server level tick whose chunk at its position is loaded. The join event also fires while a chunk is still being
 * promoted (worldgen mobs added at the chunk's entity post-load), and a biome or season read there asks the server
 * thread for a chunk it is loading itself: a permanent server hang (temperature #113). A mob saved
 * before its turn keeps the mark and is queued again when it loads; mobs loaded without the mark are never dressed.
 */
public final class UndeadClothes {
	private UndeadClothes() {}

	/** Persistent-data mark: joined new, not dressed yet. */
	static final String PENDING = "creativeatmosphere:dress_pending";
	/**
	 * Persistent-data mark of a mob risen from a frozen corpse (Creative Compat FrozenCorpses.RISEN): it wears only the
	 * corpse's gear, never dressed here (ruling R3 of plan_scratch_fixes_1213.md, row temperature #114).
	 */
	static final String RISEN = "creativecompat:risen_corpse";
	private static final Map<ServerLevel, List<Mob>> QUEUE = new WeakHashMap<>();

	public static void onJoin(EntityJoinLevelEvent event) {
		if (!(event.getLevel() instanceof ServerLevel level) || !(event.getEntity() instanceof Mob mob)) return;
		if (event.loadedFromDisk()) {
			if (mob.getPersistentData().getBoolean(PENDING)) queue(level, mob);
			return;
		}
		if (mob.getPersistentData().getBoolean(RISEN)) return;
		var key = ForgeRegistries.ENTITY_TYPES.getKey(mob.getType());
		if (key == null) return;
		MobParams mp = MobTemperature.params();
		if (!MobRules.undeadDresses(key.toString(), mp.frostbittenId, mp.parchedId)) return;
		if (level.dimension() != Level.OVERWORLD) return;
		mob.getPersistentData().putBoolean(PENDING, true);
		queue(level, mob);
	}

	private static void queue(ServerLevel level, Mob mob) {
		QUEUE.computeIfAbsent(level, l -> new ArrayList<>()).add(mob);
	}

	/** End of each server level tick, outside any chunk load: dress the queued mobs whose chunk is loaded. */
	public static void onLevelTick(TickEvent.LevelTickEvent event) {
		if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)) return;
		List<Mob> q = QUEUE.get(level);
		if (q == null || q.isEmpty()) return;
		List<Mob> now = new ArrayList<>(q);
		q.clear();
		for (Mob mob : now) {
			// removed or unloaded: the mark stays in its saved data and the load queues it again
			if (mob.isRemoved() || mob.level != level) continue;
			BlockPos pos = mob.blockPosition();
			if (!level.isLoaded(pos)) {
				q.add(mob);
				continue;
			}
			mob.getPersistentData().remove(PENDING);
			Holder<Biome> biome = level.getBiome(pos);
			Climate climate = WorldTemperature.climate(SeasonTypes.resolve(level, biome, pos));
			dress(mob, biome, climate);
		}
	}

	static void dress(Mob mob, Holder<Biome> biome, Climate climate) {
		if (mob.isBaby()) return; // CA-1, row temperature #119
		var r = mob.getRandom();
		boolean cold = MobRules.coldClimate(climate);
		boolean dry = climate == Climate.DRY || climate == Climate.ARID;
		boolean hot = dry || climate == Climate.TROPICAL || climate == Climate.PERMANENT_SUMMER;
		if (r.nextDouble() < MobRules.UNDEAD_HAT) {
			cosmetic(mob, EquipmentSlot.HEAD, MobRules.undeadHat(cold, dry, r.nextDouble(), r.nextDouble()));
		}
		if (r.nextDouble() < MobRules.UNDEAD_CHEST) {
			cosmetic(mob, EquipmentSlot.CHEST, MobRules.undeadChest(cold, hot, r.nextDouble(), r.nextDouble()));
		}
		String set = MobRules.biomeSet(biome.is(net.minecraftforge.common.Tags.Biomes.IS_SNOWY),
				biome.is(net.minecraft.tags.BiomeTags.IS_TAIGA), biome.is(net.minecraft.tags.BiomeTags.IS_JUNGLE), climate);
		for (String slot : new String[] {"feet", "legs", "chest", "head"}) {
			EquipmentSlot es = EquipmentSlot.byName(slot);
			if (!mob.getItemBySlot(es).isEmpty() || r.nextDouble() >= MobRules.UNDEAD_ARMOR) continue;
			String id;
			if (set != null && MobRules.setHas(set, slot) && r.nextDouble() < MobRules.BIOME_SET_SHARE) {
				id = "wardrobe:" + set + "_" + MobRules.piece(slot);
			} else if (cold) {
				id = MobRules.coldPick(set, slot, r.nextDouble(), r.nextDouble());
			} else {
				id = "leather";
			}
			ItemStack st = "leather".equals(id) ? item("minecraft:leather_" + MobRules.piece(slot)) : item(id);
			if (st.isEmpty()) continue;
			if (st.getItem() instanceof net.minecraft.world.item.DyeableLeatherItem) {
				int rgb = MobRules.villagerColor(slot, false, r.nextDouble(), r.nextDouble(), r.nextDouble(), r.nextDouble(),
						r.nextDouble());
				if (rgb >= 0) st.getOrCreateTagElement("display").putInt("color", rgb);
			}
			mob.setItemSlot(es, st);
		}
	}

	private static void cosmetic(Mob mob, EquipmentSlot slot, String id) {
		if (!mob.getItemBySlot(slot).isEmpty()) return;
		var r = mob.getRandom();
		if (id.equals(MobRules.ANY_FLOWER_CROWN)) id = MobRules.FLOWER_CROWNS[r.nextInt(MobRules.FLOWER_CROWNS.length)];
		ItemStack st = item(id);
		if (st.isEmpty()) return;
		mob.setItemSlot(slot, st);
		mob.setDropChance(slot, (float) MobRules.UNDEAD_COSMETIC_DROP);
	}

	private static ItemStack item(String id) {
		var it = ForgeRegistries.ITEMS.getValue(new ResourceLocation(id));
		return it == null || it == Items.AIR ? ItemStack.EMPTY : new ItemStack(it);
	}
}
