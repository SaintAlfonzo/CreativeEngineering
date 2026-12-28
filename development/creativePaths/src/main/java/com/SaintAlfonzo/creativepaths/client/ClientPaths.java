// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativepaths.client;

import com.SaintAlfonzo.creativepaths.donor.Donor;
import com.SaintAlfonzo.creativepaths.net.PathsNet;
import com.SaintAlfonzo.creativepaths.world.ViaRomanaBridge;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;

import java.util.HashSet;
import java.util.Set;

/**
 * The client side: the donor art pack ({@link DonorLooks}), the two screens, and the client half of the taken-over sign
 * click (a left click on a network sign is canceled here too, so the client does not predict breaking it).
 */
public final class ClientPaths {

	private static boolean serverActive;
	private static boolean warned;
	private static final Set<Long> SIGNS = new HashSet<>();

	private ClientPaths() {
	}

	public static void init(IEventBus modBus) {
		DonorLooks.register(modBus);
		MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGHEST, ClientPaths::onLeftClick);
		MinecraftForge.EVENT_BUS.addListener(ClientPaths::onLoggingOut);
	}

	public static void onStatus(PathsNet.Status m) {
		serverActive = m.active();
		boolean donor = Donor.present();
		if (serverActive && donor) ViaRomanaBridge.takeOverClicks(true);
		if (serverActive && !donor && !warned && Minecraft.getInstance().player != null) {
			warned = true;
			Minecraft.getInstance().player.sendSystemMessage(Donor.missingLine("your game"));
		}
		PathsNet.toServer(new PathsNet.Ready(donor));
	}

	public static void onSigns(PathsNet.Signs m) {
		SIGNS.clear();
		SIGNS.addAll(m.positions());
	}

	public static void onOpenList(PathsNet.OpenList m) {
		if (Donor.present()) Minecraft.getInstance().setScreen(new TravelListScreen(m));
	}

	public static void onOpenEdit(PathsNet.OpenEdit m) {
		if (Donor.present()) Minecraft.getInstance().setScreen(new SignEditScreen(m));
	}

	private static void onLeftClick(PlayerInteractEvent.LeftClickBlock event) {
		if (!event.getLevel().isClientSide() || !serverActive || event.getEntity().isShiftKeyDown()) return;
		if (SIGNS.contains(event.getPos().asLong())) event.setCanceled(true);
	}

	private static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
		serverActive = false;
		warned = false;
		SIGNS.clear();
		ViaRomanaBridge.takeOverClicks(false);
	}
}
