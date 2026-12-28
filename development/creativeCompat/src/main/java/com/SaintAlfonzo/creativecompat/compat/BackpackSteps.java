// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.compat;

import com.SaintAlfonzo.creativecompat.CreativeCompat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;
import net.p3pp3rf1y.sophisticatedbackpacks.common.gui.BackpackContainer;
import net.p3pp3rf1y.sophisticatedbackpacks.common.gui.BackpackContext;
import net.p3pp3rf1y.sophisticatedbackpacks.util.PlayerInventoryProvider;

/**
 * Stepping through the carried backpacks from an open backpack (storage-and-item-loss #19): the arrows of
 * client/BackpackArrows ask the server for the next or previous one. Every place Sophisticated Backpacks looks in counts
 * (inventory, offhand, armor, Curios), in its order, round the end. A backpack inside the open one steps from the carried
 * one that holds it; a placed backpack has no arrows. A held item first goes back to the slot it was picked up from, and
 * what does not fit there to the inventory, as when any screen closes; the server alone moves it, so nothing doubles.
 * Only Sophisticated Backpacks' public classes are used. Only loaded with it.
 */
public final class BackpackSteps {

	private static final String PROTOCOL = "1";

	public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
			new ResourceLocation(CreativeCompat.MOD_ID, "backpack_steps"), () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);

	/** Server: the slot the held item of an open backpack was picked up from (mixin/BackpackHeldSlotMixin). */
	private static final Map<AbstractContainerMenu, Integer> HELD_FROM = new WeakHashMap<>();

	private BackpackSteps() {
	}

	public static void register() {
		CHANNEL.registerMessage(0, Step.class, Step::encode, Step::decode, Step::handle);
	}

	/** One carried backpack: where Sophisticated Backpacks found it. */
	public record Carried(ItemStack stack, String inventory, String identifier, int slot) {
	}

	private static List<Carried> carried(Player player) {
		List<Carried> out = new ArrayList<>();
		PlayerInventoryProvider.get().runOnBackpacks(player, (stack, inventory, identifier, slot) -> {
			out.add(new Carried(stack, inventory, identifier, slot));
			return false;
		});
		return out;
	}

	/** The backpack an arrow leads to from the open one, or null: one carried backpack only, or not a carried one. */
	public static Carried next(Player player, BackpackContainer open, boolean forward) {
		BackpackContext context = open.getBackpackContext();
		if (context.getType() == BackpackContext.ContextType.ITEM_SUB_BACKPACK) context = context.getParentBackpackContext();
		if (context.getType() != BackpackContext.ContextType.ITEM_BACKPACK) return null;
		ItemStack current = context.getBackpackWrapper(player).getBackpack();
		List<Carried> all = carried(player);
		if (all.size() < 2) return null;
		for (int i = 0; i < all.size(); i++) {
			if (all.get(i).stack() == current) return all.get(Math.floorMod(i + (forward ? 1 : -1), all.size()));
		}
		return null;
	}

	/** After a click in an open backpack: remembers where a newly held item came from. */
	public static void clicked(AbstractContainerMenu menu, boolean wasEmpty, int slot) {
		if (menu.getCarried().isEmpty()) HELD_FROM.remove(menu);
		else if (wasEmpty && slot >= 0) HELD_FROM.put(menu, slot);
	}

	private static void returnHeld(BackpackContainer menu) {
		Integer from = HELD_FROM.remove(menu);
		if (from == null || menu.getCarried().isEmpty()) return;
		// what stays held goes to the inventory when the menu closes (AbstractContainerMenu.removed)
		menu.setCarried(menu.getSlot(from).safeInsert(menu.getCarried()));
	}

	private static void step(ServerPlayer player, int containerId, boolean forward) {
		if (!(player.containerMenu instanceof BackpackContainer open) || open.containerId != containerId) return;
		returnHeld(open);
		Carried to = next(player, open, forward);
		if (to == null) return;
		BackpackContext context = new BackpackContext.Item(to.inventory(), to.identifier(), to.slot(),
				open.getBackpackContext().wasOpenFromInventory());
		NetworkHooks.openScreen(player, new SimpleMenuProvider((id, inventory, user) -> new BackpackContainer(id, user, context),
				context.getDisplayName(player)), context::toBuffer);
	}

	/** Client to server: an arrow of the open backpack was pressed. */
	public record Step(int containerId, boolean forward) {

		void encode(FriendlyByteBuf buf) {
			buf.writeVarInt(containerId);
			buf.writeBoolean(forward);
		}

		static Step decode(FriendlyByteBuf buf) {
			return new Step(buf.readVarInt(), buf.readBoolean());
		}

		void handle(Supplier<NetworkEvent.Context> ctx) {
			NetworkEvent.Context c = ctx.get();
			c.enqueueWork(() -> {
				ServerPlayer player = c.getSender();
				if (player != null) step(player, containerId, forward);
			});
			c.setPacketHandled(true);
		}
	}
}
