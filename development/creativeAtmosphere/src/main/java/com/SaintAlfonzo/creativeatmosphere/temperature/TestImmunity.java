// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.network.NetworkEvent;

/**
 * Temperature immunity for test players (plan_cold_sweat.md 11.10, row temperature #112): no level effects, no
 * temperature damage, no frost and no body cue particles, so scratch shots and rows are not disturbed. Real players are
 * never immune: the switch is off in normal play.
 *
 * <ul>
 * <li>Creative Devtools' perf bots ({@code com.SaintAlfonzo.cdevperfbot.BotPlayer}, found by class name so Elements
 * does not depend on Devtools) and every Forge {@link FakePlayer}.</li>
 * <li>The capture player: a client started by {@code tools/client_capture/run_captures.py} has the system property
 * {@code cdevcapture.plan}; on login it sends {@link Claim}, and the server takes it only while Creative Devtools (a
 * dev-only jar, never in the pack) is loaded on the server. Cleared on logout.</li>
 * </ul>
 * Opt-out: a player carrying the scoreboard tag {@value #OPT_OUT_TAG} ({@code /tag <name> add ce_temp_on}) is never
 * immune, bot or capture player alike, so scratch rows can test bot temperature.
 */
public final class TestImmunity {

	private TestImmunity() {}

	private static final String BOT_PACKAGE = "com.SaintAlfonzo.cdevperfbot.";
	/** Scoreboard tag that switches immunity off for one player (scratch rows testing bot temperature). */
	public static final String OPT_OUT_TAG = "ce_temp_on";
	private static final Set<UUID> CAPTURE = ConcurrentHashMap.newKeySet();

	public static void register() {
		MinecraftForge.EVENT_BUS.addListener(TestImmunity::onLogout);
	}

	public static boolean immune(Player player) {
		if (player.getTags().contains(OPT_OUT_TAG)) return false;
		if (player instanceof FakePlayer) return true;
		if (player.getClass().getName().startsWith(BOT_PACKAGE)) return true;
		return !CAPTURE.isEmpty() && CAPTURE.contains(player.getUUID());
	}

	/** Whether this JVM is a capture client (run_captures.py sets the property). */
	public static boolean captureClient() {
		String plan = System.getProperty("cdevcapture.plan");
		return plan != null && !plan.isBlank();
	}

	/** The server accepts a capture claim only with the dev-only Creative Devtools jar loaded. */
	static boolean claimsAccepted() {
		return ModList.get() != null && ModList.get().isLoaded("creativedevtools");
	}

	private static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
		CAPTURE.remove(event.getEntity().getUUID());
	}

	/** Client to server: "this client is the capture player". No payload. */
	public record Claim() {
		void encode(FriendlyByteBuf buf) {}

		static Claim decode(FriendlyByteBuf buf) {
			return new Claim();
		}

		void handle(Supplier<NetworkEvent.Context> ctx) {
			NetworkEvent.Context c = ctx.get();
			ServerPlayer sender = c.getSender();
			if (sender != null && claimsAccepted()) {
				c.enqueueWork(() -> CAPTURE.add(sender.getUUID()));
			}
			c.setPacketHandled(true);
		}
	}
}
