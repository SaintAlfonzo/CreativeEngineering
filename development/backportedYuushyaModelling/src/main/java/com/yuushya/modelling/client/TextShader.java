// SPDX-License-Identifier: GPL-3.0-only
// Backport of Yuushya Modelling 2.4.1 client/TextShader.java (MIT, see NOTICE-upstream-MIT.txt) to Forge 1.19.2;
// deviations from 2.4.1 are listed in PORT_NOTES.md.
package com.yuushya.modelling.client;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import java.util.function.Function;
import net.minecraft.Util;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.RenderType.CompositeRenderType;
import net.minecraft.client.renderer.RenderType.CompositeState;

/**
 * Text drawn on both sides: a glyph's own render type with face culling off. Upstream keyed this by the glyph atlas's
 * texture id, which its GlyphRenderTypesMixin recorded (1.20 only). In 1.19.2 the glyph's render type already holds the
 * atlas texture and the matching shader, so both are taken from it and no mixin is needed. Taking the shader too also
 * draws TrueType fonts correctly (one-channel atlas, text_intensity shader; upstream always used the text shader).
 */
public class TextShader {
   public static final Function<RenderType, RenderType> TEXT = Util.memoize(TextShader::getText);

   private static RenderType getText(RenderType glyphType) {
      // A render type another mod wrapped or replaced: draw with it as is (one-sided text).
      if (!(glyphType instanceof CompositeRenderType composite)) {
         return glyphType;
      }

      CompositeState glyphState = composite.state();
      CompositeState state = CompositeState.builder()
         .setShaderState(glyphState.shaderState)
         .setTextureState(glyphState.textureState)
         .setTransparencyState(RenderStateShard.TRANSLUCENT_TRANSPARENCY)
         .setLightmapState(RenderStateShard.LIGHTMAP)
         .setCullState(RenderStateShard.NO_CULL)
         .createCompositeState(false);
      return RenderType.create("no_cull_text", DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP, Mode.QUADS, 256, false, true, state);
   }
}
