// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedevtools.dump;

import com.google.gson.JsonObject;
import com.google.gson.internal.Streams;
import com.google.gson.stream.JsonWriter;
import com.mojang.logging.LogUtils;

import java.io.IOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

import net.minecraftforge.fml.loading.FMLPaths;

import org.slf4j.Logger;

/**
 * Dump files are written off the server tick (plan_serious_fixes.md D7, ruling BUG-N1; server-stability #5: a
 * JsonIO.write inside a dump command held the tick for 326 s). The dump gathers its data on the tick as before and
 * hands the finished tree here; one worker thread serializes and writes the files in the order they came in, then logs
 * {@code [creativedevtools] dump written: <path>} (and {@code dump writer idle} once the queue is empty), so a test row
 * waits for that line instead of the command's chat reply. The worker is not a daemon: a server stop still finishes
 * the queue; it ends itself after 5 s idle.
 */
public final class DumpWriter {
	private static final Logger LOGGER = LogUtils.getLogger();
	private static final AtomicInteger PENDING = new AtomicInteger();
	private static final ThreadPoolExecutor WORKER = new ThreadPoolExecutor(1, 1, 5, TimeUnit.SECONDS, new LinkedBlockingQueue<>(),
		r -> {
			Thread t = new Thread(r, "ce-dump-writer");
			t.setDaemon(false);
			return t;
		});

	static {
		WORKER.allowCoreThreadTimeOut(true);
	}

	private DumpWriter() {
	}

	/**
	 * The KubeJS dump scripts' writer (writeExportJson in kubejs/data/creativedevtools/kubejs/_core/cdv_server.js): same
	 * argument conversion and output as KubeJS JsonIO.write (tab indent, nulls kept), and like it a null or JSON-null
	 * object deletes the file. {@code path} is relative to the instance root and must stay under kubejs/.
	 */
	public static void writeJson(String path, JsonObject data) {
		Path out = resolve(path);
		submit(out, () -> {
			if (data == null || data.isJsonNull()) {
				Files.deleteIfExists(out);
				return;
			}
			Files.createDirectories(out.getParent());
			try (Writer w = Files.newBufferedWriter(out, StandardCharsets.UTF_8)) {
				JsonWriter jw = new JsonWriter(w);
				jw.setIndent("\t");
				jw.setSerializeNulls(true);
				jw.setLenient(true);
				Streams.write(data, jw);
			}
		});
	}

	/** Java dumps: {@code text} is built on the worker (serialize there), then written; parent folders are made. */
	public static void writeText(Path out, Supplier<String> text) {
		submit(out, () -> {
			Files.createDirectories(out.getParent());
			Files.writeString(out, text.get(), StandardCharsets.UTF_8);
		});
	}

	/** Files queued and not yet written. */
	public static int pending() {
		return PENDING.get();
	}

	private interface Job {
		void run() throws IOException;
	}

	private static void submit(Path out, Job job) {
		String shown = shown(out);
		PENDING.incrementAndGet();
		WORKER.execute(() -> {
			try {
				job.run();
				LOGGER.info("[creativedevtools] dump written: {}", shown);
			} catch (Throwable e) {
				LOGGER.error("[creativedevtools] dump write FAILED: {}", shown, e);
			} finally {
				if (PENDING.decrementAndGet() == 0) LOGGER.info("[creativedevtools] dump writer idle");
			}
		});
	}

	private static Path resolve(String path) {
		Path root = FMLPaths.GAMEDIR.get().toAbsolutePath().normalize();
		Path out = root.resolve(path).normalize();
		if (!out.startsWith(root.resolve("kubejs"))) throw new IllegalArgumentException("dump path outside kubejs/: " + path);
		return out;
	}

	private static String shown(Path out) {
		Path root = FMLPaths.GAMEDIR.get().toAbsolutePath().normalize();
		Path abs = out.toAbsolutePath().normalize();
		return abs.startsWith(root) ? root.relativize(abs).toString() : abs.getFileName().toString();
	}
}
