// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.serverpack;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileTime;
import java.util.ArrayList;
import java.util.List;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * The game's side of the files it shares with the server launcher (feature_writeup/design_server_updates.md 7). No game
 * classes: tools/test_server_launcher.sh runs it against the real launcher.
 */
public final class LauncherLink {
	/** Something the launcher has to say to the admins; {@code at} is its time in milliseconds and grows with every message. */
	public record Message(long at, String text) {
	}

	private final Path folder;
	private FileTime read;
	private List<Message> messages = List.of();
	private long seen;

	public LauncherLink(Path server) {
		folder = server.resolve("updater");
	}

	/** Whether the launcher started this game; its files stay behind when somebody starts the game without it. */
	public static boolean present() {
		return System.getenv("CE_SERVER_LAUNCHER") != null;
	}

	/** Leaves a command for the launcher, which looks several times a second. */
	public void request(String command, String by) throws IOException {
		JsonObject r = new JsonObject();
		r.addProperty("command", command);
		r.addProperty("by", by);
		Path part = folder.resolve("request.json.part");
		Files.writeString(part, r.toString());
		Files.move(part, folder.resolve("request.json"), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
	}

	/** Messages since the last call; the first call only notes what is there. */
	public List<Message> news() {
		boolean first = read == null;
		refresh();
		List<Message> out = new ArrayList<>();
		for (Message m : messages) if (m.at > seen) out.add(m);
		if (!out.isEmpty()) seen = out.get(out.size() - 1).at;
		return first ? List.of() : out;
	}

	/** The newest message, or null when there is none younger than this. */
	public Message latest(long millis) {
		Message m = messages.isEmpty() ? null : messages.get(messages.size() - 1);
		return m == null || System.currentTimeMillis() - m.at > millis ? null : m;
	}

	private void refresh() {
		Path file = folder.resolve("status.json");
		try {
			FileTime changed = Files.exists(file) ? Files.getLastModifiedTime(file) : FileTime.fromMillis(0);
			if (changed.equals(read)) return;
			read = changed;
			if (changed.toMillis() == 0) return;
			List<Message> list = new ArrayList<>();
			for (JsonElement e : JsonParser.parseString(Files.readString(file)).getAsJsonObject().getAsJsonArray("messages")) {
				list.add(new Message(e.getAsJsonObject().get("at").getAsLong(), e.getAsJsonObject().get("text").getAsString()));
			}
			messages = list;
		} catch (IOException | RuntimeException e) {
			// not readable: the next change is read again
		}
	}

	/** Tells the launcher that the main thread is alive; without this for some minutes it restarts the game. */
	public void beat() {
		try {
			Files.writeString(folder.resolve("heartbeat"), Long.toString(System.currentTimeMillis()));
		} catch (IOException e) {
			// the disk is full or gone: the launcher must not take that for a hang, and an old file would look like one
			try {
				Files.deleteIfExists(folder.resolve("heartbeat"));
			} catch (IOException ignored) {
				// nothing more to do
			}
		}
	}

	/**
	 * What to tell somebody who may not join now, or null when joins are open: an update is about to start or is being
	 * checked, and a rollback would take their play away.
	 */
	public String closedReason() {
		Path file = folder.resolve("closed");
		if (!Files.exists(file)) return null;
		try {
			return Files.readString(file).strip();
		} catch (IOException e) {
			return "The server is updating. Try again in a few minutes.";
		}
	}

	public boolean closed() {
		return closedReason() != null;
	}
}
