// SPDX-License-Identifier: GPL-3.0-only
// Backport of Yuushya Modelling 2.4.1 blockentity/textblock/TextBlockSpecialRender.java (MIT, see NOTICE-upstream-MIT.txt) to Forge 1.19.2;
// deviations from 2.4.1 are listed in PORT_NOTES.md.
package com.yuushya.modelling.blockentity.textblock;

import com.mojang.blaze3d.vertex.PoseStack;
import com.yuushya.modelling.blockentity.transformData.ITransformTextDataInventory;
import com.yuushya.modelling.blockentity.transformData.TransformTextData;
import com.yuushya.modelling.client.SimpleGeneratedModel;
import com.yuushya.modelling.registries.BlockRegistry;
import com.yuushya.modelling.utils.YuushyaDataTags;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.ItemTransforms.TransformType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class TextBlockSpecialRender extends BlockEntityWithoutLevelRenderer {
   public static final ResourceLocation BLOCK_ATLAS = new ResourceLocation("textures/atlas/blocks.png");
   private static final ResourceLocation BACKUP_TEXTURE = new ResourceLocation("yuushya", "item/abandon_textblock");
   private static final int FULL_BRIGHT = 15728880;
   private static TextBlockSpecialRender instance;
   private SimpleGeneratedModel backup;

   public TextBlockSpecialRender(BlockEntityRenderDispatcher blockEntityRenderDispatcher, EntityModelSet entityModelSet) {
      super(blockEntityRenderDispatcher, entityModelSet);
   }

   /** One renderer (upstream made a new one, with a newly baked cube, for every item drawn). */
   public static TextBlockSpecialRender getInstance() {
      if (instance == null) {
         Minecraft minecraft = Minecraft.getInstance();
         instance = new TextBlockSpecialRender(minecraft.getBlockEntityRenderDispatcher(), minecraft.getEntityModels());
      }

      return instance;
   }

   @Override
   public void renderByItem(
      @NotNull ItemStack itemStack,
      @NotNull TransformType transformType,
      @NotNull PoseStack matrixStack,
      @NotNull MultiBufferSource multiBufferSource,
      int combinedLightIn,
      int combinedOverlayIn
   ) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.level != null) {
         CompoundTag textDataTag = YuushyaDataTags.getTextData(itemStack);
         List<TransformTextData> transformDatas = new ArrayList<>();
         ITransformTextDataInventory.load(textDataTag, transformDatas);
         // Hidden layers are not drawn (as on the block); with no shown text the item shows the backdrop cube.
         if (transformDatas.stream().noneMatch(transformData -> transformData.isShown && !transformData.textLines.isEmpty())) {
            mc.getBlockRenderer()
               .getModelRenderer()
               .renderModel(
                  matrixStack.last(),
                  multiBufferSource.getBuffer(RenderType.cutout()),
                  BlockRegistry.TEXT_BLOCK.get().defaultBlockState(),
                  this.getBackup(),
                  1.0F,
                  1.0F,
                  1.0F,
                  FULL_BRIGHT,
                  OverlayTexture.NO_OVERLAY
               );
         } else {
            for (TransformTextData transformData : transformDatas) {
               if (transformData.isShown) {
                  TextBlockEntityRender.renderLayer(mc.font, transformData, matrixStack, multiBufferSource, FULL_BRIGHT);
               }
            }
         }
      }
   }

   // Rebuilt when a resource reload stitched a new sprite.
   private BakedModel getBackup() {
      TextureAtlasSprite sprite = getTexture(BACKUP_TEXTURE);
      if (this.backup == null || this.backup.getParticleIcon() != sprite) {
         this.backup = new SimpleGeneratedModel(sprite);
      }

      return this.backup;
   }

   public static TextureAtlasSprite getTexture(ResourceLocation resource) {
      return Minecraft.getInstance().getTextureAtlas(BLOCK_ATLAS).apply(resource);
   }
}
