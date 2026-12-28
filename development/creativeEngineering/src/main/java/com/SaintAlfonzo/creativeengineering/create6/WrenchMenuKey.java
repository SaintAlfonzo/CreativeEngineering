// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.create6;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.event.TickEvent;

/** Client: the key of the wrench menu (#219), unbound by default (D30). */
final class WrenchMenuKey {
	static final KeyMapping KEY = new KeyMapping("key.creativeengineering.rotate_menu", KeyConflictContext.IN_GAME,
			InputConstants.UNKNOWN, "key.categories.creativeengineering");

	/** Ticks with the key up until it opens the menu again: a held key repeats and would reopen a menu left by a click. */
	private static int cooldown;

	private WrenchMenuKey() {
	}

	static void register(RegisterKeyMappingsEvent event) {
		event.register(KEY);
	}

	static void onTick(TickEvent.ClientTickEvent event) {
		if (event.phase != TickEvent.Phase.END) return;
		boolean pressed = false;
		while (KEY.consumeClick()) pressed = true;
		if (cooldown == 0 && pressed) open(Minecraft.getInstance());
		if (cooldown > 0 && !KEY.isDown()) cooldown--;
	}

	static void closed() {
		cooldown = 2;
	}

	private static void open(Minecraft mc) {
		if (mc.screen != null || mc.player == null || mc.level == null || mc.player.isSpectator()) return;
		if (!Create6Config.WRENCH_MENU.get() || !WrenchMenuRules.isWrench(mc.player.getMainHandItem())) return;
		if (!(mc.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) return;
		BlockPos pos = hit.getBlockPos();
		BlockState state = mc.level.getBlockState(pos);
		var turns = WrenchMenuRules.turnsFor(state, mc.level, pos);
		if (!turns.isEmpty()) mc.setScreen(new WrenchMenuScreen(state, pos, turns));
	}
}
