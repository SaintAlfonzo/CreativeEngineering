package com.SaintAlfonzo.creativeequipment.gear;

import com.SaintAlfonzo.creativeequipment.CreativeEquipment;

import net.minecraft.SharedConstants;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Renaming in the grindstone screen: one item in, a new name in the text box, the same stack out under that name. Only the
 * name changes: enchantments, wear and stored contents stay, and no experience is given. With the name left alone the
 * grindstone works as before. The menu half is {@code mixin.GrindstoneMenuMixin}, the text box
 * {@code client.GrindstoneNameBox}.
 */
public final class GrindstoneRename {

	public static final int MAX_LENGTH = 50;

	private static final String PROTOCOL = "1";

	/** Apart from the rules, which load without a network. */
	private static final class Net {
		static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
				new ResourceLocation(CreativeEquipment.MOD_ID, "grindstone"), () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);
	}

	private GrindstoneRename() {
	}

	/** Added to every {@link GrindstoneMenu}. */
	public interface Menu {
		/** The name typed for the item now in the menu. Empty: the item's own name. */
		void creativeequipment$setName(String name);
	}

	// -------------------------------------------------------------------------
	// Rules (no game needed)
	// -------------------------------------------------------------------------

	/** The item to rename: the only one in the two input slots, or empty. */
	public static ItemStack single(ItemStack top, ItemStack bottom) {
		return bottom.isEmpty() ? top : top.isEmpty() ? bottom : ItemStack.EMPTY;
	}

	/**
	 * The renamed stack, or empty when {@code name} (null: nothing typed) changes nothing. The client sends an empty name for
	 * an item's own name, which the server may know in another language.
	 */
	public static ItemStack result(ItemStack top, ItemStack bottom, String name) {
		ItemStack input = single(top, bottom);
		if (name == null || input.isEmpty()) {
			return ItemStack.EMPTY;
		}
		if (name.isBlank()) {
			if (!input.hasCustomHoverName()) {
				return ItemStack.EMPTY;
			}
			ItemStack plain = input.copy();
			plain.resetHoverName();
			return plain;
		}
		if (input.hasCustomHoverName() && name.equals(input.getHoverName().getString())) {
			return ItemStack.EMPTY;
		}
		ItemStack renamed = input.copy();
		renamed.setHoverName(Component.literal(name));
		return renamed;
	}

	/** The name as the server takes it, or null when it is too long. */
	public static String clean(String name) {
		String filtered = SharedConstants.filterText(name);
		return filtered.length() <= MAX_LENGTH ? filtered : null;
	}

	/** Same item as before in a slot; the count may differ. A typed name is dropped when this is false. */
	public static boolean sameItem(ItemStack before, ItemStack now) {
		return before.isEmpty() ? now.isEmpty() : !now.isEmpty() && ItemStack.isSameItemSameTags(before, now);
	}

	/** Whether all of {@code stack} fits in the slots {@code from} up to {@code to} (exclusive). */
	public static boolean fits(List<Slot> slots, int from, int to, ItemStack stack) {
		int room = 0;
		for (int i = from; i < to && room < stack.getCount(); i++) {
			Slot slot = slots.get(i);
			ItemStack there = slot.getItem();
			int most = Math.min(slot.getMaxStackSize(), stack.getMaxStackSize());
			if (there.isEmpty()) {
				room += most;
			} else if (ItemStack.isSameItemSameTags(there, stack)) {
				room += Math.max(0, most - there.getCount());
			}
		}
		return room >= stack.getCount();
	}

	// -------------------------------------------------------------------------
	// Packets
	// -------------------------------------------------------------------------

	public static void register() {
		Net.CHANNEL.registerMessage(0, Name.class, Name::encode, Name::decode, Name::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
		Net.CHANNEL.registerMessage(1, Rule.class, Rule::encode, Rule::decode, Rule::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
	}

	/** Client: the name typed in the open grindstone screen. */
	public static void sendName(int containerId, String name) {
		Net.CHANNEL.sendToServer(new Name(containerId, name));
	}

	/** Gamerule {@code grindstoneRepairsAll} to one player, or to all of them (null). */
	static void sendRule(ServerPlayer player, boolean repairsAll) {
		Net.CHANNEL.send(player == null ? PacketDistributor.ALL.noArg() : PacketDistributor.PLAYER.with(() -> player), new Rule(repairsAll));
	}

	/** Client to server. */
	public record Name(int containerId, String name) {

		void encode(FriendlyByteBuf buf) {
			buf.writeVarInt(containerId);
			buf.writeUtf(name, MAX_LENGTH * 4);
		}

		static Name decode(FriendlyByteBuf buf) {
			return new Name(buf.readVarInt(), buf.readUtf(MAX_LENGTH * 4));
		}

		void handle(Supplier<NetworkEvent.Context> ctx) {
			ServerPlayer player = ctx.get().getSender();
			if (player != null) {
				ctx.get().enqueueWork(() -> {
					String clean = clean(name);
					if (clean != null && player.containerMenu.containerId == containerId
							&& player.containerMenu instanceof GrindstoneMenu menu && menu.stillValid(player)) {
						((Menu) menu).creativeequipment$setName(clean);
					}
				});
			}
			ctx.get().setPacketHandled(true);
		}
	}

	/** Server to client. */
	public record Rule(boolean repairsAll) {

		void encode(FriendlyByteBuf buf) {
			buf.writeBoolean(repairsAll);
		}

		static Rule decode(FriendlyByteBuf buf) {
			return new Rule(buf.readBoolean());
		}

		void handle(Supplier<NetworkEvent.Context> ctx) {
			ctx.get().enqueueWork(() -> GrindstoneRepair.setClientRule(repairsAll));
			ctx.get().setPacketHandled(true);
		}
	}
}
