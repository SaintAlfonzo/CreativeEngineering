// SPDX-License-Identifier: GPL-3.0-only
// Backport of Yuushya Modelling 2.4.1 blockentity/textblock/TextBlockEntityRender.java (MIT, see NOTICE-upstream-MIT.txt) to Forge 1.19.2;
// deviations from 2.4.1 are listed in PORT_NOTES.md.
package com.yuushya.modelling.blockentity.textblock;

import com.google.gson.JsonParseException;
import com.mojang.blaze3d.vertex.PoseStack;
import com.yuushya.modelling.Yuushya;
import com.yuushya.modelling.blockentity.AbstractTransformBlockEntityRender;
import com.yuushya.modelling.blockentity.transformData.TransformTextData;
import com.yuushya.modelling.client.FontRenderUtil;
import com.yuushya.modelling.utils.YuushyaUtils;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map.Entry;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Camera;
import net.minecraft.client.gui.Font;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.network.chat.Component.Serializer;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import com.mojang.math.Matrix4f;
import com.mojang.math.Vector3f;

public class TextBlockEntityRender extends AbstractTransformBlockEntityRender<TextBlockEntity> {
   // Render thread only. Shared with the item renderer (TextBlockSpecialRender).
   private static final LinkedHashMap<String, MutableComponent> COMPONENT_CACHE = new LinkedHashMap<String, MutableComponent>(100, 0.75F, true) {
      @Override
      protected boolean removeEldestEntry(Entry<String, MutableComponent> eldest) {
         return this.size() > 100;
      }
   };

   public TextBlockEntityRender(Context context) {
      super(context);
   }

   @Override
   public void render(
      @NotNull TextBlockEntity blockEntity,
      float tickDelta,
      @NotNull PoseStack matrixStack,
      @NotNull MultiBufferSource multiBufferSource,
      int light,
      int overlay
   ) {
      super.render(blockEntity, tickDelta, matrixStack, multiBufferSource, light, overlay);
      if (blockEntity.getLevel() instanceof ClientLevel) {
         // Upstream drew every layer: its shown button only toggled the layer list's icon (the Item Block hides it).
         for (TransformTextData transformData : blockEntity.getTransformData()) {
            if (transformData.isShown) {
               renderLayer(this.font, transformData, matrixStack, multiBufferSource, light);
            }
         }
      }
   }

   /** The text of one layer: its lines are style runs that follow each other (as upstream). Do not change the result. */
   public static MutableComponent component(List<String> textLines) {
      String cacheKey = String.join("", textLines);
      MutableComponent component = COMPONENT_CACHE.get(cacheKey);
      if (component == null) {
         component = Component.empty();

         for (String line : textLines) {
            try {
               MutableComponent lineComponent = Serializer.fromJson(line);
               if (lineComponent != null) {
                  component.append(lineComponent);
               }
            } catch (JsonParseException e) {
               // Upstream did not catch this: one bad line (from /setblock or a share code) crashed every client near it.
               Yuushya.LOGGER.warn("Text Block line is not a text component: {}", line);
            }
         }

         COMPONENT_CACHE.put(cacheKey, component);
      }

      return component;
   }

   /** The rows of one layer: the text breaks at its newlines only (upstream drew a newline as a glyph). */
   private static List<FormattedCharSequence> rows(Font font, List<String> textLines) {
      return font.split(component(textLines), Integer.MAX_VALUE);
   }

   /** Draws one text layer; the block and the item look the same. */
   static void renderLayer(Font font, TransformTextData transformData, PoseStack matrixStack, MultiBufferSource multiBufferSource, int light) {
      List<FormattedCharSequence> rows = rows(font, transformData.textLines);
      matrixStack.pushPose();
      matrixStack.translate(0.0, 1.0, 0.0);
      scale(matrixStack, transformData.scales);
      YuushyaUtils.translate(matrixStack, transformData.pos);
      rotate(matrixStack, transformData.rot);
      matrixStack.mulPose(Vector3f.XP.rotationDegrees(180.0F));
      matrixStack.scale(0.1F, 0.1F, 0.1F);
      Matrix4f matrix4f = matrixStack.last().pose();
      if (!transformData.isCulled && !transformData.isMirror) {
         for (int row = 0; row < rows.size(); row++) {
            FontRenderUtil.drawStringUnified(font, rows.get(row), 0.0F, (float)(row * font.lineHeight), -1, false, matrix4f, multiBufferSource, 0, light);
         }
      } else {
         drawRows(font, rows, matrix4f, multiBufferSource, light);
         if (!transformData.isCulled) {
            matrixStack.mulPose(Vector3f.YP.rotationDegrees(180.0F));
            matrixStack.translate((double)(-rows.stream().mapToInt(font::width).max().orElse(0)), 0.0, 0.0);
            drawRows(font, rows, matrixStack.last().pose(), multiBufferSource, light);
         }
      }

      matrixStack.popPose();
   }

   private static void drawRows(Font font, List<FormattedCharSequence> rows, Matrix4f matrix4f, MultiBufferSource multiBufferSource, int light) {
      for (int row = 0; row < rows.size(); row++) {
         font.drawInBatch(rows.get(row), 0.0F, (float)(row * font.lineHeight), -1, false, matrix4f, multiBufferSource, false, 0, light);
      }
   }

   @Override
   protected void renderSpecific(
      TextBlockEntity blockEntity, float tickDelta, PoseStack matrixStack, MultiBufferSource multiBufferSource, int light, int overlay
   ) {
      TransformTextData transformData = blockEntity.getTransFormDataNow();
      if (transformData.isShown && (blockEntity.showPosAxis() || blockEntity.showRotAxis())) {
         this.renderAxes(blockEntity, matrixStack, multiBufferSource, transformData);
      }

      if (blockEntity.showText()) {
         this.renderTextInfo(blockEntity, transformData, matrixStack, multiBufferSource, light);
      }
   }

   private void renderTextInfo(
      TextBlockEntity blockEntity, TransformTextData transformData, PoseStack matrixStack, MultiBufferSource multiBufferSource, int light
   ) {
      matrixStack.pushPose();
      Level level = blockEntity.getLevel();
      Camera camera = this.blockEntityRenderDispatcher.camera;
      renderText(
         this.font,
         Component.translatable("block.yuushya.showblock.pos_text")
            .append(
               Component.translatable("block.yuushya.showblock.x", new Object[]{String.format("%05.1f", transformData.pos.x)}).withStyle(ChatFormatting.DARK_RED)
            )
            .append(
               Component.translatable("block.yuushya.showblock.y", new Object[]{String.format("%05.1f", transformData.pos.y)}).withStyle(ChatFormatting.GREEN)
            )
            .append(
               Component.translatable("block.yuushya.showblock.z", new Object[]{String.format("%05.1f", transformData.pos.z)}).withStyle(ChatFormatting.BLUE)
            ),
         0.8F,
         matrixStack,
         multiBufferSource,
         light,
         camera
      );
      renderText(
         this.font,
         Component.translatable("block.yuushya.showblock.rot_text")
            .append(
               Component.translatable("block.yuushya.showblock.x", new Object[]{String.format("%05.1f", transformData.rot.x())})
                  .withStyle(ChatFormatting.DARK_RED)
            )
            .append(
               Component.translatable("block.yuushya.showblock.y", new Object[]{String.format("%05.1f", transformData.rot.y())}).withStyle(ChatFormatting.GREEN)
            )
            .append(
               Component.translatable("block.yuushya.showblock.z", new Object[]{String.format("%05.1f", transformData.rot.z())}).withStyle(ChatFormatting.BLUE)
            ),
         0.55F,
         matrixStack,
         multiBufferSource,
         light,
         camera
      );
      renderText(
         this.font,
         Component.translatable("block.yuushya.showblock.scale_text", new Object[]{transformData.scales.x()}),
         0.3F,
         matrixStack,
         multiBufferSource,
         light,
         camera
      );
      float high = 0.3F;
      if (level instanceof ClientLevel) {
         for (TransformTextData everyTransformData : blockEntity.getTransformData()) {
            int slot = blockEntity.getTransformData().indexOf(everyTransformData);
            MutableComponent mutableComponent = Component.empty();
            mutableComponent.append(Component.translatable("block.yuushya.itemblock.slot_text", new Object[]{String.format("%2d", slot)}));
            for (Component run : component(everyTransformData.textLines).toFlatList(Style.EMPTY)) {
               mutableComponent.append(Component.literal(run.getString().replace('\n', ' ')).setStyle(run.getStyle()));
            }

            renderText(this.font, mutableComponent, high -= 0.25F, matrixStack, multiBufferSource, light, camera);
         }
      }

      matrixStack.popPose();
   }

   public static void scale(PoseStack arg, Vector3f scales) {
      if (scales.x() != 1.0F || scales.y() != 1.0F || scales.z() != 1.0F) {
         arg.scale(scales.x(), scales.y(), scales.z());
      }
   }

   public static void rotate(PoseStack arg, Vector3f rot) {
      float roll = rot.z();
      float yaw = rot.y();
      float pitch = rot.x();
      if (roll != 0.0F || yaw != 0.0F || pitch != 0.0F) {
         if (roll != 0.0F) {
            arg.mulPose(Vector3f.ZP.rotationDegrees(roll));
         }

         if (yaw != 0.0F) {
            arg.mulPose(Vector3f.YP.rotationDegrees(yaw));
         }

         if (pitch != 0.0F) {
            arg.mulPose(Vector3f.XP.rotationDegrees(pitch));
         }
      }
   }

   @Override
   public boolean shouldRender(@NotNull TextBlockEntity blockEntity, @NotNull Vec3 cameraPos) {
      return true;
   }
}
