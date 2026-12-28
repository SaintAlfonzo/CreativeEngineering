// SPDX-License-Identifier: GPL-3.0-only
// Backport of Yuushya Modelling 2.4.1 gui/widget/StyledMultiLineEditBox.java (MIT, see NOTICE-upstream-MIT.txt) to Forge 1.19.2;
// deviations from 2.4.1 are listed in PORT_NOTES.md.
package com.yuushya.modelling.gui.widget;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Matrix4f;
import com.yuushya.modelling.gui.textblock.TextBlockScreen;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.gui.components.AbstractScrollWidget;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceLocation;

public class StyledMultiLineEditBox extends AbstractScrollWidget {
   private static final int CURSOR_COLOR = -3092272;
   private static final int TEXT_COLOR = -2039584;
   private static final int PLACEHOLDER_TEXT_COLOR = -857677600;
   private static final int CHARACTER_LIMIT = 4096;
   private final Font font;
   private final Component placeholder;
   private final StyledMultilineTextField textField;
   private final TextBlockScreen screen;
   private long focusedTime = Util.getMillis();

   public StyledMultiLineEditBox(Font font, int x, int y, int width, int height, Component placeholder, Component message, TextBlockScreen screen) {
      super(x, y, width, height, message);
      this.font = font;
      this.placeholder = placeholder;
      this.screen = screen;
      this.textField = new StyledMultilineTextField(font.getSplitter(), width - this.totalInnerPadding(), screen::updateComponentLines);
      this.textField.setCharacterLimit(CHARACTER_LIMIT);
      this.textField.setCursorListener(() -> {
         this.scrollToCursor();
         this.syncSelectionStyle();
      });
   }

   public void setValue(List<Component> components) {
      this.textField.setValue(components);
   }

   @Override
   public void updateNarration(NarrationElementOutput narrationElementOutput) {
      narrationElementOutput.add(NarratedElementType.TITLE, Component.translatable("narration.edit_box", this.textField.getPlainText()));
   }

   @Override
   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      if (super.mouseClicked(mouseX, mouseY, button)) {
         return true;
      } else if (this.visible && this.withinContentAreaPoint(mouseX, mouseY) && button == 0) {
         this.textField.setSelecting(Screen.hasShiftDown());
         this.seekCursorScreen(mouseX, mouseY);
         return true;
      } else {
         return false;
      }
   }

   @Override
   public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
      if (super.mouseDragged(mouseX, mouseY, button, dragX, dragY)) {
         return true;
      } else if (this.visible && this.withinContentAreaPoint(mouseX, mouseY) && button == 0) {
         this.textField.setSelecting(true);
         this.seekCursorScreen(mouseX, mouseY);
         this.textField.setSelecting(Screen.hasShiftDown());
         return true;
      } else {
         return false;
      }
   }

   @Override
   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      return this.visible && this.isFocused() && this.textField.keyPressed(keyCode);
   }

   @Override
   public boolean charTyped(char codePoint, int modifiers) {
      if (this.visible && this.isFocused() && SharedConstants.isAllowedChatCharacter(codePoint)) {
         Style style = Style.EMPTY
            .withBold(this.screen.boldButton.getValue())
            .withItalic(this.screen.italicButton.getValue())
            .withUnderlined(this.screen.underlineButton.getValue())
            .withStrikethrough(this.screen.strikethroughButton.getValue())
            .withObfuscated(this.screen.obfuscatedButton.getValue());
         this.textField.insertStyledText(Component.literal(Character.toString(codePoint)).setStyle(style));
         return true;
      } else {
         return false;
      }
   }

   @Override
   protected void renderContents(PoseStack poseStack, int mouseX, int mouseY, float partialTick) {
      int left = this.x + this.innerPadding();
      int lineY = this.y + this.innerPadding();
      int length = this.textField.getPlainText().length();
      if (length == 0 && !this.isFocused()) {
         this.font.drawWordWrap(this.placeholder, left, lineY, this.width - this.totalInnerPadding(), PLACEHOLDER_TEXT_COLOR);
         return;
      }

      int cursor = this.textField.cursor();
      int cursorLine = this.textField.getLineAtCursor();
      boolean showCursor = this.isFocused() && (Util.getMillis() - this.focusedTime) / 300L % 2L == 0L;
      StyledMultilineTextField.StringView selection = this.textField.getSelected();
      int line = 0;

      for (StyledMultilineTextField.StringView view : this.textField.iterateLines()) {
         if (this.withinContentAreaTopBottom(lineY, lineY + 9)) {
            this.font.drawShadow(poseStack, this.textField.textBetween(view.beginIndex(), view.endIndex()), (float)left, (float)lineY, TEXT_COLOR);
            if (showCursor && line == cursorLine) {
               int cursorX = left + this.textField.widthBetween(view.beginIndex(), cursor);
               if (cursor < length) {
                  GuiComponent.fill(poseStack, cursorX, lineY - 1, cursorX + 1, lineY + 10, CURSOR_COLOR);
               } else {
                  this.font.drawShadow(poseStack, "_", (float)cursorX, (float)lineY, CURSOR_COLOR);
               }
            }

            if (this.textField.hasSelection() && selection.beginIndex() <= view.endIndex() && selection.endIndex() >= view.beginIndex()) {
               int startX = left + this.textField.widthBetween(view.beginIndex(), Math.max(selection.beginIndex(), view.beginIndex()));
               int endX = selection.endIndex() > view.endIndex()
                  ? this.x + this.width - this.innerPadding()
                  : left + this.textField.widthBetween(view.beginIndex(), selection.endIndex());
               renderHighlight(poseStack, startX, lineY, endX, lineY + 9);
            }
         }

         lineY += 9;
         line++;
      }
   }

   // As 1.19.2's MultiLineEditBox.renderHighlight, which is private.
   private static void renderHighlight(PoseStack poseStack, int minX, int minY, int maxX, int maxY) {
      Matrix4f pose = poseStack.last().pose();
      Tesselator tesselator = Tesselator.getInstance();
      BufferBuilder buffer = tesselator.getBuilder();
      RenderSystem.setShader(GameRenderer::getPositionShader);
      RenderSystem.setShaderColor(0.0F, 0.0F, 1.0F, 1.0F);
      RenderSystem.disableTexture();
      RenderSystem.enableColorLogicOp();
      RenderSystem.logicOp(GlStateManager.LogicOp.OR_REVERSE);
      buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION);
      buffer.vertex(pose, (float)minX, (float)maxY, 0.0F).endVertex();
      buffer.vertex(pose, (float)maxX, (float)maxY, 0.0F).endVertex();
      buffer.vertex(pose, (float)maxX, (float)minY, 0.0F).endVertex();
      buffer.vertex(pose, (float)minX, (float)minY, 0.0F).endVertex();
      tesselator.end();
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
      RenderSystem.disableColorLogicOp();
      RenderSystem.enableTexture();
   }

   // Upstream's character counter is not drawn (it had no limit either).
   @Override
   public int getInnerHeight() {
      return 9 * this.textField.getLineCount();
   }

   @Override
   protected boolean scrollbarVisible() {
      return (double)this.textField.getLineCount() > (double)(this.height - this.totalInnerPadding()) / 9.0;
   }

   @Override
   protected double scrollRate() {
      return 4.5;
   }

   private void scrollToCursor() {
      double scrollAmount = this.scrollAmount();
      StyledMultilineTextField.StringView topLine = this.textField.getLineView((int)(scrollAmount / 9.0));
      if (this.textField.cursor() <= topLine.beginIndex()) {
         scrollAmount = (double)(this.textField.getLineAtCursor() * 9);
      } else {
         StyledMultilineTextField.StringView bottomLine = this.textField.getLineView((int)((scrollAmount + (double)this.height) / 9.0) - 1);
         if (this.textField.cursor() > bottomLine.endIndex()) {
            scrollAmount = (double)(this.textField.getLineAtCursor() * 9 - this.height + 9 + this.totalInnerPadding());
         }
      }

      this.setScrollAmount(scrollAmount);
   }

   private void seekCursorScreen(double mouseX, double mouseY) {
      double relativeX = mouseX - (double)this.x - (double)this.innerPadding();
      double relativeY = mouseY - (double)this.y - (double)this.innerPadding() + this.scrollAmount();
      this.textField.seekCursorToPoint(relativeX, relativeY);
   }

   @Override
   protected void setFocused(boolean focused) {
      super.setFocused(focused);
      if (focused) {
         this.focusedTime = Util.getMillis();
      }
   }

   /** Changes the selected text's style, if text is selected. */
   public void applyStyle(UnaryOperator<Style> change) {
      this.textField.applyStyleToSelection(change);
   }

   // With nothing selected these set the style of the text typed next at the cursor (upstream did nothing).
   public void setColorTextStyle() {
      int color = this.screen.colorWidget.getColor() & 16777215;
      this.applyStyleOrNext(style -> style.withColor(color));
   }

   public void setFontTextStyle() {
      ResourceLocation font = this.screen.fontList.getSelectedFont();
      this.applyStyleOrNext(style -> style.withFont(font));
   }

   private void applyStyleOrNext(UnaryOperator<Style> change) {
      if (this.textField.hasSelection()) {
         this.textField.applyStyleToSelection(change);
      } else {
         this.textField.applyStyleToNextText(change);
      }
   }

   public void clearStyle() {
      this.applyStyle(style -> Style.EMPTY.withColor(16777215));
   }

   // The buttons show what the whole selection has.
   private void syncSelectionStyle() {
      if (this.textField.hasSelection()) {
         StyledMultilineTextField.StringView selection = this.textField.getSelected();
         List<Style> styles = this.textField.textBetween(selection.beginIndex(), selection.endIndex()).getSiblings().stream().map(Component::getStyle).toList();
         this.screen.boldButton.setValue(all(styles, Style::isBold));
         this.screen.italicButton.setValue(all(styles, Style::isItalic));
         this.screen.underlineButton.setValue(all(styles, Style::isUnderlined));
         this.screen.strikethroughButton.setValue(all(styles, Style::isStrikethrough));
         this.screen.obfuscatedButton.setValue(all(styles, Style::isObfuscated));
         TextColor color = styles.get(0).getColor();
         if (color != null && all(styles, style -> color.equals(style.getColor()))) {
            this.screen.colorWidget.setColor(color.getValue());
            this.screen.colorButton.color = color.getValue();
         }
      }
   }

   private static boolean all(List<Style> styles, Predicate<Style> has) {
      return styles.stream().allMatch(has);
   }
}
