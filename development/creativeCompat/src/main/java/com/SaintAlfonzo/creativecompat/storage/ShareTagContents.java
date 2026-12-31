// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.storage;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.Set;

/**
 * Items that hold things in an item capability keep them when moved in the creative menu on a server
 * (storage-and-item-loss #23, as Creative Delight's lunchbox, #22). The menu sends the client's stack back to the server, so
 * the client has to know the contents and that packet has to carry them ({@code mixin/CreativeSlotContentsMixin}). Forge's
 * share tag is what a packet writes and reads for a stack: here a copy of the stack's tag plus the contents under
 * {@link #KEY}. Reading takes the key out again, so it is never on a stack. The server takes stacks from that packet only
 * from a player in creative mode.
 *
 * <p>Immersive Engineering's items and Wardrobe's backpacks get their share tag from here ({@link Carrier}). The two
 * quivers send and read their contents themselves.
 */
public final class ShareTagContents {

	/** An item whose share tag carries its contents through this class. Put on by mixins. */
	public interface Carrier {}

	/** Only ever in a packet. */
	static final String KEY = "CEContents";
	/**
	 * Contents above this many bytes are not sent: the client disconnects on a tag it counts as more than 2 MiB, and it
	 * counts small values at up to 15 times their size. A toolbox takes any item, so it can hold that much.
	 */
	static final int MAX_BYTES = 128 * 1024;

	private static final Set<String> QUIVERS = Set.of("supplementaries:quiver", "nock_enough_arrows:quiver");

	private ShareTagContents() {}

	/** Whether the creative menu has to send this stack with its share tag, because its plain tag lacks the contents. */
	public static boolean carries(ItemStack stack) {
		if (stack.isEmpty()) return false;
		return stack.getItem() instanceof Carrier || QUIVERS.contains(String.valueOf(ForgeRegistries.ITEMS.getKey(stack.getItem())));
	}

	/** The share tag: the stack's tag without {@code leftover}, with the contents. */
	@Nullable
	public static CompoundTag write(ItemStack stack, String leftover) {
		ItemStackHandler items = items(stack);
		return join(stack.getTag(), items == null || isEmpty(items) ? null : items.serializeNBT(), leftover);
	}

	/** Sets the stack's tag, and its contents when the packet names any. */
	public static void read(ItemStack stack, @Nullable CompoundTag shared, String leftover) {
		stack.setTag(plain(shared, leftover));
		if (shared == null || !shared.contains(KEY, Tag.TAG_COMPOUND)) return;
		ItemStackHandler items = items(stack);
		if (items == null) return;
		CompoundTag contents = shared.getCompound(KEY).copy();
		// the item's own size, never the sender's: a client writes these packets too
		contents.putInt("Size", items.getSlots());
		items.deserializeNBT(contents);
	}

	/** Never changes {@code tag}, which is the live stack's. */
	@Nullable
	static CompoundTag join(@Nullable CompoundTag tag, @Nullable CompoundTag contents, String leftover) {
		CompoundTag out = plain(tag, leftover);
		if (contents == null || bytes(contents) > MAX_BYTES) return out;
		if (out == null) out = new CompoundTag();
		out.put(KEY, contents);
		return out;
	}

	/** A copy without the key and {@code leftover}, a key the item's own mod leaves on the stack; null when nothing is left. */
	@Nullable
	static CompoundTag plain(@Nullable CompoundTag tag, String leftover) {
		if (tag == null) return null;
		CompoundTag out = tag.copy();
		out.remove(KEY);
		out.remove(leftover);
		return out.isEmpty() ? null : out;
	}

	@Nullable
	private static ItemStackHandler items(ItemStack stack) {
		return stack.getCapability(ForgeCapabilities.ITEM_HANDLER).orElse(null) instanceof ItemStackHandler items ? items : null;
	}

	private static boolean isEmpty(ItemStackHandler items) {
		for (int i = 0; i < items.getSlots(); i++) {
			if (!items.getStackInSlot(i).isEmpty()) return false;
		}
		return true;
	}

	private static long bytes(CompoundTag tag) {
		long[] count = {0};
		try (DataOutputStream out = new DataOutputStream(new OutputStream() {
			@Override
			public void write(int b) {
				count[0]++;
			}

			@Override
			public void write(byte[] b, int off, int len) {
				count[0] += len;
			}
		})) {
			NbtIo.write(tag, out);
		} catch (IOException e) {
			return Long.MAX_VALUE;
		}
		return count[0];
	}
}
