// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.logack;

import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.core.Filter;
import org.apache.logging.log4j.core.LoggerContext;
import org.apache.logging.log4j.core.filter.ThresholdFilter;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** The shipped list parses, matches what it should, and the filter moves those lines to their own files. */
public final class LogAckTest {

	private static int bad;
	private static int n;

	private static void check(String what, boolean ok) {
		n++;
		if (!ok) {
			bad++;
			System.out.println("FAIL " + what);
		}
	}

	public static void main(String[] a) throws Exception {
		AckList list = AckList.parse(Files.readAllLines(Path.of(a[0])));
		check("list lines understood: " + list.bad, list.bad.isEmpty());
		check("list not empty", list.text.size() > 5 && list.resource.size() > 5);
		check("every rule has a reason", list.text.stream().noneMatch(r -> r.reason().isEmpty())
				&& list.resource.stream().noneMatch(r -> r.reason().isEmpty()));
		for (String s : List.of(
				"Exception loading blockstate definition: 'redeco:blockstates/oak_shelf.json' missing model for variant: 'x'",
				"Unable to resolve texture due to reference chain cross->cross in flowerpatch:block/patch",
				"Using missing texture, file supplementaries:textures/entity/flags/botania/sword.png not found",
				"Reference map 'moyai-forge-refmap.json' for moyai.mixins.json could not be read. If this is",
				"Mod file /x/fmlcore-1.jar is missing mods.toml file")) {
			check("covered: " + s, list.match(s) != null);
		}
		for (String s : List.of(
				"Exception loading blockstate definition: 'vinery:blockstates/wine_box.json' missing model for variant: 'x'",
				"Unable to resolve texture reference: #missing in redeco:block/fence",
				"Error occurred while handling event",
				"Exception in thread \"Server thread\"",
				"Can't keep up! Is the server overloaded? Running 2000ms or 40 ticks behind")) {
			check("stays in latest.log: " + s, list.match(s) == null);
		}
		AckList own = AckList.parse(List.of("wip text Known thing # being fixed", "ack text issue #12 broke # a reason", "nonsense line", "ack bogus x # y"));
		check("bad lines reported", own.bad.size() == 2);
		check("key keeps its own #", own.text.get(1).key().equals("issue #12 broke"));

		Path logs = Path.of(a[1]);
		LogAcknowledger filter = new LogAcknowledger(own, logs);
		filter.start();
		LoggerContext context = (LoggerContext) LogManager.getContext(false);
		// as Forge's log4j2.xml: its first filter accepts every WARN and worse, so ours has to come before it
		context.getConfiguration().addFilter(ThresholdFilter.createFilter(Level.WARN, Filter.Result.ACCEPT, Filter.Result.NEUTRAL));
		context.getConfiguration().addFilter(ThresholdFilter.createFilter(Level.OFF, Filter.Result.ACCEPT, Filter.Result.NEUTRAL));
		LogAcknowledger.addFirst(context.getConfiguration(), filter);
		context.updateLoggers();
		Logger log = LogManager.getLogger("t");
		log.warn("Known thing {} of {}", 1, 2);
		log.warn("Known thing {} of {}", 2, 2);
		log.error("Known thing failed", new IllegalStateException("cause"));
		log.info("Known thing at info level");
		log.warn("New problem {}", 7);
		filter.close();
		String wip = Files.readString(logs.resolve("in_progress.log"));
		check("formatted lines in the file", wip.contains("Known thing 1 of 2") && wip.contains("Known thing 2 of 2"));
		check("trace kept", wip.contains("IllegalStateException: cause"));
		check("info and new lines not moved", !wip.contains("info level") && !wip.contains("New problem"));
		check("no empty file for the unused state", !Files.exists(logs.resolve("acknowledged.log")));
		System.out.println(bad == 0 ? "ALL " + n + " OK" : bad + " FAILED");
		System.exit(bad == 0 ? 0 : 1);
	}
}
