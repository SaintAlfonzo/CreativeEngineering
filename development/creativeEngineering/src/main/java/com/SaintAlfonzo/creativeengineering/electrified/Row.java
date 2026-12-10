// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.electrified;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.phys.AABB;

/**
 * A straight run of conducting blocks between two ends: a row of one metal, or a pylon (metal {@link #PYLON}, along
 * its axis). Its ends are the positions before the first and after the last block; {@code dir} points along the positive
 * axis, so a row found from either end is equal.
 */
record Row(BlockPos first, Direction dir, int length, int tier, String metal) {

	static final String PYLON = "pylon";

	boolean pylon() {
		return metal.equals(PYLON);
	}

	BlockPos at(int i) {
		return first.relative(dir, i);
	}

	BlockPos startEnd() {
		return first.relative(dir, -1);
	}

	BlockPos farEnd() {
		return first.relative(dir, length);
	}

	AABB box() {
		return new AABB(first, at(length - 1).offset(1, 1, 1));
	}

	CompoundTag save() {
		CompoundTag tag = new CompoundTag();
		tag.put("first", NbtUtils.writeBlockPos(first));
		tag.putByte("dir", (byte) dir.get3DDataValue());
		tag.putInt("length", length);
		tag.putInt("tier", tier);
		tag.putString("metal", metal);
		return tag;
	}

	static Row load(CompoundTag tag) {
		return new Row(NbtUtils.readBlockPos(tag.getCompound("first")), Direction.from3DDataValue(tag.getByte("dir")),
				tag.getInt("length"), tag.getInt("tier"), tag.getString("metal"));
	}

	void write(FriendlyByteBuf buf) {
		buf.writeBlockPos(first).writeByte(dir.get3DDataValue());
		buf.writeVarInt(length).writeVarInt(tier).writeUtf(metal);
	}

	static Row read(FriendlyByteBuf buf) {
		return new Row(buf.readBlockPos(), Direction.from3DDataValue(buf.readByte()), buf.readVarInt(), buf.readVarInt(), buf.readUtf());
	}
}
