// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.corpse.CorpseSections;
import de.maxhenkel.corpse.gui.CorpseInventoryContainer;
import java.util.Map;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;

/**
 * Transfer Items keeps the layout the player died with (creative-compat-publish #36). Corpse Curios Compat puts every
 * item that fits a curio slot into the first free one, so a ring carried in the inventory was put on. Its
 * {@code tryTransferToCurios} (merged into the Corpse mod's menus, hence the higher priority here) now leaves alone what
 * lay in the corpse's own inventory, and worn curios, which corpse/CorpseCurios has returned already. It still places
 * curios of corpses from before the curio tags. Applied only with the Corpse mod and Corpse Curios Compat
 * (CompatMixinPlugin). require = 0: a miss leaves that mod as it is, and never a corpse that cannot be opened. remap = false.
 */
@Mixin(value = CorpseInventoryContainer.class, remap = false, priority = 1500)
public abstract class CorpseCuriosCompatLayoutMixin {

	@Inject(method = "tryTransferToCurios(Lnet/minecraft/world/item/ItemStack;Ljava/util/Map;)Z", at = @At("HEAD"),
			cancellable = true, remap = false, require = 0)
	private void creativecompat$keepLayout(ItemStack stack, Map<String, ICurioStacksHandler> curios,
			CallbackInfoReturnable<Boolean> cir) {
		if (CorpseSections.isCurio(stack)) {
			cir.setReturnValue(false);
			return;
		}
		CorpseInventoryContainer menu = (CorpseInventoryContainer) (Object) this;
		for (int i = 0; i < menu.getInventorySize() && i < menu.slots.size(); i++) {
			if (menu.slots.get(i).getItem() == stack) {
				cir.setReturnValue(false);
				return;
			}
		}
	}
}
