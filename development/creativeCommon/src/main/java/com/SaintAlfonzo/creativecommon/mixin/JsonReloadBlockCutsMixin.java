// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import com.SaintAlfonzo.creativecommon.compat.BlockCuts;
import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.storage.loot.LootTables;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.HashMap;
import java.util.Map;

/**
 * Recipes and block loot tables of a cut wood of another mod (perf.md 11.4, TODO {@code performance-and-server #44}), left
 * out when the JSON files are read (prepare, {@code m_5944_}), before vanilla or KubeJS parse them:
 * <ul>
 *   <li>a recipe that names a listed id anywhere (Create: Dreams &amp; Desires' rose wood recipes, Steam 'n' Rails' rose
 *       tracks) would fail to parse with an unknown item, or, once the swap aliases are in, turn into a copy of the
 *       survivor's recipe;</li>
 *   <li>the block loot table of a listed block ({@code <namespace>:blocks/<path>}) belongs to no block any more.</li>
 * </ul>
 * One info line per reload counts what was left out.
 */
@Mixin(value = SimpleJsonResourceReloadListener.class, remap = false)
public abstract class JsonReloadBlockCutsMixin {

	@Inject(method = "m_5944_(Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)Ljava/util/Map;", // prepare
			at = @At("RETURN"), cancellable = true, remap = false)
	private void creativecommon$dropCutFiles(CallbackInfoReturnable<Map<ResourceLocation, JsonElement>> cir) {
		if (!BlockCuts.hasModCuts()) return;
		Object self = this;
		boolean recipes = self instanceof RecipeManager;
		if (!recipes && !(self instanceof LootTables)) return;
		Map<ResourceLocation, JsonElement> files = cir.getReturnValue();
		// a copy, not removeIf on the result: another mod's prepare may hand back a map that cannot change
		Map<ResourceLocation, JsonElement> kept = new HashMap<>(files.size());
		for (Map.Entry<ResourceLocation, JsonElement> f : files.entrySet()) {
			ResourceLocation id = f.getKey();
			boolean cut = recipes
					? creativecommon$namesCutId(f.getValue())
					: id.getPath().startsWith("blocks/") && BlockCuts.isModCut(id.getNamespace() + ":" + id.getPath().substring("blocks/".length()));
			if (!cut) kept.put(id, f.getValue());
		}
		int dropped = files.size() - kept.size();
		if (dropped == 0) return;
		cir.setReturnValue(kept);
		LogUtils.getLogger().info("[block cuts] {} {} of cut woods left out", dropped, recipes ? "recipes" : "block loot tables");
	}

	private static boolean creativecommon$namesCutId(JsonElement e) {
		if (e == null) return false;
		if (e.isJsonPrimitive()) {
			JsonPrimitive p = e.getAsJsonPrimitive();
			return p.isString() && BlockCuts.isModCut(p.getAsString());
		}
		if (e.isJsonArray()) {
			for (JsonElement c : e.getAsJsonArray()) if (creativecommon$namesCutId(c)) return true;
			return false;
		}
		if (e.isJsonObject()) {
			for (Map.Entry<String, JsonElement> c : e.getAsJsonObject().entrySet()) if (creativecommon$namesCutId(c.getValue())) return true;
		}
		return false;
	}
}
