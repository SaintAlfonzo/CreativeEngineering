// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.create6.cc;

import java.util.Map;

import javax.annotation.Nullable;

import com.simibubi.create.compat.computercraft.implementation.peripherals.SyncedPeripheral;
import com.simibubi.create.content.redstone.nixieTube.NixieTubeBlock;
import com.simibubi.create.content.redstone.nixieTube.NixieTubeBlockEntity;

import dan200.computercraft.api.lua.IArguments;
import dan200.computercraft.api.lua.LuaException;
import dan200.computercraft.api.lua.LuaFunction;
import dan200.computercraft.api.lua.LuaValues;
import dan200.computercraft.api.peripheral.IComputerAccess;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;

/**
 * From Create 6's NixieTubePeripheral (MIT). A row of tubes with a computer shows what the program writes, and goes back
 * to its redstone signal when the last computer leaves.
 */
public final class NixieTubePeripheral extends SyncedPeripheral<NixieTubeBlockEntity> {
	private static final String EMPTY = Component.Serializer.toJson(Component.empty());

	NixieTubePeripheral(NixieTubeBlockEntity tube) {
		super(tube);
	}

	/** Whether a computer is attached to any tube of the row. */
	public static boolean rowAttached(LevelAccessor level, BlockPos pos) {
		boolean[] found = {false};
		NixieTubeBlock.walkNixies(level, pos, (tube, index) -> found[0] |= ComputerParts.attached(level.getBlockEntity(tube)));
		return found[0];
	}

	@Override
	public void attach(IComputerAccess computer) {
		super.attach(computer);
		if (((AttachedComputers) (Object) this).creativeengineering$count() == 1) onServer(level -> write(level, EMPTY, null));
	}

	@Override
	public void detach(IComputerAccess computer) {
		super.detach(computer);
		if (((AttachedComputers) (Object) this).creativeengineering$count() > 0) return;
		onServer(level -> {
			NixieSignal signal = blockEntity.getBehaviour(NixieSignal.TYPE);
			if (signal != null) signal.clear();
			BlockPos pos = blockEntity.getBlockPos();
			if (rowAttached(level, pos)) return;
			NixieTubeBlock.walkNixies(level, pos, (tube, index) -> {
				if (!(level.getBlockEntity(tube) instanceof NixieTubeBlockEntity be)) return;
				be.clearCustomText();
				// the tube's block tick reads the redstone signal
				level.scheduleTick(tube, level.getBlockState(tube).getBlock(), 1);
			});
		});
	}

	/** Computers come and go on their own threads too; the row is changed on the server's. */
	private void onServer(java.util.function.Consumer<ServerLevel> change) {
		if (!(blockEntity.getLevel() instanceof ServerLevel level) || !level.getServer().isRunning()) return;
		level.getServer().execute(() -> {
			if (!blockEntity.isRemoved() && level.isLoaded(blockEntity.getBlockPos())) change.accept(level);
		});
	}

	@LuaFunction(mainThread = true)
	public final void setText(IArguments arguments) throws LuaException {
		String text = Component.Serializer.toJson(Component.literal(arguments.getString(0)));
		String color = arguments.optString(1, null);
		DyeColor dye = color == null ? null : dye(1, color);
		if (blockEntity.isRemoved() || !(blockEntity.getLevel() instanceof ServerLevel level)) return;
		NixieSignal signal = blockEntity.getBehaviour(NixieSignal.TYPE);
		if (signal != null) signal.clear();
		write(level, text, dye);
	}

	@LuaFunction(mainThread = true, value = {"setTextColour", "setTextColor"})
	public final void setTextColor(String color) throws LuaException {
		DyeColor dye = dye(0, color);
		if (!blockEntity.isRemoved() && blockEntity.getLevel() instanceof ServerLevel level) write(level, null, dye);
	}

	private static DyeColor dye(int index, String color) throws LuaException {
		return LuaValues.checkEnum(index, DyeColor.class, color.equals("grey") ? "gray" : color.equals("light_grey") ? "light_gray" : color);
	}

	private void write(ServerLevel level, @Nullable String text, @Nullable DyeColor dye) {
		NixieTubeBlock.walkNixies(level, blockEntity.getBlockPos(), (tube, index) -> {
			if (text != null && level.getBlockEntity(tube) instanceof NixieTubeBlockEntity be) be.displayCustomText(text, index);
			if (dye == null) return;
			BlockState state = level.getBlockState(tube);
			level.setBlockAndUpdate(tube, NixieTubeBlock.withColor(state, dye));
		});
	}

	/** Two tables, one per tube: r, g, b, glowWidth, glowHeight, blinkPeriod, blinkOffTime. */
	@LuaFunction(mainThread = true)
	public final void setSignal(IArguments arguments) throws LuaException {
		NixieSignal signal = blockEntity.getBehaviour(NixieSignal.TYPE);
		if (signal == null) return;
		for (int tube = 0; tube < 2; tube++) {
			Map<?, ?> table = arguments.optTable(tube).orElse(null);
			if (table != null) signal.set(tube, table);
		}
		blockEntity.notifyUpdate();
	}

	@Override
	public String getType() {
		return "Create_NixieTube";
	}
}
