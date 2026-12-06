// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.corpse;

import com.SaintAlfonzo.creativecompat.CompatConfig;
import de.maxhenkel.corpse.entities.CorpseEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Stray;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Frozen corpses (snow drifts, row {@code biomes #21}; plan_cold_sweat.md 2.8 WD-H7, WD-H8, corpses rising, FC-1).
 * Creative Worldgen's drift feature builds them as Corpse mod corpses with {@code Frozen} in the
 * {@link CorpseDecay#TAG} compound: 1 a disrobed stray, 2 a Frostbitten without its frost layer, 3 with it. Compat
 * names them "Frozen Corpse", draws the look ({@code FrozenCorpseRender}, client), keeps them from decaying and, once
 * fully looted (Creative Loot's table rolled and every item taken) and {@code [corpses] frozenRiseTime} ticks have
 * passed, raises them: a stray corpse as a stray with no bow and no clothes ({@link BareStray}), a Frostbitten corpse as
 * a Frostbitten (Frostbitten Backport; a bare stray without it).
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

	public static boolean pendingLoot(CorpseEntity corpse) {
		return corpse.getPersistentData().contains(LOOT_KEY);
	}

	public static int riseTicks() {
		return CompatConfig.SPEC.isLoaded() ? CompatConfig.CORPSES.frozenRiseTime.get() : 1200;
	}

	/** The looted corpse gets up: the mob takes its place and the corpse is removed. */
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
		mob.moveTo(corpse.getX(), corpse.getY(), corpse.getZ(), corpse.getYRot(), 0.0F);
		mob.setYHeadRot(corpse.getYRot());
		level.addFreshEntity(mob);
		level.playSound(null, corpse.getX(), corpse.getY(), corpse.getZ(), SoundEvents.POWDER_SNOW_BREAK, SoundSource.HOSTILE, 1.0F, 0.8F);
		corpse.discard();
	}
}
