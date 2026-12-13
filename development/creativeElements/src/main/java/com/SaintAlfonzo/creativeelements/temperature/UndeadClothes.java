// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeelements.temperature;

import com.SaintAlfonzo.creativecalendar.seasons.SeasonTypes;
import com.SaintAlfonzo.creativeelements.temperature.TempCurves.Climate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Clothes on fresh zombies and skeletons, the Frostbitten and the Parched included (row temperature #97; rates in MobRules): a cosmetic hat and chest piece by
 * climate, which drop often, and now and then a clothing armor piece in an empty slot, which drops at the vanilla rate.
 * Runs when a new mob joins the world (after vanilla's own armor), never for mobs loaded from a save.
 */
public final class UndeadClothes {
	private UndeadClothes() {}

	public static void onJoin(EntityJoinLevelEvent event) {
		if (event.loadedFromDisk() || event.getLevel().isClientSide() || !(event.getEntity() instanceof Mob mob)) return;
		var key = ForgeRegistries.ENTITY_TYPES.getKey(mob.getType());
		if (key == null) return;
		MobParams mp = MobTemperature.params();
		if (!MobRules.undeadDresses(key.toString(), mp.frostbittenId, mp.parchedId)) return;
		Level level = event.getLevel();
		if (level.dimension() != Level.OVERWORLD) return;
		BlockPos pos = mob.blockPosition();
		Holder<Biome> biome = level.getBiome(pos);
		Climate climate = WorldTemperature.climate(SeasonTypes.resolve(level, biome, pos));
		dress(mob, biome, climate);
	}

	static void dress(Mob mob, Holder<Biome> biome, Climate climate) {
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
