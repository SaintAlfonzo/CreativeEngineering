// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes.stack;

import com.SaintAlfonzo.creativeframes.FrameExtras;
import com.SaintAlfonzo.creativeframes.convert.FrameConverter;
import com.SaintAlfonzo.creativeframes.convert.GameEnv;
import com.SaintAlfonzo.creativeframes.tools.CopycatSlots;
import com.copycatsplus.copycats.foundation.copycat.ICopycatBlockEntity;
import java.util.List;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.BlockSnapshot;
import net.minecraftforge.event.level.BlockEvent;
import xfacthd.framedblocks.api.block.FramedBlockEntity;
import xfacthd.framedblocks.api.data.CamoContainer;
import xfacthd.framedblocks.api.data.EmptyCamoContainer;

/**
 * A placed framed or copycat block becomes a larger framed block by adding an item, and everything it holds moves along: the inner
 * block, glow, reinforcement, walk-through. If the new block cannot hold the inner block, nothing changes.
 */
final class CarryOver {

	/** What the old block holds. */
	record Held(CamoContainer camo, boolean glowing, boolean intangible, boolean reinforced) {}

	private CarryOver() {}

	/** Null: the inner block cannot move into a FramedBlocks block without loss. */
	static Held held(Level level, BlockPos pos, BlockState state) {
		BlockEntity be = level.getBlockEntity(pos);
		if (be instanceof FramedBlockEntity framed)
			return new Held(framed.getCamo(), framed.isGlowing(), framed.saveWithoutMetadata().getBoolean(FrameConverter.INTANGIBLE), framed.isReinforced());
		if (!(be instanceof ICopycatBlockEntity copycat)) return null;
		List<CopycatSlots.Slot> slots = CopycatSlots.all(state, copycat);
		if (slots.size() != 1) return null;
		CamoContainer camo = EmptyCamoContainer.EMPTY;
		CopycatSlots.Slot slot = slots.get(0);
		if (slot.filled()) {
			// FramedBlocks hands out the block's plain item later: only what is worth exactly that may move
			boolean plain = !slot.item().hasTag() && slot.item().is(slot.material().getBlock().asItem()) && !slot.item().isEmpty();
			if (!plain || !GameEnv.framed(slot.material())) return null;
			CompoundTag tag = new CompoundTag();
			tag.putString("type", "framedblocks:block");
			tag.put("state", NbtUtils.writeBlockState(slot.material()));
			camo = CamoContainer.load(tag);
			if (camo.isEmpty()) return null;
		} else if (!slot.item().isEmpty()) {
			return null;
		}
		return new Held(camo, FrameExtras.get(be, FrameConverter.GLOWING), FrameExtras.get(be, FrameConverter.INTANGIBLE), FrameExtras.get(be, FrameConverter.REINFORCED));
	}

	/** Server side. Puts the new block in place, moves the content to its first or second slot and takes one item. */
	static boolean replace(Level level, BlockPos pos, Player player, ItemStack stack, Direction face, Held held, BlockState next, boolean second, SoundType sound) {
		BlockSnapshot before = BlockSnapshot.create(level.dimension(), level, pos);
		BlockState against = level.getBlockState(pos.relative(face.getOpposite()));
		// Copycat blocks drop their item when they are replaced, so it leaves first; the snapshot still has it
		if (level.getBlockEntity(pos) instanceof ICopycatBlockEntity copycat) CopycatSlots.takeAll(copycat);
		level.setBlock(pos, next, Block.UPDATE_ALL);
		boolean refused = MinecraftForge.EVENT_BUS.post(new BlockEvent.EntityPlaceEvent(before, against, player));
		if (refused || !(level.getBlockEntity(pos) instanceof FramedBlockEntity be)) {
			before.restore(true, false);
			return false;
		}
		if (!held.camo().isEmpty()) be.setCamo(held.camo(), second);
		if (held.reinforced()) be.setReinforced(true);
		if (held.intangible()) be.setIntangible(true);
		if (held.glowing()) be.setGlowing(true);
		be.checkCamoSolid();
		if (player instanceof ServerPlayer server) CriteriaTriggers.PLACED_BLOCK.trigger(server, pos, stack);
		if (!player.getAbilities().instabuild) stack.shrink(1);
		level.playSound(null, pos, sound.getPlaceSound(), SoundSource.BLOCKS, (sound.getVolume() + 1) / 2, sound.getPitch() * 0.8F);
		level.gameEvent(GameEvent.BLOCK_PLACE, pos, GameEvent.Context.of(player, next));
		return true;
	}
}
