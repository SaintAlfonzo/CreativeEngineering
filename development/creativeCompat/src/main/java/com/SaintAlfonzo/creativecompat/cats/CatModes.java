// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.cats;

import com.SaintAlfonzo.creativecommon.util.HotbarMessages;
import java.util.Locale;
import net.cozy.cozysimprovedcats.entity.custom.ImprovedCatEntity;
import net.cozy.cozysimprovedcats.entity.state.CatHomeService;
import net.cozy.cozysimprovedcats.entity.state.CatMode;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.player.Player;

/**
 * An owner's click on a Cozy cat: Sit, Follow, Wander, Guard and Sit again with a usable home, Sit and Follow without one
 * ({@link ClickModes}; from mixin/CatCozyCommandMixin). Sitting is vanilla's flag beside Cozy's mode, and goes with
 * Follow. Cozy's Stay is only in the pet bed's menu; a click on a cat in Stay calls it to follow. Only loaded with Cozy.
 */
public final class CatModes {

	private CatModes() {}

	/** Server side. */
	public static void click(Cat clicked, Player owner) {
		if (!(clicked instanceof ImprovedCatEntity cat)) return;
		ClickModes mode = ClickModes.next(now(cat), next -> take(cat, owner, next));
		if (!(owner instanceof ServerPlayer player)) return;
		String key = "message.creativecompat.cat." + mode.name().toLowerCase(Locale.ROOT);
		HotbarMessages.send(player, "cat", "mode", Component.translatable(key, cat.getDisplayName()));
		if (mode == ClickModes.FOLLOW && cat.featureState().homeId().isEmpty()) {
			HotbarMessages.send(player, "pet_bed", "mode", Component.translatable("message.creativecompat.pet.needs_bed"));
		}
	}

	private static ClickModes now(ImprovedCatEntity cat) {
		if (cat.isOrderedToSit()) return ClickModes.SIT;
		return switch (cat.featureState().mode()) {
			case FOLLOW -> ClickModes.FOLLOW;
			case WANDER -> ClickModes.WANDER;
			case GUARD -> ClickModes.GUARD;
			case STAY -> ClickModes.SIT;
		};
	}

	private static boolean take(ImprovedCatEntity cat, Player owner, ClickModes mode) {
		CatMode cozy = switch (mode) {
			case SIT, FOLLOW -> CatMode.FOLLOW;
			case WANDER -> CatMode.WANDER;
			case GUARD -> CatMode.GUARD;
		};
		// Cozy checks the owner, the distance and the bed, and refuses Wander and Guard without a usable one
		boolean set = CatHomeService.mode(owner, cat, cat.featureState().petId(), cozy) == CatHomeService.Result.MODE_CHANGED;
		if (set || cozy == CatMode.FOLLOW) cat.setOrderedToSit(mode == ClickModes.SIT);
		return set;
	}
}
