// Pack addition (CreativeEngineering2, TODO items/jars #14). Own work, GPLv3.
package net.ribs.vintagedelight.block.entity.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Vector3f;
import java.util.List;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.model.data.ModelData;
import net.ribs.vintagedelight.block.custom.MasonJarBlock;
import net.ribs.vintagedelight.block.custom.MixedMasonJarBlock;
import net.ribs.vintagedelight.block.entity.MixedMasonJarBlockEntity;

/** Draws each jar as its own block's one-jar model, moved to where the two to four jar models have it. */
public class MixedMasonJarBlockEntityRenderer implements BlockEntityRenderer<MixedMasonJarBlockEntity> {
    /** Middle of each jar from the block's middle (x, z), facing north. */
    private static final float[][] PLACES = {{0.25F, 0.25F}, {-0.25F, 0.25F}, {-0.25F, -0.25F}, {0.25F, -0.25F}};

    private final BlockRenderDispatcher blocks;

    public MixedMasonJarBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.blocks = context.getBlockRenderDispatcher();
    }

    @Override
    public void render(MixedMasonJarBlockEntity be, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        List<ItemStack> jars = be.jars();
        Direction facing = be.getBlockState().getValue(MasonJarBlock.FACING);
        pose.pushPose();
        pose.translate(0.5, 0.0, 0.5);
        pose.mulPose(Vector3f.YP.rotationDegrees(180.0F - facing.toYRot()));
        pose.translate(-0.5, 0.0, -0.5);
        for (int n = 0; n < jars.size() && n < PLACES.length; n++) {
            MasonJarBlock jar = MixedMasonJarBlock.blockOf(jars.get(n));
            if (jar == null) continue;
            pose.pushPose();
            if (jars.size() > 1) pose.translate(PLACES[n][0], 0.0, PLACES[n][1]);
            blocks.renderSingleBlock(jar.defaultBlockState(), pose, buffers, light, overlay, ModelData.EMPTY, null);
            pose.popPose();
        }
        pose.popPose();
    }
}
