// SPDX-License-Identifier: GPL-3.0-only
// Fetches the donor jars listed in donors.csv into the game folder's <name>_upstream/ folders.
// Run with Java 17, no build step:
//   java DonorFetch.java [game folder] [--downloads DIR] [--no-browser]
// "direct" rows download by themselves. "browser" rows open the download page and wait for the file
// to appear in the downloads folder. Every file is checked against its sha1 before it is used.

import java.awt.Desktop;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;

public class DonorFetch {
    record Donor(String folder, String file, String sha1, String method, String url) {}

    static final Duration BROWSER_WAIT = Duration.ofMinutes(10);

    public static void main(String[] args) throws Exception {
        Path game = Path.of(".");
        Path downloads = Path.of(System.getProperty("user.home"), "Downloads");
        boolean browser = true;
        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "--downloads" -> downloads = Path.of(args[++i]);
                case "--no-browser" -> browser = false;
                default -> game = Path.of(args[i]);
            }
        }
        // Source-file mode has no class location: donors.csv is found next to this file.
        String source = System.getProperty("jdk.launcher.sourcefile", "DonorFetch.java");
        Path list = Path.of(source).toAbsolutePath().resolveSibling("donors.csv");

        List<String> missing = new ArrayList<>();
        for (Donor d : read(list)) {
            Path target = game.resolve(d.folder()).resolve(d.file());
            if (matches(target, d.sha1())) {
                System.out.println("have     " + d.file());
                continue;
            }
            Files.createDirectories(target.getParent());
            try {
                boolean done = d.method().equals("direct")
                        ? download(d, target) : fromBrowser(d, target, downloads, browser);
                System.out.println((done ? "fetched  " : "MISSING  ") + d.file());
                if (!done) missing.add(d.file() + "  " + d.url());
            } catch (IOException e) {
                System.out.println("FAILED   " + d.file() + ": " + e.getMessage());
                missing.add(d.file() + "  " + d.url());
            }
        }
        if (!missing.isEmpty()) {
            System.out.println("\nStill missing (put each in its folder, then run this again):");
            missing.forEach(m -> System.out.println("  " + m));
            System.exit(1);
        }
        System.out.println("All donor jars are in place.");
    }

    // No field holds a comma, so a plain split is enough.
    static List<Donor> read(Path csv) throws IOException {
        List<Donor> donors = new ArrayList<>();
        List<String> lines = Files.readAllLines(csv);
        for (String line : lines.subList(1, lines.size())) {
            if (line.isBlank()) continue;
            String[] f = line.split(",", -1);
            donors.add(new Donor(f[0], f[1], f[2], f[3], f[4]));
        }
        return donors;
    }

    static boolean download(Donor d, Path target) throws IOException, InterruptedException {
        HttpClient client = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NORMAL)
                .connectTimeout(Duration.ofSeconds(30)).build();
        HttpRequest request = HttpRequest.newBuilder(URI.create(d.url()))
                .header("User-Agent", "CreativeEngineering-DonorFetch").timeout(Duration.ofMinutes(5)).build();
        Path part = target.resolveSibling(d.file() + ".part");
        try {
            HttpResponse<Path> response = client.send(request, HttpResponse.BodyHandlers.ofFile(part));
            if (response.statusCode() != 200) throw new IOException("HTTP " + response.statusCode());
            if (!matches(part, d.sha1())) throw new IOException("sha1 does not match");
            Files.move(part, target, StandardCopyOption.REPLACE_EXISTING);
            return true;
        } finally {
            Files.deleteIfExists(part);
        }
    }

    static boolean fromBrowser(Donor d, Path target, Path downloads, boolean browser)
            throws IOException, InterruptedException {
        if (take(downloads, d.sha1(), target)) return true;
        System.out.println("Download " + d.file() + " from " + d.url());
        if (!browser) return false;
        try {
            Desktop.getDesktop().browse(URI.create(d.url()));
        } catch (Exception e) {
            System.out.println("Could not open a browser; open the address above yourself.");
        }
        System.out.println("Waiting for it in " + downloads + " ...");
        long end = System.nanoTime() + BROWSER_WAIT.toNanos();
        while (System.nanoTime() < end) {
            Thread.sleep(2000);
            if (take(downloads, d.sha1(), target)) return true;
        }
        return false;
    }

    // Matches by content, so a renamed download ("name (1).jar") is still found. The original stays.
    static boolean take(Path downloads, String sha1, Path target) throws IOException {
        if (!Files.isDirectory(downloads)) return false;
        try (DirectoryStream<Path> jars = Files.newDirectoryStream(downloads, "*.jar")) {
            for (Path jar : jars) {
                if (matches(jar, sha1)) {
                    Files.copy(jar, target, StandardCopyOption.REPLACE_EXISTING);
                    return true;
                }
            }
        }
        return false;
    }

    static boolean matches(Path file, String sha1) throws IOException {
        if (!Files.isRegularFile(file)) return false;
        try (InputStream in = Files.newInputStream(file)) {
            MessageDigest digest = MessageDigest.getInstance("SHA-1");
            byte[] buffer = new byte[1 << 16];
            for (int n; (n = in.read(buffer)) > 0; ) digest.update(buffer, 0, n);
            return HexFormat.of().formatHex(digest.digest()).equals(sha1);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
