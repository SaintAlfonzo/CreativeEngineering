// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeequipment.compat;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.event.CurioAttributeModifierEvent;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;
import top.theillusivec4.curios.common.inventory.CosmeticCurioSlot;
import top.theillusivec4.curios.common.inventory.CurioSlot;

/**
 * The quiver Curios slot (temperature #101, CS-180; rules and constants in {@link QuiverSlotRules}). Registered with 0
 * slots (CuriosSlots); a #creativeequipment:belts item in the first belt slot carries a +1 quiver slot modifier, added
 * here through CurioAttributeModifierEvent. Curios applies and removes item slot modifiers itself when the belt slot's
 * stack changes, syncs them to the client, and when the slot shrinks hands its item to the player (inventory, or dropped
 * when full). Curios copies slot modifiers to the new player on respawn even when the belt was dropped at death, so
 * login and respawn drop a modifier no belt backs. Shift-click order is mixin/CuriosQuiverQuickMoveMixin through
 * {@link #quickMove}. Supplementaries' quiver has no curio capability, so Curios' right-click equip never takes it.
 * Only loaded when Curios is.
 */
public final class QuiverSlot {

	private QuiverSlot() {
	}

	public static final TagKey<Item> BELTS = ItemTags.create(new ResourceLocation(QuiverSlotRules.BELTS_TAG));
	public static final TagKey<Item> QUIVERS = ItemTags.create(new ResourceLocation(QuiverSlotRules.QUIVER_TAG));
	private static final UUID MODIFIER = UUID.fromString(QuiverSlotRules.MODIFIER_UUID);

	@SubscribeEvent
	public static void onCurioModifiers(CurioAttributeModifierEvent event) {
		SlotContext ctx = event.getSlotContext();
		if (!QuiverSlotRules.opensQuiver(ctx.identifier(), ctx.index(), ctx.cosmetic(), event.getItemStack().is(BELTS))) return;
		Multimap<Attribute, AttributeModifier> add = HashMultimap.create();
		CuriosApi.getCuriosHelper().addSlotModifier(add, QuiverSlotRules.SLOT, MODIFIER, QuiverSlotRules.OPENED_SLOTS,
				AttributeModifier.Operation.ADDITION);
		add.forEach(event::addModifier);
	}

	@SubscribeEvent
	public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
		dropUnbacked(event.getEntity());
	}

	@SubscribeEvent
	public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
		dropUnbacked(event.getEntity());
	}

	/** Removes the quiver modifier when the first belt slot holds no belt; its quiver then goes back to the player. */
	private static void dropUnbacked(Player player) {
		if (player.level.isClientSide) return;
		CuriosApi.getCuriosHelper().getCuriosHandler(player).ifPresent(handler -> {
			Map<String, ICurioStacksHandler> curios = handler.getCurios();
			ICurioStacksHandler quiver = curios.get(QuiverSlotRules.SLOT);
			if (quiver == null || !quiver.getModifiers().containsKey(MODIFIER)) return;
			ICurioStacksHandler belt = curios.get(QuiverSlotRules.BELT);
			boolean backed = belt != null && belt.getSlots() > QuiverSlotRules.BELT_INDEX
					&& belt.getStacks().getStackInSlot(QuiverSlotRules.BELT_INDEX).is(BELTS);
			if (backed) return;
			quiver.removeModifier(MODIFIER);
			quiver.getCachedModifiers().removeIf(m -> MODIFIER.equals(m.getId()));
		});
	}

	/**
	 * Shift-click of a #curios:quiver item in the Curios screen: into the first free, accepting quiver, belt or back slot
	 * in that order; every curio slot is in the menu, as the Curios screen has no paging (CuriosContainerColumnsMixin).
	 * Returns what CuriosContainer.quickMoveStack returns on a move, or null to leave the click to Curios (not a quiver,
	 * not from the inventory, or no such slot free).
	 */
	public static ItemStack quickMove(AbstractContainerMenu menu, int index) {
		if (!QuiverSlotRules.quickMoveSource(index) || index >= menu.slots.size()) return null;
		Slot from = menu.slots.get(index);
		if (!from.hasItem()) return null;
		ItemStack stack = from.getItem();
		if (!stack.is(QUIVERS)) return null;
		List<Slot> targets = new ArrayList<>();
		List<String> ids = new ArrayList<>();
		for (Slot slot : menu.slots) {
			if (slot instanceof CurioSlot curio && !(slot instanceof CosmeticCurioSlot)) {
				targets.add(slot);
				ids.add(curio.getIdentifier());
			}
		}
		int pick = QuiverSlotRules.pick(ids, i -> !targets.get(i).hasItem() && targets.get(i).mayPlace(stack));
		if (pick < 0) return null;
		ItemStack moved = stack.copy();
		Slot to = targets.get(pick);
		to.set(stack.split(to.getMaxStackSize(stack)));
		if (stack.isEmpty()) from.set(ItemStack.EMPTY);
		else from.setChanged();
		return moved;
	}
}
