// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.serverlauncher;

import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileStore;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/** Changes the server's files: plan, back up, apply, put back. Only ever called while the game is stopped, except plan(). */
final class Installer {
	private static final Pattern HOST_LINE = Pattern.compile("(?m)^(\\s*advertised-host\\s*=\\s*).*$");
	private static final Pattern OWN_LINES = Pattern.compile("^(MEMORY|JAVAPATH|set maxmemory|set javapath)=.*");
	private static final String TOML = "automodpack/server.toml";
	private final Path server, updater;
	private final String siteHost;

	Installer(Path server, String site) {
		this.server = server;
		this.updater = server.resolve("updater");
		this.siteHost = URI.create(site).getRawAuthority().replaceFirst(":\\d+$", "");
	}

	/** What an update has to do. hand: files the owner still has to put into updater/drop/. */
	static final class Plan {
		final Map<String, Pack.Entry> write = new LinkedHashMap<>();
		final List<String> remove = new ArrayList<>();
		final List<String> hand = new ArrayList<>();
	}

	/** info.json of a backup. */
	static final class Backup {
		Pack installed;                 // before the change
		String reason;
		List<String> replaced = new ArrayList<>(), created = new ArrayList<>();
		boolean world, complete;
	}

	Path backups() {
		return updater.resolve("backups");
	}

	Path setAside() {
		return updater.resolve("set_aside");
	}

	Path staging() {
		return updater.resolve("staging");
	}

	Path world() throws IOException {
		Properties p = new Properties();
		Path file = server.resolve("server.properties");
		if (Files.exists(file)) {
			try (var r = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
				p.load(r);
			}
		}
		String name = p.getProperty("level-name", "world").trim();
		return server.resolve(name.isEmpty() ? "world" : name).normalize();
	}

	private Path place(String path) throws IOException {
		if (path.equals("updater/launcher.jar")) return updater.resolve("launcher-next.jar");    // the start script swaps it in
		return path.startsWith("@world/") ? world().resolve(path.substring("@world/".length())) : server.resolve(path);
	}

	/** Files an admin may edit: replaced only when the pack changed them. */
	private static boolean editable(String path) {
		return path.startsWith("config/") || path.startsWith("defaultconfigs/") || path.startsWith("@world/") || path.startsWith("LaunchServer.");
	}

	Plan plan(Pack from, Pack to) throws IOException {
		Plan plan = new Plan();
		boolean newWorld = !Files.exists(world().resolve("level.dat"));
		Map<String, Path> dropped = dropped();
		for (var e : to.files.entrySet()) {
			String path = e.getKey();
			Pack.Entry want = e.getValue(), had = from == null ? null : from.files.get(path);
			if (path.startsWith("@world/") && newWorld) continue;     // defaultconfigs/ covers a new world
			Path file = path.equals("updater/launcher.jar") ? updater.resolve("launcher.jar") : place(path);
			if (Files.exists(file)) {
				if (editable(path) && had != null && had.sha1.equals(want.sha1)) continue;
				if (Disk.sha1(file).equals(want.sha1)) continue;
			}
			plan.write.put(path, want);
			if (want.hand && !dropped.containsKey(want.sha1)) plan.hand.add(path.substring(path.lastIndexOf('/') + 1));
		}
		if (from != null) for (var e : from.files.entrySet()) {
			if (to.files.containsKey(e.getKey())) continue;
			Path file = place(e.getKey());
			if (!Files.exists(file) || e.getKey().startsWith("updater/")) continue;
			if (editable(e.getKey()) && !Disk.sha1(file).equals(e.getValue().sha1)) continue;    // edited here: stays
			plan.remove.add(e.getKey());
		}
		return plan;
	}

	private Map<String, Path> dropped() throws IOException {
		Path drop = Files.createDirectories(updater.resolve("drop"));
		Map<String, Path> out = new LinkedHashMap<>();
		try (Stream<Path> files = Files.list(drop)) {
			for (Path f : files.filter(Files::isRegularFile).toList()) out.put(Disk.sha1(f), f);
		}
		return out;
	}

	/** Everything the plan writes lies in staging/ afterwards, checked. */
	void fetch(Plan plan, Site site) throws IOException {
		Files.createDirectories(staging());
		Map<String, Path> dropped = dropped();
		Map<String, Pack.Entry> load = new LinkedHashMap<>();
		for (Pack.Entry e : plan.write.values()) {
			if (e.hand) Disk.put(dropped.get(e.sha1), staging().resolve(e.sha1));
			else load.put(e.sha1, e);
		}
		long size = load.values().stream().mapToLong(e -> e.size).sum();
		needSpace(size + backupSize(plan));
		site.download(load.values(), staging());
	}

	private long backupSize(Plan plan) throws IOException {
		long n = Files.exists(world()) ? Disk.size(world().toRealPath()).bytes() : 0;
		for (String p : plan.write.keySet()) if (Files.exists(place(p))) n += Files.size(place(p));
		for (String p : plan.remove) n += Files.size(place(p));
		return n;
	}

	private void needSpace(long bytes) throws IOException {
		FileStore store = Files.getFileStore(updater);
		long need = bytes + bytes / 20 + (512L << 20);
		if (store.getUsableSpace() < need) {
			throw new IOException("not enough disk space for a backup: " + (need >> 20) + " MB needed, " + (store.getUsableSpace() >> 20) + " MB free");
		}
	}

	/** Copies the world and every file the plan touches; returns the folder's name. */
	String backUp(Pack installed, Plan plan, String name, String reason) throws IOException {
		needSpace(backupSize(plan));
		String id = Launcher.stamp() + "_" + name;
		Path dir = backups().resolve(id);
		Backup info = new Backup();
		info.installed = installed;
		info.reason = reason;
		Files.createDirectories(dir);
		State.write(dir.resolve("info.json"), info);
		List<String> touched = new ArrayList<>(plan.write.keySet());
		touched.addAll(plan.remove);
		if (Files.exists(server.resolve(TOML))) touched.add(TOML);
		for (String path : touched) {
			Path file = path.equals(TOML) ? server.resolve(TOML) : place(path);
			if (Files.exists(file)) {
				Path copy = dir.resolve("files").resolve(path);
				Disk.put(file, copy);
				if (Files.size(copy) != Files.size(file)) throw new IOException("copied wrong: " + file);
				info.replaced.add(path);
			} else info.created.add(path);
		}
		if (Files.exists(world())) {
			Disk.copyTree(world().toRealPath(), dir.resolve("world"));
			info.world = true;
		}
		info.complete = true;
		State.write(dir.resolve("info.json"), info);
		return id;
	}

	void apply(Plan plan, Pack to) throws IOException {
		for (String path : plan.remove) Files.deleteIfExists(place(path));
		for (var e : plan.write.entrySet()) {
			Path from = staging().resolve(e.getValue().sha1), target = place(e.getKey());
			if (e.getKey().startsWith("LaunchServer.") && Files.exists(target)) from = withOwnLines(from, target);
			Disk.put(from, target);
			if (e.getKey().endsWith(".sh")) target.toFile().setExecutable(true);
		}
		name(to);
	}

	/** The start script keeps the server's own memory and Java lines. */
	private Path withOwnLines(Path fresh, Path old) throws IOException {
		Map<String, String> own = new LinkedHashMap<>();
		for (String line : Files.readAllLines(old)) if (OWN_LINES.matcher(line).matches()) own.putIfAbsent(line.substring(0, line.indexOf('=')), line);
		String text = Files.readString(fresh);
		StringBuilder out = new StringBuilder();
		for (String line : text.split("(?<=\n)")) {
			String bare = line.stripTrailing();
			String kept = OWN_LINES.matcher(bare).matches() ? own.remove(bare.substring(0, bare.indexOf('='))) : null;
			out.append(kept == null ? line : kept + line.substring(bare.length()));
		}
		return Files.writeString(staging().resolve("start-script"), out);
	}

	/** Players' games fetch the version whose folder the server names at the join. */
	private void name(Pack pack) throws IOException {
		Path toml = server.resolve(TOML);
		if (!Files.exists(toml)) return;
		String text = Files.readString(toml);
		Matcher m = HOST_LINE.matcher(text);
		if (!m.find()) throw new IOException(TOML + " has no advertised-host line");
		Files.writeString(toml, m.replaceFirst("$1" + Matcher.quoteReplacement('"' + siteHost + "/v/" + pack.folder + '"')));
	}

	/** The folder automodpack/server.toml names, or null: how a fresh server knows what it runs. */
	String namedFolder() throws IOException {
		Path toml = server.resolve(TOML);
		if (!Files.exists(toml)) return null;
		Matcher m = Pattern.compile("(?m)^\\s*advertised-host\\s*=\\s*\"[^\"/]+/v/([A-Za-z0-9._-]+)\"").matcher(Files.readString(toml));
		return m.find() ? m.group(1) : null;
	}

	Backup info(Path dir) throws IOException {
		Backup b = State.GSON.fromJson(Files.readString(dir.resolve("info.json")), Backup.class);
		if (b == null || !b.complete) throw new IOException("the backup " + dir.getFileName() + " is not complete");
		return b;
	}

	void restoreFiles(Path dir) throws IOException {
		Backup b = info(dir);
		for (String path : b.created) Files.deleteIfExists(place(path));
		for (String path : b.replaced) Disk.put(dir.resolve("files").resolve(path), path.equals(TOML) ? server.resolve(TOML) : place(path));
	}

	/** Puts a saved world in place; the present one is set aside first (or dropped when nobody can have played in it). */
	void restoreWorld(Path savedWorld, String asideName, boolean keepPresent, Pack ranOn, String reason) throws IOException {
		Path world = world();
		Path real = Files.exists(world) ? world.toRealPath() : world;
		Path fresh = real.resolveSibling(real.getFileName() + ".restoring");
		Disk.deleteTree(fresh);
		needSpace(Disk.size(savedWorld).bytes());
		Disk.copyTree(savedWorld, fresh);
		if (Files.exists(real)) {
			Path aside = setAside().resolve(Launcher.stamp() + "_" + asideName);
			Files.createDirectories(aside);
			Backup info = new Backup();
			info.installed = ranOn;
			info.reason = reason;
			info.world = info.complete = true;
			State.write(aside.resolve("info.json"), info);
			try {
				Files.move(real, aside.resolve("world"));
			} catch (IOException otherDisk) {
				Disk.copyTree(real, aside.resolve("world"));
				Disk.deleteTree(real);
			}
			if (!keepPresent) Disk.deleteTree(aside);
		}
		Files.move(fresh, real);
	}

	/** A cut-off restoreWorld() can leave no world, only the finished copy; without this the game would make a new one. */
	void finishWorld() throws IOException {
		Path world = world(), real = Files.exists(world) ? world.toRealPath() : world;
		Path fresh = real.resolveSibling(real.getFileName() + ".restoring");
		if (!Files.exists(real) && Files.exists(fresh)) Files.move(fresh, real);
		else Disk.deleteTree(fresh);
	}

	List<Path> list(Path folder) throws IOException {
		if (!Files.isDirectory(folder)) return List.of();
		try (Stream<Path> s = Files.list(folder)) {
			return s.filter(Files::isDirectory).sorted(Comparator.comparing((Path p) -> p.getFileName().toString()).reversed()).toList();
		}
	}

	/** Keeps the newest ones and everything young enough; names start with the date. */
	void prune(int keep, Duration age, String inUse) throws IOException {
		String oldest = Launcher.STAMP.format(LocalDateTime.now().minus(age));
		for (Path folder : List.of(backups(), setAside())) {
			List<Path> all = list(folder);
			for (Path p : all.subList(Math.min(keep, all.size()), all.size())) {
				String name = p.getFileName().toString();
				if (name.compareTo(oldest) < 0 && !name.equals(inUse) && Files.exists(p.resolve("info.json"))) Disk.deleteTree(p);
			}
		}
	}
}
