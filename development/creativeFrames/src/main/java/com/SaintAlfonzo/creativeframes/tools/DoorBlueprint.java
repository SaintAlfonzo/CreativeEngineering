// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes.tools;

import com.SaintAlfonzo.creativeframes.FrameRegistry;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Optional;
import java.util.Set;
import java.util.stream.IntStream;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.RegistryObject;
import xfacthd.framedblocks.api.FramedBlocksAPI;
import xfacthd.framedblocks.api.block.FramedBlockEntity;
import xfacthd.framedblocks.api.blueprint.BlueprintCopyBehaviour;
import xfacthd.framedblocks.api.data.CamoContainer;

/** The Framed Blueprint on doors of two or three parts: every part is copied and paid for, also when two hold the same block. */
public record DoorBlueprint(int parts) implements BlueprintCopyBehaviour {

	public static void register() {
		FramedBlocksAPI api = FramedBlocksAPI.getInstance();
		api.registerBlueprintCopyBehaviour(new DoorBlueprint(2), FrameRegistry.DOORS.values().stream().map(RegistryObject::get).toArray(Block[]::new));
		Block[] tall = TallDoors.blocks();
		if (tall.length > 0) api.registerBlueprintCopyBehaviour(new DoorBlueprint(3), tall);
	}

	/** The upper parts lie inside the first one's tag, so clearing the Blueprint clears them too. */
	private static CompoundTag tag(CompoundTag data, int part) {
		CompoundTag first = data.getCompound(MAIN_CAMO_KEY);
		return part == 0 ? first : first.getCompound("part" + part);
	}

	@Override
	public boolean writeToBlueprint(Level level, BlockPos pos, BlockState state, FramedBlockEntity be, CompoundTag data) {
		BlockPos lowest = pos.below(part(state));
		for (int part = 0; part < parts; part++) {
			CompoundTag tag = level.getBlockEntity(lowest.above(part)) instanceof FramedBlockEntity tile ? tile.writeToBlueprint() : new CompoundTag();
			if (part == 0) data.put(MAIN_CAMO_KEY, tag);
			else data.getCompound(MAIN_CAMO_KEY).put("part" + part, tag);
		}
		return true;
	}

	/** 0 for the lowest part, read from the vanilla half or Dramatic Doors' third. */
	private int part(BlockState state) {
		return state.getValues().entrySet().stream().filter(e -> e.getKey().getName().equals("half") || e.getKey().getName().equals("third"))
				.mapToInt(e -> switch (((net.minecraft.util.StringRepresentable) e.getValue()).getSerializedName()) {
					case "lower" -> 0;
					case "middle" -> 1;
					default -> parts - 1;
				}).findFirst().orElse(0);
	}

	private int count(CompoundTag data, String flag) {
		return (int) IntStream.range(0, parts).filter(part -> tag(data, part).getBoolean(flag)).count();
	}

	@Override
	public Optional<Set<CamoContainer>> getCamos(CompoundTag data) {
		// By identity: two parts with the same block cost two
		Set<CamoContainer> camos = Collections.newSetFromMap(new IdentityHashMap<>());
		for (int part = 0; part < parts; part++) camos.add(CamoContainer.load(tag(data, part).getCompound(CAMO_CONTAINER_KEY)));
		return Optional.of(camos);
	}

	@Override
	public int getGlowstoneCount(CompoundTag data) {
		return count(data, GLOWSTONE_KEY);
	}

	@Override
	public int getIntangibleCount(CompoundTag data) {
		return 0;
	}

	@Override
	public int getReinforcementCount(CompoundTag data) {
		return count(data, REINFORCEMENT_KEY);
	}

	@Override
	public void postProcessPaste(Level level, BlockPos pos, Player player, CompoundTag data, ItemStack dummy) {
		for (int part = 1; part < parts; part++) {
			BlockPos at = pos.above(part);
			if (tag(data, part).isEmpty() || !(level.getBlockEntity(at) instanceof FramedBlockEntity)) continue;
			dummy.getOrCreateTag().put("BlockEntityTag", tag(data, part).copy());
			BlockItem.updateCustomBlockEntityTag(level, player, at, dummy);
		}
	}
}
