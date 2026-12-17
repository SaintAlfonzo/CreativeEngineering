// SPDX-License-Identifier: GPL-3.0-only
// Port of Create: Oxidized 1.0.0 (Mr.Mulle, MIT; NOTICE-upstream-MIT.txt).
package com.SaintAlfonzo.creativeoxidation.mixin;

import com.SaintAlfonzo.creativeoxidation.OxidationItemData;
import com.SaintAlfonzo.creativeoxidation.OxidationManager;
import com.SaintAlfonzo.creativeoxidation.OxidationProperties;
import com.SaintAlfonzo.creativeoxidation.OxidationRules;
import com.SaintAlfonzo.creativeoxidation.OxidationStage;
import com.SaintAlfonzo.creativeoxidation.cauldron.CopperCauldronBlock;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Random ticks for aging states (B2 fix): an aging state answers true, every other state falls through to its block's
 * own answer (upstream replaced the answer on every state that carried the properties). The aging step runs first in
 * randomTick; the block's own randomTick then runs only when the block random ticks by itself and the state did not
 * just change ({@link OxidationRules#runOwnRandomTick}).
 *
 * <p>Drops (P3, R8): every loot-table drop of a staged or waxed target goes through getDrops(LootContext.Builder)
 * (player and tool breaks, Create's drills, saws and wrench pickup, explosions, pistons), so the stage is written there
 * instead of on Block.getDrops' entity overload only (upstream).
 */
@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class BlockStateBaseMixin {
	/**
	 * Whether this state carries the two properties, cached per block state (performance-and-server #24): 0 not yet
	 * read, 1 no, 2 yes. A state's properties never change, so the first read holds; isRandomlyTicking runs for every
	 * random tick of every block and on chunk section loads (worker threads: a racing first read writes the same value).
	 * The tag and the property values are not cached (tags reload, values are per state anyway).
	 */
	@Unique
	private byte creativeoxidation$props;

	@Unique
	private boolean creativeoxidation$hasProps() {
		byte cached = creativeoxidation$props;
		if (cached == 0) {
			cached = OxidationProperties.hasProperties((BlockState) (Object) this) ? (byte) 2 : (byte) 1;
			creativeoxidation$props = cached;
		}
		return cached == 2;
	}

	@Inject(method = "isRandomlyTicking", at = @At("HEAD"), cancellable = true)
	private void creativeoxidation$agingTicks(CallbackInfoReturnable<Boolean> cir) {
		if (!creativeoxidation$hasProps()) return;
		Boolean forced = OxidationRules.forceRandomTicking(OxidationProperties.isAging((BlockState) (Object) this));
		if (forced != null) cir.setReturnValue(forced);
	}

	@Inject(method = "randomTick", at = @At("HEAD"), cancellable = true)
	private void creativeoxidation$age(ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo ci) {
		if (!creativeoxidation$hasProps()) return;
		BlockState state = (BlockState) (Object) this;
		if (!OxidationProperties.isAging(state)) return;
		boolean aged = OxidationManager.randomTick(level, pos, state, random);
		if (!OxidationRules.runOwnRandomTick(state.getBlock().isRandomlyTicking(state), aged)) ci.cancel();
	}

	@Inject(method = "getDrops", at = @At("RETURN"))
	private void creativeoxidation$keepStageInDrops(LootContext.Builder builder, CallbackInfoReturnable<List<ItemStack>> cir) {
		ItemStack tool = builder.getOptionalParameter(LootContextParams.TOOL);
		boolean silkTouch = tool != null && EnchantmentHelper.getItemEnchantmentLevel(Enchantments.SILK_TOUCH, tool) > 0;
		OxidationItemData.keepStageInDrops((BlockState) (Object) this, cir.getReturnValue(), silkTouch);
	}

	/**
	 * Aged copper lamps give less light (R22, TODO mod-integration #153): the 4 Create Deco cage lamps and the Design n'
	 * Decor copper light, any target that gives light. Only lit states pay for the property check.
	 */
	@Inject(method = "getLightEmission()I", at = @At("RETURN"), cancellable = true)
	private void creativeoxidation$agedLight(CallbackInfoReturnable<Integer> cir) {
		int clean = cir.getReturnValueI();
		if (clean <= 0) return;
		if (!creativeoxidation$hasProps()) return;
		BlockState state = (BlockState) (Object) this;
		if (state.getBlock() instanceof CopperCauldronBlock) return; // its light is the lava's
		OxidationStage stage = state.getValue(OxidationProperties.STAGE);
		if (stage != OxidationStage.UNAFFECTED) cir.setReturnValue(OxidationRules.agedLight(clean, stage));
	}
}
