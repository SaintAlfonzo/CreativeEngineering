// SPDX-License-Identifier: GPL-3.0-only
// Backport of Yuushya Modelling 2.4.1 blockentity/textblock/TextBlockEntity.java (MIT, see NOTICE-upstream-MIT.txt) to Forge 1.19.2;
// deviations from 2.4.1 are listed in PORT_NOTES.md.
package com.yuushya.modelling.blockentity.textblock;

import com.yuushya.modelling.block.blockstate.YuushyaBlockStates;
import com.yuushya.modelling.blockentity.AbstractTransformBlock;
import com.yuushya.modelling.blockentity.AbstractTransformBlockEntity;
import com.yuushya.modelling.blockentity.BlockShape;
import com.yuushya.modelling.blockentity.transformData.ITransformTextDataInventory;
import com.yuushya.modelling.blockentity.transformData.TransformTextData;
import com.yuushya.modelling.gui.engrave.EngraveTextResult;
import com.yuushya.modelling.item.showblocktool.HistoryItem;
import com.yuushya.modelling.registries.BlockEntityRegistry;
import com.yuushya.modelling.utils.ShareUtils;
import com.yuushya.modelling.utils.YuushyaDataTags;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class TextBlockEntity extends AbstractTransformBlockEntity implements ITransformTextDataInventory {
   private final List<TransformTextData> transformData = new ArrayList<>();

   public TextBlockEntity(BlockPos blockPos, BlockState blockState) {
      super(BlockEntityRegistry.TEXT_BLOCK_ENTITY.get(), blockPos, blockState);
      this.transformData.add(new TransformTextData());
      this.slot = 0;
   }

   @NotNull
   public TransformTextData getTransFormDataNow() {
      return this.getTransformData(this.slot);
   }

   @Override
   public void setSlot(int slot) {
      if (slot >= this.transformData.size()) {
         for (int i = slot - this.transformData.size() + 1; i > 0; i--) {
            this.transformData.add(new TransformTextData());
         }
      }

      this.slot = slot;
   }

   @Override
   public void load(@NotNull CompoundTag compoundTag) {
      super.load(compoundTag);
      ITransformTextDataInventory.load(compoundTag, this.transformData);
   }

   @Override
   protected void saveAdditional(@NotNull CompoundTag compoundTag) {
      super.saveAdditional(compoundTag);
      ITransformTextDataInventory.saveAdditional(compoundTag, this.transformData);
   }

   @Nullable
   @Override
   public ClientboundBlockEntityDataPacket getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }

   @NotNull
   @Override
   public CompoundTag getUpdateTag() {
      return this.saveWithoutMetadata();
   }

   @Override
   public void writeBlockState(ItemStack itemStack, BlockState blockState) {
      YuushyaDataTags.setLit(itemStack, (Integer)blockState.getValue(YuushyaBlockStates.LIT));
      YuushyaDataTags.setShapes(itemStack, ((BlockShape)blockState.getValue(YuushyaBlockStates.SHAPES)).getSerializedName());
      YuushyaDataTags.setEnableAO(itemStack, (Boolean)blockState.getValue(AbstractTransformBlock.ENABLE_AO));
   }

   @Override
   public void setRemoved() {
      if (this.level != null && this.level.isClientSide && !this.isEmpty()) {
         String res = ShareUtils.transferText(this.getTransformData());
         ShareUtils.SharedTextInformation information = ShareUtils.fromText(res);
         if (this.level != null) {
            String name = this.level.dimension().location() + "/" + this.getBlockPos().toShortString();
            HistoryItem.HISTORY_TEXTBLOCK_TEXT_MAP.put(name, new EngraveTextResult(name, information));
         }
      }

      super.setRemoved();
   }

   @Override
   public List<TransformTextData> getTransformData() {
      return this.transformData;
   }
}
