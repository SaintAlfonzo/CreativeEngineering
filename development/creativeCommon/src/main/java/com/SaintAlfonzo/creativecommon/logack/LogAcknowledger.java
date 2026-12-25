// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.logack;

import com.SaintAlfonzo.creativecommon.util.EarlyConfig;
import net.minecraftforge.fml.loading.FMLPaths;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.core.Filter;
import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.Logger;
import org.apache.logging.log4j.core.LoggerContext;
import org.apache.logging.log4j.core.config.Configuration;
import org.apache.logging.log4j.core.filter.AbstractFilter;
import org.apache.logging.log4j.message.Message;
import org.apache.logging.log4j.message.ParameterizedMessage;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Sends known warnings and errors to files of their own, so latest.log shows only what is new (TODO
 * tooling/generators-and-tests #14, feature_writeup/log_warnings.md 11). The rules are {@code creativecommon_log_ack.txt}
 * in the jar: harmless ones go to {@code logs/acknowledged.log}, ones being worked on to {@code logs/in_progress.log}.
 * latest.log keeps one note per rule, at its first line.
 *
 * <p>A config-level filter on the running log4j context: it is asked before a message is formatted, once per logger
 * call, and only formats WARN and worse.
 */
public final class LogAcknowledger extends AbstractFilter {

	private static final String LIST = "/creativecommon_log_ack.txt";
	private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");
	private static final long FLUSH_NANOS = 1_000_000_000L;
	private static boolean installed;

	private final AckList rules;
	private final Path folder;
	private final Set<AckList.Rule> noted = ConcurrentHashMap.newKeySet();
	private final Map<AckList.State, PrintWriter> files = new EnumMap<>(AckList.State.class);
	private long flushed;

	LogAcknowledger(AckList rules, Path folder) {
		super(Result.NEUTRAL, Result.NEUTRAL);
		this.rules = rules;
		this.folder = folder;
	}

	/** Reads the list and adds the filter, once; does nothing when {@code [logging] routeAcknowledged} is false. */
	public static synchronized void install() {
		if (installed || !EarlyConfig.on("creativecommon-common.toml", "logging", "routeAcknowledged")
				|| !(LogManager.getContext(false) instanceof LoggerContext context)) {
			return;
		}
		org.apache.logging.log4j.Logger log = LogManager.getLogger("creativecommon");
		AckList list;
		try (InputStream in = LogAcknowledger.class.getResourceAsStream(LIST)) {
			if (in == null) {
				return;
			}
			list = AckList.parse(new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8)).lines().toList());
		} catch (IOException e) {
			log.warn("Acknowledged log list not read: {}", e.toString());
			return;
		}
		if (!list.bad.isEmpty()) {
			log.warn("Acknowledged log list: {} line(s) not understood, first: {}", list.bad.size(), list.bad.get(0));
		}
		LogAcknowledger filter = new LogAcknowledger(list, FMLPaths.GAMEDIR.get().resolve("logs"));
		filter.start();
		addFirst(context.getConfiguration(), filter);
		context.updateLoggers();
		Runtime.getRuntime().addShutdownHook(new Thread(filter::close, "creativecommon log acknowledger"));
		installed = true;
		log.info("Known warnings go to logs/acknowledged.log and logs/in_progress.log ({} rules)",
				list.text.size() + list.resource.size());
	}

	/** Puts the filter before the configuration's own: Forge's list starts with one that accepts every WARN and worse. */
	public static void addFirst(Configuration config, Filter filter) {
		Filter own = config.getFilter();
		if (own != null) {
			config.removeFilter(own);
		}
		config.addFilter(filter);
		if (own != null) {
			config.addFilter(own);
		}
	}

	static String fileName(AckList.State state) {
		return state == AckList.State.ACK ? "acknowledged.log" : "in_progress.log";
	}

	private Result check(Logger logger, Level level, String text, Object[] params, Throwable t) {
		if (text == null || !level.isMoreSpecificThan(Level.WARN)) {
			return Result.NEUTRAL;
		}
		String message = text;
		Throwable thrown = t;
		if (params != null && params.length > 0) {
			ParameterizedMessage m = new ParameterizedMessage(text, params);
			message = m.getFormattedMessage();
			thrown = t == null ? m.getThrowable() : t;
		}
		AckList.Rule rule = rules.match(message);
		if (rule == null) {
			return Result.NEUTRAL;
		}
		if (!write(rule, logger.getName(), level, message, thrown)) {
			return Result.NEUTRAL;   // the file cannot be written: the line stays in latest.log
		}
		if (noted.add(rule)) {
			LogManager.getLogger("creativecommon").info("Known, see logs/{}: {}{}", fileName(rule.state()), rule.label(),
					rule.reason().isEmpty() ? "" : " (" + rule.reason() + ")");
		}
		return Result.DENY;
	}

	private synchronized boolean write(AckList.Rule rule, String logger, Level level, String message, Throwable t) {
		PrintWriter out = files.get(rule.state());
		if (out == null) {
			try {
				Files.createDirectories(folder);
				out = new PrintWriter(Files.newBufferedWriter(folder.resolve(fileName(rule.state())), StandardCharsets.UTF_8));
			} catch (IOException e) {
				return false;
			}
			files.put(rule.state(), out);
		}
		out.printf("[%s] [%s/%s] [%s/]: %s%n", LocalTime.now().format(TIME), Thread.currentThread().getName(), level, logger, message);
		if (t != null) {
			t.printStackTrace(out);
		}
		long now = System.nanoTime();
		if (now - flushed > FLUSH_NANOS) {
			out.flush();
			flushed = now;
		}
		return true;
	}

	synchronized void close() {
		for (PrintWriter out : files.values()) {
			out.flush();
		}
	}

	@Override
	public Result filter(LogEvent event) {
		return Result.NEUTRAL;   // judged at the logger call below; an event is the same line a second time
	}

	@Override
	public Result filter(Logger logger, Level level, Marker marker, String msg, Object... params) {
		return check(logger, level, msg, params, null);
	}

	@Override
	public Result filter(Logger logger, Level level, Marker marker, Object msg, Throwable t) {
		return check(logger, level, msg == null ? null : msg.toString(), null, t);
	}

	@Override
	public Result filter(Logger logger, Level level, Marker marker, Message msg, Throwable t) {
		return check(logger, level, msg == null ? null : msg.getFormattedMessage(), null, t);
	}
}
