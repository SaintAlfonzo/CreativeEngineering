// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import blusunrize.immersiveengineering.common.items.InternalStorageItem;
import com.SaintAlfonzo.creativecompat.storage.ShareTagContents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;

import javax.annotation.Nullable;

/**
 * Toolbox, revolver, speedloader, drill, buzzsaw, chemical thrower, railgun, powerpack, shield and skyhook: the client is
 * sent all they hold ({@link ShareTagContents}). Both methods are Forge's. The revolver, drill and buzzsaw send a part
 * themselves and call these from their own; the revolver leaves its {@code bullets} copy on the stack's tag, which nothing
 * reads, so it goes too.
 */
@Mixin(value = InternalStorageItem.class, remap = false)
public abstract class IeItemContentsMixin extends Item implements ShareTagContents.Carrier {

	protected IeItemContentsMixin(Properties properties) {
		super(properties);
	}

	@Nullable
	@Override
	public CompoundTag getShareTag(ItemStack stack) {
		return ShareTagContents.write(stack, "bullets");
	}

	@Override
	public void readShareTag(ItemStack stack, @Nullable CompoundTag nbt) {
		ShareTagContents.read(stack, nbt, "bullets");
	}
}
