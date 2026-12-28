// SPDX-License-Identifier: GPL-3.0-only
// Backport of Yuushya Modelling 2.4.1 blockentity/transformData/ITransformTextDataInventory.java (MIT, see NOTICE-upstream-MIT.txt) to Forge 1.19.2;
// deviations from 2.4.1 are listed in PORT_NOTES.md.
package com.yuushya.modelling.blockentity.transformData;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import org.jetbrains.annotations.NotNull;

public interface ITransformTextDataInventory {
   static ITransformTextDataInventory of(List<TransformTextData> transformDatas) {
      return () -> transformDatas;
   }

   static void load(CompoundTag compoundTag, List<TransformTextData> transformDatas) {
      ListTag listTag = compoundTag.getList("Blocks", 10);
      if (!transformDatas.isEmpty()) {
         transformDatas.clear();
      }

      for (int index = 0; index < listTag.size(); index++) {
         TransformTextData transformData = new TransformTextData();
         CompoundTag compoundTagTemp = listTag.getCompound(index);
         transformData.load(compoundTagTemp);
         transformDatas.add(transformData);
      }

      if (transformDatas.isEmpty()) {
         transformDatas.add(new TransformTextData());
      }
   }

   static void saveAdditional(CompoundTag compoundTag, List<TransformTextData> transformDatas) {
      ListTag listTag = new ListTag();
      int index = 0;

      for (TransformTextData transformData : transformDatas) {
         CompoundTag compoundTagTemp = new CompoundTag();
         compoundTagTemp.putByte("Slot", (byte)index);
         transformData.saveAdditional(compoundTagTemp);
         listTag.add(compoundTagTemp);
         index++;
      }

      if (!listTag.isEmpty()) {
         compoundTag.put("Blocks", listTag);
      }
   }

   static void saveAdditionalWithoutEmpty(CompoundTag compoundTag, List<TransformTextData> transformDatas) {
      ListTag listTag = new ListTag();
      int index = 0;

      for (TransformTextData transformData : transformDatas) {
         if (!transformData.textLines.isEmpty()) {
            CompoundTag compoundTagTemp = new CompoundTag();
            compoundTagTemp.putByte("Slot", (byte)index);
            transformData.saveAdditional(compoundTagTemp);
            listTag.add(compoundTagTemp);
         }

         index++;
      }

      if (!listTag.isEmpty()) {
         compoundTag.put("Blocks", listTag);
      }
   }

   List<TransformTextData> getTransformData();

   default int size() {
      return this.getTransformData().size();
   }

   default boolean isEmpty() {
      for (TransformTextData transformData : this.getTransformData()) {
         if (!transformData.textLines.isEmpty()) {
            return false;
         }
      }

      return true;
   }

   @NotNull
   default TransformTextData getTransformData(int slot) {
      return slot < this.size() ? this.getTransformData().get(slot) : this.getTransformData().get(Math.min(this.size() - 1, 0));
   }

   default void addTransformData(int slot, TransformTextData transformData) {
      if (slot < this.size()) {
         this.getTransformData().add(slot, transformData);
      } else {
         this.getTransformData().add(transformData);
      }
   }

   default void addTransformData(TransformTextData transformData) {
      this.getTransformData().add(transformData);
   }

   default void removeTransformData(int slot) {
      this.getTransformData(slot).set();
   }

   default void removeSlotTextLines(int slot) {
      this.getTransformData(slot).textLines.clear();
   }

   default void setTransformData(int slot, TransformTextData transformData) {
      this.getTransformData(slot).set(transformData);
   }

   default void setSlotTextLines(int slot, List<String> textLines) {
      this.getTransformData(slot).textLines = new ArrayList<>(textLines);
   }

   default void setSlotShown(int slot, boolean isShown) {
      this.getTransformData(slot).isShown = isShown;
   }

   default void clear() {
      this.getTransformData().clear();
   }
}
