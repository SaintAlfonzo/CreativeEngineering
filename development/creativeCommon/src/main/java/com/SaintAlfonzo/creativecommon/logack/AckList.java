// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.logack;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** The rules of {@code creativecommon_log_ack.txt} and the match of one log message against them. No game classes. */
final class AckList {

	enum State { ACK, WIP }

	record Rule(State state, String kind, String key, String reason) {
		String label() {
			return kind.equals("text") ? '"' + key + '"' : kind + ' ' + key;
		}
	}

	/** The five resource messages; the group is the namespace a rule names. Same patterns as tools/log_warnings_scan.py. */
	private enum Kind {
		blockstate("Exception loading blockstate definition: '", "Exception loading blockstate definition: '([a-z0-9_.-]+):blockstates/"),
		texref("Unable to resolve texture reference: #", "Unable to resolve texture reference: #\\w+ in ([a-z0-9_.-]+):"),
		chain("Unable to resolve texture due to reference chain", "Unable to resolve texture due to reference chain \\S+ in ([a-z0-9_.-]+):"),
		missingfile("Using missing texture, file ", "Using missing texture, file ([a-z0-9_.-]+):"),
		modelload("Unable to load model: '", "Unable to load model: '[^']+' referenced from: ([a-z0-9_.-]+):");

		final String start;
		final Pattern pattern;

		Kind(String start, String regex) {
			this.start = start;
			this.pattern = Pattern.compile(regex);
		}
	}

	final List<Rule> text = new ArrayList<>();
	final List<Rule> resource = new ArrayList<>();
	final List<String> bad = new ArrayList<>();

	static AckList parse(List<String> lines) {
		AckList out = new AckList();
		for (String raw : lines) {
			String line = raw.strip();
			if (line.isEmpty() || line.startsWith("#")) {
				continue;
			}
			// the reason starts at the last " #": messages may hold a # of their own
			int hash = line.lastIndexOf(" #");
			String reason = hash < 0 ? "" : line.substring(hash + 2).strip();
			String[] p = (hash < 0 ? line : line.substring(0, hash)).strip().split("\\s+", 3);
			State state = p[0].equals("ack") ? State.ACK : p[0].equals("wip") ? State.WIP : null;
			boolean text = p.length == 3 && p[1].equals("text");
			if (state == null || p.length < 3 || !(text || isKind(p[1]))) {
				out.bad.add(line);
				continue;
			}
			(text ? out.text : out.resource).add(new Rule(state, p[1], p[2], reason));
		}
		return out;
	}

	private static boolean isKind(String s) {
		for (Kind k : Kind.values()) {
			if (k.name().equals(s)) {
				return true;
			}
		}
		return false;
	}

	/** The first rule that covers this message, or null. */
	Rule match(String message) {
		if (message == null) {
			return null;
		}
		for (Kind k : Kind.values()) {
			if (!message.startsWith(k.start)) {
				continue;
			}
			Matcher m = k.pattern.matcher(message);
			if (m.find()) {
				for (Rule r : resource) {
					if (r.kind.equals(k.name()) && (r.key.equals("*") || r.key.equals(m.group(1)))) {
						return r;
					}
				}
			}
			return null;
		}
		for (Rule r : text) {
			if (message.contains(r.key)) {
				return r;
			}
		}
		return null;
	}
}
