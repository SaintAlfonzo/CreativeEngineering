// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeflesh.pack;

import com.SaintAlfonzo.creativeflesh.CreativeFlesh;
import net.minecraft.ResourceLocationException;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.forgespi.language.IModFileInfo;
import net.minecraftforge.forgespi.locating.IModFile;
import net.minecraftforge.resource.PathPackResources;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Stream;

/**
 * Another mod's own mod pack, with files from this jar laid over it (plan_creative_flesh.md D3).
 *
 * <p>Forge 1.19.2 serves one copy of a shared resource path, the first jar's (agent memory forge-shared-asset-path), so a
 * file this jar shipped under {@code assets/biomancy/...} or {@code data/biomancy/...} could lose to the owner's own
 * copy by jar order. Here the owner's pack itself answers with this jar's copy: a file at
 * {@code cfoverlay/<modid>/<assets|data>/<namespace>/<path>} in Creative Flesh replaces (or adds) that resource of
 * mod {@code <modid>}. Subclasses hide or rewrite the owner's own files ({@link #visible}, {@link #transform}); overlay
 * files are served as they are.
 */
public class OverlayPackResources extends PathPackResources {

	public static final String ROOT = "cfoverlay";

	protected final IModFile file;
	private final String modId;

	public OverlayPackResources(IModFileInfo info, String modId) {
		super(info.getFile().getFileName(), info.getFile().getFilePath());
		this.file = info.getFile();
		this.modId = modId;
	}

	/** Whether one of the owner's own files is served (overlay files always are). */
	protected boolean visible(PackType type, String namespace, String path) {
		return true;
	}

	/** One of the owner's own files as served; the stream is closed by the caller. */
	protected InputStream transform(PackType type, ResourceLocation location, InputStream original) throws IOException {
		return original;
	}

	@Override
	protected Path resolve(String... paths) {
		return file.findResource(paths);
	}

	/** {@code cfoverlay/<modid>/<type dir>} in Creative Flesh, or null. */
	private Path overlayRoot(PackType type) {
		IModFileInfo own = ModList.get() == null ? null : ModList.get().getModFileById(CreativeFlesh.MOD_ID);
		if (own == null) return null;
		Path root = own.getFile().findResource(ROOT, modId, type.getDirectory());
		return Files.isDirectory(root) ? root : null;
	}

	private Path overlay(PackType type, ResourceLocation location) {
		Path root = overlayRoot(type);
		if (root == null) return null;
		Path path = root.resolve(location.getNamespace()).resolve(location.getPath());
		return Files.isRegularFile(path) ? path : null;
	}

	@Override
	public boolean hasResource(PackType type, ResourceLocation location) {
		if (overlay(type, location) != null) return true;
		return visible(type, location.getNamespace(), location.getPath()) && super.hasResource(type, location);
	}

	@Override
	public InputStream getResource(PackType type, ResourceLocation location) throws IOException {
		Path over = overlay(type, location);
		if (over != null) return Files.newInputStream(over);
		if (!visible(type, location.getNamespace(), location.getPath())) throw new FileNotFoundException(location.toString());
		return transform(type, location, super.getResource(type, location));
	}

	@Override
	public Collection<ResourceLocation> getResources(PackType type, String namespace, String path, Predicate<ResourceLocation> filter) {
		Set<ResourceLocation> found = new LinkedHashSet<>();
		for (ResourceLocation location : super.getResources(type, namespace, path, filter)) {
			if (visible(type, location.getNamespace(), location.getPath())) found.add(location);
		}
		Path root = overlayRoot(type);
		if (root != null) {
			Path nsRoot = root.resolve(namespace);
			Path start = nsRoot.resolve(path);
			if (Files.isDirectory(start)) {
				try (Stream<Path> walk = Files.walk(start)) {
					walk.filter(Files::isRegularFile)
							.map(p -> nsRoot.relativize(p).toString().replace('\\', '/'))
							.filter(rel -> !rel.endsWith(".mcmeta"))
							.map(rel -> location(namespace, rel))
							.filter(location -> location != null && filter.test(location))
							.forEach(found::add);
				} catch (IOException e) {
					CreativeFlesh.LOGGER.warn("[creativeflesh] overlay for {}: cannot list {}: {}", modId, start, e.toString());
				}
			}
		}
		return found;
	}

	private static ResourceLocation location(String namespace, String path) {
		try {
			return new ResourceLocation(namespace, path);
		} catch (ResourceLocationException e) {
			return null;
		}
	}

	@Override
	public Set<String> getNamespaces(PackType type) {
		Set<String> namespaces = new LinkedHashSet<>(super.getNamespaces(type));
		Path root = overlayRoot(type);
		if (root != null) {
			try (Stream<Path> list = Files.list(root)) {
				list.filter(Files::isDirectory)
						.map(p -> p.getFileName().toString().replace("/", ""))
						.filter(ResourceLocation::isValidNamespace)
						.forEach(namespaces::add);
			} catch (IOException e) {
				CreativeFlesh.LOGGER.warn("[creativeflesh] overlay for {}: cannot list namespaces: {}", modId, e.toString());
			}
		}
		return namespaces;
	}
}
