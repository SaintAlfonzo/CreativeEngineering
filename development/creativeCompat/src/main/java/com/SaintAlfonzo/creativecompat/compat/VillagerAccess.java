// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.compat;

import forge.net.mca.Config;
import forge.net.mca.entity.VillagerEntityMCA;
import forge.net.mca.entity.ai.Chore;
import forge.net.mca.entity.ai.Memories;
import forge.net.mca.entity.ai.Relationship;
import forge.net.mca.entity.interaction.Constraint;
import forge.net.mca.resources.Rank;
import forge.net.mca.resources.Tasks;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

/**
 * Who may use an MCA villager's inventory, armor, job and bed commands (mob-and-block-tweaks #11, rulings R22, R85,
 * D114): family, friends (MCA's friend hearts, 40 by default), players of rank Merchant or higher in its home village, and
 * creative players. MCA only hid its buttons and ran any command it was sent, for any villager in the level.
 */
public final class VillagerAccess {

	/** Commands from farther away are ignored (the interaction screen needs the villager close). */
	public static final double REACH = 8;

	private VillagerAccess() {
	}

	public static boolean inReach(ServerPlayer player, Entity villager) {
		return player.distanceToSqr(villager) <= REACH * REACH;
	}

	public static boolean allowed(VillagerEntityMCA villager, ServerPlayer player) {
		if (player.isCreative() || Relationship.IS_FAMILY.test(villager, player)) return true;
		Memories memories = villager.getVillagerBrain().getMemories().get(player.getUUID());
		if (memories != null && memories.getHearts() >= Config.getInstance().heartsToBeConsideredAsFriend) return true;
		return villager.getResidency().getHomeVillage()
				.map(village -> Tasks.getRank(village, player).isAtLeast(Rank.MERCHANT)).orElse(false);
	}

	/**
	 * Whether the command may run: never from more than 8 blocks away (also for dialogue and the editor, which run next to
	 * the villager anyway). A hired mercenary's inventory and work stay open to everyone, as MCA shows them (D140);
	 * a profession change also needs MCA's own Monarch rank, as its button does.
	 */
	public static boolean mayRun(VillagerEntityMCA villager, ServerPlayer player, String command) {
		if (!inReach(player, villager)) return false;
		int dot = command.indexOf('.');
		String base = dot < 0 ? command : command.substring(0, dot);
		return switch (base) {
			case "inventory", "stopworking" -> Constraint.MERCENARY.test(villager, player) || allowed(villager, player);
			case "armor", "sethome", "setworkplace", "gohome" -> allowed(villager, player);
			case "profession" -> player.isCreative() || Constraint.MONARCH.test(villager, player) && allowed(villager, player);
			default -> Chore.byCommand(command).isEmpty() || Constraint.MERCENARY.test(villager, player)
					|| allowed(villager, player);
		};
	}
}
