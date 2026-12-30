// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.client.title;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * Which dimensions the player has entered on each world or server, on this computer only:
 * {@code local/creativecompat/title_panorama.json} in the game folder. Worlds and servers are kept as hashes, so the file
 * holds no world name or address. Read once at the start for the title panorama, written when something new is entered.
 */
public final class VisitRecord {

	private static final Logger LOGGER = LoggerFactory.getLogger("creativecompat");
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	/** The file's shape. */
	private static final class Data {
		String shown = "";
		String lastJoined = "";
		Map<String, Set<String>> entered = new TreeMap<>();
	}

	private final Path file;
	private final Data data;

	private VisitRecord(Path file, Data data) {
		this.file = file;
		this.data = data;
	}

	/** An unreadable or missing file reads as an empty record. */
	public static VisitRecord load(Path file) {
		Data data = null;
		if (Files.isRegularFile(file)) {
			try {
				data = GSON.fromJson(Files.readString(file), Data.class);
			} catch (IOException | JsonParseException e) {
				LOGGER.warn("[title panorama] {} is not readable, starting a new one", file.getFileName(), e);
			}
		}
		if (data == null) data = new Data();
		if (data.shown == null) data.shown = "";
		if (data.lastJoined == null) data.lastJoined = "";
		if (data.entered == null) data.entered = new TreeMap<>();
		return new VisitRecord(file, data);
	}

	/** The key of a world or server; {@code id} says what it is ({@code "world:"} and its folder, {@code "server:"} and its address). */
	public static String key(String id) {
		try {
			byte[] hash = MessageDigest.getInstance("SHA-256").digest(id.getBytes(StandardCharsets.UTF_8));
			return String.format("%064x", new BigInteger(1, hash)).substring(0, 16);
		} catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException(e);
		}
	}

	public String shown() {
		return data.shown;
	}

	public void show(String base) {
		if (base.equals(data.shown)) return;
		data.shown = base;
		save();
	}

	/** The dimensions entered on the world or server joined last. */
	public Set<String> visitedOnLast() {
		Set<String> entered = data.entered.get(data.lastJoined);
		return entered == null ? Set.of() : Set.copyOf(entered);
	}

	/** The player is in {@code dimension} on {@code key}, which is now the last one joined. */
	public void enter(String key, String dimension) {
		boolean changed = !key.equals(data.lastJoined);
		data.lastJoined = key;
		changed |= data.entered.computeIfAbsent(key, k -> new TreeSet<>()).add(dimension);
		if (changed) save();
	}

	private void save() {
		try {
			Files.createDirectories(file.getParent());
			Path next = file.resolveSibling(file.getFileName() + ".new");
			Files.writeString(next, GSON.toJson(data));
			Files.move(next, file, StandardCopyOption.REPLACE_EXISTING);
		} catch (IOException e) {
			LOGGER.warn("[title panorama] {} not written", file.getFileName(), e);
		}
	}
}
