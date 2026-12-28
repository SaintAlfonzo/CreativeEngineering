// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.pets;

import java.util.UUID;
import net.cozy.cozysimprovedcats.entity.custom.ImprovedCatEntity;
import net.cozy.cozysimprovedcats.entity.state.CatHomeService;
import net.cozy.cozysimprovedcats.entity.state.CatMode;
import net.cozy.cozysimprovedcats.entity.state.CatWorldState;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;

/**
 * A Cozy cat's way back through Cozy's own ledger of pets: a cat that returns without it is made inert
 * ({@code CatRevivalTickets.reconcile}). Mirrors {@code CollarRevival.spawn}. Only loaded with Cozy's Improved Cats.
 */
final class CozyRevival {

	enum Outcome { ADDED, REFUSED, ALREADY_ALIVE }

	private CozyRevival() {}

	static boolean isCat(Entity entity) {
		return entity instanceof ImprovedCatEntity;
	}

	static boolean following(Entity entity) {
		ImprovedCatEntity cat = (ImprovedCatEntity) entity;
		return cat.hasReadableData() && cat.featureState().mode() == CatMode.FOLLOW;
	}

	/** @param died false for a lost cat, which only moves */
	static Outcome add(Entity entity, ServerLevel level, boolean died) {
		ImprovedCatEntity cat = (ImprovedCatEntity) entity;
		if (!cat.hasReadableData()) return Outcome.REFUSED;
		if (died) {
			// the data was saved as the death began, before Cozy counted it
			cat.incrementDeathCount();
			cat.restoreFeatureState(cat.featureState().withCare(100.0, 0.0, 0, 0));
		}
		CatWorldState ledger = CatWorldState.get(level);
		UUID id = cat.featureState().petId();
		CatWorldState.Pet known = ledger.pet(id).orElse(null);
		// an old Cat Collar of the same cat was used first
		if (known != null && known.phase() == CatWorldState.Phase.ACTIVE
				&& known.entity().filter(cat.getUUID()::equals).isEmpty()) {
			return Outcome.ALREADY_ALIVE;
		}
		if (known != null && known.phase() == CatWorldState.Phase.SPAWNING) return Outcome.REFUSED;
		GlobalPos destination = GlobalPos.of(level.dimension(), cat.blockPosition());
		UUID ticket = null;
		if (known != null && known.phase() == CatWorldState.Phase.DEAD) {
			ticket = known.ticket().orElseThrow();
			if (ledger.beginRevival(id, ticket, cat.getUUID(), destination) != CatWorldState.Change.SUCCESS) {
				return Outcome.REFUSED;
			}
		}
		boolean added = false;
		try {
			added = level.addFreshEntity(cat);
		} finally {
			// the load event may have finished it already
			if (ticket != null && ledger.pet(id).orElseThrow().phase() == CatWorldState.Phase.SPAWNING) {
				ledger.finishRevival(id, ticket, cat.getUUID(), destination, added);
			}
		}
		if (added) CatHomeService.reconcile(cat);
		return added ? Outcome.ADDED : Outcome.REFUSED;
	}
}
