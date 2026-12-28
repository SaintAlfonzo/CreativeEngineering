// SPDX-License-Identifier: GPL-3.0-only
// Backport of Yuushya Modelling 2.4.1 gui/widget/TextIconList.java (MIT, see NOTICE-upstream-MIT.txt) to Forge 1.19.2;
// deviations from 2.4.1 are listed in PORT_NOTES.md.
package com.yuushya.modelling.gui.widget;

import com.mojang.blaze3d.vertex.PoseStack;
import com.yuushya.modelling.blockentity.textblock.TextBlockEntityRender;
import com.yuushya.modelling.blockentity.transformData.TransformTextData;
import com.yuushya.modelling.gui.textblock.TextBlockScreen;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import com.yuushya.modelling.gui.compat.GuiGraphics;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

public class TextIconList extends ObjectSelectionList<TextIconList.Entry> {
   protected final List<TransformTextData> transformDataList;
   protected final List<TextIconList.Entry> chosen = new ArrayList<>();
   protected final TextBlockScreen screen;
   private int itemHeight;
   private int itemWidth;

   public TextIconList(
      Minecraft minecraft,
      int width,
      int height,
      int x,
      int y0,
      int itemWidth,
      int itemHeight,
      List<TransformTextData> transformDataList,
      TextBlockScreen textBlockScreen
   ) {
      super(minecraft, width, height, y0, y0 + height, itemHeight);
      this.setLeftPos(x);
      this.transformDataList = transformDataList;
      this.screen = textBlockScreen;
      this.centerListVertically = false;
      this.setRenderHeader(false, 0);
      this.itemWidth = itemWidth;
      this.itemHeight = itemHeight;
      this.updateRenderList();
   }

   public void updateRenderList() {
      this.clearEntries();

      for (int i = 0; i < this.transformDataList.size(); i++) {
         TextIconList.Entry entry = new TextIconList.Entry(this, i);
         this.addEntry(entry);
      }
   }

   public void addSlot() {
      if (this.getSelected() == null || !this.transformDataList.get(((TextIconList.Entry)this.getSelected()).slot).textLines.isEmpty()) {
         if (this.children().size() == this.transformDataList.size()) {
            TextIconList.Entry entry = new TextIconList.Entry(this, this.transformDataList.size());
            this.addEntry(entry);
            this.setSelected(entry);
         }
      }
   }

   public int getChosenOne() {
      return !this.chosen.isEmpty() ? this.chosen.get(this.chosen.size() - 1).slot : -1;
   }

   @Override
   public void setSelected(@Nullable TextIconList.Entry selected) {
      super.setSelected(selected);
      if (selected != null) {
         this.screen.setSlot(selected.slot);
      }
   }

   public void setSelectedSlot(int slot) {
      this.setSelected((TextIconList.Entry)this.children().get(slot));
   }

   // Clipped to the list bounds, as 1.20's list does (see ItemStackIconList).
   @Override
   public void render(PoseStack poseStack, int mouseX, int mouseY, float partialTick) {
      GuiComponent.enableScissor(this.x0, this.y0, this.x1, this.y1);
      try {
         super.render(poseStack, mouseX, mouseY, partialTick);
      } finally {
         GuiComponent.disableScissor();
      }
   }

   @Override
   public int getRowWidth() {
      return this.itemWidth;
   }

   @Override
   protected int getScrollbarPosition() {
      return this.getLeft() + this.getWidth() - 4;
   }

   public class Entry extends net.minecraft.client.gui.components.ObjectSelectionList.Entry<TextIconList.Entry> {
      private final TextIconList parent;
      private final int slot;
      private final Minecraft minecraft;
      private boolean chosen = false;

      public Entry(TextIconList parent, int slot) {
         this.parent = parent;
         this.minecraft = parent.minecraft;
         this.slot = slot;
      }

      public TransformTextData getTransformData() {
         return this.parent.transformDataList.size() > this.slot ? this.parent.transformDataList.get(this.slot) : new TransformTextData();
      }

      public List<String> updateRenderTextLines() {
         return (List<String>)(this.parent.transformDataList.size() > this.slot ? this.parent.transformDataList.get(this.slot).textLines : new ArrayList<>());
      }

      public boolean updateRenderShown() {
         return this.parent.transformDataList.size() <= this.slot || this.parent.transformDataList.get(this.slot).isShown;
      }

      @Override
      public void render(
         PoseStack poseStack, int index, int y, int x, int itemWidth, int itemHeight, int mouseX, int mouseY, boolean isMouseOver, float partialTick
      ) {
         GuiGraphics guiGraphics = new GuiGraphics(poseStack);
         List<String> textLines = this.updateRenderTextLines();
         Font font = Minecraft.getInstance().font;
         String previewText = textLines.isEmpty() ? "[Empty]" : TextBlockEntityRender.component(textLines).getString().replace('\n', ' ');
         if (previewText.length() > 6) {
            previewText = previewText.substring(0, 6) + "...";
         }

         guiGraphics.drawString(font, previewText, x + 2, y + itemHeight / 2 - 9 / 2, 16777215, false);
         String indexStr = String.valueOf(this.slot);
         int textX = x + itemWidth - font.width(indexStr) - 2;
         int textY = y + 2;
         guiGraphics.drawString(font, indexStr, textX, textY, 16777215, true);
         String lineCountStr = "(" + textLines.size() + ")";
         guiGraphics.drawString(font, lineCountStr, x + 2, y + itemHeight - 9 - 2, 11184810, false);
         if (isMouseOver || this == TextIconList.this.getSelected()) {
            guiGraphics.fill(x - 1, y - 1, x + itemWidth + 1, y + itemHeight + 1, -2130706433);
         }

         if (this.chosen) {
            guiGraphics.fill(x, y, x + itemWidth, y + itemHeight, 1608014895);
         }

         if (this.updateRenderShown()) {
            guiGraphics.fill(x, y, x + 3, y + itemHeight, -2147418368);
         }
      }

      @Override
      public boolean mouseClicked(double mouseX, double mouseY, int button) {
         TextIconList.Entry previousSelected = (TextIconList.Entry)this.parent.getSelected();
         this.parent.setSelected(this);
         if (previousSelected == this) {
            if (this.chosen) {
               this.chosen = false;
               this.parent.chosen.remove(this);
            } else {
               this.chosen = true;
               this.parent.chosen.add(this);
            }
         }

         return true;
      }

      @Override
      public Component getNarration() {
         return Component.translatable("narrator.select", new Object[]{this.slot});
      }
   }
}
