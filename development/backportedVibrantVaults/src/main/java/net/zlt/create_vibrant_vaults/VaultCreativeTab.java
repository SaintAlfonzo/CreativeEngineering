// SPDX-License-Identifier: GPL-3.0-only
// Written for the Forge 1.19.2 port of Create: Vibrant Vaults 0.2.0 (backportedVibrantVaults). Replaces upstream's 1.20
// item/AllCreativeModeTabs (CreativeModeTab.builder()): same title key and icon.
package net.zlt.create_vibrant_vaults;

import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

/** The "Create: Vibrant Vaults" creative tab ({@code itemGroup.create_vibrant_vaults.base}); icon Create's item vault. */
public class VaultCreativeTab extends CreativeModeTab {
	public static final VaultCreativeTab TAB = new VaultCreativeTab();

	private VaultCreativeTab() {
		super(CreateVibrantVaults.ID + ".base");
	}

	@Override
	public ItemStack makeIcon() {
		return com.simibubi.create.AllBlocks.ITEM_VAULT.asStack();
	}
}
