// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.decor;

import com.SaintAlfonzo.creativecommon.recolor.PaletteSwap;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipFile;

/**
 * The game's side of tools/test_recolor_pack.sh: {@code swap <shape> <palette> <drop darkest> <preserve> <out>} runs one look,
 * {@code rose <Create Deco jar> <MCA jar> <out folder> <block ids...>} writes every file of the rose gold blocks.
 */
public final class RecolorTest {
	public static void main(String[] args) throws IOException {
		Path out = Path.of(args[args[0].equals("swap") ? 5 : 3]);
		if (args[0].equals("swap")) {
			List<Integer> palette = PaletteSwap.palette(PaletteSwap.read(Files.readAllBytes(Path.of(args[2]))), Integer.parseInt(args[3]));
			Files.write(out, PaletteSwap.png(PaletteSwap.swap(PaletteSwap.read(Files.readAllBytes(Path.of(args[1]))), palette, Double.parseDouble(args[4]))));
			return;
		}
		List<String> ids = List.of(args).subList(4, args.length);
		try (ZipFile deco = new ZipFile(args[1]); ZipFile mca = new ZipFile(args[2])) {
			Map<String, ZipFile> jars = Map.of("createdeco", deco, "mca", mca);
			RoseGoldFiles.Jar jar = (mod, path) -> {
				var entry = jars.get(mod).getEntry(path);
				return entry == null ? null : jars.get(mod).getInputStream(entry).readAllBytes();
			};
			for (RoseGoldFiles.Made made : List.of(RoseGoldFiles.assets(ids, jar), RoseGoldFiles.data(ids, jar))) {
				for (String missing : made.missing()) System.out.println("missing " + missing);
				for (var file : made.files().entrySet()) {
					Path to = out.resolve(file.getKey());
					Files.createDirectories(to.getParent());
					Files.write(to, file.getValue());
				}
			}
		}
	}
}
