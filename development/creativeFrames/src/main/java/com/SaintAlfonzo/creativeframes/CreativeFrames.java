// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes;

import com.SaintAlfonzo.creativecommon.swap.ItemMerges;
import com.SaintAlfonzo.creativeframes.convert.Conversion;
import com.SaintAlfonzo.creativeframes.convert.FrameStacks;
import com.SaintAlfonzo.creativeframes.convert.GameEnv;
import com.SaintAlfonzo.creativeframes.schematic.FrameSchematics;
import com.SaintAlfonzo.creativeframes.stack.Lines;
import com.SaintAlfonzo.creativeframes.stack.Stacking;
import com.SaintAlfonzo.creativeframes.table.FrameTable;
import com.SaintAlfonzo.creativeframes.tools.DoorBlueprint;
import com.SaintAlfonzo.creativeframes.tools.ToolClicks;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.ForgeRegistries;
import org.slf4j.Logger;

/** Creative Frames: one set of framed blocks out of FramedBlocks and Create copycats (feature_writeup/plan_creative_frames.md). */
@Mod(CreativeFrames.ID)
public final class CreativeFrames {

	public static final String ID = "creativeframes";
	public static final Logger LOGGER = LogUtils.getLogger();

	public CreativeFrames() {
		ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, FramesConfig.SPEC);
		IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
		FrameRegistry.register(bus);
		bus.addListener(this::commonSetup);
		MinecraftForge.EVENT_BUS.register(Conversion.class);
		LOGGER.info("[creativeframes] block table: {} rows, {} old ids with a new block", FrameTable.get().rows().size(),
				FrameTable.get().converts().size());
	}

	private void commonSetup(FMLCommonSetupEvent event) {
		event.enqueueWork(() -> {
			FrameRegistry.addGateToCopycats();
			ToolClicks.register();
			Stacking.register();
			Lines.register();
			DoorBlueprint.register();
			FrameSchematics.register();
		});
		event.enqueueWork(() -> ItemMerges.addRules(FrameStacks.rules(FrameTable.get().converts(),
				id -> ForgeRegistries.ITEMS.containsKey(new ResourceLocation(id)), GameEnv.INSTANCE,
				() -> Conversion.READY && FramesConfig.CONVERT_STACKS.get()), Conversion.READY && FramesConfig.CONVERT_STACKS.get() ? "frames1" : "frames0"));
	}

	public static ResourceLocation id(String path) {
		return new ResourceLocation(ID, path);
	}
}
