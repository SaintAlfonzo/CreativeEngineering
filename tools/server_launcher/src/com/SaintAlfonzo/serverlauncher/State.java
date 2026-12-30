// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.serverlauncher;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;

/** updater/state.json: what is installed, and an update that is not finished. Survives a power cut at any point. */
final class State {
	static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

	enum Phase {
		NONE,
		APPLYING,    // files are being changed; the game is not running. A new start puts the old files back
		RESTORING,   // files and world from before are being put back; a new start does it again
		CHECKING,    // first start; players may not join yet
		WATCHING     // players may join; a crash still goes back
	}

	Pack installed;
	Phase phase = Phase.NONE;
	String backup;           // folder name in updater/backups of the unfinished update
	long watchUntil;         // wall clock, milliseconds
	List<Long> bad = new ArrayList<>();      // numbers of versions that failed here

	static State load(Path file) throws IOException {
		if (!Files.exists(file)) return new State();
		try {
			State s = GSON.fromJson(Files.readString(file), State.class);
			if (s != null && s.phase != null) return s;
		} catch (JsonSyntaxException e) {
			// below
		}
		throw new IOException(file + " is damaged; move it away to start fresh");
	}

	void save(Path file) throws IOException {
		write(file, this);
	}

	static void write(Path file, Object value) throws IOException {
		Files.createDirectories(file.getParent());
		Path part = file.resolveSibling(file.getFileName() + ".part");
		Files.writeString(part, GSON.toJson(value));
		Files.move(part, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
	}
}
