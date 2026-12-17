package com.SaintAlfonzo.creativemagic.mixin;

import com.SaintAlfonzo.creativemagic.compat.TrinketCaseRules;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vazkii.botania.client.gui.box.BaubleBoxContainer;
import vazkii.botania.common.handler.EquipmentHandler;
import vazkii.quark.api.IQuarkButtonAllowed;

/**
 * The Trinket Case menu. Shift-click into the case uses {@link TrinketCaseRules}, and the menu is
 * marked {@link IQuarkButtonAllowed}: with only 24 case slots it is under Quark's 27-slot cutoff,
 * so Quark would otherwise skip its sort / transfer buttons and search bar. The screen class must
 * also be in Quark's "Allowed Screens" config (keybind handlers check only that list).
 *
 * The hotbar (or off hand) key of the open case itself moves nothing, over any slot, on both sides. The check is the
 * inventory slot the case was opened from: the client's menu holds its 24 slots in a plain container that knows no case
 * stack, so {@link TrinketCaseRules#isOpenCase} says no there and the client moved the case out of the hand by itself.
 */
@Mixin(value = BaubleBoxContainer.class, remap = false)
public abstract class TrinketCaseMenuMixin extends AbstractContainerMenu implements IQuarkButtonAllowed {
	@Shadow(remap = false) @Final private ItemStack box;

	/** The player inventory slot the open case is in: the held hotbar slot or the off hand. */
	@Unique private int creativemagic$caseSlot;

	protected TrinketCaseMenuMixin(MenuType<?> type, int id) {
		super(type, id);
	}

	@Inject(method = "<init>(ILnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/world/item/ItemStack;)V", at = @At("TAIL"), remap = false)
	private void creativemagic$findCase(int id, Inventory inv, ItemStack box, CallbackInfo ci) {
		creativemagic$caseSlot = inv.getSelected() == box ? inv.selected : Inventory.SLOT_OFFHAND;
	}

	@Override
	public void clicked(int slot, int button, ClickType type, Player player) {
		if (type == ClickType.SWAP && button == creativemagic$caseSlot) return;
		super.clicked(slot, button, type, player);
	}


	@Redirect(method = "m_7648_", remap = false, at = @At(value = "INVOKE",
			target = "Lvazkii/botania/common/handler/EquipmentHandler;isAccessory(Lnet/minecraft/world/item/ItemStack;)Z"))
	private boolean creativeengineering$anyItem(EquipmentHandler handler, ItemStack stack) {
		return stack != box && (TrinketCaseRules.allowed(stack) || handler.isAccessory(stack));
	}
}
