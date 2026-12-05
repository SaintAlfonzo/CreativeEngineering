// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import com.SaintAlfonzo.creativecommon.effect.ShockRules;
import com.SaintAlfonzo.creativecommon.effect.Shocked;
import com.SaintAlfonzo.creativecommon.effect.ShockedMoves;

import net.minecraft.network.protocol.game.ClientboundSetCarriedItemPacket;
import net.minecraft.network.protocol.game.ServerboundContainerClickPacket;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Server side of Shocked: drops the packets of actions the player's level blocks, so a client that ignores the effect
 * gains nothing, and sends back the state the client guessed wrong. Each handler first runs on the network thread and
 * reschedules itself, so only the server thread's run counts. SRG names: handleMovePlayer {@code m_7185_},
 * handleContainerClick {@code m_5914_}, handleSetCarriedItem {@code m_7798_}, handleUseItemOn {@code m_6371_},
 * handleUseItem {@code m_5760_}, handlePlayerAction {@code m_7502_}, handleInteract {@code m_6946_},
 * handlePlayerCommand {@code m_5681_}.
 */
@Mixin(value = ServerGamePacketListenerImpl.class, remap = false)
public abstract class ServerGamePacketListenerShockedMixin {

	@Unique
	private ServerPlayer creativecommon$player() {
		return ((ServerGamePacketListenerImpl) (Object) this).player;
	}

	@Unique
	private boolean creativecommon$blocked(int from) {
		ServerPlayer player = creativecommon$player();
		return player.server.isSameThread() && Shocked.acting(player) >= from;
	}

	@Inject(method = "m_7185_", at = @At("HEAD"), cancellable = true)
	private void creativecommon$shockedMove(ServerboundMovePlayerPacket packet, CallbackInfo ci) {
		ServerPlayer player = creativecommon$player();
		if (!packet.hasPosition() || !player.server.isSameThread()
				|| ShockedMoves.mayMove(player, packet.getX(player.getX()), packet.getZ(player.getZ()))) return;
		player.connection.teleport(player.getX(), player.getY(), player.getZ(), player.getYRot(), player.getXRot());
		ci.cancel();
	}

	@Inject(method = "m_5914_", at = @At("HEAD"), cancellable = true)
	private void creativecommon$shockedClick(ServerboundContainerClickPacket packet, CallbackInfo ci) {
		if (!creativecommon$blocked(ShockRules.WALK)) return;
		creativecommon$player().containerMenu.sendAllDataToRemote();
		ci.cancel();
	}

	@Inject(method = "m_7798_", at = @At("HEAD"), cancellable = true)
	private void creativecommon$shockedSlot(ServerboundSetCarriedItemPacket packet, CallbackInfo ci) {
		if (!creativecommon$blocked(ShockRules.LOOK)) return;
		ServerPlayer player = creativecommon$player();
		player.connection.send(new ClientboundSetCarriedItemPacket(player.getInventory().selected));
		ci.cancel();
	}

	@Inject(method = "m_6371_", at = @At("HEAD"), cancellable = true)
	private void creativecommon$shockedUseOn(ServerboundUseItemOnPacket packet, CallbackInfo ci) {
		if (!creativecommon$blocked(ShockRules.USE)) return;
		creativecommon$undo(packet.getSequence());
		ci.cancel();
	}

	@Inject(method = "m_5760_", at = @At("HEAD"), cancellable = true)
	private void creativecommon$shockedUse(ServerboundUseItemPacket packet, CallbackInfo ci) {
		if (!creativecommon$blocked(ShockRules.USE)) return;
		creativecommon$undo(packet.getSequence());
		ci.cancel();
	}

	@Inject(method = "m_7502_", at = @At("HEAD"), cancellable = true)
	private void creativecommon$shockedAction(ServerboundPlayerActionPacket packet, CallbackInfo ci) {
		// if-chain, not an enum switch: a switch compiles to a synthetic $1 class in the mixin package,
		// which crashes at load (agent_notes/mixin-package-helpers.md)
		ServerboundPlayerActionPacket.Action a = packet.getAction();
		int from;
		if (a == ServerboundPlayerActionPacket.Action.SWAP_ITEM_WITH_OFFHAND) from = ShockRules.LOOK;
		else if (a == ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK
				|| a == ServerboundPlayerActionPacket.Action.STOP_DESTROY_BLOCK
				|| a == ServerboundPlayerActionPacket.Action.DROP_ITEM
				|| a == ServerboundPlayerActionPacket.Action.DROP_ALL_ITEMS) from = ShockRules.USE;
		else from = Integer.MAX_VALUE;
		if (!creativecommon$blocked(from)) return;
		creativecommon$undo(packet.getSequence());
		ci.cancel();
	}

	@Inject(method = "m_6946_", at = @At("HEAD"), cancellable = true)
	private void creativecommon$shockedInteract(ServerboundInteractPacket packet, CallbackInfo ci) {
		if (creativecommon$blocked(ShockRules.USE)) ci.cancel();
	}

	@Inject(method = "m_5681_", at = @At("HEAD"), cancellable = true)
	private void creativecommon$shockedSneak(ServerboundPlayerCommandPacket packet, CallbackInfo ci) {
		ServerboundPlayerCommandPacket.Action action = packet.getAction();
		if ((action == ServerboundPlayerCommandPacket.Action.PRESS_SHIFT_KEY
				|| action == ServerboundPlayerCommandPacket.Action.START_SPRINTING) && creativecommon$blocked(ShockRules.WALK)) {
			ci.cancel();
		}
	}

	/** Reverts the client's guess: the block change it predicted and the items it thinks it used. */
	@Unique
	private void creativecommon$undo(int sequence) {
		ServerPlayer player = creativecommon$player();
		if (sequence > 0) player.connection.ackBlockChangesUpTo(sequence);
		player.containerMenu.sendAllDataToRemote();
	}
}
