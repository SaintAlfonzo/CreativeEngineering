// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.compat.BackpackSteps;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MenuType;
import net.p3pp3rf1y.sophisticatedbackpacks.common.gui.BackpackContainer;
import net.p3pp3rf1y.sophisticatedcore.common.gui.StorageContainerMenuBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Remembers, on the server, the slot the held item of an open backpack came from, so switching backpacks puts it back
 * (storage-and-item-loss #19, compat/BackpackSteps). Applied only with Sophisticated Backpacks and Core
 * (CompatMixinPlugin). SRG: m_150399_ = clicked.
 */
@Mixin(value = StorageContainerMenuBase.class, remap = false)
public abstract class BackpackHeldSlotMixin extends AbstractContainerMenu {

	@Unique
	private boolean creativecompat$wasEmpty;

	private BackpackHeldSlotMixin(MenuType<?> type, int id) {
		super(type, id);
	}

	@Inject(method = "m_150399_", at = @At("HEAD"), remap = false, require = 1)
	private void creativecompat$before(int slot, int button, ClickType type, Player player, CallbackInfo ci) {
		this.creativecompat$wasEmpty = this.getCarried().isEmpty();
	}

	@Inject(method = "m_150399_", at = @At("RETURN"), remap = false, require = 1)
	private void creativecompat$after(int slot, int button, ClickType type, Player player, CallbackInfo ci) {
		if (!player.level.isClientSide && (Object) this instanceof BackpackContainer)
			BackpackSteps.clicked(this, this.creativecompat$wasEmpty, slot);
	}
}
