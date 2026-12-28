// SPDX-License-Identifier: GPL-3.0-only
// Backport of Yuushya Modelling 2.4.1 item/TextBlockItem.java (MIT, see NOTICE-upstream-MIT.txt) to Forge 1.19.2;
// deviations from 2.4.1 are listed in PORT_NOTES.md.
package com.yuushya.modelling.item;

import com.yuushya.modelling.blockentity.textblock.TextBlockSpecialRender;
import com.yuushya.modelling.registries.BlockRegistry;
import com.yuushya.modelling.registries.GroupRegistry;
import java.util.function.Consumer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

public class TextBlockItem extends BlockItem {
   public TextBlockItem() {
      super((Block)BlockRegistry.TEXT_BLOCK.get(), new Properties().tab(GroupRegistry.YUUSHYA_MODELLING));
   }

   // Forge calls this on the client only, so no client class loads on a dedicated server (upstream held the extension in
   // a static field of TextBlock).
   @Override
   public void initializeClient(Consumer<IClientItemExtensions> consumer) {
      consumer.accept(new IClientItemExtensions() {
         @Override
         public BlockEntityWithoutLevelRenderer getCustomRenderer() {
            return TextBlockSpecialRender.getInstance();
         }
      });
   }
}
