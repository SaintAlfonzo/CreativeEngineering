// SPDX-License-Identifier: GPL-3.0-only
// Room For Two fork (row room-for-two-fork #2): a bed slot can reach the client after the villager's sleeping position,
// so the villagers of a slot update rebuild their hitbox (VillagerMixin.makeBoundingBox) for the new side. Client only.
package sircow.roomfortwo.client;

import java.util.Collection;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.Villager;

public final class SleepingHitboxRefresh {
	private SleepingHitboxRefresh() {
	}

	public static void refresh(Collection<Integer> entityIds) {
		ClientLevel level = Minecraft.getInstance().level;
		if (level == null) {
			return;
		}
		for (int id : entityIds) {
			Entity entity = level.getEntity(id);
			if (entity instanceof Villager villager && villager.isSleeping()) {
				villager.setPos(villager.getX(), villager.getY(), villager.getZ());
			}
		}
	}
}
