// SPDX-License-Identifier: GPL-3.0-only
// Port of Create: Oxidized 1.0.0 (Mr.Mulle, MIT; NOTICE-upstream-MIT.txt).
package com.SaintAlfonzo.creativeoxidation.client;

import com.SaintAlfonzo.creativeoxidation.CreativeOxidation;
import com.SaintAlfonzo.creativeoxidation.OxidationProperties;
import com.SaintAlfonzo.creativeoxidation.OxidationStage;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Swaps a quad's copper sprite for its staged copy {@code creativeoxidation:<block|item>/<stage>/[compat/<namespace>/]<path>}.
 * The source sprite is the quad's own when its UVs lie inside it, else the listed sprite whose atlas area holds all four
 * UVs (Create's connected textures keep the base sprite but move the UVs). A missing staged sprite keeps the quad.
 * The result is cached per sprite, UVs and stage ({@link QuadUvCache}, bounded) and cleared on every model bake.
 */
public final class QuadRemapper {
	private static final int U_OFFSET = 4;
	private static final int V_OFFSET = 5;
	private static final Set<String> OXIDIZABLE_TEXTURES = loadTextureManifest();
	private static final List<ResourceLocation> OXIDIZABLE_LOCATIONS = OXIDIZABLE_TEXTURES.stream().map(ResourceLocation::tryParse).toList();
	private static final int MAX_CACHED = 16384;
	private static final QuadUvCache<Remap> CACHE = new QuadUvCache<>(MAX_CACHED);

	private QuadRemapper() {
	}

	public static void clearCaches() {
		CACHE.clear();
	}

	public static List<BakedQuad> remap(List<BakedQuad> quads, BlockState state) {
		if (state == null || !OxidationProperties.hasProperties(state)) return quads;
		return remap(quads, state.getValue(OxidationProperties.STAGE));
	}

	public static List<BakedQuad> remap(List<BakedQuad> quads, OxidationStage stage) {
		if (stage == OxidationStage.UNAFFECTED || quads.isEmpty()) return quads;
		List<BakedQuad> result = new ArrayList<>(quads.size());
		for (BakedQuad quad : quads) {
			result.add(remap(quad, stage));
		}
		return result;
	}

	/** The same quad with the staged sprite's UVs; the cache holds only the UVs, positions and shading stay the quad's own. */
	private static BakedQuad remap(BakedQuad quad, OxidationStage stage) {
		int[] uvs = readUvs(quad.getVertices());
		Remap remap = CACHE.get(new QuadUvCache.Key(quad.getSprite(), stage, uvs), () -> remapUvs(quad, stage, uvs));
		if (remap == Remap.KEEP) return quad;
		int[] vertices = quad.getVertices().clone();
		int stride = vertices.length / 4;
		for (int vertex = 0; vertex < 4; vertex++) {
			vertices[vertex * stride + U_OFFSET] = remap.uvs()[vertex * 2];
			vertices[vertex * stride + V_OFFSET] = remap.uvs()[vertex * 2 + 1];
		}
		return new BakedQuad(vertices, quad.getTintIndex(), quad.getDirection(), remap.sprite(), quad.isShade());
	}

	private static int[] readUvs(int[] vertices) {
		int stride = vertices.length / 4;
		int[] uvs = new int[8];
		for (int vertex = 0; vertex < 4; vertex++) {
			uvs[vertex * 2] = vertices[vertex * stride + U_OFFSET];
			uvs[vertex * 2 + 1] = vertices[vertex * stride + V_OFFSET];
		}
		return uvs;
	}

	private static Function<ResourceLocation, TextureAtlasSprite> blockAtlas() {
		return Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS);
	}

	private static ResourceLocation actualSource(BakedQuad quad) {
		TextureAtlasSprite declared = quad.getSprite();
		ResourceLocation declaredLocation = declared.getName();
		if (OXIDIZABLE_TEXTURES.contains(declaredLocation.toString()) && containsAllUvs(declared, quad.getVertices())) {
			return declaredLocation;
		}
		Function<ResourceLocation, TextureAtlasSprite> atlas = blockAtlas();
		for (ResourceLocation location : OXIDIZABLE_LOCATIONS) {
			TextureAtlasSprite candidate = atlas.apply(location);
			if (candidate.getName().equals(location) && containsAllUvs(candidate, quad.getVertices())) return location;
		}
		return null;
	}

	private static boolean containsAllUvs(TextureAtlasSprite sprite, int[] vertices) {
		int stride = vertices.length / 4;
		float epsilon = 1.0E-5F;
		float minU = Math.min(sprite.getU0(), sprite.getU1()) - epsilon;
		float maxU = Math.max(sprite.getU0(), sprite.getU1()) + epsilon;
		float minV = Math.min(sprite.getV0(), sprite.getV1()) - epsilon;
		float maxV = Math.max(sprite.getV0(), sprite.getV1()) + epsilon;
		for (int vertex = 0; vertex < 4; vertex++) {
			int base = vertex * stride;
			float u = Float.intBitsToFloat(vertices[base + U_OFFSET]);
			float v = Float.intBitsToFloat(vertices[base + V_OFFSET]);
			if (u < minU || u > maxU || v < minV || v > maxV) return false;
		}
		return true;
	}

	/** The staged copy of a listed sprite: {@code creativeoxidation:<block|item>/<stage>/[compat/<namespace>/]<path>}, or null. */
	static ResourceLocation stagedLocation(ResourceLocation source, OxidationStage stage) {
		String path = source.getPath();
		String textureRoot;
		if (path.startsWith("block/")) {
			path = path.substring("block/".length());
			textureRoot = "block/";
		} else if (path.startsWith("item/")) {
			path = path.substring("item/".length());
			textureRoot = "item/";
		} else {
			return null;
		}
		String namespacePath = source.getNamespace().equals("create") ? "" : "compat/" + source.getNamespace() + "/";
		return new ResourceLocation(CreativeOxidation.MOD_ID, textureRoot + stage.getSerializedName() + "/" + namespacePath + path);
	}

	/**
	 * Every staged sprite whose PNG is in this jar. Minecraft 1.19.2 stitches only the textures models name (1.20's
	 * atlas sources took the whole folder upstream), so the client adds these to the block atlas before stitching.
	 */
	static List<ResourceLocation> stagedSprites() {
		List<ResourceLocation> sprites = new ArrayList<>();
		for (ResourceLocation source : OXIDIZABLE_LOCATIONS) {
			if (source == null) continue;
			for (OxidationStage stage : OxidationStage.values()) {
				if (stage == OxidationStage.UNAFFECTED) continue;
				ResourceLocation staged = stagedLocation(source, stage);
				if (staged != null && QuadRemapper.class.getResource("/assets/" + staged.getNamespace() + "/textures/" + staged.getPath() + ".png") != null) {
					sprites.add(staged);
				}
			}
		}
		return sprites;
	}

	private static Remap remapUvs(BakedQuad quad, OxidationStage stage, int[] uvs) {
		ResourceLocation source = actualSource(quad);
		ResourceLocation targetLocation = source == null ? null : stagedLocation(source, stage);
		if (targetLocation == null) return Remap.KEEP;
		Function<ResourceLocation, TextureAtlasSprite> atlas = blockAtlas();
		TextureAtlasSprite target = atlas.apply(targetLocation);
		if (!target.getName().equals(targetLocation)) return Remap.KEEP;
		TextureAtlasSprite sourceSprite = atlas.apply(source);
		int[] staged = new int[8];
		for (int vertex = 0; vertex < 4; vertex++) {
			float oldU = Float.intBitsToFloat(uvs[vertex * 2]);
			float oldV = Float.intBitsToFloat(uvs[vertex * 2 + 1]);
			float localU = Math.max(0.0F, Math.min(16.0F, (float) sourceSprite.getUOffset(oldU)));
			float localV = Math.max(0.0F, Math.min(16.0F, (float) sourceSprite.getVOffset(oldV)));
			staged[vertex * 2] = Float.floatToRawIntBits(target.getU(localU));
			staged[vertex * 2 + 1] = Float.floatToRawIntBits(target.getV(localV));
		}
		return new Remap(target, staged);
	}

	private static Set<String> loadTextureManifest() {
		InputStream stream = QuadRemapper.class.getResourceAsStream("/assets/" + CreativeOxidation.MOD_ID + "/oxidizable_textures.txt");
		if (stream == null) return Collections.emptySet();
		try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
			return reader.lines().map(String::trim).filter(line -> !line.isEmpty() && !line.startsWith("#"))
					.collect(Collectors.toUnmodifiableSet());
		} catch (IOException e) {
			throw new IllegalStateException("Could not read the oxidizable texture manifest", e);
		}
	}

	/** The staged sprite and the quad's UVs on it, as raw float bits (u, v per vertex). */
	private record Remap(TextureAtlasSprite sprite, int[] uvs) {
		/** No staged copy: the quad stays as it is. */
		static final Remap KEEP = new Remap(null, null);
	}
}
