// SPDX-License-Identifier: GPL-3.0-only
// Derived from Create: Vibrant Vaults 0.2.0 mixin/ItemVaultBlockIWrenchableMixin (by ZLT, MIT;
// NOTICE-upstream-MIT.txt). Port change: a Forge event before the wrench's own use instead of a mixin into Create.
package net.zlt.create_vibrant_vaults;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.logistics.vault.ItemVaultBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.zlt.create_vibrant_vaults.block.VaultBlocks;

/**
 * Create's wrench on a long side of Create's own item vault turns it into the undyed upright item vault (upstream).
 * Its items stay ({@link VaultTurnContents}). Everything else about Create's vault and the wrench stays as Create has it.
 */
public final class CreateVaultWrench {
	static final VaultKind VERTICAL_ITEM_VAULT = new VaultKind(VaultKind.Shape.ITEM_VAULT, null, true);

	private CreateVaultWrench() {}

	static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
		Player player = event.getEntity();
		Level level = event.getLevel();
		BlockPos pos = event.getPos();
		Direction face = event.getFace();
		if (face == null || player.isShiftKeyDown() || !player.mayBuild() || !AllItems.WRENCH.isIn(event.getItemStack()))
			return;
		BlockState state = level.getBlockState(pos);
		if (!AllBlocks.ITEM_VAULT.has(state))
			return;
		Direction.Axis clicked = face.getAxis();
		if (!clicked.isHorizontal() || clicked == state.getValue(ItemVaultBlock.HORIZONTAL_AXIS))
			return;
		event.setCanceled(true);
		event.setCancellationResult(InteractionResult.SUCCESS);
		BlockState upright = VaultBlocks.block(VERTICAL_ITEM_VAULT).defaultBlockState();
		if (!upright.canSurvive(level, pos)) {
			event.setCancellationResult(InteractionResult.PASS);
			return;
		}
		// As IWrenchable.onWrenched: switchToBlockState does nothing on the client. The items stay (mod-integration #245).
		VaultTurnContents.Carried carried = VaultTurnContents.take(level, pos);
		KineticBlockEntity.switchToBlockState(level, pos, Block.updateFromNeighbourShapes(upright, level, pos));
		VaultTurnContents.giveBack(level, pos, state.getBlock(), carried);
		if (level.getBlockState(pos) != state)
			((IWrenchable) state.getBlock()).playRotateSound(level, pos);
	}
}
