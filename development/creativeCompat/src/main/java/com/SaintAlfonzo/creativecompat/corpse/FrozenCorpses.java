// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.corpse;

import com.SaintAlfonzo.creativecompat.CompatConfig;
import de.maxhenkel.corpse.corelib.death.Death;
import de.maxhenkel.corpse.entities.CorpseEntity;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.monster.Stray;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Frozen corpses (snow drifts, row {@code biomes #21}; plan_cold_sweat.md 2.8 WD-H7, WD-H8, corpses rising, FC-1).
 * Creative Worldgen's drift feature builds them as Corpse mod corpses with {@code Frozen} in the
 * {@link CorpseDecay#TAG} compound: 1 a disrobed stray, 2 a Frostbitten without its frost layer, 3 with it. Compat
 * names them "Frozen Corpse", draws the look ({@code FrozenCorpseRender}, client), keeps them from decaying and, once
 * looted down to its worn armor and held items (Creative Loot's table rolled; ruling R3 of plan_scratch_fixes_1213.md,
 * row temperature #114) and {@code [corpses] frozenRiseTime} ticks have passed, raises them: a stray corpse as a
 * clothless stray ({@link BareStray}), a Frostbitten corpse as a Frostbitten (Frostbitten Backport; a bare stray
 * without it). The risen mob wears and holds exactly what was left on the corpse, drops all of it, never despawns and
 * carries {@link #RISEN}, so no spawn dressing (Creative Atmosphere's UndeadClothes) adds anything.
 */
public final class FrozenCorpses {
	private FrozenCorpses() {}

	/** Creative Loot's key (creativeloot corpse/AncientCorpseFeature#LOOT_KEY): the table still to roll on first open. */
	public static final String LOOT_KEY = "creativeloot:corpse_loot";
	public static final ResourceLocation FROSTBITTEN = new ResourceLocation("frostbittenbackport", "frostbitten");

	/** Synced flag bits for a saved {@code Frozen} value (0 = not frozen). */
	public static byte flags(byte look) {
		return switch (look) {
			case 1 -> CorpseState.FLAG_FROZEN_STRAY;
			case 2 -> CorpseState.FLAG_FROZEN_BITTEN;
			case 3 -> (byte) (CorpseState.FLAG_FROZEN_BITTEN | CorpseState.FLAG_FROZEN_FROST);
			default -> 0;
		};
	}

	/** The saved {@code Frozen} value for the flag bits (0 = not frozen). */
	public static byte look(byte flags) {
		if ((flags & CorpseState.FLAG_FROZEN_BITTEN) != 0) return (byte) ((flags & CorpseState.FLAG_FROZEN_FROST) != 0 ? 3 : 2);
		return (byte) ((flags & CorpseState.FLAG_FROZEN_STRAY) != 0 ? 1 : 0);
	}

	/** Persistent-data mark of a mob risen from a frozen corpse; Creative Atmosphere's UndeadClothes reads the same key. */
	public static final String RISEN = "creativecompat:risen_corpse";

	/**
	 * Ruling R3 (row temperature #114): the corpse may rise once its loot has rolled and only worn armor and held items
	 * are left: no additional items (Curios, the elytra slot, loose items) and nothing in the main inventory but the
	 * held stack. Worn armor and the offhand may stay.
	 */
	public static boolean riseReady(CorpseEntity corpse) {
		if (pendingLoot(corpse) || !corpse.isAdditionalInventoryEmpty()) return false;
		Death death = corpse.getDeath();
		int held = heldIndex(death);
		NonNullList<ItemStack> main = death.getMainInventory();
		for (int i = 0; i < main.size(); i++) {
			if (i != held && !main.get(i).isEmpty()) return false;
		}
		return true;
	}

	/** The main inventory slot of the held stack (the death snapshot's main hand, as CorpseDecay.shown), or -1. */
	static int heldIndex(Death death) {
		NonNullList<ItemStack> snapshot = death.getEquipment();
		int at = EquipmentSlot.MAINHAND.ordinal();
		ItemStack held = snapshot.size() > at ? snapshot.get(at) : ItemStack.EMPTY;
		if (held.isEmpty()) return -1;
		NonNullList<ItemStack> main = death.getMainInventory();
		for (int i = 0; i < main.size(); i++) {
			if (!main.get(i).isEmpty() && ItemStack.isSameItemSameTags(main.get(i), held)) return i;
		}
		return -1;
	}

	public static boolean pendingLoot(CorpseEntity corpse) {
		return corpse.getPersistentData().contains(LOOT_KEY);
	}

	public static int riseTicks() {
		return CompatConfig.SPEC.isLoaded() ? CompatConfig.CORPSES.frozenRiseTime.get() : 1200;
	}

	/**
	 * The looted corpse gets up: the mob takes its place wearing and holding what was left on the corpse (ruling R3),
	 * and the corpse is removed.
	 */
	public static void rise(CorpseEntity corpse, byte flags) {
		if (!(corpse.level instanceof ServerLevel level)) return;
		Mob mob = null;
		if ((flags & CorpseState.FLAG_FROZEN_BITTEN) != 0 && ForgeRegistries.ENTITY_TYPES.containsKey(FROSTBITTEN)) {
			EntityType<?> type = ForgeRegistries.ENTITY_TYPES.getValue(FROSTBITTEN);
			Entity e = type == null ? null : type.create(level);
			if (e instanceof Mob m) mob = m;
		}
		if (mob == null) {
			Stray stray = EntityType.STRAY.create(level);
			if (stray == null) return;
			((BareStray) stray).creativecompat$setBare(true);
			mob = stray;
		}
		Death death = corpse.getDeath();
		NonNullList<ItemStack> armor = death.getArmorInventory();
		for (EquipmentSlot slot : EquipmentSlot.values()) {
			if (slot.getType() == EquipmentSlot.Type.ARMOR && slot.getIndex() < armor.size()) equip(mob, slot, armor.get(slot.getIndex()));
		}
		NonNullList<ItemStack> offhand = death.getOffHandInventory();
		equip(mob, EquipmentSlot.OFFHAND, offhand.isEmpty() ? ItemStack.EMPTY : offhand.get(0));
		int held = heldIndex(death);
		equip(mob, EquipmentSlot.MAINHAND, held < 0 ? ItemStack.EMPTY : death.getMainInventory().get(held));
		mob.setPersistenceRequired();
		mob.getPersistentData().putBoolean(RISEN, true);
		mob.moveTo(corpse.getX(), corpse.getY(), corpse.getZ(), corpse.getYRot(), 0.0F);
		mob.setYHeadRot(corpse.getYRot());
		level.addFreshEntity(mob);
		level.playSound(null, corpse.getX(), corpse.getY(), corpse.getZ(), SoundEvents.POWDER_SNOW_BREAK, SoundSource.HOSTILE, 1.0F, 0.8F);
		corpse.discard();
	}

	/** Puts a copy of the corpse stack on the mob (nothing for an empty one); it always drops, undamaged (chance over 1). */
	private static void equip(Mob mob, EquipmentSlot slot, ItemStack stack) {
		mob.setItemSlot(slot, stack.isEmpty() ? ItemStack.EMPTY : stack.copy());
		mob.setDropChance(slot, stack.isEmpty() ? 0.0F : 2.0F);
	}
}
