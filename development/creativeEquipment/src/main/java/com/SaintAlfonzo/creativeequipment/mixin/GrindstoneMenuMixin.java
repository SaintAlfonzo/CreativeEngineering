package com.SaintAlfonzo.creativeequipment.mixin;

import com.SaintAlfonzo.creativeequipment.gear.GrindstoneRename;
import com.SaintAlfonzo.creativeequipment.gear.GrindstoneRepair;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Grindstone screen: renaming ({@link GrindstoneRename}) and removal of Quark's rune colors with the enchantments. Runs
 * before Pollen's and Supplementaries' {@code createResult} mixins (lower priority): Pollen leaves the result empty for
 * every plain item.
 */
@Mixin(value = GrindstoneMenu.class, priority = 500)
public abstract class GrindstoneMenuMixin extends AbstractContainerMenu implements GrindstoneRename.Menu {

	@Shadow(remap = false) @Final private Container f_39559_; // resultSlots
	@Shadow(remap = false) @Final Container f_39560_; // repairSlots
	// Experience for the result; -1: counted from the enchantments of the two inputs. Added by Forge.
	@Shadow(remap = false) private int xp;

	@Unique private String creativeequipment$name;
	@Unique private ItemStack creativeequipment$top = ItemStack.EMPTY;
	@Unique private ItemStack creativeequipment$bottom = ItemStack.EMPTY;

	private GrindstoneMenuMixin(MenuType<?> type, int id) {
		super(type, id);
	}

	@Override
	public void creativeequipment$setName(String name) {
		this.creativeequipment$name = name;
		this.slotsChanged(this.f_39560_);
	}

	@Inject(method = "m_39593_", at = @At("HEAD"), cancellable = true, remap = false)
	private void creativeequipment$rename(CallbackInfo ci) {
		ItemStack top = this.f_39560_.getItem(0);
		ItemStack bottom = this.f_39560_.getItem(1);
		if (!GrindstoneRename.sameItem(this.creativeequipment$top, top) || !GrindstoneRename.sameItem(this.creativeequipment$bottom, bottom)) {
			this.creativeequipment$name = null;
			this.creativeequipment$top = top.copy();
			this.creativeequipment$bottom = bottom.copy();
		}
		ItemStack renamed = GrindstoneRename.result(top, bottom, this.creativeequipment$name);
		if (renamed.isEmpty()) {
			this.xp = -1;
			return;
		}
		this.xp = 0;
		this.f_39559_.setItem(0, renamed);
		this.broadcastChanges();
		ci.cancel();
	}

	/** Shift-click on the result: taking it empties both inputs, so all of it has to fit in the inventory. */
	@Inject(method = "m_7648_", at = @At("HEAD"), cancellable = true, remap = false)
	private void creativeequipment$wholeResult(Player player, int index, CallbackInfoReturnable<ItemStack> cir) {
		if (index == GrindstoneMenu.RESULT_SLOT && !GrindstoneRename.fits(this.slots, 3, 39, this.slots.get(index).getItem())) {
			cir.setReturnValue(ItemStack.EMPTY);
		}
	}

	@Inject(method = "m_39579_", at = @At("RETURN"), remap = false)
	private void creativeequipment$removeRunes(ItemStack input, int damage, int count, CallbackInfoReturnable<ItemStack> cir) {
		GrindstoneRepair.removeRunes(cir.getReturnValue());
	}
}
