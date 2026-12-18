// SPDX-License-Identifier: GPL-3.0-only
package ce.shared;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

/**
 * The chat line a mod prints when its upstream (donor) jar is missing or not the pinned file and its feature therefore
 * stays off (feature_writeup/agent_notes/missing-upstream-warning.md). Written once here, compiled into each jar under
 * its own package like {@link DonorJars}. One instance per mod: {@code new DonorWarning("message.<modid>.donor_missing",
 * folder, jar)}, with a lang string that takes four arguments: where, the file name, the folder and the official address.
 *
 * The line is a yellow translatable component; the address is an aqua, underlined link that opens the jar's page.
 * {@link #tell} sends it at most once per player per game session.
 */
public final class DonorWarning {
	private final String langKey;
	private final String folder;
	private final DonorJars.Jar jar;
	private final Set<UUID> told = ConcurrentHashMap.newKeySet();

	public DonorWarning(String langKey, String folder, DonorJars.Jar jar) {
		this.langKey = langKey;
		this.folder = folder;
		this.jar = jar;
	}

	/** The line itself. {@code where} says whose game lacks the file ("the server", "your game"). */
	public Component line(String where) {
		return line(langKey, where, folder, jar);
	}

	/** The line for any key, for a caller that keeps its own sending (Creative Paths sends it per action too). */
	public static Component line(String langKey, String where, String folder, DonorJars.Jar jar) {
		String url = jar.url();
		MutableComponent link = Component.literal(url).withStyle(Style.EMPTY.withColor(ChatFormatting.AQUA).withUnderlined(true)
				.withClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL, url)));
		return Component.translatable(langKey, where, jar.file(), folder, link).withStyle(ChatFormatting.YELLOW);
	}

	/** "the server" on a dedicated server, "your game" otherwise (a client, or the server inside a single-player world). */
	public static String where(boolean dedicatedServer) {
		return dedicatedServer ? "the server" : "your game";
	}

	/** Sends the line to this player unless it was sent to them already this session. True when it was sent now. */
	public boolean tell(UUID player, String where, Consumer<Component> send) {
		if (!told.add(player)) return false;
		send.accept(line(where));
		return true;
	}

	/** Forgets who was told (a client leaving a world: the next world gets the line again). */
	public void reset() {
		told.clear();
	}
}
