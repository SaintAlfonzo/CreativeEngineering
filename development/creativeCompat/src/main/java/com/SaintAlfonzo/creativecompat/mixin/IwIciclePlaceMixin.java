// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.CompatConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.ForgeRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * One icicle item, two icicles (FB-5, row {@code temperature #31}; plan_cold_sweat.md 2.8): Immersive Weathering's
 * icicle item places either its own (thick) icicle or Frostbitten Backport's 26.4 (thin) one, whose item is merged
 * into it. A segment added to a column keeps the column's type (the other type cannot hang from it anyway); a new
 * column is either at random ({@code [icicles] sharedItemThinChance}). Server only: the client predicts the thick one
 * and the server's block update corrects it. Without Frostbitten Backport's icicle registered nothing changes.
 * SRG names, no refmap (m_40576_ place).
 */
@Mixin(BlockItem.class)
public abstract class IwIciclePlaceMixin {

	private static final ResourceLocation IW_ICICLE = new ResourceLocation("immersive_weathering", "icicle");
	private static final ResourceLocation FB_ICICLE = new ResourceLocation("frostbittenbackport", "icicle");

	@Inject(method = "m_40576_", at = @At("HEAD"), cancellable = true, remap = false)
	private void creativeengineering$placeEitherIcicle(BlockPlaceContext ctx, CallbackInfoReturnable<InteractionResult> cir) {
		Level level = ctx.getLevel();
		if (level.isClientSide) return;
		BlockItem self = (BlockItem) (Object) this;
		if (!IW_ICICLE.equals(ForgeRegistries.ITEMS.getKey(self))) return;
		Item other = ForgeRegistries.ITEMS.getValue(FB_ICICLE);
		if (!(other instanceof BlockItem thin) || thin == self) return;
		BlockPos pos = ctx.getClickedPos();
		Block thinBlock = thin.getBlock();
		Block thickBlock = self.getBlock();
		boolean onThin = level.getBlockState(pos.above()).is(thinBlock) || level.getBlockState(pos.below()).is(thinBlock);
		boolean onThick = level.getBlockState(pos.above()).is(thickBlock) || level.getBlockState(pos.below()).is(thickBlock);
		boolean useThin = onThin || (!onThick && level.random.nextDouble() < CompatConfig.ICICLES.sharedItemThinChance.get());
		if (!useThin) return;
		InteractionResult result = thin.place(ctx);
		if (result.consumesAction()) cir.setReturnValue(result);
	}
}
