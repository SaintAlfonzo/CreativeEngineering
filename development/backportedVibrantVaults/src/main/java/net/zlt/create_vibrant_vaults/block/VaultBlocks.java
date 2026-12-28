// SPDX-License-Identifier: GPL-3.0-only
// Derived from Create: Vibrant Vaults 0.2.0 block/AllBlocks and block/entity/AllBlockEntityTypes (by ZLT (upstream MIT text names no holder or year),
// MIT; NOTICE-upstream-MIT.txt): the same 101 ids and block properties, registered in one loop over VaultKind.ALL.
package net.zlt.create_vibrant_vaults.block;

import com.simibubi.create.foundation.data.CreateRegistrate;
import com.simibubi.create.foundation.data.SharedProperties;
import com.tterrag.registrate.util.entry.BlockEntityEntry;
import com.tterrag.registrate.util.entry.BlockEntry;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.material.MaterialColor;
import net.zlt.create_vibrant_vaults.CreateVibrantVaults;
import net.zlt.create_vibrant_vaults.VaultCreativeTab;
import net.zlt.create_vibrant_vaults.VaultKind;
import net.zlt.create_vibrant_vaults.client.VaultCTBehaviour;
import net.zlt.create_vibrant_vaults.item.VaultItem;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** The 101 blocks, their items and their 101 block entity types (one per kind, same id as the block). */
public final class VaultBlocks {
	private static final Map<VaultKind, BlockEntry<? extends VaultBlock>> BLOCKS = new LinkedHashMap<>();
	private static final Map<VaultKind, BlockEntityEntry<VaultBlockEntity>> BLOCK_ENTITIES = new LinkedHashMap<>();

	private VaultBlocks() {}

	public static void register() {
		CreateRegistrate r = CreateVibrantVaults.REGISTRATE;
		r.creativeModeTab(() -> VaultCreativeTab.TAB);
		for (VaultKind kind : VaultKind.ALL) {
			// upstream: undyed ones terracotta blue on the map, dyed ones their dye's color
			MaterialColor mapColor = kind.color() == null ? MaterialColor.TERRACOTTA_BLUE
					: DyeColor.byName(kind.color(), DyeColor.WHITE).getMaterialColor();
			BlockEntry<? extends VaultBlock> block = r
					.block(kind.id(), p -> kind.vertical() ? new VerticalVaultBlock(p, kind) : new VaultBlock(p, kind))
					.initialProperties(SharedProperties::softMetal)
					.properties(p -> p.color(mapColor).sound(SoundType.NETHERITE_BLOCK).explosionResistance(1200))
					.onRegister(CreateRegistrate.connectedTextures(() -> new VaultCTBehaviour(kind)))
					.item(VaultItem::new)
					.build()
					.register();
			BLOCKS.put(kind, block);
			BLOCK_ENTITIES.put(kind, r.blockEntity(kind.id(), VaultBlockEntity::new)
					.validBlocks(block)
					.register());
		}
	}

	public static VaultBlock block(VaultKind kind) {
		return BLOCKS.get(kind).get();
	}

	public static BlockEntityType<VaultBlockEntity> blockEntityType(VaultKind kind) {
		return BLOCK_ENTITIES.get(kind).get();
	}

	public static Map<VaultKind, BlockEntry<? extends VaultBlock>> blocks() {
		return Collections.unmodifiableMap(BLOCKS);
	}
}
