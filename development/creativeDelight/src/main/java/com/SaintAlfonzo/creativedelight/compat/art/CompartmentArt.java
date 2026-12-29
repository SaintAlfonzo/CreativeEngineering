package com.SaintAlfonzo.creativedelight.compat.art;

import com.SaintAlfonzo.creativedelight.CreativeDelight;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.forgespi.language.IModFileInfo;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Client only. The compartment textures that are copies or recolors of other mods' art, built in memory from the
 * installed jars when the resource pack loads (like Creative Brewing's Vinery bottle looks), so CD's jar ships none of
 * it (license audit TODO licence/cd #1 and mobs/nests #2). Served as the hidden resource pack
 * {@code creativedelight_compartment_art} at the bottom of the stack (CompartmentPacks); resource packs and
 * kubejs/assets still override any of the paths. Recipes in {@link ArtRecipes} and {@link WoodArt};
 * sources are read from each mod's own jar (vanilla from the vanilla pack), never from the resource pack stack, so the
 * result is the same with any resource pack on.
 */
public final class CompartmentArt {

	private static Map<String, byte[]> files, quarkSets;

	private CompartmentArt() {}

	/** @param cfb Cooking for Blockheads compartment on; @param incubation Incubation compartment on; @param cherry Vinery loaded */
	public static Map<String, byte[]> files(boolean cfb, boolean incubation, boolean cherry) {
		synchronized (CompartmentArt.class) {
			if (files == null) files = build(cfb, incubation, cherry);
			return files;
		}
	}

	private static Map<String, byte[]> build(boolean cfb, boolean incubation, boolean cherry) {
		Map<String, byte[]> out = new HashMap<>();
		List<String> missing = new ArrayList<>();
		WoodArt wood = new WoodArt(CompartmentArt::file, missing);
		if (cfb) add(out, "racks", wood::racks);
		if (incubation) incubation(out, missing);
		if (cherry) add(out, "cherry", wood::cherry);
		CreativeDelight.LOGGER.info("[compartment art] {} textures built from installed mods{}", out.size(),
				missing.isEmpty() ? "" : "; sources not found (fallback or left out): " + missing);
		return out;
	}

	/** Quark's Blossom and Ancient woods in their new colors: a pack of its own, above the mods' files (CompartmentPacks). */
	public static Map<String, byte[]> quarkSets() {
		synchronized (CompartmentArt.class) {
			if (quarkSets != null) return quarkSets;
			quarkSets = new HashMap<>();
			List<String> missing = new ArrayList<>();
			add(quarkSets, "Blossom and Ancient", new WoodArt(CompartmentArt::file, missing)::quarkSets);
			CreativeDelight.LOGGER.info("[wood art] {} Blossom and Ancient textures recolored{}", quarkSets.size(),
					missing.isEmpty() ? "" : "; not found (Quark's own look stays): " + missing);
			return quarkSets;
		}
	}

	private interface Maker {
		Map<String, byte[]> make() throws IOException;
	}

	private static void add(Map<String, byte[]> out, String what, Maker maker) {
		try {
			out.putAll(maker.make());
		} catch (IOException | RuntimeException ex) {
			CreativeDelight.LOGGER.warn("[compartment art] {}: {}", what, ex.toString());
		}
	}

	private static void incubation(Map<String, byte[]> out, List<String> missing) {
		for (ArtRecipes.Derived d : ArtRecipes.INCUBATION) {
			if (!ModList.get().isLoaded(d.mod())) continue;
			byte[] src = bytes(d.source());
			if (src == null) {
				missing.add(d.source());
				continue;
			}
			try {
				out.put(ArtRecipes.file(d.out()), d.colours().isEmpty() ? src : Recolour.png(Recolour.recolour(Recolour.read(src), d.colours())));
			} catch (Exception ex) {
				CreativeDelight.LOGGER.warn("[compartment art] {}: {}", d.out(), ex.toString());
			}
		}
	}

	/** Vinery's art as Creative Brewing's port serves it (by name: this jar does not build against the port), or null. */
	private static byte[] vineryArt(String file) throws ReflectiveOperationException {
		if (!ModList.get().isLoaded("vinery")) return null;
		Object assets = Class.forName("net.satisfy.vinery.forge.upstream.UpstreamTranslator").getMethod("assets").invoke(null);
		return (byte[]) ((Map<?, ?>) assets).get(file);
	}

	/** The texture's bytes from its own mod's jar (vanilla: the vanilla pack), or null. */
	static byte[] bytes(String id) {
		return file(ArtRecipes.file(id));
	}

	/** A file {@code assets/<namespace>/...} from the jar of the mod with that id (vanilla: the vanilla pack), or null. */
	static byte[] file(String file) {
		String ns = file.split("/")[1];
		try {
			if (ns.equals("minecraft")) {
				ResourceLocation rl = new ResourceLocation(ns, file.substring(("assets/" + ns + "/").length()));
				try (InputStream in = Minecraft.getInstance().getClientPackSource().getVanillaPack().getResource(PackType.CLIENT_RESOURCES, rl)) {
					return in.readAllBytes();
				}
			}
			if (ns.equals("vinery")) return vineryArt(file);
			IModFileInfo mod = ModList.get().getModFileById(ns);
			if (mod == null) return null;
			Path p = mod.getFile().findResource(file.split("/"));
			return Files.isRegularFile(p) ? Files.readAllBytes(p) : null;
		} catch (Exception ex) {
			return null;
		}
	}
}
