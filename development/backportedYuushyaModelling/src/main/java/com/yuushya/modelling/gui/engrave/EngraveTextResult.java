// SPDX-License-Identifier: GPL-3.0-only
// Backport of Yuushya Modelling 2.4.1 gui/engrave/EngraveTextResult.java (MIT, see NOTICE-upstream-MIT.txt) to Forge 1.19.2;
// deviations from 2.4.1 are listed in PORT_NOTES.md.
package com.yuushya.modelling.gui.engrave;

import com.yuushya.modelling.blockentity.transformData.ITransformTextDataInventory;
import com.yuushya.modelling.blockentity.transformData.TransformTextData;
import com.yuushya.modelling.registries.BlockEntityRegistry;
import com.yuushya.modelling.registries.ItemRegistry;
import com.yuushya.modelling.utils.ShareUtils;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class EngraveTextResult implements IEngraveResult {
   private final String name;
   private final ItemStack resultItemStack;

   public EngraveTextResult(String name, ShareUtils.SharedTextInformation itemInfo) {
      this.name = name;
      List<TransformTextData> transformDataList = new ArrayList<>();
      itemInfo.transferTexts(transformDataList);
      this.resultItemStack = ((Item)ItemRegistry.TEXT_BLOCK.get()).getDefaultInstance();
      this.resultItemStack.setHoverName(Component.literal(name));
      saveTextBlockData(this.resultItemStack, transformDataList);
   }

   private static void saveTextBlockData(ItemStack itemStack, List<TransformTextData> transformDataList) {
      CompoundTag compoundTag = new CompoundTag();
      ITransformTextDataInventory.saveAdditional(compoundTag, transformDataList);
      BlockItem.setBlockEntityData(itemStack, BlockEntityRegistry.TEXT_BLOCK_ENTITY.get(), compoundTag);
   }

   @Override
   public ItemStack getResultItem() {
      return this.resultItemStack;
   }

   @Override
   public String getName() {
      return this.name;
   }
}
