// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeflesh.mixin.fth;

import com.SaintAlfonzo.creativeflesh.CreativeFlesh;
import com.SaintAlfonzo.creativeflesh.fth.FthAllowlist;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegisterEvent;
import net.minecraftforge.registries.RegistryObject;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;
import java.util.function.Supplier;

/**
 * Drops every Flesh That Hates entry outside {@link FthAllowlist} before its supplier runs (FTH plan A5), so left-out
 * blocks, items, mobs, effects and the potion never exist in saves, JEI or commands. Pattern: Creative Worldgen's
 * HeapDeferredRegisterMixin.
 */
@Mixin(value = DeferredRegister.class, remap = false)
public abstract class FthDeferredRegisterMixin<T> {

	@Shadow @Final private ResourceKey<? extends Registry<T>> registryKey;
	@Shadow @Final private String modid;
	@Shadow @Final private Map<RegistryObject<T>, Supplier<? extends T>> entries;

	@Inject(method = "addEntries", at = @At("HEAD"))
	private void creativeflesh$keepAllowed(RegisterEvent event, CallbackInfo ci) {
		if (!FthAllowlist.MOD_ID.equals(modid) || !event.getRegistryKey().equals(registryKey)) return;
		int before = entries.size();
		entries.keySet().removeIf(object -> !FthAllowlist.keep(registryKey.location(), object.getId().getPath()));
		if (entries.size() != before) {
			CreativeFlesh.LOGGER.info("[creativeflesh] Flesh That Hates: kept {} of {} entries in {}",
					entries.size(), before, registryKey.location());
		}
	}
}
