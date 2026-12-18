// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativepaths.donor;

import com.SaintAlfonzo.creativepaths.CreativePaths;
import com.SaintAlfonzo.creativepaths.shared.DonorJars;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;

import java.util.concurrent.CompletableFuture;

/**
 * The Via Romana 2.2.3 donor jar (R78, D116): fetched in the background from the mod constructor on, on each side that
 * runs the game. Without it the addon stays off: it registers its item but changes nothing, Via Romana 1.1.3 works as
 * before, and the player gets one chat line that names the file and its official address.
 */
public final class Donor {

	private static CompletableFuture<String> problems = CompletableFuture.completedFuture("\n  not checked yet");

	private Donor() {
	}

	/** From the mod constructor. */
	public static void start() {
		problems = new CompletableFuture<>();
		Thread fetch = new Thread(() -> {
			try {
				problems.complete(DonorJars.fetchMissing(UpstreamJars.FOLDER, UpstreamJars.VIA_ROMANA_223));
			} catch (Throwable t) {
				problems.complete("\n  " + t);
			}
		}, "Creative Paths donor jar");
		fetch.setDaemon(true);
		fetch.start();
	}

	/** Whether the check (and any download) has finished. */
	public static boolean decided() {
		return problems.isDone();
	}

	/** True when the jar is in place with the pinned sha1. False while still downloading. */
	public static boolean present() {
		return problems.isDone() && problems.getNow("x").isEmpty();
	}

	/** What is wrong, for the log; empty when the jar is in place. */
	public static String problems() {
		return problems.isDone() ? problems.getNow("") : "\n  still being checked or downloaded";
	}

	/** Waits up to {@code millis} for the check; true when it finished. */
	public static boolean await(long millis) {
		try {
			problems.get(millis, java.util.concurrent.TimeUnit.MILLISECONDS);
			return true;
		} catch (java.util.concurrent.TimeoutException e) {
			return false;
		} catch (java.util.concurrent.ExecutionException e) {
			return true;
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			return false;
		}
	}

	/**
	 * The chat line of a missing donor: the file, the folder, and the official address (Modrinth), which opens on a
	 * click. {@code where} says whose game lacks it ("the server", "this game").
	 */
	public static Component missingLine(String where) {
		String url = UpstreamJars.VIA_ROMANA_223.url();
		MutableComponent link = Component.literal(url).withStyle(Style.EMPTY.withColor(ChatFormatting.AQUA).withUnderlined(true)
				.withClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL, url)));
		return Component.translatable("message." + CreativePaths.MOD_ID + ".donor_missing", where, UpstreamJars.VIA_ROMANA_223.file(),
				UpstreamJars.FOLDER, link).withStyle(ChatFormatting.YELLOW);
	}
}
