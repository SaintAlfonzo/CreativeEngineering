// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeelements.compat;

import com.SaintAlfonzo.creativecompat.compat.HookFaults;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Rare ice in freezing water (CS-159, {@code mod-integration #162}): water the pack freezes
 * ({@code temperature.Freezing}) becomes Rare Ice's {@code rare-ice:rare_ice} (filled from its own loot table) at Rare
 * Ice's chance, else plain ice. The chance per block is Rare Ice's worldgen density: {@code probabilityOfRareIce}
 * veins (3 in the pack) of about {@link #VEIN_BLOCKS} blocks each per chunk column of its height range (above_bottom 32
 * to below_top 32, 320 blocks): 3 x 32.9 / (16 x 16 x 320), about 1 in 830 (agent estimate from a simulation of its
 * vein shape, 2026-12-13). Only while Rare Ice is loaded; reflection, no compile dependency.
 */
public final class RareIceFreeze {

	private RareIceFreeze() {}

	/** Average blocks one Rare Ice vein (size 20) covers, from 20000 simulated veins. */
	public static final double VEIN_BLOCKS = 32.9;
	/** Blocks in one chunk column of Rare Ice's height range (16 x 16 x 320). */
	public static final double COLUMN_BLOCKS = 16 * 16 * 320;

	private static final boolean LOADED = ModList.get() != null && ModList.get().isLoaded("rare_ice");
	private static volatile boolean resolved;
	private static Block block;
	private static Field probability;
	private static Method addLoot;

	/** Chance a frozen water block is rare ice, for {@code veins} veins a chunk. */
	public static double chance(int veins) {
		return Math.max(0, veins) * VEIN_BLOCKS / COLUMN_BLOCKS;
	}

	/** What freezing water at {@code pos} becomes: rare ice at Rare Ice's chance, else ice. */
	public static BlockState frozen(RandomSource random) {
		if (!LOADED || !resolve()) return Blocks.ICE.defaultBlockState();
		try {
			int veins = probability != null ? probability.getInt(null) : 3;
			if (random.nextDouble() < chance(veins)) return block.defaultBlockState();
		} catch (Throwable t) {
			HookFaults.once("RareIceFreeze#frozen", t);
		}
		return Blocks.ICE.defaultBlockState();
	}

	/** After {@code state} went in at {@code pos}: a rare ice block fills itself from Rare Ice's loot table. */
	public static void placed(ServerLevel level, BlockPos pos, BlockState state) {
		if (block == null || state.getBlock() != block || addLoot == null) return;
		try {
			BlockEntity be = level.getBlockEntity(pos);
			if (be != null && addLoot.getDeclaringClass().isInstance(be)) addLoot.invoke(be, (Level) level);
		} catch (Throwable t) {
			HookFaults.once("RareIceFreeze#placed", t);
		}
	}

	private static boolean resolve() {
		if (resolved) return block != null;
		synchronized (RareIceFreeze.class) {
			if (resolved) return block != null;
			try {
				Block b = ForgeRegistries.BLOCKS.getValue(new ResourceLocation("rare-ice", "rare_ice"));
				if (b != null && b != Blocks.AIR) block = b;
				Class<?> main = Class.forName("me.shedaniel.rareice.forge.RareIce");
				probability = main.getField("probabilityOfRareIce");
				Class<?> be = Class.forName("me.shedaniel.rareice.forge.blocks.entities.RareIceBlockEntity");
				addLoot = be.getMethod("addLootTable", Level.class);
			} catch (Throwable t) {
				HookFaults.once("RareIceFreeze#resolve", t);
			}
			resolved = true;
			return block != null;
		}
	}
}
