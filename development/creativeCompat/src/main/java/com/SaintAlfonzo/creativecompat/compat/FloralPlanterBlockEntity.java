// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.compat;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.client.model.data.ModelProperty;
import net.minecraftforge.registries.ForgeRegistries;

/** The plants inside a {@link FloralPlanterBlock}, one item for each of its places (NBT {@code Items}, as a container). */
public class FloralPlanterBlockEntity extends BlockEntity implements PottedPlantHolder {

	/** One entry per place for the client model, null where empty; absent when nothing is inside. */
	public static final ModelProperty<List<Block>> PLANTS = new ModelProperty<>();

	private final NonNullList<ItemStack> items = NonNullList.withSize(FloralPlanterBlock.PLACES, ItemStack.EMPTY);

	public FloralPlanterBlockEntity(BlockPos pos, BlockState state) {
		super(FloralPlanter.TYPE.get(), pos, state);
	}

	public ItemStack get(int place) {
		return items.get(place);
	}

	/** Server side: puts {@code stack} in a place, sets the block's light and sends both; returns what was there. */
	ItemStack set(int place, ItemStack stack) {
		ItemStack old = items.set(place, stack);
		setChanged();
		if (level != null) {
			int light = 0;
			for (int i = 0; i < items.size(); i++) {
				Block plant = block(i);
				if (plant != null) light = Math.max(light, plant.defaultBlockState().getLightEmission());
			}
			BlockState before = getBlockState();
			BlockState after = before.setValue(FloralPlanterBlock.LIGHT_LEVEL, Math.min(light, 15));
			if (after != before) level.setBlock(worldPosition, after, Block.UPDATE_ALL);
			level.sendBlockUpdated(worldPosition, before, after, Block.UPDATE_ALL);
		}
		return old;
	}

	@Nullable
	private Block block(int place) {
		return items.get(place).getItem() instanceof BlockItem item ? item.getBlock() : null;
	}

	@Nullable
	@Override
	public ResourceLocation plant() {
		List<ResourceLocation> plants = plants();
		return plants.isEmpty() ? null : plants.get(0);
	}

	@Override
	public List<ResourceLocation> plants() {
		List<ResourceLocation> out = new ArrayList<>(items.size());
		for (int i = 0; i < items.size(); i++) {
			Block plant = block(i);
			if (plant != null) out.add(ForgeRegistries.BLOCKS.getKey(plant));
		}
		return out;
	}

	@Override
	public void load(CompoundTag tag) {
		super.load(tag);
		items.clear();
		ContainerHelper.loadAllItems(tag, items);
	}

	@Override
	protected void saveAdditional(CompoundTag tag) {
		super.saveAdditional(tag);
		ContainerHelper.saveAllItems(tag, items);
	}

	@Override
	public CompoundTag getUpdateTag() {
		return saveWithoutMetadata();
	}

	@Override
	public Packet<ClientGamePacketListener> getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	@Override
	public void handleUpdateTag(CompoundTag tag) {
		load(tag);
		refreshModel();
	}

	@Override
	public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket pkt) {
		CompoundTag tag = pkt.getTag();
		load(tag == null ? new CompoundTag() : tag);
		refreshModel();
	}

	private void refreshModel() {
		requestModelDataUpdate();
		if (level != null && level.isClientSide) {
			level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
		}
	}

	@Override
	public ModelData getModelData() {
		Block[] plants = new Block[items.size()];
		boolean any = false;
		for (int i = 0; i < plants.length; i++) {
			plants[i] = block(i);
			any |= plants[i] != null;
		}
		return any ? ModelData.builder().with(PLANTS, Arrays.asList(plants)).build() : ModelData.EMPTY;
	}
}
