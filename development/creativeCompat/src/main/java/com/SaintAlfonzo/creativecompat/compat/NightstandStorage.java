package com.SaintAlfonzo.creativecompat.compat;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * Chest storage in Handcrafted 2.0.6's nightstands (every wood, Every Compat's included: their block and block entity
 * extend Handcrafted's). {@code mixin/HandcraftedNightstandStorageMixin} gives the block entity a 27-slot
 * {@link NightstandContainer}; {@code mixin/HandcraftedItemHoldingSaveMixin} saves it under its own key
 * ({@value #KEY}) beside Handcrafted's {@code Item} (the sheet on top), which is left as it was;
 * {@code mixin/HandcraftedNightstandUseMixin} opens it as a chest and drops it when the block is broken. Player access
 * only: no item handler capability, so hoppers and pipes cannot insert or extract (owner ruling N5,
 * decor-and-framed-blocks #3). Saved by mixin rather than as a capability, as ItemHoldingBlockEntity's load does not
 * call BlockEntity's, so ForgeCaps would never be read back.
 */
public final class NightstandStorage {

	public static final String KEY = "CENightstandItems";
	public static final int SIZE = 27;

	private NightstandStorage() {}

	/** The nightstand block entity, given storage by mixin. */
	public interface Holder {
		NightstandContainer ce$nightstandStorage();
	}

	/** A three-row chest menu on the nightstand's container, titled with the block's name. */
	public static MenuProvider menu(NightstandContainer container, Component title) {
		return new SimpleMenuProvider((id, inventory, player) -> ChestMenu.threeRows(id, inventory, container), title);
	}

	public static void save(Object blockEntity, CompoundTag tag) {
		if (blockEntity instanceof Holder holder) {
			tag.put(KEY, holder.ce$nightstandStorage().save());
		}
	}

	public static void load(Object blockEntity, CompoundTag tag) {
		if (blockEntity instanceof Holder holder && tag.contains(KEY, Tag.TAG_LIST)) {
			holder.ce$nightstandStorage().load(tag.getList(KEY, Tag.TAG_COMPOUND));
		}
	}

	/** Marks the block entity for saving on every change and closes the menu when the nightstand goes or the player walks off. */
	public static final class NightstandContainer extends SimpleContainer {
		private final BlockEntity owner;

		public NightstandContainer(BlockEntity owner) {
			super(SIZE);
			this.owner = owner;
		}

		@Override
		public void setChanged() {
			super.setChanged();
			owner.setChanged();
		}

		@Override
		public boolean stillValid(Player player) {
			BlockPos pos = owner.getBlockPos();
			return owner.getLevel() != null && owner.getLevel().getBlockEntity(pos) == owner
					&& player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64.0;
		}

		ListTag save() {
			ListTag items = new ListTag();
			for (int i = 0; i < getContainerSize(); ++i) {
				ItemStack stack = getItem(i);
				if (!stack.isEmpty()) {
					CompoundTag item = stack.save(new CompoundTag());
					item.putByte("Slot", (byte) i);
					items.add(item);
				}
			}
			return items;
		}

		void load(ListTag items) {
			clearContent();
			for (int i = 0; i < items.size(); ++i) {
				CompoundTag item = items.getCompound(i);
				int slot = item.getByte("Slot") & 255;
				if (slot < getContainerSize()) {
					setItem(slot, ItemStack.of(item));
				}
			}
		}
	}
}
