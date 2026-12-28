// SPDX-License-Identifier: GPL-3.0-only
// Backport of Yuushya Modelling 2.4.1 client/FontRenderUtil.java (MIT, see NOTICE-upstream-MIT.txt) to Forge 1.19.2;
// deviations from 2.4.1 are listed in PORT_NOTES.md.
package com.yuushya.modelling.client;

import com.mojang.blaze3d.font.GlyphInfo;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Font.DisplayMode;
import net.minecraft.client.gui.font.FontSet;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import net.minecraft.client.gui.font.glyphs.EmptyGlyph;
import net.minecraft.client.gui.font.glyphs.BakedGlyph.Effect;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.FormattedCharSink;
import com.mojang.math.Matrix4f;
import com.mojang.math.Vector3f;

public final class FontRenderUtil {
   private static final Vector3f SHADOW_OFFSET = new Vector3f(0.0F, 0.0F, 0.03F);

   private FontRenderUtil() {
   }

   private static int adjustColor(int color) {
      return (color & -67108864) == 0 ? color | 0xFF000000 : color;
   }

   public static int drawStringUnified(
      Font font,
      FormattedCharSequence text,
      float x,
      float y,
      int color,
      boolean dropShadow,
      Matrix4f pose,
      MultiBufferSource buffer,
      int backgroundColor,
      int packedLight
   ) {
      color = adjustColor(color);
      Matrix4f mainPose = pose.copy();
      if (dropShadow) {
         renderTextOnce(font, text, x, y, color, true, pose, buffer, backgroundColor, packedLight);
         mainPose.translate(SHADOW_OFFSET);
      }

      float endX = renderTextOnce(font, text, x, y, color, false, mainPose, buffer, backgroundColor, packedLight);
      return (int)endX + (dropShadow ? 1 : 0);
   }

   private static float renderTextOnce(
      Font font,
      FormattedCharSequence text,
      float x,
      float y,
      int color,
      boolean dropShadow,
      Matrix4f pose,
      MultiBufferSource buffer,
      int backgroundColor,
      int packedLight
   ) {
      FontRenderUtil.StringRenderOutputUnified out = new FontRenderUtil.StringRenderOutputUnified(font, buffer, x, y, color, dropShadow, pose, packedLight);
      text.accept(out);
      return out.finish(backgroundColor, x);
   }

   private static class StringRenderOutputUnified implements FormattedCharSink {
      private final Font font;
      private final MultiBufferSource bufferSource;
      private final boolean dropShadow;
      private final float dimFactor;
      private final float r;
      private final float g;
      private final float b;
      private final float a;
      private final Matrix4f pose;
      private final int packedLight;
      float x;
      float y;
      @Nullable
      private List<Effect> effects;

      StringRenderOutputUnified(Font font, MultiBufferSource bufferSource, float x, float y, int color, boolean dropShadow, Matrix4f pose, int packedLight) {
         this.font = font;
         this.bufferSource = bufferSource;
         this.x = x;
         this.y = y;
         this.dropShadow = dropShadow;
         this.dimFactor = dropShadow ? 0.25F : 1.0F;
         this.r = (float)(color >> 16 & 0xFF) / 255.0F * this.dimFactor;
         this.g = (float)(color >> 8 & 0xFF) / 255.0F * this.dimFactor;
         this.b = (float)(color & 0xFF) / 255.0F * this.dimFactor;
         this.a = (float)(color >> 24 & 0xFF) / 255.0F;
         this.pose = pose;
         this.packedLight = packedLight;
      }

      private void addEffect(Effect effect) {
         if (this.effects == null) {
            this.effects = new ArrayList<>();
         }

         this.effects.add(effect);
      }

      @Override
      public boolean accept(int positionInCurrentSequence, Style style, int codePoint) {
         FontSet fontset = this.font.getFontSet(style.getFont());
         GlyphInfo glyphinfo = fontset.getGlyphInfo(codePoint, this.font.filterFishyGlyphs);
         BakedGlyph bakedglyph = style.isObfuscated() && codePoint != 32 ? fontset.getRandomGlyph(glyphinfo) : fontset.getGlyph(codePoint);
         boolean bold = style.isBold();
         float alpha = this.a;
         TextColor tc = style.getColor();
         float cr;
         float cg;
         float cb;
         if (tc != null) {
            int v = tc.getValue();
            cr = (float)(v >> 16 & 0xFF) / 255.0F * this.dimFactor;
            cg = (float)(v >> 8 & 0xFF) / 255.0F * this.dimFactor;
            cb = (float)(v & 0xFF) / 255.0F * this.dimFactor;
         } else {
            cr = this.r;
            cg = this.g;
            cb = this.b;
         }

         if (!(bakedglyph instanceof EmptyGlyph)) {
            float boldOffset = bold ? glyphinfo.getBoldOffset() : 0.0F;
            float shadowOffset = this.dropShadow ? glyphinfo.getShadowOffset() : 0.0F;
            VertexConsumer vc = this.bufferSource.getBuffer(TextShader.TEXT.apply(bakedglyph.renderType(DisplayMode.NORMAL)));
            this.font
               .renderChar(
                  bakedglyph,
                  bold,
                  style.isItalic(),
                  boldOffset,
                  this.x + shadowOffset,
                  this.y + shadowOffset,
                  this.pose,
                  vc,
                  cr,
                  cg,
                  cb,
                  alpha,
                  this.packedLight
               );
         }

         float advance = glyphinfo.getAdvance(bold);
         float shadowPad = this.dropShadow ? 1.0F : 0.0F;
         if (style.isStrikethrough()) {
            this.addEffect(
               new Effect(
                  this.x + shadowPad - 1.0F,
                  this.y + shadowPad + 4.5F,
                  this.x + shadowPad + advance,
                  this.y + shadowPad + 4.5F - 1.0F,
                  0.01F,
                  cr,
                  cg,
                  cb,
                  alpha
               )
            );
         }

         if (style.isUnderlined()) {
            this.addEffect(
               new Effect(
                  this.x + shadowPad - 1.0F,
                  this.y + shadowPad + 9.0F,
                  this.x + shadowPad + advance,
                  this.y + shadowPad + 9.0F - 1.0F,
                  0.01F,
                  cr,
                  cg,
                  cb,
                  alpha
               )
            );
         }

         this.x += advance;
         return true;
      }

      public float finish(int backgroundColor, float startX) {
         if (backgroundColor != 0) {
            float a = (float)(backgroundColor >> 24 & 0xFF) / 255.0F;
            float r = (float)(backgroundColor >> 16 & 0xFF) / 255.0F;
            float g = (float)(backgroundColor >> 8 & 0xFF) / 255.0F;
            float b = (float)(backgroundColor & 0xFF) / 255.0F;
            this.addEffect(new Effect(startX - 1.0F, this.y + 9.0F, this.x + 1.0F, this.y - 1.0F, 0.01F, r, g, b, a));
         }

         if (this.effects != null) {
            BakedGlyph white = this.font.getFontSet(Style.DEFAULT_FONT).whiteGlyph();
            VertexConsumer vc = this.bufferSource.getBuffer(TextShader.TEXT.apply(white.renderType(DisplayMode.NORMAL)));

            for (Effect e : this.effects) {
               white.renderEffect(e, this.pose, vc, this.packedLight);
            }
         }

         return this.x;
      }
   }
}
