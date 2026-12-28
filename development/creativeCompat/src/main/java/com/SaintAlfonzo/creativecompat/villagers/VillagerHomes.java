// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.villagers;

import forge.net.mca.entity.VillagerEntityMCA;
import forge.net.mca.server.world.data.Building;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.CompoundContainer;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;

/**
 * The chests in an MCA villager's home (the building its bed stands in), where it also looks for weather clothing
 * (ruling R85, mob-and-block-tweaks #11). Only loaded chunks; a chest a player has open is left alone.
 */
public final class VillagerHomes {

	/** Chests looked at per villager at most, and the largest home side read. */
	private static final int MAX_CHESTS = 16, MAX_SIDE = 64;

	private VillagerHomes() {
	}

	public static List<Container> chests(VillagerEntityMCA villager) {
		if (!(villager.level instanceof ServerLevel level)) return List.of();
		Optional<GlobalPos> home = villager.getResidency().getHome();
		if (home.isEmpty() || home.get().dimension() != level.dimension()) return List.of();
		BlockPos bed = home.get().pos();
		Optional<Building> building = villager.getResidency().getHomeVillage().flatMap(village -> village.getBuildingAt(bed));
		if (building.isEmpty()) return List.of();
		Building b = building.get();
		BlockPos from = b.getPos0(), to = b.getPos1();
		if (to.getX() - from.getX() > MAX_SIDE || to.getZ() - from.getZ() > MAX_SIDE || to.getY() - from.getY() > MAX_SIDE) return List.of();
		List<Container> out = new ArrayList<>();
		for (int cx = from.getX() >> 4; cx <= to.getX() >> 4; cx++) {
			for (int cz = from.getZ() >> 4; cz <= to.getZ() >> 4; cz++) {
				if (!level.hasChunk(cx, cz)) continue;
				LevelChunk chunk = level.getChunk(cx, cz);
				for (BlockEntity be : chunk.getBlockEntities().values()) {
					if (out.size() >= MAX_CHESTS) return out;
					if (be instanceof RandomizableContainerBlockEntity chest && b.containsPos(be.getBlockPos()) && !open(level, chest)) out.add(chest);
				}
			}
		}
		return out;
	}

	/** Some player has this container open. */
	private static boolean open(ServerLevel level, Container container) {
		for (ServerPlayer player : level.players()) {
			if (player.containerMenu == player.inventoryMenu) continue;
			for (Slot slot : player.containerMenu.slots) {
				if (slot.container == container || slot.container instanceof CompoundContainer both && both.contains(container)) return true;
			}
		}
		return false;
	}
}
