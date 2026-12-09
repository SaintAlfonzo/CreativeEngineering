// SPDX-License-Identifier: GPL-3.0-only
// Backport of Yuushya Modelling 2.4.1 gui/widget/StyledMultilineTextField.java (MIT, see NOTICE-upstream-MIT.txt) to Forge 1.19.2;
// deviations from 2.4.1 are listed in PORT_NOTES.md.
package com.yuushya.modelling.gui.widget;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.UnaryOperator;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.StringSplitter;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import org.jetbrains.annotations.Nullable;
import net.minecraft.util.Mth;

/**
 * Multi-line text made of styled runs. Every width is measured with the runs' own styles (upstream measured plain text,
 * so the cursor, selection and wrapping were off for bold text and other fonts). Takes a StringSplitter and a listener
 * instead of the font and the screen, so tools/test_yuushya_text.sh can run it without the game.
 */
public class StyledMultilineTextField {
   public static final int NO_CHARACTER_LIMIT = Integer.MAX_VALUE;
   private static final int LINE_SEEK_PIXEL_BIAS = 2;
   private final StringSplitter splitter;
   private final List<StyledMultilineTextField.StringView> displayLines = Lists.newArrayList();
   private final List<Component> components;
   private final int width;
   private final Consumer<List<Component>> editListener;
   private String plainText;
   private int cursor;
   private int selectCursor;
   private boolean selecting;
   private int characterLimit = Integer.MAX_VALUE;
   private Runnable cursorListener = () -> {
   };
   // A color or font picked with nothing selected (upstream dropped it): applies to the text typed or pasted next, then
   // the run continues it. Null when none is waiting.
   @Nullable
   private Style pendingStyle;

   /** editListener hears the user's edits, not setValue. */
   public StyledMultilineTextField(StringSplitter splitter, int width, Consumer<List<Component>> editListener) {
      this.splitter = splitter;
      this.width = width;
      this.components = new ArrayList<>();
      this.plainText = "";
      this.editListener = editListener;
      this.setValue(List.of());
   }

   public int characterLimit() {
      return this.characterLimit;
   }

   public void setCharacterLimit(int characterLimit) {
      if (characterLimit < 0) {
         throw new IllegalArgumentException("Character limit cannot be negative");
      } else {
         this.characterLimit = characterLimit;
      }
   }

   public boolean hasCharacterLimit() {
      return this.characterLimit != Integer.MAX_VALUE;
   }

   public void setValue(List<Component> components) {
      this.pendingStyle = null;
      this.replaceComponents(components);
      this.cursor = this.plainText.length();
      this.selectCursor = this.cursor;
      this.onValueChange();
   }

   public List<Component> getComponents() {
      return new ArrayList<>(this.components);
   }

   public void insertText(String text) {
      this.insertStyledText(Component.literal(text));
   }

   public void insertStyledText(Component component) {
      if (!component.getString().isEmpty() || this.hasSelection()) {
         String insertText = SharedConstants.filterText(component.getString(), true);
         if (this.hasCharacterLimit()) {
            int availableSpace = Math.max(0, this.characterLimit - this.plainText.length() + this.getSelectedText().length());
            if (insertText.length() > availableSpace) {
               insertText = insertText.substring(0, availableSpace);
            }
         }

         // Upstream appended the text to the end when the cursor stood at the start or between two runs, and gave it the
         // default color and font; it goes where the cursor is and continues the run there.
         StyledMultilineTextField.StringView selection = this.getSelected();
         Style style = component.getStyle().applyTo(this.styleAt(this.hasSelection() ? selection.beginIndex : selection.beginIndex - 1));
         if (this.pendingStyle != null && !this.hasSelection() && !insertText.isEmpty()) {
            style = this.pendingStyle.applyTo(style);
            this.pendingStyle = null;
         }
         List<Component> newComponents = this.slice(0, selection.beginIndex);
         if (!insertText.isEmpty()) {
            newComponents.add(Component.literal(insertText).setStyle(style));
         }

         newComponents.addAll(this.slice(selection.endIndex, this.plainText.length()));
         this.replaceComponents(newComponents);
         this.cursor = selection.beginIndex + insertText.length();
         this.selectCursor = this.cursor;
         this.onValueChange();
         this.editListener.accept(this.getComponents());
      }
   }

   /** Changes the style of the selected text; each run keeps what the change does not touch. */
   public void applyStyleToSelection(UnaryOperator<Style> change) {
      if (this.hasSelection()) {
         StyledMultilineTextField.StringView selection = this.getSelected();
         List<Component> newComponents = this.slice(0, selection.beginIndex);

         for (Component component : this.slice(selection.beginIndex, selection.endIndex)) {
            newComponents.add(Component.literal(component.getString()).setStyle(change.apply(component.getStyle())));
         }

         newComponents.addAll(this.slice(selection.endIndex, this.plainText.length()));
         this.replaceComponents(newComponents);
         this.selectCursor = selection.beginIndex;
         this.cursor = selection.endIndex;
         this.onValueChange();
         this.editListener.accept(this.getComponents());
      }
   }

   /** Changes the style the text typed next gets (used when nothing is selected). */
   public void applyStyleToNextText(UnaryOperator<Style> change) {
      this.pendingStyle = change.apply(this.pendingStyle == null ? Style.EMPTY : this.pendingStyle);
   }

   /** The style of the character at index (clamped to the text). */
   public Style styleAt(int index) {
      int start = Mth.clamp(index, 0, Math.max(0, this.plainText.length() - 1));
      List<Component> character = this.slice(start, start + 1);
      return character.isEmpty() ? Style.EMPTY : character.get(0).getStyle();
   }

   /** The styled runs between two positions. */
   private List<Component> slice(int beginIndex, int endIndex) {
      List<Component> slice = new ArrayList<>();
      int currentIndex = 0;

      for (Component component : this.components) {
         String text = component.getString();
         int start = Math.max(0, beginIndex - currentIndex);
         int end = Math.min(text.length(), endIndex - currentIndex);
         if (start < end) {
            slice.add(Component.literal(text.substring(start, end)).setStyle(component.getStyle()));
         }

         currentIndex += text.length();
      }

      return slice;
   }

   /** The styled text between two positions, for drawing and measuring. */
   public Component textBetween(int beginIndex, int endIndex) {
      MutableComponent text = Component.empty();
      this.slice(beginIndex, endIndex).forEach(text::append);
      return text;
   }

   public int widthBetween(int beginIndex, int endIndex) {
      return Mth.ceil(this.splitter.stringWidth(this.textBetween(beginIndex, endIndex)));
   }

   private int charsWithin(StyledMultilineTextField.StringView line, int pixels) {
      return this.splitter.headByWidth(this.textBetween(line.beginIndex, line.endIndex), pixels, Style.EMPTY).getString().length();
   }

   public void deleteText(int length) {
      if (!this.hasSelection()) {
         this.selectCursor = Mth.clamp(this.cursor + length, 0, this.plainText.length());
      }

      this.insertText("");
   }

   public int cursor() {
      return this.cursor;
   }

   public StyledMultilineTextField.StringView getSelected() {
      return new StyledMultilineTextField.StringView(Math.min(this.selectCursor, this.cursor), Math.max(this.selectCursor, this.cursor));
   }

   public int getSelectionStart() {
      return Math.min(this.selectCursor, this.cursor);
   }

   public int getSelectionEnd() {
      return Math.max(this.selectCursor, this.cursor);
   }

   public void seekCursor(StyledMultilineTextField.Whence whence, int position) {
      switch (whence) {
         case ABSOLUTE:
            this.cursor = position;
            break;
         case RELATIVE:
            this.cursor += position;
            break;
         case END:
            this.cursor = this.plainText.length() + position;
      }

      this.cursor = Mth.clamp(this.cursor, 0, this.plainText.length());
      if (!this.selecting) {
         this.selectCursor = this.cursor;
      }

      this.cursorListener.run();
   }

   public void seekCursorLine(int offset) {
      if (offset != 0) {
         StyledMultilineTextField.StringView currentLine = this.getCursorLineView();
         int pixelPos = this.widthBetween(currentLine.beginIndex, this.cursor) + LINE_SEEK_PIXEL_BIAS;
         StyledMultilineTextField.StringView targetLine = this.getCursorLineView(offset);
         int charOffset = this.charsWithin(targetLine, pixelPos);
         this.seekCursor(StyledMultilineTextField.Whence.ABSOLUTE, targetLine.beginIndex + charOffset);
      }
   }

   public void seekCursorToPoint(double x, double y) {
      int lineIndex = Mth.clamp(Mth.floor(y / 9.0), 0, this.displayLines.size() - 1);
      StyledMultilineTextField.StringView line = this.displayLines.get(lineIndex);
      int charOffset = this.charsWithin(line, Mth.floor(x));
      this.seekCursor(StyledMultilineTextField.Whence.ABSOLUTE, line.beginIndex + charOffset);
   }

   public int getLineCount() {
      return this.displayLines.size();
   }

   public int getLineAtCursor() {
      for (int i = 0; i < this.displayLines.size(); i++) {
         StyledMultilineTextField.StringView view = this.displayLines.get(i);
         if (this.cursor >= view.beginIndex && this.cursor <= view.endIndex) {
            return i;
         }
      }

      return -1;
   }

   public StyledMultilineTextField.StringView getLineView(int lineNumber) {
      return this.displayLines.get(Mth.clamp(lineNumber, 0, this.displayLines.size() - 1));
   }

   public Iterable<StyledMultilineTextField.StringView> iterateLines() {
      return this.displayLines;
   }

   private StyledMultilineTextField.StringView getCursorLineView() {
      return this.getCursorLineView(0);
   }

   private StyledMultilineTextField.StringView getCursorLineView(int offset) {
      int lineIndex = this.getLineAtCursor();
      if (lineIndex < 0) {
         throw new IllegalStateException("Cursor is not within text (cursor = " + this.cursor + ", length = " + this.plainText.length() + ")");
      } else {
         return this.displayLines.get(Mth.clamp(lineIndex + offset, 0, this.displayLines.size() - 1));
      }
   }

   public boolean keyPressed(int keyCode) {
      this.selecting = Screen.hasShiftDown();
      if (Screen.isSelectAll(keyCode)) {
         this.cursor = this.plainText.length();
         this.selectCursor = 0;
         this.cursorListener.run();
         return true;
      } else if (Screen.isCopy(keyCode)) {
         Minecraft.getInstance().keyboardHandler.setClipboard(this.getSelectedText());
         return true;
      } else if (Screen.isPaste(keyCode)) {
         this.insertText(Minecraft.getInstance().keyboardHandler.getClipboard());
         return true;
      } else if (Screen.isCut(keyCode)) {
         Minecraft.getInstance().keyboardHandler.setClipboard(this.getSelectedText());
         this.insertText("");
         return true;
      } else {
         return switch (keyCode) {
            case 257, 335 -> {
               this.insertText("\n");
               yield true;
            }
            case 259 -> {
               if (Screen.hasControlDown()) {
                  StyledMultilineTextField.StringView word = this.getPreviousWord();
                  this.deleteText(word.beginIndex - this.cursor);
               } else {
                  this.deleteText(-1);
               }

               yield true;
            }
            case 261 -> {
               if (Screen.hasControlDown()) {
                  StyledMultilineTextField.StringView word = this.getNextWord();
                  this.deleteText(word.beginIndex - this.cursor);
               } else {
                  this.deleteText(1);
               }

               yield true;
            }
            case 262 -> {
               if (Screen.hasControlDown()) {
                  StyledMultilineTextField.StringView word = this.getNextWord();
                  this.seekCursor(StyledMultilineTextField.Whence.ABSOLUTE, word.beginIndex);
               } else {
                  this.seekCursor(StyledMultilineTextField.Whence.RELATIVE, 1);
               }

               yield true;
            }
            case 263 -> {
               if (Screen.hasControlDown()) {
                  StyledMultilineTextField.StringView word = this.getPreviousWord();
                  this.seekCursor(StyledMultilineTextField.Whence.ABSOLUTE, word.beginIndex);
               } else {
                  this.seekCursor(StyledMultilineTextField.Whence.RELATIVE, -1);
               }

               yield true;
            }
            case 264 -> {
               if (!Screen.hasControlDown()) {
                  this.seekCursorLine(1);
               }

               yield true;
            }
            case 265 -> {
               if (!Screen.hasControlDown()) {
                  this.seekCursorLine(-1);
               }

               yield true;
            }
            case 266 -> {
               this.seekCursor(StyledMultilineTextField.Whence.ABSOLUTE, 0);
               yield true;
            }
            case 267 -> {
               this.seekCursor(StyledMultilineTextField.Whence.END, 0);
               yield true;
            }
            case 268 -> {
               if (Screen.hasControlDown()) {
                  this.seekCursor(StyledMultilineTextField.Whence.ABSOLUTE, 0);
               } else {
                  this.seekCursor(StyledMultilineTextField.Whence.ABSOLUTE, this.getCursorLineView().beginIndex);
               }

               yield true;
            }
            case 269 -> {
               if (Screen.hasControlDown()) {
                  this.seekCursor(StyledMultilineTextField.Whence.END, 0);
               } else {
                  this.seekCursor(StyledMultilineTextField.Whence.ABSOLUTE, this.getCursorLineView().endIndex);
               }

               yield true;
            }
            default -> false;
         };
      }
   }

   public boolean hasSelection() {
      return this.selectCursor != this.cursor;
   }

   public String getSelectedText() {
      StyledMultilineTextField.StringView selection = this.getSelected();
      return this.plainText.substring(selection.beginIndex, selection.endIndex);
   }

   public StyledMultilineTextField.StringView getPreviousWord() {
      if (this.plainText.isEmpty()) {
         return StyledMultilineTextField.StringView.EMPTY;
      } else {
         int i = this.cursor;

         while (i > 0 && Character.isWhitespace(this.plainText.charAt(i - 1))) {
            i--;
         }

         while (i > 0 && !Character.isWhitespace(this.plainText.charAt(i - 1))) {
            i--;
         }

         return new StyledMultilineTextField.StringView(i, this.getWordEndPosition(i));
      }
   }

   public StyledMultilineTextField.StringView getNextWord() {
      if (this.plainText.isEmpty()) {
         return StyledMultilineTextField.StringView.EMPTY;
      } else {
         int i = this.cursor;

         while (i < this.plainText.length() && !Character.isWhitespace(this.plainText.charAt(i))) {
            i++;
         }

         while (i < this.plainText.length() && Character.isWhitespace(this.plainText.charAt(i))) {
            i++;
         }

         return new StyledMultilineTextField.StringView(i, this.getWordEndPosition(i));
      }
   }

   private int getWordEndPosition(int start) {
      int i = start;

      while (i < this.plainText.length() && !Character.isWhitespace(this.plainText.charAt(i))) {
         i++;
      }

      return i;
   }

   private static List<Component> mergeSameStyle(List<Component> list) {
      List<Component> merged = new ArrayList<>();

      for (Component comp : list) {
         if (merged.isEmpty()) {
            merged.add(comp);
         } else {
            Component last = merged.get(merged.size() - 1);
            if (last.getStyle().equals(comp.getStyle())) {
               String newText = last.getString() + comp.getString();
               Component var6 = Component.literal(newText).setStyle(last.getStyle());
               merged.set(merged.size() - 1, var6);
            } else {
               merged.add(comp);
            }
         }
      }

      return merged;
   }

   private void replaceComponents(List<Component> newComponents) {
      List<Component> merged = mergeSameStyle(newComponents);
      this.components.clear();
      this.components.addAll(merged);
      if (this.hasCharacterLimit()) {
         List<Component> truncated = this.slice(0, this.characterLimit);
         this.components.clear();
         this.components.addAll(truncated);
      }

      StringBuilder text = new StringBuilder();
      this.components.forEach(component -> text.append(component.getString()));
      this.plainText = text.toString();
   }

   private void onValueChange() {
      this.reflowDisplayLines();
      this.cursorListener.run();
   }

   private void reflowDisplayLines() {
      this.displayLines.clear();
      int begin = 0;

      for (FormattedText line : this.splitter.splitLines(this.textBetween(0, this.plainText.length()), this.width, Style.EMPTY)) {
         int end = begin + line.getString().length();
         this.displayLines.add(new StyledMultilineTextField.StringView(begin, end));
         // The splitter drops the newline or space a line breaks at.
         begin = end < this.plainText.length() && (this.plainText.charAt(end) == '\n' || this.plainText.charAt(end) == ' ') ? end + 1 : end;
      }

      // A cursor behind a space dropped at the very end still needs a line (upstream threw there).
      if (this.displayLines.isEmpty() || this.displayLines.get(this.displayLines.size() - 1).endIndex < this.plainText.length()) {
         this.displayLines.add(new StyledMultilineTextField.StringView(this.plainText.length(), this.plainText.length()));
      }
   }

   public String getPlainText() {
      return this.plainText;
   }

   public void setSelecting(boolean selecting) {
      this.selecting = selecting;
   }

   public void setCursorListener(Runnable cursorListener) {
      this.cursorListener = cursorListener;
   }

   public static record StringView(int beginIndex, int endIndex) {
      static final StyledMultilineTextField.StringView EMPTY = new StyledMultilineTextField.StringView(0, 0);
   }

   public static enum Whence {
      ABSOLUTE,
      RELATIVE,
      END;
   }
}
