// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.compat;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.client.ChunkRenderTypeSet;
import net.minecraftforge.client.model.data.ModelData;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * A block model whose axis-aligned quads are cut to a set of boxes (positions clamped, texture coordinates following),
 * so a vanilla snow layer model can be drawn clipped by a block's shape: the snow layers on a stairs' lower step
 * ({@code mod-integration #163}, CS-161). Quads that are not axis-aligned rectangles are kept whole when their plane
 * lies in a box. Client only; no new art.
 */
public final class ClippedModel implements BakedModel {

	private static final int STRIDE = 8, X = 0, U = 4;
	private static final float EPS = 1.0e-4f;

	final BakedModel delegate;
	private final List<AABB> boxes;

	public ClippedModel(BakedModel delegate, List<AABB> boxes) {
		this.delegate = delegate;
		this.boxes = boxes;
	}

	@Override
	public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand) {
		return clip(delegate.getQuads(state, side, rand));
	}

	@Override
	public @NotNull List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, @NotNull RandomSource rand,
											 @NotNull ModelData data, @Nullable RenderType type) {
		return clip(delegate.getQuads(state, side, rand, data, type));
	}

	private List<BakedQuad> clip(List<BakedQuad> quads) {
		List<BakedQuad> out = new ArrayList<>();
		for (BakedQuad quad : quads)
			for (AABB box : boxes) {
				BakedQuad cut = clip(quad, box);
				if (cut != null) out.add(cut);
			}
		return out;
	}

	/** {@code quad} cut to {@code box}, or null when nothing of it lies in the box. */
	@Nullable
	static BakedQuad clip(BakedQuad quad, AABB box) {
		int[] v = quad.getVertices().clone();
		if (v.length < 4 * STRIDE) return null;
		Direction.Axis axis = quad.getDirection().getAxis();
		int n = axis.ordinal(), a = (n + 1) % 3, b = (n + 2) % 3;
		float plane = pos(v, 0, n);
		if (plane < (float) box.min(axis) - EPS || plane > (float) box.max(axis) + EPS) return null;
		Direction.Axis axA = Direction.Axis.values()[a], axB = Direction.Axis.values()[b];
		float minA = (float) box.min(axA), maxA = (float) box.max(axA), minB = (float) box.min(axB), maxB = (float) box.max(axB);
		// texture coordinates as an affine map of the two in-plane coordinates, from vertices 0, 1, 2
		float a0 = pos(v, 0, a), b0 = pos(v, 0, b), a1 = pos(v, 1, a), b1 = pos(v, 1, b), a2 = pos(v, 2, a), b2 = pos(v, 2, b);
		float det = (a1 - a0) * (b2 - b0) - (a2 - a0) * (b1 - b0);
		if (Math.abs(det) < 1.0e-7f) return null;
		float[][] map = new float[2][3];
		for (int t = 0; t < 2; t++) {
			float t0 = uv(v, 0, t), t1 = uv(v, 1, t), t2 = uv(v, 2, t);
			float ca = ((t1 - t0) * (b2 - b0) - (t2 - t0) * (b1 - b0)) / det;
			float cb = ((a1 - a0) * (t2 - t0) - (a2 - a0) * (t1 - t0)) / det;
			map[t] = new float[] {ca, cb, t0 - ca * a0 - cb * b0};
		}
		float loA = Float.MAX_VALUE, hiA = -Float.MAX_VALUE, loB = Float.MAX_VALUE, hiB = -Float.MAX_VALUE;
		for (int i = 0; i < 4; i++) {
			float pa = Math.max(minA, Math.min(maxA, pos(v, i, a)));
			float pb = Math.max(minB, Math.min(maxB, pos(v, i, b)));
			v[i * STRIDE + X + a] = Float.floatToRawIntBits(pa);
			v[i * STRIDE + X + b] = Float.floatToRawIntBits(pb);
			for (int t = 0; t < 2; t++)
				v[i * STRIDE + U + t] = Float.floatToRawIntBits(map[t][0] * pa + map[t][1] * pb + map[t][2]);
			loA = Math.min(loA, pa);
			hiA = Math.max(hiA, pa);
			loB = Math.min(loB, pb);
			hiB = Math.max(hiB, pb);
		}
		if (hiA - loA < EPS || hiB - loB < EPS) return null;
		return new BakedQuad(v, quad.getTintIndex(), quad.getDirection(), quad.getSprite(), quad.isShade());
	}

	private static float pos(int[] v, int vertex, int axis) {
		return Float.intBitsToFloat(v[vertex * STRIDE + X + axis]);
	}

	private static float uv(int[] v, int vertex, int t) {
		return Float.intBitsToFloat(v[vertex * STRIDE + U + t]);
	}

	@Override
	public boolean useAmbientOcclusion() {
		return delegate.useAmbientOcclusion();
	}

	@Override
	public boolean isGui3d() {
		return delegate.isGui3d();
	}

	@Override
	public boolean usesBlockLight() {
		return delegate.usesBlockLight();
	}

	@Override
	public boolean isCustomRenderer() {
		return false;
	}

	@SuppressWarnings("deprecation")
	@Override
	public TextureAtlasSprite getParticleIcon() {
		return delegate.getParticleIcon();
	}

	@SuppressWarnings("deprecation")
	@Override
	public ItemTransforms getTransforms() {
		return delegate.getTransforms();
	}

	@Override
	public ItemOverrides getOverrides() {
		return delegate.getOverrides();
	}

	@Override
	public @NotNull ChunkRenderTypeSet getRenderTypes(@NotNull BlockState state, @NotNull RandomSource rand,
													  @NotNull ModelData data) {
		return delegate.getRenderTypes(state, rand, data);
	}
}
