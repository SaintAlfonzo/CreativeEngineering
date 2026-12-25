// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.decor;

import com.SaintAlfonzo.creativeengineering.CreativeEngineering;
import com.SaintAlfonzo.creativeengineering.shared.BuiltInPacks;
import com.github.talrey.createdeco.blocks.CageLampBlock;
import com.github.talrey.createdeco.blocks.CatwalkBlock;
import com.github.talrey.createdeco.blocks.CatwalkStairBlock;
import com.github.talrey.createdeco.blocks.HullBlock;
import com.github.talrey.createdeco.blocks.SupportBlock;
import com.github.talrey.createdeco.blocks.VerticalSlabBlock;
import com.github.talrey.createdeco.connected.CatwalkCTBehaviour;
import com.github.talrey.createdeco.connected.SheetMetalCTBehaviour;
import com.github.talrey.createdeco.connected.SheetMetalSlabCTBehaviour;
import com.github.talrey.createdeco.connected.SheetMetalVertCTBehaviour;
import com.github.talrey.createdeco.items.CatwalkBlockItem;
import com.mojang.logging.LogUtils;
import com.mojang.math.Vector3f;
import com.simibubi.create.content.decoration.MetalLadderBlock;
import com.simibubi.create.foundation.block.connected.AllCTTypes;
import com.simibubi.create.foundation.block.connected.CTSpriteShiftEntry;
import com.simibubi.create.foundation.block.connected.CTSpriteShifter;
import com.simibubi.create.foundation.data.CreateRegistrate;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Material;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegisterEvent;
import net.minecraftforge.registries.RegistryObject;
import org.slf4j.Logger;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Create Deco's metal set in rose gold (row metal-and-materials #4; plan_scratchpad_1214 R34, D107): its public block classes
 * with the values of its gold blocks (Registration, SheetMetal, MetalDecoBuilders and Props in Create Deco 1.3.3). Looks and
 * loot tables come out of the installed jars while the game loads ({@link RoseGoldFiles}); recipes and tags are the pack's
 * scripts. Registered only with Create Deco. Left out: the coin stack (D107) and the panel bars.
 */
public final class RoseGoldDecor {
	private static final Logger LOGGER = LogUtils.getLogger();
	private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, CreativeEngineering.MODID);
	private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, CreativeEngineering.MODID);

	private static final RegistryObject<Block> SHEET_METAL = block("rose_gold_sheet_metal", () -> new Block(metal()));
	private static final RegistryObject<Block> SHEET_SLAB = block("rose_gold_sheet_slab", () -> new SlabBlock(metal()));
	private static final RegistryObject<Block> SHEET_SLAB_VERT = block("rose_gold_sheet_slab_vert", () -> new VerticalSlabBlock(metal()));
	private static final RegistryObject<Block> SHEET_STAIRS = block("rose_gold_sheet_stairs",
			() -> new StairBlock(() -> SHEET_METAL.get().defaultBlockState(), metal()));
	/** The gold bars ask for no tool either. */
	private static final RegistryObject<Block> BARS = block("rose_gold_bars", () -> new IronBarsBlock(
			BlockBehaviour.Properties.of(Material.METAL).noOcclusion().strength(5, 6).sound(SoundType.NETHERITE_BLOCK)));
	private static final RegistryObject<Block> MESH_FENCE = block("rose_gold_mesh_fence", () -> new FenceBlock(metal().sound(SoundType.CHAIN)));
	private static final RegistryObject<Block> HULL = block("rose_gold_hull", () -> new HullBlock(
			metal().noOcclusion().isViewBlocking((state, level, pos) -> false)));
	private static final RegistryObject<Block> CATWALK = block("rose_gold_catwalk", () -> new CatwalkBlock(metal().noOcclusion()),
			block -> new CatwalkBlockItem((CatwalkBlock) block, item()));
	private static final RegistryObject<Block> CATWALK_STAIRS = block("rose_gold_catwalk_stairs", () -> new CatwalkStairBlock(metal().noOcclusion()));
	private static final RegistryObject<Block> LADDER = block("rose_gold_ladder", () -> new MetalLadderBlock(
			BlockBehaviour.Properties.copy(Blocks.LADDER).sound(SoundType.COPPER)));
	private static final RegistryObject<Block> SUPPORT = block("rose_gold_support", () -> new SupportBlock(metal().noOcclusion()
			.isViewBlocking((state, level, pos) -> false).isSuffocating((state, level, pos) -> false)));
	private static final List<RegistryObject<Block>> LAMPS = List.of(lamp("yellow"), lamp("red"), lamp("green"), lamp("blue"));

	private RoseGoldDecor() {
	}

	public static void register(IEventBus modBus) {
		BLOCKS.register(modBus);
		ITEMS.register(modBus);
		modBus.addListener(RoseGoldDecor::onAddPackFinders);
		if (FMLEnvironment.dist.isClient()) {
			modBus.addListener(RoseGoldDecor::onRegisterItems);
			modBus.addListener((FMLClientSetupEvent event) -> event.enqueueWork(Client::setRenderLayers));
		}
	}

	private static BlockBehaviour.Properties metal() {
		return BlockBehaviour.Properties.of(Material.METAL).strength(5, 6).requiresCorrectToolForDrops().sound(SoundType.NETHERITE_BLOCK);
	}

	private static Item.Properties item() {
		return new Item.Properties().tab(CreativeModeTab.TAB_DECORATIONS);
	}

	private static RegistryObject<Block> block(String id, Supplier<Block> block) {
		return block(id, block, made -> new BlockItem(made, item()));
	}

	private static RegistryObject<Block> block(String id, Supplier<Block> block, Function<Block, Item> item) {
		RegistryObject<Block> made = BLOCKS.register(id, block);
		ITEMS.register(id, () -> item.apply(made.get()));
		return made;
	}

	/** Create Deco gives all four lamp colors the same spark color. */
	private static RegistryObject<Block> lamp(String color) {
		return block(color + "_rose_gold_lamp", () -> new CageLampBlock(BlockBehaviour.Properties.of(Material.METAL).noOcclusion()
				.strength(0.5F).sound(SoundType.LANTERN).lightLevel(state -> state.getValue(BlockStateProperties.LIT) ? 15 : 0),
				new Vector3f(0.3F, 0.3F, 0)));
	}

	private static void onAddPackFinders(AddPackFindersEvent event) {
		BuiltInPacks.addUpstream(event, "creativeengineering_rose_gold", "Rose gold blocks, made from Create Deco's gold ones",
				Files.ASSETS, Files.DATA);
	}

	/** Each half is built once per game start, on the first read. */
	private static final class Files implements Supplier<Map<String, byte[]>> {
		static final Files ASSETS = new Files(RoseGoldFiles::assets), DATA = new Files(RoseGoldFiles::data);

		@FunctionalInterface
		private interface Maker {
			RoseGoldFiles.Made make(List<String> ids, RoseGoldFiles.Jar jar) throws IOException;
		}

		private final Maker maker;
		private Map<String, byte[]> files;

		private Files(Maker maker) {
			this.maker = maker;
		}

		@Override
		public synchronized Map<String, byte[]> get() {
			if (files != null) return files;
			files = Map.of();
			long start = System.nanoTime();
			try {
				List<String> ids = BLOCKS.getEntries().stream().map(block -> block.getId().getPath()).toList();
				RoseGoldFiles.Made made = maker.make(ids, BuiltInPacks::modFile);
				files = made.files();
				LOGGER.info("[creativeengineering] Rose gold blocks: {} files made in {} ms", files.size(),
						(System.nanoTime() - start) / 1_000_000);
				if (!made.missing().isEmpty()) LOGGER.warn("[creativeengineering] Rose gold blocks: not found {}", made.missing());
			} catch (IOException | RuntimeException e) {
				LOGGER.error("[creativeengineering] Rose gold blocks have no looks or drops", e);
			}
			return files;
		}
	}

	/** The item registry comes after the blocks: the first moment the block ids exist, and before any texture or model. */
	private static void onRegisterItems(RegisterEvent event) {
		if (event.getRegistryKey().equals(Registry.ITEM_REGISTRY)) Client.connectTextures();
	}

	/** Create's connected textures and the render layers, loaded only on a client. */
	private static final class Client {
		static void connectTextures() {
			CTSpriteShiftEntry sheet = shift(AllCTTypes.VERTICAL, "sheet_metal/rose_gold_sheet_metal");
			CreateRegistrate.connectedTextures(() -> new SheetMetalCTBehaviour(sheet)).accept(SHEET_METAL.get());
			CreateRegistrate.connectedTextures(() -> new SheetMetalCTBehaviour(sheet)).accept(SHEET_STAIRS.get());
			CreateRegistrate.connectedTextures(() -> new SheetMetalSlabCTBehaviour(sheet)).accept(SHEET_SLAB.get());
			CreateRegistrate.connectedTextures(() -> new SheetMetalVertCTBehaviour(sheet)).accept(SHEET_SLAB_VERT.get());
			CTSpriteShiftEntry top = shift(AllCTTypes.OMNIDIRECTIONAL, "catwalks/rose_gold_catwalk");
			CreateRegistrate.connectedTextures(() -> new CatwalkCTBehaviour(top)).accept(CATWALK.get());
		}

		private static CTSpriteShiftEntry shift(AllCTTypes type, String sprite) {
			ResourceLocation plain = new ResourceLocation(CreativeEngineering.MODID, "block/palettes/" + sprite);
			return CTSpriteShifter.getCT(type, plain, new ResourceLocation(plain.getNamespace(), plain.getPath() + "_connected"));
		}

		/** Set by code, as Create Deco does: the models are its own and name no layer. */
		@SuppressWarnings("removal")
		static void setRenderLayers() {
			for (RegistryObject<Block> block : List.of(BARS, MESH_FENCE, HULL, CATWALK, CATWALK_STAIRS)) {
				ItemBlockRenderTypes.setRenderLayer(block.get(), RenderType.cutoutMipped());
			}
			for (RegistryObject<Block> block : LAMPS) ItemBlockRenderTypes.setRenderLayer(block.get(), RenderType.cutoutMipped());
			ItemBlockRenderTypes.setRenderLayer(LADDER.get(), RenderType.cutout());
			ItemBlockRenderTypes.setRenderLayer(SUPPORT.get(), RenderType.translucent());
		}
	}
}
