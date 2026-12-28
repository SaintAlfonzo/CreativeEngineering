// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes.client;

import com.SaintAlfonzo.creativeframes.CreativeFrames;
import com.SaintAlfonzo.creativeframes.FrameRegistry;
import com.SaintAlfonzo.creativeframes.tools.TallDoors;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.registries.RegistryObject;
import xfacthd.framedblocks.api.FramedBlocksClientAPI;
import xfacthd.framedblocks.client.data.ghost.DoorGhostRenderBehaviour;

/** Client side of the new blocks: tint of the inner block and placement previews. */
@Mod.EventBusSubscriber(modid = CreativeFrames.ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class FramesClient {

	private FramesClient() {}

	@SubscribeEvent
	public static void setup(FMLClientSetupEvent event) {
		FramedBlocksClientAPI api = FramedBlocksClientAPI.getInstance();
		api.registerGhostRenderBehaviour(new DoorGhostRenderBehaviour(), FrameRegistry.DOORS.values().stream().map(RegistryObject::get).toArray(Block[]::new));
		api.registerGhostRenderBehaviour(new CopycatPreview(), CopycatPreview.items());
		Block[] tall = TallDoors.blocks();
		if (tall.length > 0) api.registerGhostRenderBehaviour(new TallDoorPreview(), tall);
	}

	@SubscribeEvent
	public static void colors(RegisterColorHandlersEvent.Block event) {
		event.register(FramedBlocksClientAPI.getInstance().defaultBlockColor(), FrameRegistry.framed().toArray(Block[]::new));
		Block[] tall = TallDoors.blocks();
		if (tall.length > 0) event.register(FramedBlocksClientAPI.getInstance().defaultBlockColor(), tall);
	}
}
