// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import com.SaintAlfonzo.creativecommon.compat.BlockCuts;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagLoader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.Map;

/**
 * Tag files that name a block or item of a cut wood of another mod (perf.md 11.4, TODO {@code performance-and-server #44}):
 * Create: Dreams &amp; Desires lists its rose wood in about fifty vanilla, Forge and Create tags, Steam 'n' Rails its rose
 * tracks in the track and pickaxe tags. A required entry naming an unregistered id makes 1.19.2 drop the whole tag (the
 * Immersive Posts crash cause, perf.md 12.2), so those entries are removed from the loaded tag files before the tags are
 * built. Tag references ({@code #id}) are left alone.
 */
@Mixin(value = TagLoader.class, remap = false)
public abstract class TagLoaderBlockCutsMixin {

	@Inject(method = "m_144495_(Lnet/minecraft/server/packs/resources/ResourceManager;)Ljava/util/Map;", // load
			at = @At("RETURN"), remap = false)
	private void creativecommon$dropCutIds(CallbackInfoReturnable<Map<ResourceLocation, List<TagLoader.EntryWithSource>>> cir) {
		if (!BlockCuts.hasModCuts()) return;
		for (List<TagLoader.EntryWithSource> entries : cir.getReturnValue().values()) {
			// TagEntry.toString() is "#id" for a tag and ends in '?' when optional; its fields are private
			entries.removeIf(e -> {
				String s = e.entry().toString();
				if (s.startsWith("#")) return false;
				if (s.endsWith("?")) s = s.substring(0, s.length() - 1);
				return BlockCuts.isModCut(s);
			});
		}
	}
}
