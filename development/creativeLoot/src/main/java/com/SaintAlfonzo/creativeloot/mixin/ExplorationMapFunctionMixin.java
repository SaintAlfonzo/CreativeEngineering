// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeloot.mixin;

import com.SaintAlfonzo.creativeloot.treasure.UnreadMap;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.ExplorationMapFunction;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Loot hands out an unread map ({@link UnreadMap}) instead of searching around the chest, for the destinations of
 * {@code [treasure_maps]}. At the head of {@code run}, before Async Locator's own hook; other destinations go on as before.
 */
@Mixin(value = ExplorationMapFunction.class, remap = false)
public abstract class ExplorationMapFunctionMixin {

	@Shadow @Final TagKey<Structure> f_80524_;
	@Shadow @Final MapDecoration.Type f_80525_;
	@Shadow @Final byte f_80526_;
	@Shadow @Final boolean f_80528_;

	@Inject(method = "m_7372_(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/storage/loot/LootContext;)Lnet/minecraft/world/item/ItemStack;",
			at = @At("HEAD"), cancellable = true, remap = false)
	private void creativeloot$unread(ItemStack stack, LootContext context, CallbackInfoReturnable<ItemStack> cir) {
		if (!stack.is(Items.MAP)) return;
		ItemStack unread = UnreadMap.forLoot(f_80524_, f_80525_, f_80526_, f_80528_);
		if (unread != null) cir.setReturnValue(unread);
	}
}
