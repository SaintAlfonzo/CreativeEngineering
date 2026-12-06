// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.frostbittenbackport.block;

import com.SaintAlfonzo.frostbittenbackport.FBRegistry;
import com.SaintAlfonzo.frostbittenbackport.FrostbittenBackport;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.Material;
import net.minecraft.world.level.material.MaterialColor;
import net.minecraftforge.common.util.ForgeSoundType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Minecraft 26.4's decorative ice and snow blocks, ice crystal, icicle and brittle ice (rows {@code temperature #31},
 * {@code #32}; plan_cold_sweat.md 2.8). Ids keep 26.4's names under this mod's namespace; properties are 26.4's,
 * with 1.19.2 materials (snow bricks: snow; the ice blocks: solid ice, brittle ice: ice) and DESTROY push reaction
 * where 26.4 pops the block. Each block but brittle ice has an item; brittle ice has one too (26.4 drops it with
 * Silk Touch).
 */
public final class FBBlocks {
	private FBBlocks() {}

	public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, FrostbittenBackport.MOD_ID);

	public static final SoundType PACKED_ICE_SOUND = new ForgeSoundType(1.0F, 1.0F, FBRegistry.PACKED_ICE_BREAK, FBRegistry.PACKED_ICE_STEP,
			FBRegistry.PACKED_ICE_PLACE, FBRegistry.PACKED_ICE_HIT, FBRegistry.PACKED_ICE_FALL);
	public static final SoundType ICICLE_SOUND = new ForgeSoundType(1.0F, 1.0F, FBRegistry.ICICLE_BREAK, FBRegistry.ICICLE_STEP,
			FBRegistry.ICICLE_PLACE, FBRegistry.ICICLE_HIT, FBRegistry.ICICLE_FALL);
	public static final SoundType ICE_CRYSTAL_SOUND = new ForgeSoundType(1.0F, 1.0F, FBRegistry.ICE_CRYSTAL_BREAK, FBRegistry.ICE_CRYSTAL_STEP,
			FBRegistry.ICE_CRYSTAL_PLACE, FBRegistry.ICE_CRYSTAL_HIT, FBRegistry.ICE_CRYSTAL_FALL);
	public static final SoundType BRITTLE_ICE_SOUND = new ForgeSoundType(1.0F, 1.0F, FBRegistry.BRITTLE_ICE_BREAK, FBRegistry.BRITTLE_ICE_STEP,
			FBRegistry.BRITTLE_ICE_PLACE, FBRegistry.BRITTLE_ICE_HIT, FBRegistry.BRITTLE_ICE_FALL);

	// ---------------------------------------------------------------------------------------------------- snow bricks

	public static final RegistryObject<Block> SNOW_BRICKS = block("snow_bricks", Block::new,
			() -> BlockBehaviour.Properties.of(Material.SNOW, MaterialColor.SNOW).requiresCorrectToolForDrops().strength(0.6F).sound(SoundType.SNOW),
			CreativeModeTab.TAB_BUILDING_BLOCKS);
	public static final RegistryObject<Block> SNOW_BRICK_SLAB = block("snow_brick_slab", SlabBlock::new, () -> copy(SNOW_BRICKS), CreativeModeTab.TAB_BUILDING_BLOCKS);
	public static final RegistryObject<Block> SNOW_BRICK_STAIRS = block("snow_brick_stairs",
			p -> new StairBlock(() -> SNOW_BRICKS.get().defaultBlockState(), p), () -> copy(SNOW_BRICKS), CreativeModeTab.TAB_BUILDING_BLOCKS);
	public static final RegistryObject<Block> SNOW_BRICK_WALL = block("snow_brick_wall", WallBlock::new, () -> copy(SNOW_BRICKS), CreativeModeTab.TAB_DECORATIONS);

	// ---------------------------------------------------------------------------------------------------- packed ice bricks

	public static final RegistryObject<Block> PACKED_ICE_BRICKS = block("packed_ice_bricks", Block::new,
			() -> BlockBehaviour.Properties.of(Material.ICE_SOLID, MaterialColor.ICE).requiresCorrectToolForDrops().friction(0.6F).strength(0.5F)
					.sound(PACKED_ICE_SOUND),
			CreativeModeTab.TAB_BUILDING_BLOCKS);
	public static final RegistryObject<Block> PACKED_ICE_BRICK_SLAB = block("packed_ice_brick_slab", SlabBlock::new, () -> copy(PACKED_ICE_BRICKS),
			CreativeModeTab.TAB_BUILDING_BLOCKS);
	public static final RegistryObject<Block> PACKED_ICE_BRICK_STAIRS = block("packed_ice_brick_stairs",
			p -> new StairBlock(() -> PACKED_ICE_BRICKS.get().defaultBlockState(), p), () -> copy(PACKED_ICE_BRICKS), CreativeModeTab.TAB_BUILDING_BLOCKS);
	public static final RegistryObject<Block> PACKED_ICE_BRICK_WALL = block("packed_ice_brick_wall", WallBlock::new, () -> copy(PACKED_ICE_BRICKS),
			CreativeModeTab.TAB_DECORATIONS);
	public static final RegistryObject<Block> CHISELED_PACKED_ICE = block("chiseled_packed_ice", Block::new, () -> copy(PACKED_ICE_BRICKS),
			CreativeModeTab.TAB_BUILDING_BLOCKS);

	// ---------------------------------------------------------------------------------------------------- natural

	public static final RegistryObject<Block> ICE_CRYSTAL = block("ice_crystal", IceCrystalBlock::new,
			() -> BlockBehaviour.Properties.of(Material.ICE_SOLID, MaterialColor.ICE).sound(ICE_CRYSTAL_SOUND).strength(1.5F, 1.5F)
					.lightLevel(s -> 4).noOcclusion().isRedstoneConductor((s, l, p) -> false),
			CreativeModeTab.TAB_DECORATIONS);
	public static final RegistryObject<Block> ICICLE = block("icicle", IcicleBlock::new,
			() -> BlockBehaviour.Properties.of(Material.ICE_SOLID, MaterialColor.ICE).noOcclusion().sound(ICICLE_SOUND).randomTicks()
					.strength(0.5F, 0.5F).dynamicShape().isRedstoneConductor((s, l, p) -> false),
			CreativeModeTab.TAB_DECORATIONS);
	public static final RegistryObject<Block> BRITTLE_ICE = block("brittle_ice", BrittleIceBlock::new,
			() -> BlockBehaviour.Properties.of(Material.ICE, MaterialColor.ICE).friction(0.98F).strength(0.5F).sound(BRITTLE_ICE_SOUND).noOcclusion()
					.randomTicks().isValidSpawn((s, l, p, type) -> type == EntityType.POLAR_BEAR).isRedstoneConductor((s, l, p) -> false),
			CreativeModeTab.TAB_BUILDING_BLOCKS);

	private static BlockBehaviour.Properties copy(RegistryObject<Block> base) {
		return BlockBehaviour.Properties.copy(base.get());
	}

	private static RegistryObject<Block> block(String name, Function<BlockBehaviour.Properties, Block> make,
			Supplier<BlockBehaviour.Properties> props, CreativeModeTab tab) {
		RegistryObject<Block> b = BLOCKS.register(name, () -> make.apply(props.get()));
		FBRegistry.ITEMS.register(name, () -> new BlockItem(b.get(), new Item.Properties().tab(tab)));
		return b;
	}

	/** Loads the class (the registry objects above) before the registers are attached. */
	public static void init() {}
}
