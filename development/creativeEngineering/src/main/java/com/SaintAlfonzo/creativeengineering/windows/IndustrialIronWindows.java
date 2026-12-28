// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.windows;

import com.SaintAlfonzo.creativeengineering.CreativeEngineering;
import com.SaintAlfonzo.creativeengineering.donor.Create6Looks;
import com.simibubi.create.content.decoration.palettes.ConnectedGlassPaneBlock;
import com.simibubi.create.content.decoration.palettes.WindowBlock;
import com.simibubi.create.foundation.block.connected.AllCTTypes;
import com.simibubi.create.foundation.block.connected.CTSpriteShiftEntry;
import com.simibubi.create.foundation.block.connected.CTSpriteShifter;
import com.simibubi.create.foundation.block.connected.CTType;
import com.simibubi.create.foundation.block.connected.ConnectedTextureBehaviour;
import com.simibubi.create.foundation.block.connected.GlassPaneCTBehaviour;
import com.simibubi.create.foundation.block.connected.HorizontalCTBehaviour;
import com.simibubi.create.foundation.data.CreateRegistrate;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MaterialColor;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegisterEvent;
import net.minecraftforge.registries.RegistryObject;

/**
 * Create 6's industrial iron window and pane as our own blocks (R86, mod-integration #234; feature_writeup/create_6.md),
 * made the way Create 0.5.1 makes its ornate iron window: its window and pane classes, with a frame that runs around the
 * whole wall. The four sprites {@code creativeengineering:block/industrial_iron_window*} are no files of this jar:
 * {@link Create6Looks} serves them from the Create 6 donor jar, or 0.5.1's
 * ornate iron window without it, whose frames join only top to bottom. Registered only with Create.
 */
public final class IndustrialIronWindows {
	private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, CreativeEngineering.MODID);
	private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, CreativeEngineering.MODID);

	private static final String WINDOW_ID = "industrial_iron_window";
	private static final RegistryObject<Block> WINDOW = BLOCKS.register(WINDOW_ID, () -> new WindowBlock(
			BlockBehaviour.Properties.copy(Blocks.GLASS).color(MaterialColor.COLOR_GRAY)
					.isValidSpawn((state, level, pos, type) -> false).isRedstoneConductor((state, level, pos) -> false)
					.isSuffocating((state, level, pos) -> false).isViewBlocking((state, level, pos) -> false), false));
	private static final RegistryObject<Block> PANE = BLOCKS.register(WINDOW_ID + "_pane", () -> new ConnectedGlassPaneBlock(
			BlockBehaviour.Properties.copy(Blocks.GLASS_PANE).color(MaterialColor.COLOR_GRAY)));

	private IndustrialIronWindows() {
	}

	public static void register(IEventBus modBus) {
		for (RegistryObject<Block> block : java.util.List.of(WINDOW, PANE)) {
			ITEMS.register(block.getId().getPath(), () -> new BlockItem(block.get(), new Item.Properties().tab(CreativeModeTab.TAB_BUILDING_BLOCKS)));
		}
		BLOCKS.register(modBus);
		ITEMS.register(modBus);
		if (FMLEnvironment.dist.isClient()) modBus.addListener(IndustrialIronWindows::onRegisterItems);
	}

	/** The item registry comes after the blocks: the first moment both block ids exist, and before any texture or model. */
	private static void onRegisterItems(RegisterEvent event) {
		if (event.getRegistryKey().equals(Registry.ITEM_REGISTRY)) Client.connectTextures();
	}

	/** Create's connected texture classes, loaded only on a client. */
	private static final class Client {
		static void connectTextures() {
			CTSpriteShiftEntry shift = CTSpriteShifter.getCT(new Joining(), sprite(WINDOW_ID), sprite(WINDOW_ID + "_connected"));
			CreateRegistrate.connectedTextures(() -> new HorizontalCTBehaviour(shift)).accept(WINDOW.get());
			CreateRegistrate.connectedTextures(() -> new GlassPaneCTBehaviour(shift)).accept(PANE.get());
		}

		private static ResourceLocation sprite(String name) {
			return new ResourceLocation(CreativeEngineering.MODID, "block/" + name);
		}

		/** Create 6's connected sheet has 4 x 4 tiles, the borrowed ornate one 2 x 2; which one it is shows only when the pack is read. */
		private static final class Joining implements CTType {
			private static AllCTTypes now() {
				return Create6Looks.windowIsBorrowed() ? AllCTTypes.VERTICAL : AllCTTypes.RECTANGLE;
			}

			@Override
			public ResourceLocation getId() {
				return new ResourceLocation(CreativeEngineering.MODID, WINDOW_ID);
			}

			@Override
			public int getSheetSize() {
				return now().getSheetSize();
			}

			@Override
			public ConnectedTextureBehaviour.ContextRequirement getContextRequirement() {
				return now().getContextRequirement();
			}

			@Override
			public int getTextureIndex(ConnectedTextureBehaviour.CTContext context) {
				return now().getTextureIndex(context);
			}
		}
	}
}
