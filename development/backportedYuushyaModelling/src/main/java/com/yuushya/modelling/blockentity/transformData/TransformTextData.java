// SPDX-License-Identifier: GPL-3.0-only
// Backport of Yuushya Modelling 2.4.1 blockentity/transformData/TransformTextData.java (MIT, see NOTICE-upstream-MIT.txt) to Forge 1.19.2;
// deviations from 2.4.1 are listed in PORT_NOTES.md.
package com.yuushya.modelling.blockentity.transformData;

import com.yuushya.modelling.utils.YuushyaUtils;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import com.mojang.math.Vector3d;
import com.mojang.math.Vector3f;

public class TransformTextData implements ITransformDataProvider {
   public Vector3d pos = new Vector3d(0.0, 0.0, 0.0);
   public Vector3f rot = new Vector3f(0.0F, 0.0F, 0.0F);
   public Vector3f scales = new Vector3f(1.0F, 1.0F, 1.0F);
   public List<String> textLines = new ArrayList<>();
   public boolean isCulled = false;
   public boolean isMirror = false;
   // Upstream: false, which did not matter while hidden layers were still drawn. Now that they are not, a new or reset
   // layer (the block's first layer, which takes text without the add button) starts shown.
   public boolean isShown = true;

   public TransformTextData() {
   }

   public TransformTextData(Vector3d pos, Vector3f rot, Vector3f scales, List<String> textLines, boolean isCulled, boolean isMirror, boolean isShown) {
      this();
      this.pos.set(pos);
      this.rot.set(rot.x(), rot.y(), rot.z());
      this.scales.set(scales.x(), scales.y(), scales.z());
      this.textLines = new ArrayList<>(textLines);
      this.isCulled = isCulled;
      this.isMirror = isMirror;
      this.isShown = isShown;
   }

   public void set(Vector3d pos, Vector3f rot, Vector3f scales, List<String> textLines, boolean isCulled, boolean isMirror, boolean isShown) {
      this.pos.set(pos);
      this.rot.set(rot.x(), rot.y(), rot.z());
      this.scales.set(scales.x(), scales.y(), scales.z());
      this.textLines = new ArrayList<>(textLines);
      this.isCulled = isCulled;
      this.isMirror = isMirror;
      this.isShown = isShown;
   }

   public void set(TransformTextData old) {
      this.set(old.pos, old.rot, old.scales, old.textLines, old.isCulled, old.isMirror, old.isShown);
   }

   public void set() {
      this.pos.set(0.0, 0.0, 0.0);
      this.rot.set(0.0F, 0.0F, 0.0F);
      this.scales.set(1.0F, 1.0F, 1.0F);
      this.textLines.clear();
      this.isCulled = false;
      this.isMirror = false;
      this.isShown = true;
   }

   public void load(CompoundTag compoundTag) {
      ListTag listTagPos = compoundTag.getList("ShowPos", 6);
      ListTag listTagRot = compoundTag.getList("ShowRotation", 5);
      ListTag listTagScales = compoundTag.getList("ShowScales", 5);
      this.pos.set(listTagPos.getDouble(0), listTagPos.getDouble(1), listTagPos.getDouble(2));
      this.rot.set(listTagRot.getFloat(0), listTagRot.getFloat(1), listTagRot.getFloat(2));
      this.scales.set(listTagScales.getFloat(0), listTagScales.getFloat(1), listTagScales.getFloat(2));
      this.isCulled = compoundTag.getBoolean("Culled");
      this.isMirror = compoundTag.getBoolean("Mirrored");
      this.isShown = !compoundTag.contains("isShown") || compoundTag.getBoolean("isShown");
      this.textLines.clear();
      ListTag textListTag = compoundTag.getList("TextLines", 8);

      for (int i = 0; i < textListTag.size(); i++) {
         this.textLines.add(textListTag.getString(i));
      }
   }

   @Override
   public void saveAdditional(CompoundTag compoundTag) {
      compoundTag.put("ShowPos", YuushyaUtils.toListTag(this.pos.x, this.pos.y, this.pos.z));
      compoundTag.put("ShowRotation", YuushyaUtils.toListTag(this.rot.x(), this.rot.y(), this.rot.z()));
      compoundTag.put("ShowScales", YuushyaUtils.toListTag(this.scales.x(), this.scales.y(), this.scales.z()));
      compoundTag.putBoolean("Culled", this.isCulled);
      compoundTag.putBoolean("Mirrored", this.isMirror);
      compoundTag.putBoolean("isShown", this.isShown);
      ListTag textListTag = new ListTag();

      for (String line : this.textLines) {
         textListTag.add(StringTag.valueOf(line));
      }

      compoundTag.put("TextLines", textListTag);
   }

   @Override
   public Vector3d getPosition() {
      return this.pos;
   }

   @Override
   public Vector3f getRotation() {
      return this.rot;
   }

   @Override
   public Vector3f getScale() {
      return this.scales;
   }

   @Override
   public boolean isShown() {
      return this.isShown;
   }

   @Override
   public void setShown(boolean shown) {
      this.isShown = shown;
   }
}
