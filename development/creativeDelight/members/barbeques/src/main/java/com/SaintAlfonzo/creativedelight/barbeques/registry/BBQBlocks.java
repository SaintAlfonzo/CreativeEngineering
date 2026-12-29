package com.SaintAlfonzo.creativedelight.barbeques.registry;

import com.SaintAlfonzo.creativedelight.barbeques.BarbequesDelight;
import com.SaintAlfonzo.creativedelight.barbeques.block.BasinBlock;
import com.SaintAlfonzo.creativedelight.barbeques.block.BasinBlockEntity;
import com.SaintAlfonzo.creativedelight.barbeques.block.GrillBlock;
import com.SaintAlfonzo.creativedelight.barbeques.block.GrillBlockEntity;
import com.SaintAlfonzo.creativedelight.barbeques.block.TrayBlock;
import com.SaintAlfonzo.creativedelight.barbeques.block.TrayBlockEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.Material;
import net.minecraft.world.level.material.MaterialColor;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Stream;

/**
 * The grill, the basin and tray in each vanilla wood and in nine modded ones, and their block entities. Ids and properties as 1.3.0's BBQDBlocks;
 * oak keeps 1.3.0's plain {@code basin} / {@code tray} ids, the other woods are {@code <wood>_basin} / {@code <wood>_tray}.
 */
public final class BBQBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, BarbequesDelight.MODID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, BarbequesDelight.MODID);

    public static final RegistryObject<GrillBlock> GRILL = BLOCKS.register("grill", () -> new GrillBlock(
            BlockBehaviour.Properties.of(Material.METAL, MaterialColor.METAL).strength(0.5F, 6.0F).sound(SoundType.LANTERN)
                    .noOcclusion().lightLevel(GrillBlock::lightLevel)));
    /** Basin and tray show the wood's planks and copy the planks' properties. */
    public enum Wood {
        OAK, SPRUCE, BIRCH, JUNGLE, ACACIA, DARK_OAK, MANGROVE, CRIMSON, WARPED;

        public final String key = name().toLowerCase(Locale.ROOT);

        /** {@code basin} for oak (1.3.0's id), {@code <wood>_basin} for the rest. */
        public String id(String base) {
            return this == OAK ? base : key + "_" + base;
        }

        Block planks() {
            return switch (this) {
                case OAK -> Blocks.OAK_PLANKS;
                case SPRUCE -> Blocks.SPRUCE_PLANKS;
                case BIRCH -> Blocks.BIRCH_PLANKS;
                case JUNGLE -> Blocks.JUNGLE_PLANKS;
                case ACACIA -> Blocks.ACACIA_PLANKS;
                case DARK_OAK -> Blocks.DARK_OAK_PLANKS;
                case MANGROVE -> Blocks.MANGROVE_PLANKS;
                case CRIMSON -> Blocks.CRIMSON_PLANKS;
                case WARPED -> Blocks.WARPED_PLANKS;
            };
        }
    }

    public static final Map<Wood, RegistryObject<BasinBlock>> BASINS = woods("basin", BasinBlock::new);
    /** Modded wood and the mod it comes from (plan_wood_kitchen.md): basin and tray register only with that mod. */
    private static final String[][] MODDED_WOODS = {{"ancient", "quark"}, {"azalea", "quark"}, {"blossom", "quark"},
            {"twisted", "architects_palette"}, {"cherry", "vinery"}, {"bamboo", "quark"}, {"driftwood", "upgrade_aquatic"},
            {"dreamwood", "botania"}, {"treated_wood", "immersiveengineering"}};
    /** Block id -> basin, for the modded woods whose mod is loaded. */
    public static final Map<String, RegistryObject<BasinBlock>> MODDED_BASINS = modded("basin", BasinBlock::new);
    public static final Map<Wood, RegistryObject<TrayBlock>> TRAYS = woods("tray", TrayBlock::new);
    public static final Map<String, RegistryObject<TrayBlock>> MODDED_TRAYS = modded("tray", TrayBlock::new);
    public static final RegistryObject<BasinBlock> BASIN = BASINS.get(Wood.OAK);
    public static final RegistryObject<TrayBlock> TRAY = TRAYS.get(Wood.OAK);

    private static <B extends Block> Map<Wood, RegistryObject<B>> woods(String base, Function<BlockBehaviour.Properties, B> factory) {
        Map<Wood, RegistryObject<B>> map = new EnumMap<>(Wood.class);
        for (Wood wood : Wood.values()) {
            map.put(wood, BLOCKS.register(wood.id(base), () -> factory.apply(BlockBehaviour.Properties.copy(wood.planks()).noOcclusion())));
        }
        return Collections.unmodifiableMap(map);
    }

    /** Oak planks' properties: the wood's own planks may not be registered yet. */
    private static <B extends Block> Map<String, RegistryObject<B>> modded(String base, Function<BlockBehaviour.Properties, B> factory) {
        Map<String, RegistryObject<B>> map = new LinkedHashMap<>();
        for (String[] wood : MODDED_WOODS) {
            if (!ModList.get().isLoaded(wood[1])) continue;
            String id = wood[0] + "_" + base;
            map.put(id, BLOCKS.register(id, () -> factory.apply(BlockBehaviour.Properties.copy(Blocks.OAK_PLANKS).noOcclusion())));
        }
        return Collections.unmodifiableMap(map);
    }

    private static Block[] all(Map<Wood, ? extends RegistryObject<? extends Block>> vanilla, Map<String, ? extends RegistryObject<? extends Block>> modded) {
        return Stream.concat(vanilla.values().stream(), modded.values().stream()).map(RegistryObject::get).toArray(Block[]::new);
    }

    @SuppressWarnings("DataFlowIssue")
    public static final RegistryObject<BlockEntityType<GrillBlockEntity>> GRILL_BE = BLOCK_ENTITIES.register("grill",
            () -> BlockEntityType.Builder.of(GrillBlockEntity::new, GRILL.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final RegistryObject<BlockEntityType<BasinBlockEntity>> BASIN_BE = BLOCK_ENTITIES.register("basin",
            () -> BlockEntityType.Builder.of(BasinBlockEntity::new, all(BASINS, MODDED_BASINS)).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final RegistryObject<BlockEntityType<TrayBlockEntity>> TRAY_BE = BLOCK_ENTITIES.register("tray",
            () -> BlockEntityType.Builder.of(TrayBlockEntity::new, all(TRAYS, MODDED_TRAYS)).build(null));

    private BBQBlocks() {
    }
}
