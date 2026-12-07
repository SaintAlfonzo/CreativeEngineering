// SPDX-License-Identifier: GPL-3.0-only
// Couples for Room For Two's bed rules (rows room-for-two-fork #4, #5): two entities are a couple when MCA's family
// tree has them married or engaged to each other. MCA is optional: without it nobody is a couple, so villagers never
// share a bed and a player in a villager's bed kicks it out (vanilla). The MCA classes are reached only through
// McaRelations, and only when MCA is loaded.
package sircow.roomfortwo.compat;

import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.fml.ModList;

public final class Relations {
	private static Boolean mca;

	public record Partner(UUID id, boolean player) {
	}

	private Relations() {
	}

	public static boolean available() {
		if (mca == null) {
			mca = ModList.get() != null && ModList.get().isLoaded("mca") && McaRelations.init();
		}
		return mca;
	}

	// The partner an entity is married or engaged to, or null.
	public static Partner partnerOf(ServerLevel level, UUID id) {
		return available() ? McaRelations.partnerOf(level, id) : null;
	}

	public static boolean couple(ServerLevel level, Entity a, Entity b) {
		if (a == b || !available()) {
			return false;
		}
		Partner p = McaRelations.partnerOf(level, a.getUUID());
		return p != null && p.id().equals(b.getUUID());
	}
}
