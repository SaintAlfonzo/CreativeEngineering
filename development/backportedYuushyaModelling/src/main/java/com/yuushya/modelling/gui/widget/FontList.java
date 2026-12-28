// SPDX-License-Identifier: GPL-3.0-only
// Backport of Yuushya Modelling 2.4.1 gui/widget/FontList.java (MIT, see NOTICE-upstream-MIT.txt) to Forge 1.19.2;
// deviations from 2.4.1 are listed in PORT_NOTES.md.
package com.yuushya.modelling.gui.widget;

import com.mojang.blaze3d.vertex.PoseStack;
import com.yuushya.modelling.gui.textblock.TextBlockScreen;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import com.yuushya.modelling.gui.compat.GuiGraphics;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class FontList extends ObjectSelectionList<FontList.Entry> {
   protected final List<ResourceLocation> fontList;
   private final TextBlockScreen parentScreen;
   private int itemHeight;
   private int itemWidth;
   private boolean visible = true;

   public FontList(Minecraft minecraft, TextBlockScreen textBlockScreen, int width, int height, int x, int y0, int itemHeight) {
      super(minecraft, width, height, y0, y0 + height, itemHeight);
      this.setLeftPos(x);
      this.parentScreen = textBlockScreen;
      this.fontList = new ArrayList<>();
      this.centerListVertically = false;
      this.setRenderHeader(false, 0);
      this.itemWidth = width;
      this.itemHeight = itemHeight;
   }

   public boolean isVisible() {
      return this.visible;
   }

   public void setVisible(boolean visible) {
      this.visible = visible;
   }

   public void updateRenderList(List<ResourceLocation> fonts) {
      this.fontList.clear();
      this.fontList.addAll(fonts);
      this.clearEntries();

      for (int i = 0; i < this.fontList.size(); i++) {
         FontList.Entry entry = new FontList.Entry(this, i);
         this.addEntry(entry);
      }
   }

   public ResourceLocation getSelectedFont() {
      FontList.Entry selected = (FontList.Entry)this.getSelected();
      return selected != null && selected.slot < this.fontList.size() ? this.fontList.get(selected.slot) : Minecraft.DEFAULT_FONT;
   }

   public void setSelectedSlot(int slot) {
      if (slot >= 0 && slot < this.children().size()) {
         this.setSelected((FontList.Entry)this.children().get(slot));
      }
   }

   // Clipped to the list bounds, as 1.20's list does (see ItemStackIconList).
   @Override
   public void render(PoseStack poseStack, int mouseX, int mouseY, float partialTick) {
      if (!this.visible) {
         return;
      }

      GuiComponent.enableScissor(this.x0, this.y0, this.x1, this.y1);
      try {
         super.render(poseStack, mouseX, mouseY, partialTick);
      } finally {
         GuiComponent.disableScissor();
      }
   }

   @Override
   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      return this.visible && super.mouseClicked(mouseX, mouseY, button);
   }

   @Override
   public boolean mouseReleased(double mouseX, double mouseY, int button) {
      return this.visible && super.mouseReleased(mouseX, mouseY, button);
   }

   @Override
   public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
      return this.visible && super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
   }

   @Override
   public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount) {
      return this.visible && super.mouseScrolled(mouseX, mouseY, horizontalAmount);
   }

   @Override
   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      return this.visible && super.keyPressed(keyCode, scanCode, modifiers);
   }

   @Override
   public boolean charTyped(char codePoint, int modifiers) {
      return this.visible && super.charTyped(codePoint, modifiers);
   }

   @Override
   public void setSelected(@Nullable FontList.Entry selected) {
      super.setSelected(selected);
   }

   @Override
   public int getRowWidth() {
      return this.itemWidth;
   }

   @Override
   public int getRowLeft() {
      return this.getLeft() + 4;
   }

   @Override
   protected int getScrollbarPosition() {
      return this.getLeft() + this.getWidth() - 4;
   }

   public class Entry extends net.minecraft.client.gui.components.ObjectSelectionList.Entry<FontList.Entry> {
      private final FontList parent;
      private final int slot;
      private final Minecraft minecraft;

      public Entry(FontList parent, int slot) {
         this.parent = parent;
         this.minecraft = parent.minecraft;
         this.slot = slot;
      }

      public ResourceLocation getFont() {
         return this.parent.fontList.size() > this.slot ? this.parent.fontList.get(this.slot) : null;
      }

      @Override
      public void render(
         @NotNull PoseStack poseStack,
         int index,
         int y,
         int x,
         int itemWidth,
         int itemHeight,
         int mouseX,
         int mouseY,
         boolean isMouseOver,
         float partialTick
      ) {
         ResourceLocation fontLoc = this.getFont();
         GuiGraphics guiGraphics = new GuiGraphics(poseStack);
         Component fontName = Component.literal(fontLoc.toString()).withStyle(style -> style.withFont(fontLoc));
         guiGraphics.drawString(this.minecraft.font, fontName, x, y + (itemHeight - 9) / 2, 16777215, true);
         if (isMouseOver || this == FontList.this.getSelected()) {
            guiGraphics.fill(x - 1, y - 1, x + itemWidth + 1, y + itemHeight + 1, -2130706433);
         }
      }

      @Override
      public boolean mouseClicked(double mouseX, double mouseY, int button) {
         this.parent.setSelected(this);
         this.parent.parentScreen.textEditBox.setFontTextStyle();
         return true;
      }

      @Override
      public Component getNarration() {
         return Component.empty();
      }
   }
}
