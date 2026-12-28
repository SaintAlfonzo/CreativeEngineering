// SPDX-License-Identifier: GPL-3.0-only
// Backport of Yuushya Modelling 2.4.1 gui/textblock/TextBlockScreen.java (MIT, see NOTICE-upstream-MIT.txt) to Forge 1.19.2;
// deviations from 2.4.1 are listed in PORT_NOTES.md.
package com.yuushya.modelling.gui.textblock;

import com.yuushya.modelling.Yuushya;
import com.mojang.blaze3d.vertex.PoseStack;
import com.yuushya.modelling.gui.compat.ButtonUtils;
import com.yuushya.modelling.blockentity.BlockShape;
import com.yuushya.modelling.blockentity.textblock.TextBlockEntity;
import com.yuushya.modelling.blockentity.textblock.TextBlockEntityRender;
import com.yuushya.modelling.blockentity.transformData.TextTransformType;
import com.yuushya.modelling.blockentity.transformData.TransformTextData;
import com.yuushya.modelling.gui.engrave.EngraveTextResultLoader;
import com.yuushya.modelling.gui.showblock.EditScreen;
import com.yuushya.modelling.gui.validate.DividedDoubleRange;
import com.yuushya.modelling.gui.validate.DoubleRange;
import com.yuushya.modelling.gui.validate.LazyDoubleRange;
import com.yuushya.modelling.gui.widget.AbstractColorScreen;
import com.yuushya.modelling.gui.widget.ColorButton;
import com.yuushya.modelling.gui.widget.ColorWidget;
import com.yuushya.modelling.gui.widget.FontList;
import com.yuushya.modelling.gui.widget.StyledMultiLineEditBox;
import com.yuushya.modelling.gui.widget.TextIconList;
import com.yuushya.modelling.gui.widget.TextTransformComponent;
import com.yuushya.modelling.item.showblocktool.PosTransItem;
import com.yuushya.modelling.network.TextLinesPacket;
import com.yuushya.modelling.network.TextTransformDataOncePacket;
import com.yuushya.modelling.utils.ClientMethod;
import com.yuushya.modelling.utils.ShareUtils;
import java.awt.Color;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.client.GameNarrator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import com.yuushya.modelling.gui.compat.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import com.yuushya.modelling.gui.compat.Tooltip;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.components.toasts.SystemToast.SystemToastIds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.network.chat.Component.Serializer;
import net.minecraft.util.StringRepresentable;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class TextBlockScreen extends AbstractColorScreen {
   public static final int PER_HEIGHT = 20;
   public static final int SMALL_BUTTON_WIDTH = 10;
   private static final int TOP = 10;
   private static final int RIGHT_COLUMN_X = 2;
   private static final int RIGHT_BAR_WIDTH = 20;
   private static final int RIGHT_LIST_WIDTH = 40;
   private static final int RIGHT_LIST_PER_HEIGHT = 45;
   private static final int RIGHT_LIST_TOP = 35;
   private static final int RIGHT_LIST_HEIGHT = 137;
   private static final int RIGHT_LIST_BOTTOM = 172;
   private static final int RIGHT_STATE_PANEL_Y = 177;
   private static final int RIGHT_STATE_INFORM_X = 45;
   private static final int[] rainbowColors = new int[]{
      Color.WHITE.getRGB(),
      Color.BLACK.getRGB(),
      Color.RED.getRGB(),
      Color.ORANGE.getRGB(),
      Color.YELLOW.getRGB(),
      Color.GREEN.getRGB(),
      Color.CYAN.getRGB(),
      Color.BLUE.getRGB(),
      Color.MAGENTA.getRGB()
   };
   private static final int RAINBOW_COUNT = rainbowColors.length;
   private final TextBlockEntity blockEntity;
   private final Map<TextTransformType, Double> storage = new HashMap<>();
   private final Map<TextTransformType, TextTransformComponent> panel = new LinkedHashMap<>();
   private final ColorButton[] rainbowColorButtons = new ColorButton[RAINBOW_COUNT];
   public CycleButton<Boolean> boldButton;
   public CycleButton<Boolean> italicButton;
   public CycleButton<Boolean> underlineButton;
   public CycleButton<Boolean> strikethroughButton;
   public CycleButton<Boolean> obfuscatedButton;
   public CycleButton<Boolean> fontButton;
   public ColorButton colorButton;
   public Button clearButton;
   public CycleButton<Boolean> cullButton;
   public CycleButton<Boolean> mirrorButton;
   public EditBox colorEditBox;
   private Button colorFinishButton;
   public ColorWidget colorWidget;
   public StyledMultiLineEditBox textEditBox;
   public FontList fontList;
   private int slot;
   // The current layer's text when changed since it was last sent, else null. An empty list is a change too: upstream
   // used it for "unchanged", so a layer whose text was deleted got it back.
   @Nullable
   private List<String> textLines;
   private CycleButton<TextBlockScreen.Mode> modeButton;
   private CycleButton<Boolean> shownStateButton;
   private TextIconList textIconList;

   public TextBlockScreen(TextBlockEntity blockEntity) {
      super(GameNarrator.NO_TITLE);
      this.blockEntity = blockEntity;
      if (blockEntity.getSlot() < blockEntity.getTransformData().size()) {
         this.slot = blockEntity.getSlot();
      }
   }

   private static int top(int i, int offset) {
      return 40 + 20 * i + offset;
   }

   /** Sends the current layer's changes. */
   private void sendChanges() {
      for (TextTransformType key : this.storage.keySet()) {
         TextTransformDataOncePacket.sendToServerSide(this.blockEntity.getBlockPos(), this.slot, key, this.storage.get(key));
      }

      if (this.textLines != null) {
         TextLinesPacket.sendToServerSide(this.blockEntity.getBlockPos(), this.slot, this.textLines);
      }

      this.textLines = null;
      this.storage.clear();
   }

   public void setSlot(int slot) {
      this.sendChanges();
      this.slot = slot;
      this.blockEntity.setSlot(slot);

      for (TextTransformComponent component : this.panel.values()) {
         component.setSliderInitial(this.blockEntity, this.slot);
      }

      this.shownStateButton.setValue(this.blockEntity.getTransformData(slot).isShown);
      this.cullButton.setValue(this.blockEntity.getTransformData(slot).isCulled);
      this.mirrorButton.setValue(this.blockEntity.getTransformData(slot).isMirror);
      this.textEditBox.setValue(this.currentText());
   }

   private List<Component> currentText() {
      return TextBlockEntityRender.component(this.getTextLines()).toFlatList(Style.EMPTY);
   }

   // Sent at once, after the pending changes: upstream queued it with them, so text typed before came back.
   private void removeLayer() {
      this.sendChanges();
      TextTransformType.REMOVE.modify(this.blockEntity, this.slot, 0.0);
      TextTransformDataOncePacket.sendToServerSide(this.blockEntity.getBlockPos(), this.slot, TextTransformType.REMOVE, 0.0);
      this.setSlot(this.slot);
      this.blockEntity.getLevel().sendBlockUpdated(this.blockEntity.getBlockPos(), this.blockEntity.getBlockState(), this.blockEntity.getBlockState(), 11);
   }

   private TextTransformComponent choose(TextTransformType type) {
      return this.panel.computeIfAbsent(type, TextTransformComponent::new);
   }

   public List<String> getTextLines() {
      return this.blockEntity.getTransformData(this.slot).textLines;
   }

   private int leftColumnX() {
      return this.width / 4 * 3 + 10;
   }

   private int leftColumnWidth() {
      return this.width / 4 - 20;
   }

   @Override
   protected void init() {
      if (this.minecraft != null) {
         Button addTextButton = ButtonUtils.builder(Component.literal("+"), btn -> {
            this.textIconList.addSlot();
            this.updateTextLines(List.of(Serializer.toJson(Component.literal("New Text"))));
            this.textEditBox.setValue(this.currentText());
            this.updateTransformDataClient(TextTransformType.SHOWN, 1.0);
            this.shownStateButton.setValue(true);
         }).tooltip(Tooltip.create(Component.translatable("gui.showBlockScreen.display.add"))).bounds(2, 10, 20, 20).build();
         Button copyTextButton = ButtonUtils.builder(Component.literal("\u29c9"), btn -> {
            TextIconList.Entry selected = (TextIconList.Entry)this.textIconList.getSelected();
            if (selected != null) {
               this.textIconList.addSlot();
               this.updateTransformDataClient(selected.getTransformData());
               this.textIconList.setSelectedSlot(this.slot);
            }
         }).tooltip(Tooltip.create(Component.translatable("gui.showBlockScreen.display.copy"))).bounds(22, 10, 20, 20).build();
         Button removeTextButton = ButtonUtils.builder(Component.literal("\u00d7"), btn -> this.removeLayer())
            .tooltip(Tooltip.create(Component.translatable("gui.showBlockScreen.display.remove")))
            .bounds(42, 10, 20, 20)
            .build();
         Button copyButton = ButtonUtils.builder(
               Component.literal("\u2191").withStyle(ChatFormatting.BOLD),
               btn -> {
                  String res = ShareUtils.transferText(this.blockEntity.getTransformData());
                  ClientMethod.setClipboard(res);
                  this.minecraft
                     .getToasts()
                     .addToast(
                        SystemToast.multiline(
                           this.minecraft,
                           SystemToastIds.NARRATOR_TOGGLE,
                           Component.translatable("gui.showBlockScreen.workshop.copy_pass"),
                           Component.translatable("gui.showBlockScreen.workshop.share_hint")
                        )
                     );
               }
            )
            .tooltip(Tooltip.create(Component.translatable("gui.showBlockScreen.workshop.copy")))
            .bounds(122, 10, 20, 20)
            .build();
         Button parseButton = ButtonUtils.builder(
               Component.literal("\u2193").withStyle(ChatFormatting.BOLD),
               btn -> {
                  String string = ClientMethod.getClipboard();

                  try {
                     ShareUtils.SharedTextInformation shareInformation = ShareUtils.fromText(string);
                     if (shareInformation.texts().isEmpty()) {
                        this.minecraft
                           .getToasts()
                           .addToast(
                              SystemToast.multiline(
                                 this.minecraft,
                                 SystemToastIds.PACK_LOAD_FAILURE,
                                 Component.translatable("gui.showBlockScreen.workshop.error"),
                                 Component.literal("No text data found")
                              )
                           );
                        return;
                     }

                     this.updateAllTransformData(shareInformation);
                     this.minecraft
                        .getToasts()
                        .addToast(new SystemToast(SystemToastIds.NARRATOR_TOGGLE, Component.translatable("gui.showBlockScreen.workshop.paste_pass"), null));
                  } catch (Exception var4x) {
                     this.minecraft
                        .getToasts()
                        .addToast(
                           SystemToast.multiline(
                              this.minecraft,
                              SystemToastIds.PACK_LOAD_FAILURE,
                              Component.translatable("gui.showBlockScreen.workshop.error"),
                              Component.literal(var4x.getMessage())
                           )
                        );
                  }
               }
            )
            .tooltip(Tooltip.create(Component.translatable("gui.showBlockScreen.workshop.paste")))
            .bounds(142, 10, 20, 20)
            .build();
         Button saveButton = ButtonUtils.builder(
               Component.literal("\u270e").withStyle(ChatFormatting.BOLD),
               btn -> this.minecraft
                     .setScreen(
                        new EditScreen(
                           this,
                           Component.translatable("gui.showBlockScreen.workshop.save"),
                           Component.translatable("gui.showBlockScreen.workshop.save.tip"),
                           string -> {
                              if (string != null) {
                                 String res = ShareUtils.transferText(this.blockEntity.getTransformData());

                                 try {
                                    EngraveTextResultLoader.saveItem(res, string);
                                    this.minecraft
                                       .getToasts()
                                       .addToast(
                                          SystemToast.multiline(
                                             this.minecraft,
                                             SystemToastIds.NARRATOR_TOGGLE,
                                             Component.translatable("gui.showBlockScreen.workshop.save_pass"),
                                             Component.translatable("gui.showBlockScreen.workshop.share_hint")
                                          )
                                       );
                                 } catch (IOException var4x) {
                                    this.minecraft
                                       .getToasts()
                                       .addToast(
                                          SystemToast.multiline(
                                             this.minecraft,
                                             SystemToastIds.PACK_LOAD_FAILURE,
                                             Component.translatable("gui.showBlockScreen.workshop.save_error"),
                                             Component.literal(var4x.getMessage())
                                          )
                                       );
                                 }

                                 this.minecraft.setScreen(this);
                              } else {
                                 this.minecraft.setScreen(this);
                              }
                           },
                           string -> true
                        )
                     )
            )
            .tooltip(Tooltip.create(Component.translatable("gui.showBlockScreen.workshop.save")))
            .bounds(162, 10, 20, 20)
            .build();
         this.shownStateButton = CycleButton.booleanBuilder(Component.literal("\u2611"), Component.literal("\u2610"))
            .displayOnlyValue()
            .withInitialValue(true)
            .withTooltip(
               on -> Tooltip.lines(on ? Component.translatable("gui.showBlockScreen.display.on") : Component.translatable("gui.showBlockScreen.display.off"))
            )
            .create(62, 10, 20, 20, Component.empty(), (btn, bl) -> this.updateTransformDataClient(TextTransformType.SHOWN, bl ? 1.0 : 0.0));
         this.cullButton = CycleButton.booleanBuilder(Component.literal("\u25a2"), Component.literal("\u25a0"))
            .displayOnlyValue()
            .withInitialValue(TextTransformType.CULLED.extract(this.blockEntity, this.slot) != 0.0)
            .withTooltip(on -> Tooltip.lines(on ? Component.translatable("gui.textBlockScreen.cull.on") : Component.translatable("gui.textBlockScreen.cull.off")))
            .create(82, 10, 20, 20, Component.empty(), (btn, bl) -> this.updateTransformDataClient(TextTransformType.CULLED, bl ? 1.0 : 0.0));
         this.mirrorButton = CycleButton.booleanBuilder(Component.literal("\u21e2"), Component.literal("\u21e0"))
            .displayOnlyValue()
            .withInitialValue(TextTransformType.MIRROR.extract(this.blockEntity, this.slot) != 0.0)
            .withTooltip(
               on -> Tooltip.lines(on ? Component.translatable("gui.textBlockScreen.mirror.on") : Component.translatable("gui.textBlockScreen.mirror.off"))
            )
            .create(102, 10, 20, 20, Component.empty(), (btn, bl) -> this.updateTransformDataClient(TextTransformType.MIRROR, bl ? 1.0 : 0.0));
         this.textIconList = new TextIconList(this.minecraft, 40, 137, 2, 35, 40, 45, this.blockEntity.getTransformData(), this);
         this.textIconList.setRenderTopAndBottom(false);
         // Upstream: 40 wide at leftColumnX() - 50, too narrow for "No Collision"; grows to the left to fit its widest label.
         int shapeWidth = ButtonUtils.fitWidth(this.font, 40, Arrays.stream(BlockShape.values()).map(BlockShape::getSymbol));
         CycleButton<BlockShape> shapeButton = CycleButton.builder(BlockShape::getSymbol)
            .displayOnlyValue()
            .withValues(BlockShape.values())
            .withInitialValue(TextTransformType.SHAPE.extractShape(this.blockEntity))
            .create(
               this.leftColumnX() - 10 - shapeWidth,
               10,
               shapeWidth,
               20,
               Component.literal("shape"),
               (button, shape) -> this.updateTransformDataClient(TextTransformType.SHAPE, (double)shape.ordinal())
            );
         this.modeButton = CycleButton.builder(TextBlockScreen.Mode::getSymbol)
            .displayOnlyValue()
            .withValues(TextBlockScreen.Mode.values())
            .withInitialValue(TextBlockScreen.Mode.SLIDER)
            .withTooltip(mode -> {
               return Tooltip.lines(switch (mode) {
                  case SLIDER -> Component.translatable("gui.showBlockScreen.mode.slider.tooltip");
                  case EDIT -> Component.translatable("gui.showBlockScreen.mode.edit.tooltip");
                  case FINE_TUNE -> Component.translatable("gui.showBlockScreen.mode.fine_tune.tooltip");
                  case TEXT -> Component.translatable("gui.showBlockScreen.mode.text.tooltip");
               });
            })
            .create(this.leftColumnX(), 10, this.leftColumnWidth(), 20, Component.literal("MODE"), (btn, mode) -> {
               this.setTextInputVisible(mode == TextBlockScreen.Mode.TEXT);

               for (TextTransformComponent component : this.panel.values()) {
                  switch (mode) {
                     case SLIDER:
                        component.setSliderStep();
                        component.triggerVisible(true);
                        break;
                     case EDIT:
                        component.setSliderFineTune();
                        component.triggerVisible(false);
                        break;
                     case FINE_TUNE:
                        component.setSliderFineTune();
                        component.triggerVisible(true);
                        break;
                     case TEXT:
                        component.setInvisible();
                  }
               }
            });
         this.choose(TextTransformType.SCALE_X);
         double posX = Math.max(
            PosTransItem.getMaxPos((double)this.blockEntity.getTransformData(this.slot).scales.x()),
            Math.abs(this.blockEntity.getTransformData(this.slot).pos.x)
         );
         this.choose(TextTransformType.POS_X).sliderButton = LazyDoubleRange.buttonBuilder(
               Component.translatable("gui.yuushya.showBlockScreen.pos_text"),
               () -> -posX,
               () -> posX,
               () -> PosTransItem.getStep(posX),
               number -> this.updateTransformDataClient(TextTransformType.POS_X, number)
            )
            .text(
               (caption, number) -> Component.empty()
                     .append(caption)
                     .append(
                        Component.translatable("block.yuushya.showblock.x", new Object[]{String.format("%05.1f", number)}).withStyle(ChatFormatting.DARK_RED)
                     )
            )
            .step(this.choose(TextTransformType.POS_X).setStandardStep(0.0))
            .onMouseOver(btn -> {
               this.blockEntity.setShowAxis(Axis.X);
               this.blockEntity.setShowPosAxis();
            })
            .initial(TextTransformType.POS_X.extract(this.blockEntity, this.slot))
            .bounds(this.leftColumnX(), top(0, 0), this.leftColumnWidth(), 20)
            .build();
         double posY = Math.max(
            PosTransItem.getMaxPos((double)this.blockEntity.getTransformData(this.slot).scales.y()),
            Math.abs(this.blockEntity.getTransformData(this.slot).pos.y)
         );
         this.choose(TextTransformType.POS_Y).sliderButton = LazyDoubleRange.buttonBuilder(
               Component.translatable("gui.yuushya.showBlockScreen.pos_text"),
               () -> -posY,
               () -> posY,
               () -> PosTransItem.getStep(posY),
               number -> this.updateTransformDataClient(TextTransformType.POS_Y, number)
            )
            .text(
               (caption, number) -> Component.empty()
                     .append(caption)
                     .append(Component.translatable("block.yuushya.showblock.y", new Object[]{String.format("%05.1f", number)}).withStyle(ChatFormatting.GREEN))
            )
            .step(this.choose(TextTransformType.POS_Y).setStandardStep(0.0))
            .onMouseOver(btn -> {
               this.blockEntity.setShowAxis(Axis.Y);
               this.blockEntity.setShowPosAxis();
            })
            .initial(TextTransformType.POS_Y.extract(this.blockEntity, this.slot))
            .bounds(this.leftColumnX(), top(1, 0), this.leftColumnWidth(), 20)
            .build();
         double posZ = Math.max(
            PosTransItem.getMaxPos((double)this.blockEntity.getTransformData(this.slot).scales.z()),
            Math.abs(this.blockEntity.getTransformData(this.slot).pos.z)
         );
         this.choose(TextTransformType.POS_Z).sliderButton = LazyDoubleRange.buttonBuilder(
               Component.translatable("gui.yuushya.showBlockScreen.pos_text"),
               () -> -posZ,
               () -> posZ,
               () -> PosTransItem.getStep(posZ),
               number -> this.updateTransformDataClient(TextTransformType.POS_Z, number)
            )
            .text(
               (caption, number) -> Component.empty()
                     .append(caption)
                     .append(Component.translatable("block.yuushya.showblock.z", new Object[]{String.format("%05.1f", number)}).withStyle(ChatFormatting.BLUE))
            )
            .step(this.choose(TextTransformType.POS_Z).setStandardStep(0.0))
            .onMouseOver(btn -> {
               this.blockEntity.setShowAxis(Axis.Z);
               this.blockEntity.setShowPosAxis();
            })
            .initial(TextTransformType.POS_Z.extract(this.blockEntity, this.slot))
            .bounds(this.leftColumnX(), top(2, 0), this.leftColumnWidth(), 20)
            .build();
         this.choose(TextTransformType.ROT_X).sliderButton = DoubleRange.buttonBuilder(
               Component.translatable("gui.yuushya.showBlockScreen.rot_text"),
               0.0,
               360.0,
               number -> this.updateTransformDataClient(TextTransformType.ROT_X, number)
            )
            .text(
               (caption, number) -> Component.empty()
                     .append(caption)
                     .append(
                        Component.translatable("block.yuushya.showblock.x", new Object[]{String.format("%05.1f", number)}).withStyle(ChatFormatting.DARK_RED)
                     )
            )
            .step(this.choose(TextTransformType.ROT_X).setStandardStep(22.5))
            .onMouseOver(btn -> {
               this.blockEntity.setShowAxis(Axis.X);
               this.blockEntity.setShowRotAxis();
            })
            .initial(TextTransformType.ROT_X.extract(this.blockEntity, this.slot))
            .bounds(this.leftColumnX(), top(3, 10), this.leftColumnWidth(), 20)
            .build();
         this.choose(TextTransformType.ROT_Y).sliderButton = DoubleRange.buttonBuilder(
               Component.translatable("gui.yuushya.showBlockScreen.rot_text"),
               0.0,
               360.0,
               number -> this.updateTransformDataClient(TextTransformType.ROT_Y, number)
            )
            .text(
               (caption, number) -> Component.empty()
                     .append(caption)
                     .append(Component.translatable("block.yuushya.showblock.y", new Object[]{String.format("%05.1f", number)}).withStyle(ChatFormatting.GREEN))
            )
            .step(this.choose(TextTransformType.ROT_Y).setStandardStep(22.5))
            .onMouseOver(btn -> {
               this.blockEntity.setShowAxis(Axis.Y);
               this.blockEntity.setShowRotAxis();
            })
            .initial(TextTransformType.ROT_Y.extract(this.blockEntity, this.slot))
            .bounds(this.leftColumnX(), top(4, 10), this.leftColumnWidth(), 20)
            .build();
         this.choose(TextTransformType.ROT_Z).sliderButton = DoubleRange.buttonBuilder(
               Component.translatable("gui.yuushya.showBlockScreen.rot_text"),
               0.0,
               360.0,
               number -> this.updateTransformDataClient(TextTransformType.ROT_Z, number)
            )
            .text(
               (caption, number) -> Component.empty()
                     .append(caption)
                     .append(Component.translatable("block.yuushya.showblock.z", new Object[]{String.format("%05.1f", number)}).withStyle(ChatFormatting.BLUE))
            )
            .step(this.choose(TextTransformType.ROT_Z).setStandardStep(22.5))
            .onMouseOver(btn -> {
               this.blockEntity.setShowAxis(Axis.Z);
               this.blockEntity.setShowRotAxis();
            })
            .initial(TextTransformType.ROT_Z.extract(this.blockEntity, this.slot))
            .bounds(this.leftColumnX(), top(5, 10), this.leftColumnWidth(), 20)
            .build();
         this.choose(TextTransformType.SCALE_X).sliderButton = DividedDoubleRange.buttonBuilder(Component.empty(), 0.0, 1.0, 10.0, number -> {
               this.updateTransformDataClient(TextTransformType.SCALE_X, number);
               this.updateTransformDataClient(TextTransformType.SCALE_Y, number);
               this.updateTransformDataClient(TextTransformType.SCALE_Z, number);
               this.choose(TextTransformType.POS_X).sliderButton.setValidatedValue(this.choose(TextTransformType.POS_X).sliderButton.getValidatedValue());
               this.choose(TextTransformType.POS_Y).sliderButton.setValidatedValue(this.choose(TextTransformType.POS_Y).sliderButton.getValidatedValue());
               this.choose(TextTransformType.POS_Z).sliderButton.setValidatedValue(this.choose(TextTransformType.POS_Z).sliderButton.getValidatedValue());
            })
            .text((caption, number) -> Component.translatable("gui.yuushya.showBlockScreen.scale_text", new Object[]{String.format("%05.1f", number)}))
            .step(this.choose(TextTransformType.SCALE_X).setStandardStep(0.1))
            .initial(TextTransformType.SCALE_X.extract(this.blockEntity, this.slot))
            .bounds(this.leftColumnX(), top(6, 20), this.leftColumnWidth(), 20)
            .build();
         this.choose(TextTransformType.LIT).sliderButton = DoubleRange.buttonBuilder(
               Component.translatable("gui.yuushya.showBlockScreen.brightness_text"),
               0.0,
               15.0,
               number -> this.updateTransformDataClient(TextTransformType.LIT, number)
            )
            .text(LazyDoubleRange::captionToString)
            .step(this.choose(TextTransformType.LIT).setStandardStep(1.0))
            .initial(TextTransformType.LIT.extract(this.blockEntity, this.slot))
            .bounds(this.leftColumnX(), top(7, 30), this.leftColumnWidth(), 20)
            .build();
         this.fontList = new FontList(this.minecraft, this, 200, 160, this.leftColumnX() - 200, top(0, 30), 30);
         this.fontList.setRenderTopAndBottom(false);
         this.boldButton = CycleButton.booleanBuilder(
               Component.literal("B").withStyle(Style.EMPTY.withBold(true).withColor(Color.RED.getRGB())),
               Component.literal("B").withStyle(Style.EMPTY.withBold(true))
            )
            .displayOnlyValue()
            .withInitialValue(Boolean.FALSE)
            .create(this.leftColumnX() - 20, top(0, 0), 20, 20, Component.empty(), (btn, bl) -> this.textEditBox.applyStyle(style -> style.withBold(bl)));
         this.italicButton = CycleButton.booleanBuilder(
               Component.literal("I").withStyle(Style.EMPTY.withItalic(true).withColor(Color.RED.getRGB())),
               Component.literal("I").withStyle(Style.EMPTY.withItalic(true))
            )
            .displayOnlyValue()
            .withInitialValue(Boolean.FALSE)
            .create(this.leftColumnX(), top(0, 0), 20, 20, Component.empty(), (btn, bl) -> this.textEditBox.applyStyle(style -> style.withItalic(bl)));
         this.underlineButton = CycleButton.booleanBuilder(
               Component.literal("U").withStyle(Style.EMPTY.withUnderlined(true).withColor(Color.RED.getRGB())),
               Component.literal("U").withStyle(Style.EMPTY.withUnderlined(true))
            )
            .displayOnlyValue()
            .withInitialValue(Boolean.FALSE)
            .create(this.leftColumnX() + 20, top(0, 0), 20, 20, Component.empty(), (btn, bl) -> this.textEditBox.applyStyle(style -> style.withUnderlined(bl)));
         this.strikethroughButton = CycleButton.booleanBuilder(
               Component.literal("S").withStyle(Style.EMPTY.withStrikethrough(true).withColor(Color.RED.getRGB())),
               Component.literal("S").withStyle(Style.EMPTY.withStrikethrough(true))
            )
            .displayOnlyValue()
            .withInitialValue(Boolean.FALSE)
            .create(this.leftColumnX() + 40, top(0, 0), 20, 20, Component.empty(), (btn, bl) -> this.textEditBox.applyStyle(style -> style.withStrikethrough(bl)));
         this.obfuscatedButton = CycleButton.booleanBuilder(
               Component.literal("O").withStyle(Style.EMPTY.withObfuscated(true).withColor(Color.RED.getRGB())),
               Component.literal("O").withStyle(Style.EMPTY.withObfuscated(true))
            )
            .displayOnlyValue()
            .withInitialValue(Boolean.FALSE)
            .create(this.leftColumnX() + 60, top(0, 0), 20, 20, Component.empty(), (btn, bl) -> this.textEditBox.applyStyle(style -> style.withObfuscated(bl)));
         this.fontButton = CycleButton.booleanBuilder(Component.translatable("gui.textBlockScreen.font"), Component.translatable("gui.textBlockScreen.font"))
            .displayOnlyValue()
            .withInitialValue(Boolean.FALSE)
            .create(this.leftColumnX() - 40, top(0, 0), 20, 20, Component.empty(), (btn, bl) -> {
               this.fontList.setVisible(bl);
               if (this.colorWidget.visible) {
                  this.colorWidget.visible = !bl;
                  this.colorButton.showEditor = !bl;

                  for (ColorButton rainbowColorButtonx : this.rainbowColorButtons) {
                     rainbowColorButtonx.visible = !bl;
                  }

                  this.syncColorEditBox();
               }

               this.fontList.updateRenderList(Minecraft.getInstance().fontManager.fontSets.keySet().stream().sorted().toList());
            });
         this.clearButton = ButtonUtils.builder(Component.literal("C"), button -> this.textEditBox.clearStyle())
            .bounds(this.leftColumnX() + 80, top(0, 0), 20, 20)
            .build();
         this.colorButton = new ColorButton(this.leftColumnX() - 60, top(0, 0), 20, 20, button -> {
            this.colorButton.showEditor = !this.colorButton.showEditor;
            this.colorWidget.visible = this.colorButton.showEditor;
            this.syncColorEditBox();
            if (this.fontList.isVisible()) {
               this.fontList.setVisible(!this.colorButton.showEditor);
               this.fontButton.setValue(!this.colorButton.showEditor);
            }

            for (ColorButton rainbowColorButtonx : this.rainbowColorButtons) {
               rainbowColorButtonx.visible = this.colorButton.showEditor;
            }
         });
         this.colorWidget = new ColorWidget(
            this.leftColumnX() - 120, top(0, 30), 110, 160, Color.WHITE.getRGB(), Component.translatable("gui.yuushya.itemBlockScreen.color_text"), this
         );
         // Upstream built the hex field (at the Item Block screen's place, inside the text box here) but never added it.
         // It sits under the picker's HSV line; the check button applies a typed #RRGGBB, as on the Item Block screen.
         this.colorEditBox = new EditBox(
            this.font, this.colorWidget.x + 5, this.colorWidget.y + 162, 80, 18, Component.translatable("gui.yuushya.itemBlockScreen.color_text")
         );
         this.colorEditBox.setMaxLength(7);
         this.colorEditBox.setValue(hex(this.colorWidget.getColor()));
         this.colorFinishButton = ButtonUtils.builder(Component.literal("\u221a").withStyle(ChatFormatting.GREEN), button -> {
            String text = this.colorEditBox.getValue();
            if (text.startsWith("#") && text.length() == 7) {
               try {
                  int color = Integer.parseInt(text.substring(1), 16);
                  this.colorWidget.setColor(color);
                  this.updateColorData(color);
               } catch (NumberFormatException e) {
                  Yuushya.LOGGER.error("Invalid color number");
               }
            }
         }).bounds(this.colorWidget.x + 87, this.colorWidget.y + 161, 18, 20).build();

         for (int i = 0; i < rainbowColors.length; i++) {
            this.rainbowColorButtons[i] = new ColorButton(this.leftColumnX() - 20 * (4 + i), top(0, 0), 20, 20, button -> {
               if (button instanceof ColorButton selectButton) {
                  this.colorWidget.setColor(selectButton.color);
                  this.colorButton.color = selectButton.color;
                  this.colorEditBox.setValue(hex(selectButton.color));
                  this.textEditBox.setColorTextStyle();
               }
            }, rainbowColors[i]);
            this.rainbowColorButtons[i].visible = false;
         }

         this.boldButton.visible = false;
         this.italicButton.visible = false;
         this.underlineButton.visible = false;
         this.strikethroughButton.visible = false;
         this.obfuscatedButton.visible = false;
         this.clearButton.visible = false;
         this.fontButton.visible = false;
         this.colorButton.visible = false;
         this.colorWidget.visible = false;
         this.syncColorEditBox();
         this.fontList.setVisible(false);
         this.textEditBox = new StyledMultiLineEditBox(
            this.font, this.leftColumnX(), top(1, 0), this.leftColumnWidth(), 160, Component.literal(""), Component.literal("Text"), this
         );
         this.textEditBox.visible = false;
         List<Component> components = this.currentText();
         this.textEditBox.setValue(components);
         TextColor textColor = components.isEmpty() ? null : components.get(0).getStyle().getColor();
         if (textColor != null) {
            this.colorWidget.setColor(textColor.getValue());
            this.colorEditBox.setValue(hex(textColor.getValue()));
         }

         for (TextTransformComponent component : this.panel.values()) {
            component.initWidget(this.font);
            this.addRenderableWidget(component.sliderButton);
            this.addRenderableWidget(component.minusButton);
            this.addRenderableWidget(component.addButton);
            this.addRenderableWidget(component.editBox);
            this.addRenderableWidget(component.cancelButton);
            this.addRenderableWidget(component.finishButton);
         }

         this.addRenderableWidget(copyButton);
         this.addRenderableWidget(parseButton);
         this.addRenderableWidget(saveButton);
         this.addRenderableWidget(this.modeButton);
         this.addRenderableWidget(shapeButton);
         this.addRenderableWidget(this.cullButton);
         this.addRenderableWidget(this.mirrorButton);
         this.addWidget(this.textIconList);
         this.addRenderableWidget(addTextButton);
         this.addRenderableWidget(removeTextButton);
         this.addRenderableWidget(copyTextButton);
         this.addRenderableWidget(this.shownStateButton);
         this.addRenderableWidget(this.textEditBox);
         this.addRenderableWidget(this.boldButton);
         this.addRenderableWidget(this.italicButton);
         this.addRenderableWidget(this.underlineButton);
         this.addRenderableWidget(this.strikethroughButton);
         this.addRenderableWidget(this.obfuscatedButton);
         this.addRenderableWidget(this.clearButton);
         this.addRenderableWidget(this.colorButton);
         this.addRenderableWidget(this.fontButton);
         this.addRenderableWidget(this.colorWidget);
         this.addRenderableWidget(this.colorEditBox);
         this.addRenderableWidget(this.colorFinishButton);
         this.addRenderableWidget(this.fontList);

         for (ColorButton rainbowColorButton : this.rainbowColorButtons) {
            this.addRenderableWidget(rainbowColorButton);
         }

         this.textIconList.setSelectedSlot(this.slot);
      }
   }

   // Upstream draws no background behind this screen.
   @Override
   public void renderBackground(PoseStack poseStack) {
   }

   @Override
   public void render(PoseStack poseStack, int mouseX, int mouseY, float partialTick) {
      GuiGraphics guiGraphics = new GuiGraphics(poseStack);
      this.textIconList.render(poseStack, mouseX, mouseY, partialTick);
      if (this.modeButton.getValue() == TextBlockScreen.Mode.EDIT) {
         for (TextTransformComponent component : this.panel.values()) {
            guiGraphics.drawString(
               this.font,
               component.editBox.getMessage(),
               component.editBox.x + component.editBox.getWidth() / 2,
               component.editBox.y + component.editBox.getHeight() / 3,
               7368816
            );
            component.editBox.render(poseStack, mouseX, mouseY, partialTick);
         }
      }

      super.render(poseStack, mouseX, mouseY, partialTick);
      Tooltip.renderHovered(this, this.children(), poseStack, mouseX, mouseY);
   }

   @Override
   public boolean isPauseScreen() {
      return false;
   }

   @Override
   public void removed() {
      this.sendChanges();
      TextTransformDataOncePacket.sendToServerSideSuccess(this.blockEntity.getBlockPos());
   }

   private void updateTransformDataClient(TransformTextData data) {
      this.updateTransformDataClient(TextTransformType.POS_X, data.pos.x);
      this.updateTransformDataClient(TextTransformType.POS_Y, data.pos.y);
      this.updateTransformDataClient(TextTransformType.POS_Z, data.pos.z);
      this.updateTransformDataClient(TextTransformType.ROT_X, (double)data.rot.x());
      this.updateTransformDataClient(TextTransformType.ROT_Y, (double)data.rot.y());
      this.updateTransformDataClient(TextTransformType.ROT_Z, (double)data.rot.z());
      this.updateTransformDataClient(TextTransformType.SCALE_X, (double)data.scales.x());
      this.updateTransformDataClient(TextTransformType.SCALE_Y, (double)data.scales.y());
      this.updateTransformDataClient(TextTransformType.SCALE_Z, (double)data.scales.z());
      this.updateTransformDataClient(TextTransformType.CULLED, data.isCulled ? 1.0 : 0.0);
      this.updateTransformDataClient(TextTransformType.MIRROR, data.isMirror ? 1.0 : 0.0);
      this.updateTransformDataClient(TextTransformType.SHOWN, data.isShown ? 1.0 : 0.0);
      this.updateTextLines(data.textLines);
   }

   private void updateAllTransformData(ShareUtils.SharedTextInformation shareInformation) {
      // Read first: a broken share code throws here, before any layer is removed.
      List<TransformTextData> newData = new ArrayList<>();
      shareInformation.transferTexts(newData);
      List<TransformTextData> dataList = this.blockEntity.getTransformData();
      BlockPos pos = this.blockEntity.getBlockPos();
      int currentSize = dataList.size();

      // Upstream sent Item Block packets for REMOVE and SUCCESS, which the server ignores on a Text Block.
      for (int slot = 0; slot < currentSize; slot++) {
         TextTransformDataOncePacket.sendToServerSide(pos, slot, TextTransformType.REMOVE, 0.0);
      }

      dataList.clear();
      dataList.addAll(newData);
      this.storage.clear();
      this.textLines = null;

      for (int slot = 0; slot < newData.size(); slot++) {
         this.updateTransformDataServerImmediate(newData.get(slot), slot);
      }

      TextTransformDataOncePacket.sendToServerSideSuccess(pos);
      // The server keeps its emptied layers.
      if (newData.size() < currentSize) {
         this.blockEntity.setSlot(currentSize - 1);
      }

      this.textIconList.updateRenderList();
      this.textIconList.setSelectedSlot(this.slot);
   }

   private void updateTransformDataServerImmediate(TransformTextData data, int slot) {
      if (!data.textLines.isEmpty()) {
         BlockPos pos = this.blockEntity.getBlockPos();
         TextTransformDataOncePacket.sendToServerSide(pos, slot, TextTransformType.POS_X, data.pos.x);
         TextTransformDataOncePacket.sendToServerSide(pos, slot, TextTransformType.POS_Y, data.pos.y);
         TextTransformDataOncePacket.sendToServerSide(pos, slot, TextTransformType.POS_Z, data.pos.z);
         TextTransformDataOncePacket.sendToServerSide(pos, slot, TextTransformType.ROT_X, (double)data.rot.x());
         TextTransformDataOncePacket.sendToServerSide(pos, slot, TextTransformType.ROT_Y, (double)data.rot.y());
         TextTransformDataOncePacket.sendToServerSide(pos, slot, TextTransformType.ROT_Z, (double)data.rot.z());
         TextTransformDataOncePacket.sendToServerSide(pos, slot, TextTransformType.SCALE_X, (double)data.scales.x());
         TextTransformDataOncePacket.sendToServerSide(pos, slot, TextTransformType.SCALE_Y, (double)data.scales.y());
         TextTransformDataOncePacket.sendToServerSide(pos, slot, TextTransformType.SCALE_Z, (double)data.scales.z());
         TextTransformDataOncePacket.sendToServerSide(pos, slot, TextTransformType.SHOWN, data.isShown ? 1.0 : 0.0);
         TextTransformDataOncePacket.sendToServerSide(pos, slot, TextTransformType.CULLED, data.isCulled ? 1.0 : 0.0);
         TextTransformDataOncePacket.sendToServerSide(pos, slot, TextTransformType.MIRROR, data.isMirror ? 1.0 : 0.0);
         TextLinesPacket.sendToServerSide(pos, slot, data.textLines);
      }
   }

   public void updateTransformDataClient(TextTransformType type, Double number) {
      this.storage.put(type, number);
      type.modify(this.blockEntity, this.slot, number);
      this.blockEntity.getLevel().sendBlockUpdated(this.blockEntity.getBlockPos(), this.blockEntity.getBlockState(), this.blockEntity.getBlockState(), 11);
   }

   private void updateTextLines(List<String> textLines) {
      this.textLines = new ArrayList<>(TextLinesPacket.fitting(textLines));
      TextTransformType.TEXT_LINES.modify(this.blockEntity, this.slot, this.textLines);
      this.blockEntity.getLevel().sendBlockUpdated(this.blockEntity.getBlockPos(), this.blockEntity.getBlockState(), this.blockEntity.getBlockState(), 11);
   }

   public void updateComponentLines(List<Component> textLines) {
      this.updateTextLines(textLines.stream().map(Serializer::toJson).toList());
   }

   private void setTextInputVisible(boolean visible) {
      this.textEditBox.visible = visible;
      this.boldButton.visible = visible;
      this.italicButton.visible = visible;
      this.underlineButton.visible = visible;
      this.strikethroughButton.visible = visible;
      this.obfuscatedButton.visible = visible;
      this.clearButton.visible = visible;
      this.fontButton.visible = visible;
      this.colorButton.visible = visible;
      this.colorWidget.visible = false;
      this.colorButton.showEditor = false;
      this.syncColorEditBox();
      this.fontList.setVisible(false);
      this.fontButton.setValue(false);

      for (ColorButton rainbowColorButton : this.rainbowColorButtons) {
         rainbowColorButton.visible = false;
      }
   }

   // The hex field and its check button show with the color picker.
   private void syncColorEditBox() {
      this.colorEditBox.visible = this.colorWidget.visible;
      this.colorFinishButton.visible = this.colorWidget.visible;
      if (!this.colorWidget.visible && this.getFocused() == this.colorEditBox) {
         this.setFocused(null);
      }
   }

   private static String hex(int color) {
      return String.format("#%06X", 16777215 & color);
   }

   @Override
   public Font getColorFont() {
      return this.font;
   }

   @Override
   public EditBox getColorEditBox() {
      return this.colorEditBox;
   }

   @Override
   public void updateColorData(int colorValue) {
      this.colorButton.color = colorValue;
      this.textEditBox.setColorTextStyle();
   }

   @Override
   public void setColorFocused(AbstractWidget widget) {
      this.setFocused(widget);
   }

   @Override
   public void setColorDragging(boolean dragging) {
      this.setDragging(dragging);
   }

   public static enum Mode implements StringRepresentable {
      SLIDER("slider"),
      FINE_TUNE("fine_tune"),
      EDIT("edit"),
      TEXT("text");

      private final String name;
      private final Component symbol;

      private Mode(String name) {
         this.name = name;
         this.symbol = Component.translatable("gui.showBlockScreen.mode." + name);
      }

      @Override
      @NotNull
      public String getSerializedName() {
         return this.name;
      }

      public Component getSymbol() {
         return this.symbol;
      }
   }
}
