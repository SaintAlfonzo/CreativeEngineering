// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeequipment.compat;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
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
import top.theillusivec4.curios.api.type.ISlotType;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;
import top.theillusivec4.curios.common.inventory.CosmeticCurioSlot;
import top.theillusivec4.curios.common.inventory.CurioSlot;

/**
 * The pack's Curios slots at runtime (rules and constants in {@link PackSlotRules}; feature_writeup/curios_slots.md):
 * <ul>
 * <li>A #creativeequipment:belts item in the first belt slot carries slot modifiers (a quiver slot, a spyglass slot,
 * two charm slots), added through CurioAttributeModifierEvent. Curios applies and removes item slot modifiers itself
 * when the belt slot's stack changes, syncs them to the client, and when a slot shrinks hands its item to the player
 * (inventory, or dropped when full). Curios copies slot modifiers to the new player on respawn even when the belt was
 * dropped at death, so login and respawn drop the modifiers no belt backs.</li>
 * <li>Shift-click order per item, mixin/CuriosPackQuickMoveMixin through {@link #quickMove}.</li>
 * <li>Saved inventories of older worlds, mixin/CuriosLoadMixin through {@link #prepareLoad}.</li>
 * </ul>
 * Only loaded when Curios is.
 */
public final class PackSlots {

	private PackSlots() {
	}

	public static final TagKey<Item> BELTS = itemTag(PackSlotRules.BELTS_TAG);
	private static final TagKey<Item> MOUTH = itemTag(PackSlotRules.tag(PackSlotRules.MOUTH));

	private static TagKey<Item> itemTag(String id) {
		return ItemTags.create(new ResourceLocation(id));
	}

	@SubscribeEvent
	public static void onCurioModifiers(CurioAttributeModifierEvent event) {
		SlotContext ctx = event.getSlotContext();
		if (!PackSlotRules.opensSlots(ctx.identifier(), ctx.index(), ctx.cosmetic(), event.getItemStack().is(BELTS))) return;
		Multimap<Attribute, AttributeModifier> add = HashMultimap.create();
		for (PackSlotRules.Opening o : PackSlotRules.BELT_OPENS) {
			CuriosApi.getCuriosHelper().addSlotModifier(add, o.slot(), UUID.fromString(o.modifierId()), o.amount(),
					AttributeModifier.Operation.ADDITION);
		}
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

	/** Removes the belt's slot modifiers when the first belt slot holds no belt; the slots' items then go to the player. */
	private static void dropUnbacked(Player player) {
		if (player.level.isClientSide) return;
		CuriosApi.getCuriosHelper().getCuriosHandler(player).ifPresent(handler -> {
			Map<String, ICurioStacksHandler> curios = handler.getCurios();
			ICurioStacksHandler belt = curios.get(PackSlotRules.BELT);
			if (belt != null && belt.getSlots() > PackSlotRules.BELT_INDEX
					&& belt.getStacks().getStackInSlot(PackSlotRules.BELT_INDEX).is(BELTS)) return;
			for (PackSlotRules.Opening o : PackSlotRules.BELT_OPENS) {
				ICurioStacksHandler opened = curios.get(o.slot());
				UUID id = UUID.fromString(o.modifierId());
				if (opened == null || !opened.getModifiers().containsKey(id)) continue;
				opened.removeModifier(id);
				opened.getCachedModifiers().removeIf(m -> id.equals(m.getId()));
			}
		});
	}

	/**
	 * Shift-click in the Curios screen of an item with an order in {@link PackSlotRules#ORDERS}: into the first free,
	 * accepting slot in that order; every curio slot is in the menu, as the Curios screen has no paging
	 * (CuriosContainerColumnsMixin). Returns what CuriosContainer.quickMoveStack returns on a move, or null to leave the
	 * click to Curios (no order, not from the inventory, or no such slot free).
	 */
	public static ItemStack quickMove(AbstractContainerMenu menu, int index) {
		if (!PackSlotRules.quickMoveSource(index) || index >= menu.slots.size()) return null;
		Slot from = menu.slots.get(index);
		if (!from.hasItem()) return null;
		ItemStack stack = from.getItem();
		List<String> order = PackSlotRules.orderFor(tag -> stack.is(itemTag(tag)));
		if (order == null) return null;
		List<Slot> targets = new ArrayList<>();
		List<String> ids = new ArrayList<>();
		for (Slot slot : menu.slots) {
			if (slot instanceof CurioSlot curio && !(slot instanceof CosmeticCurioSlot)) {
				targets.add(slot);
				ids.add(curio.getIdentifier());
			}
		}
		int pick = PackSlotRules.pick(order, ids, i -> !targets.get(i).hasItem() && targets.get(i).mayPlace(stack));
		if (pick < 0) return null;
		ItemStack moved = stack.copy();
		Slot to = targets.get(pick);
		to.set(stack.split(to.getMaxStackSize(stack)));
		if (stack.isEmpty()) from.set(ItemStack.EMPTY);
		else from.setChanged();
		return moved;
	}

	/**
	 * A saved Curios inventory before Curios reads it (login, respawn, dimension copy). The old Face slot's entry is
	 * renamed to Eyes or Mouth by its item, so the item stays worn. A cosmetic item of a slot type that has no cosmetic
	 * slot any more (head, interface #39) is handed to Curios' list of items it gives to the player on the next tick
	 * (inventory, or dropped when full); Curios would keep it in a slot nobody can open. Any other item Curios finds no
	 * slot for already goes that way.
	 */
	public static Tag prepareLoad(ICuriosItemHandler handler, Tag saved) {
		if (!(saved instanceof CompoundTag root) || CuriosApi.getSlotHelper() == null) return saved;
		CompoundTag out = root.copy();
		ListTag entries = out.getList("Curios", Tag.TAG_COMPOUND);
		Set<String> present = new HashSet<>();
		for (int i = 0; i < entries.size(); i++) present.add(entries.getCompound(i).getString("Identifier"));
		for (int i = 0; i < entries.size(); i++) {
			CompoundTag entry = entries.getCompound(i);
			CompoundTag data = entry.getCompound("StacksHandler");
			String id = entry.getString("Identifier");
			if (PackSlotRules.FACE.equals(id) && slotType(id) == null) {
				List<ItemStack> worn = items(data, "Stacks");
				String target = PackSlotRules.faceTarget(!worn.isEmpty() && worn.get(0).is(MOUTH));
				if (slotType(target) != null && present.add(target)) {
					entry.putString("Identifier", target);
					id = target;
				}
			}
			ISlotType type = slotType(id);
			if (type != null && !type.hasCosmetic()) {
				List<ItemStack> cosmetics = items(data, "Cosmetics");
				cosmetics.forEach(handler::loseInvalidStack);
				if (!cosmetics.isEmpty()) data.getCompound("Cosmetics").put("Items", new ListTag());
			}
		}
		return out;
	}

	private static ISlotType slotType(String id) {
		return CuriosApi.getSlotHelper().getSlotType(id).orElse(null);
	}

	/** The non-empty stacks of a saved item handler ({@code Stacks} or {@code Cosmetics}). */
	private static List<ItemStack> items(CompoundTag stacksHandler, String key) {
		List<ItemStack> out = new ArrayList<>();
		ListTag list = stacksHandler.getCompound(key).getList("Items", Tag.TAG_COMPOUND);
		for (int i = 0; i < list.size(); i++) {
			ItemStack stack = ItemStack.of(list.getCompound(i));
			if (!stack.isEmpty()) out.add(stack);
		}
		return out;
	}
}
