// SPDX-License-Identifier: GPL-3.0-only
// Derived from Room For Two 0.2.0 ForgeNetworkRegistry.java (Sir_Cow, MIT, see NOTICE-upstream-MIT.txt), recovered from
// the release jar with Vineflower and Mojang names. Fork change (room-for-two-fork #2): after a slot update the client
// rebuilds the hitboxes of the sleeping villagers in it (SleepingHitboxRefresh); the rest is unchanged.
package sircow.roomfortwo.network;

import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.NetworkEvent.Context;
import net.minecraftforge.network.simple.SimpleChannel;
import sircow.roomfortwo.Constants;
import sircow.roomfortwo.client.SleepingHitboxRefresh;
import sircow.roomfortwo.util.BedOccupancyTracker;

@EventBusSubscriber(
	modid = "roomfortwo",
	bus = Bus.MOD
)
public class ForgeNetworkRegistry {
	private static final String PROTOCOL_VERSION = "1";
	public static final SimpleChannel INSTANCE = NetworkRegistry.newSimpleChannel(Constants.id("main"), () -> "1", "1"::equals, "1"::equals);

	@SubscribeEvent
	public static void onCommonSetup(FMLCommonSetupEvent event) {
		INSTANCE.registerMessage(
			0, BedOccupancySyncPayload.class, BedOccupancySyncPayload::encode, BedOccupancySyncPayload::new, ForgeNetworkRegistry::handleClientPayload
		);
	}

	private static void handleClientPayload(BedOccupancySyncPayload payload, Supplier<Context> contextSupplier) {
		Context context = contextSupplier.get();
		context.enqueueWork(() -> Minecraft.getInstance().execute(() -> {
			BedOccupancyTracker.updateClientCache(payload.entitySlots());
			SleepingHitboxRefresh.refresh(payload.entitySlots().keySet());
		}));
		context.setPacketHandled(true);
	}
}
