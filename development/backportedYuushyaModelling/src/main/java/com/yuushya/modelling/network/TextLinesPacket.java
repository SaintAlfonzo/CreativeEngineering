// SPDX-License-Identifier: GPL-3.0-only
// Backport of Yuushya Modelling 2.4.1 network/TextLinesPacket.java (MIT, see NOTICE-upstream-MIT.txt) to Forge 1.19.2;
// deviations from 2.4.1 are listed in PORT_NOTES.md.
package com.yuushya.modelling.network;

import com.yuushya.modelling.blockentity.textblock.TextBlock;
import com.yuushya.modelling.blockentity.textblock.TextBlockEntity;
import com.yuushya.modelling.blockentity.transformData.TextTransformType;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.network.NetworkEvent.Context;

public class TextLinesPacket {
   private static final int MAX_TEXT_BYTES = 32000;
   private final BlockPos blockPos;
   private final int slot;
   private final List<String> textLines;

   public TextLinesPacket(BlockPos blockPos, int slot, List<String> textLines) {
      this.blockPos = blockPos;
      this.slot = slot;
      this.textLines = textLines;
   }

   public TextLinesPacket(FriendlyByteBuf buffer) {
      this.blockPos = buffer.readBlockPos();
      this.slot = buffer.readVarInt();
      this.textLines = (List<String>)buffer.readCollection(ArrayList::new, FriendlyByteBuf::readUtf);
   }

   public void encode(FriendlyByteBuf buffer) {
      buffer.writeBlockPos(this.blockPos);
      buffer.writeVarInt(this.slot);
      buffer.writeCollection(this.textLines, FriendlyByteBuf::writeUtf);
   }

   /** The runs that fit in one packet: the server disconnects a client that sends a larger one. */
   public static List<String> fitting(List<String> textLines) {
      int bytes = 0;

      for (int line = 0; line < textLines.size(); line++) {
         bytes += textLines.get(line).getBytes(StandardCharsets.UTF_8).length + 3;
         if (bytes > MAX_TEXT_BYTES) {
            return new ArrayList<>(textLines.subList(0, line));
         }
      }

      return textLines;
   }

   public static void sendToServerSide(BlockPos blockPos, int slot, List<String> textLines) {
      YuushyaModellingNetwork.INSTANCE.sendToServer(new TextLinesPacket(blockPos, slot, fitting(textLines)));
   }

   public static void handle(TextLinesPacket packet, Supplier<Context> ctx) {
      ctx.get()
         .enqueueWork(
            () -> {
               if ((Object)ctx.get().getSender().getLevel() instanceof ServerLevel serverLevel
                  && serverLevel.hasChunkAt(packet.blockPos)
                  && serverLevel.getBlockState(packet.blockPos).getBlock() instanceof TextBlock) {
                  if (!(serverLevel.getBlockEntity(packet.blockPos) instanceof TextBlockEntity textBlockEntity)) {
                     return;
                  }

                  TextTransformType.TEXT_LINES.modify(textBlockEntity, packet.slot, packet.textLines);
               }
            }
         );
      ctx.get().setPacketHandled(true);
   }
}
