// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import com.SaintAlfonzo.creativecommon.swap.SwapLists;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.ForgeRegistry;
import net.minecraftforge.registries.GameData;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.RegistryManager;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Map;

/**
 * Swaps for ids a save holds as Forge dummies (TODO {@code performance-and-server #45}, perf.md 11.4). When a world loads
 * once with an id gone and nothing remapping it, Forge 1.19.2 places a dummy block (one state, no block entity) under the
 * old id and writes the id into the save's {@code dummied} list. On every later load {@code GameData.injectSnapshot}
 * re-creates that dummy before {@code MissingMappingsEvent} is posted, so the id is never "missing" again and no swap
 * list can move it: the Domum Ornamentum cactus ids in {@code Workspace} (gone from the jar set before the cut) stayed
 * placeholders. This drops every id a swap list moves, and whose survivor is registered, from the snapshot's dummied
 * sets first; the id is then missing as usual and {@code SwapRemapper} remaps it. Removed-only ids keep Forge's dummy.
 */
@Mixin(value = GameData.class, remap = false)
public abstract class GameDataDummySwapMixin {
	private static final Logger CREATIVECOMMON$LOGGER = LogUtils.getLogger();

	@Inject(method = "injectSnapshot", at = @At("HEAD"), remap = false)
	private static void creativecommon$undummySwapped(Map<ResourceLocation, ForgeRegistry.Snapshot> snapshot, boolean injectFrozenData,
			boolean isLocalWorld, CallbackInfoReturnable<?> cir) {
		SwapLists lists = SwapLists.get();
		if (lists.isEmpty() || snapshot == null) return;
		int freed = 0;
		for (Map.Entry<ResourceLocation, ForgeRegistry.Snapshot> e : snapshot.entrySet()) {
			ForgeRegistry.Snapshot snap = e.getValue();
			if (snap == null || snap.dummied.isEmpty()) continue;
			IForgeRegistry<?> active = RegistryManager.ACTIVE.getRegistry(RegistryManager.ACTIVE.updateLegacyName(e.getKey()));
			if (active == null) continue;
			int before = snap.dummied.size();
			snap.dummied.removeIf(id -> {
				if (active.containsKey(id)) return false;
				ResourceLocation target = lists.target(id);
				return target != null && active.containsKey(target);
			});
			freed += before - snap.dummied.size();
		}
		if (freed > 0) CREATIVECOMMON$LOGGER.info("[swaps] {} dummied id(s) in the save handed back to the swap lists", freed);
	}
}
