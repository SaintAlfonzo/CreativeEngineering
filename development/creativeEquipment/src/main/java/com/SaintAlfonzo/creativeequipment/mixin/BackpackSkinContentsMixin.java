// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeequipment.mixin;

import com.SaintAlfonzo.creativeequipment.backpackskin.BackpackSkins;
import com.SaintAlfonzo.creativeequipment.backpackskin.SkinContents;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackBlockEntity;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.wrapper.IBackpackWrapper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * A placed backpack with the storage pot skin sends what lies in its slots to the client. The backpack itself sends only its
 * stack, whose contents stay on the server.
 */
@Mixin(value = BackpackBlockEntity.class, remap = false)
public abstract class BackpackSkinContentsMixin extends BlockEntity implements SkinContents.Holder {

	@Shadow private IBackpackWrapper backpackWrapper;
	@Shadow private boolean updateBlockRender;

	@Unique private final SkinContents creativeequipment$contents = new SkinContents();

	private BackpackSkinContentsMixin(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	@Override
	public SkinContents creativeequipment$skinContents() {
		return creativeequipment$contents;
	}

	@Unique
	private boolean creativeequipment$showsContents() {
		return level != null && !level.isClientSide && BackpackSkins.showsContents(BackpackSkins.getSkin(backpackWrapper.getBackpack()));
	}

	/** SB's slot change handler. Sends an update only when the pile looks different; the block model stays as it is. */
	@Override
	public void setChanged() {
		super.setChanged();
		if (creativeequipment$showsContents() && creativeequipment$contents.update(backpackWrapper.getInventoryHandler())) {
			updateBlockRender = false;
			level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
		}
	}

	/** getUpdateTag */
	@Inject(method = "m_5995_", at = @At("RETURN"), remap = false, require = 1)
	private void creativeequipment$sendContents(CallbackInfoReturnable<CompoundTag> cir) {
		if (!creativeequipment$showsContents()) return;
		creativeequipment$contents.update(backpackWrapper.getInventoryHandler());
		cir.getReturnValue().put(SkinContents.KEY, creativeequipment$contents.write(true));
	}

	/** saveAdditional: the order only, so the pile lies the same after a reload. */
	@Inject(method = "m_183515_", at = @At("TAIL"), remap = false, require = 1)
	private void creativeequipment$saveOrder(CompoundTag tag, CallbackInfo ci) {
		if (!creativeequipment$contents.layers().isEmpty()) tag.put(SkinContents.KEY, creativeequipment$contents.write(false));
	}

	/** From the world save and from every packet. */
	@Inject(method = "setBackpackFromNbt", at = @At("TAIL"), remap = false, require = 1)
	private void creativeequipment$readContents(CompoundTag tag, CallbackInfo ci) {
		creativeequipment$contents.read(tag.getCompound(SkinContents.KEY));
	}
}
