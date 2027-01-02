// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeloot.mixin;

import com.SaintAlfonzo.creativeloot.treasure.TreasureRecords;
import net.minecraft.world.Container;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Who opened a buried treasure ({@link TreasureRecords}): Lootr and vanilla chests both fill through here. */
@Mixin(value = LootTable.class, remap = false)
public abstract class LootTableFillMixin {

	@Inject(method = "m_79123_(Lnet/minecraft/world/Container;Lnet/minecraft/world/level/storage/loot/LootContext;)V",
			at = @At("HEAD"), remap = false)
	private void creativeloot$opened(Container container, LootContext context, CallbackInfo ci) {
		TreasureRecords.onFill(((LootTable) (Object) this).getLootTableId(), context);
	}
}
