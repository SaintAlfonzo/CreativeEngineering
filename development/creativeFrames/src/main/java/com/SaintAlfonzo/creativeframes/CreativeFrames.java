// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes;

import com.SaintAlfonzo.creativeframes.table.FrameTable;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

/** Creative Frames: one set of framed blocks out of FramedBlocks and Create copycats (feature_writeup/plan_creative_frames.md). */
@Mod(CreativeFrames.ID)
public final class CreativeFrames {

	public static final String ID = "creativeframes";
	public static final Logger LOGGER = LogUtils.getLogger();

	public CreativeFrames() {
		ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, FramesConfig.SPEC);
		FrameRegistry.register(FMLJavaModLoadingContext.get().getModEventBus());
		LOGGER.info("[creativeframes] block table: {} rows, {} old ids with a new block", FrameTable.get().rows().size(),
				FrameTable.get().converts().size());
	}

	public static ResourceLocation id(String path) {
		return new ResourceLocation(ID, path);
	}
}
