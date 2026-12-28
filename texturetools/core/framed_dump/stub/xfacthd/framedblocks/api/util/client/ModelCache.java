// SPDX-License-Identifier: GPL-3.0-only
package xfacthd.framedblocks.api.util.client;
import java.time.Duration;
import java.util.function.Function;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.ChunkRenderTypeSet;
import net.minecraftforge.client.model.data.ModelData;
/** Stand-in: models come from the dump tool instead of the game's block renderer. */
public final class ModelCache {
	public static final Duration DEFAULT_CACHE_DURATION = Duration.ofMinutes(10L);
	public static Function<BlockState, BakedModel> lookup;
	public static void clear(ModelBakery bakery) {}
	public static BakedModel getModel(BlockState state) { return lookup.apply(state); }
	public static ChunkRenderTypeSet getRenderTypes(BlockState state, RandomSource random, ModelData data) {
		return getModel(state).getRenderTypes(state, random, data);
	}
	public static ChunkRenderTypeSet getCamoRenderTypes(BlockState state, RandomSource random, ModelData data) {
		return getRenderTypes(state, random, data);
	}
	public static ModelBakery getModelBakery() { return null; }
}
