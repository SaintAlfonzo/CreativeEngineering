// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.frostbittenbackport.block;

import com.SaintAlfonzo.frostbittenbackport.FrostbittenBackport;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;

/** 26.4's tags for the ice blocks, under this mod's namespace (data/frostbittenbackport/tags/). */
public final class FBTags {
	private FBTags() {}

	/** Blocks that melt an icicle 1 or 2 blocks above them (26.4: magma block). */
	public static final TagKey<Block> MELTS_ICICLE_ABOVE = block("melts_icicle_above");
	/** An ice crystal on these chimes now and then (26.4: packed ice). */
	public static final TagKey<Block> TRIGGERS_AMBIENT_ICE_CRYSTAL_SOUNDS = block("triggers_ambient_ice_crystal_sounds");
	/** Faces between brittle ice and these are not drawn (26.4: ice, brittle ice, frosted ice). */
	public static final TagKey<Block> FACE_OCCLUDING_ICE_BLOCKS = block("face_occluding_ice_blocks");
	/** Mobs that walk on brittle ice without cracking it (26.4: Frostbite, stray). */
	public static final TagKey<EntityType<?>> DOES_NOT_BREAK_BRITTLE_ICE =
			TagKey.create(Registry.ENTITY_TYPE_REGISTRY, new ResourceLocation(FrostbittenBackport.MOD_ID, "does_not_break_brittle_ice"));

	private static TagKey<Block> block(String name) {
		return TagKey.create(Registry.BLOCK_REGISTRY, new ResourceLocation(FrostbittenBackport.MOD_ID, name));
	}
}
