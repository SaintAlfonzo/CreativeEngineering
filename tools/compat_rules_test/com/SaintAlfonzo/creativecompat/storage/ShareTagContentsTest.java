// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.storage;

import com.SaintAlfonzo.creativecompat.Checks;
import net.minecraft.nbt.CompoundTag;

/** The tag a packet carries for an item with contents (storage-and-item-loss #23). */
public final class ShareTagContentsTest {

	private static CompoundTag tag(String key, String value) {
		CompoundTag tag = new CompoundTag();
		tag.putString(key, value);
		return tag;
	}

	public static void run() {
		CompoundTag live = tag("name", "Box");
		live.putString("bullets", "old copy");
		CompoundTag before = live.copy(), contents = tag("Items", "x");

		CompoundTag sent = ShareTagContents.join(live, contents, "bullets");
		Checks.eq("share tag: the live stack's tag is not changed", live.equals(before), true);
		Checks.eq("share tag: the contents are in the packet", sent.getCompound(ShareTagContents.KEY).equals(contents), true);
		Checks.eq("share tag: the tag goes along, the mod's leftover does not", sent.getString("name").equals("Box") && !sent.contains("bullets"), true);
		Checks.eq("share tag: nothing of ours stays on the stack that reads it", tag("name", "Box").equals(ShareTagContents.plain(sent, "bullets")), true);
		Checks.eq("share tag: reading leaves the packet's tag alone", sent.contains(ShareTagContents.KEY), true);

		Checks.eq("share tag: contents without a tag on the stack", ShareTagContents.join(null, contents, "Inventory").contains(ShareTagContents.KEY), true);
		Checks.eq("share tag: no tag before, none after", ShareTagContents.plain(ShareTagContents.join(null, contents, "Inventory"), "Inventory") == null, true);
		Checks.eq("share tag: an empty item without a tag", ShareTagContents.join(null, null, "Inventory") == null, true);
		Checks.eq("share tag: only a leftover", ShareTagContents.join(tag("Inventory", "y"), null, "Inventory") == null, true);

		CompoundTag huge = new CompoundTag();
		huge.putByteArray("Items", new byte[ShareTagContents.MAX_BYTES + 1]);
		CompoundTag without = ShareTagContents.join(live, huge, "bullets");
		Checks.eq("share tag: contents too large for a client are left out, the tag is sent", tag("name", "Box").equals(without), true);
	}
}
