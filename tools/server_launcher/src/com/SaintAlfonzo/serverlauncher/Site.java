// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.serverlauncher;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import pl.skidam.automodpack_core.signing.HeadSignature;

/** The download site: which versions there are, a version's signed list, and its files. */
final class Site {
	static final String SERVER_LIST = "kubejs/pack_server_files.json";
	private static final Gson GSON = new Gson();
	private final HttpClient http = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NORMAL)
			.connectTimeout(Duration.ofSeconds(20)).build();
	private final String url;
	private final String fingerprint;

	Site(String url, String fingerprint) {
		this.url = url;
		this.fingerprint = fingerprint;
	}

	/** Folders on the site, newest first. The index is not signed: it only says where to look. */
	List<String> folders() throws IOException {
		List<String> out = new ArrayList<>();
		for (JsonElement e : json(get(url + "/v/index.json")).getAsJsonArray("versions")) {
			String folder = e.getAsJsonObject().get("folder").getAsString();
			if (!folder.matches("[A-Za-z0-9][A-Za-z0-9._-]*")) throw new IOException("bad folder name in the index: " + folder);
			out.add(folder);
		}
		return out;
	}

	/** The server's half of a version. Signature -> head -> server list: a changed byte anywhere ends here. */
	Pack pack(String folder) throws IOException {
		if (!fingerprint.matches("[0-9a-f]{64}")) throw new IOException("no key fingerprint in updater/settings.properties");
		String at = url + "/v/" + folder + "/";
		byte[] head = get(at + "head"), journal = get(at + "journal"), sig = get(at + "head.sig");
		HeadSignature signature;
		try {
			signature = HeadSignature.parse(sig);
		} catch (Exception e) {
			throw new IOException("version " + folder + " has no valid signature", e);
		}
		if (!signature.fingerprint().equals(fingerprint)) {
			throw new IOException("version " + folder + " is signed by another key: " + signature.fingerprint());
		}
		if (!signature.headSha256().equals(HeadSignature.sha256Hex(head)) || !signature.journalSha256().equals(HeadSignature.sha256Hex(journal))) {
			throw new IOException("version " + folder + ": the signature does not cover these lists (GitHub may still hold old copies; try again in 10 minutes)");
		}
		JsonObject signed = json(head);
		String listSha = null;
		for (var group : signed.getAsJsonObject("policy").getAsJsonObject("groups").entrySet()) {
			JsonObject files = group.getValue().getAsJsonObject().getAsJsonObject("files");
			if (files != null && files.has(SERVER_LIST)) listSha = files.getAsJsonObject(SERVER_LIST).get("sha1").getAsString();
		}
		if (listSha == null) throw new IOException("version " + folder + " has no server list");
		byte[] list = get(url + "/objects/" + listSha);
		if (!Disk.sha1(list).equals(listSha)) throw new IOException("the server list of " + folder + " arrived damaged");
		Pack pack = GSON.fromJson(new String(list, StandardCharsets.UTF_8), Pack.class);
		pack.folder = folder;
		pack.number = signed.get("journalHead").getAsLong();
		for (var e : pack.files.entrySet()) {
			Disk.checkPath(e.getKey());
			if (!e.getValue().sha1.matches("[0-9a-f]{40}")) throw new IOException("bad checksum for " + e.getKey());
		}
		return pack;
	}

	/** Fetches the files into the folder under their checksum. */
	void download(Collection<Pack.Entry> entries, Path staging) throws IOException {
		ExecutorService pool = Executors.newFixedThreadPool(6, r -> {
			Thread t = new Thread(r, "download");
			t.setDaemon(true);
			return t;
		});
		try {
			List<Future<?>> all = new ArrayList<>();
			for (Pack.Entry e : entries) all.add(pool.submit(() -> {
				fetch(e, staging);
				return null;
			}));
			for (Future<?> f : all) f.get();
		} catch (ExecutionException e) {
			throw e.getCause() instanceof IOException io ? io : new IOException(e.getCause());
		} catch (InterruptedException e) {
			throw new IOException("interrupted", e);
		} finally {
			pool.shutdownNow();
		}
	}

	private void fetch(Pack.Entry e, Path staging) throws IOException, InterruptedException {
		Path target = staging.resolve(e.sha1);
		if (Files.exists(target) && Disk.sha1(target).equals(e.sha1)) return;
		String from = e.url != null ? e.url : url + "/objects/" + e.sha1;
		Path part = staging.resolve(e.sha1 + ".part");
		IOException last = null;
		for (int i = 0; i < 3; i++) {
			if (i > 0) Thread.sleep(2000L * i);
			try {
				HttpResponse<Path> r = http.send(request(from, Duration.ofMinutes(10)), HttpResponse.BodyHandlers.ofFile(part));
				if (r.statusCode() != 200) throw new IOException("answer " + r.statusCode() + " from " + from);
				if (!Disk.sha1(part).equals(e.sha1)) throw new IOException("wrong checksum from " + from);
				Files.move(part, target, StandardCopyOption.REPLACE_EXISTING);
				return;
			} catch (IOException x) {
				last = x;
			}
		}
		throw last;
	}

	private byte[] get(String from) throws IOException {
		try {
			HttpResponse<byte[]> r = http.send(request(from, Duration.ofSeconds(60)), HttpResponse.BodyHandlers.ofByteArray());
			if (r.statusCode() != 200) throw new IOException("answer " + r.statusCode() + " from " + from);
			return r.body();
		} catch (InterruptedException e) {
			throw new IOException("interrupted", e);
		}
	}

	private static HttpRequest request(String from, Duration timeout) {
		return HttpRequest.newBuilder(URI.create(from)).timeout(timeout).header("User-Agent", "pack-server-launcher").build();
	}

	private static JsonObject json(byte[] data) throws IOException {
		try {
			return JsonParser.parseString(new String(data, StandardCharsets.UTF_8)).getAsJsonObject();
		} catch (RuntimeException e) {
			throw new IOException("unreadable list from the site", e);
		}
	}
}
