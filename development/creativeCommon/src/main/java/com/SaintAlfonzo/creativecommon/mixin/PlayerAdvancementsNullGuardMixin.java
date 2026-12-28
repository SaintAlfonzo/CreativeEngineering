// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import com.SaintAlfonzo.creativecommon.CommonConfig;
import com.mojang.logging.LogUtils;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementProgress;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The pack drops every advancement at load ({@link ServerAdvancementManagerMixin}), so a mod that looks one up by id
 * gets null and hands it to {@code PlayerAdvancements} (MCreator procedures: Felsic Gear's
 * {@code BowDownToTheRulerAdvancemntProcedure} in the player tick, Flesh That Hates and Blocky Siege on kill or
 * summon, Via Romana). Vanilla then throws a NullPointerException, and in the player tick that crashes the server at
 * every login of that player (server-stability #1).
 *
 * <p>Null, or any advancement while {@code [advancements] enabled = false} (none is known then):
 * {@code getOrStartProgress} (m_135996_) returns an empty progress (not done, no criteria, so the usual
 * "award each remaining criterion" loop does nothing), {@code award} (m_135988_) and {@code revoke} (m_135998_)
 * return false. Logged once per session.
 */
@Mixin(value = net.minecraft.server.PlayerAdvancements.class, remap = false)
public abstract class PlayerAdvancementsNullGuardMixin {

	@Unique
	private static boolean creativecommon$logged;

	@Unique
	private static boolean creativecommon$skip(Advancement advancement) {
		boolean skip = advancement == null
				|| (CommonConfig.COMMON_SPEC.isLoaded() && !CommonConfig.ADVANCEMENTS.enabled.get());
		if (skip && !creativecommon$logged) {
			creativecommon$logged = true;
			LogUtils.getLogger().info("[advancements] a mod asked for an advancement that is not loaded ({}); skipped "
					+ "(logged once)", advancement == null ? "null" : advancement.getId());
		}
		return skip;
	}

	@Inject(method = "m_135996_", at = @At("HEAD"), cancellable = true, remap = false)
	private void creativecommon$progressGuard(Advancement advancement, CallbackInfoReturnable<AdvancementProgress> cir) {
		if (creativecommon$skip(advancement)) cir.setReturnValue(new AdvancementProgress());
	}

	@Inject(method = "m_135988_", at = @At("HEAD"), cancellable = true, remap = false)
	private void creativecommon$awardGuard(Advancement advancement, String criterion, CallbackInfoReturnable<Boolean> cir) {
		if (creativecommon$skip(advancement)) cir.setReturnValue(false);
	}

	@Inject(method = "m_135998_", at = @At("HEAD"), cancellable = true, remap = false)
	private void creativecommon$revokeGuard(Advancement advancement, String criterion, CallbackInfoReturnable<Boolean> cir) {
		if (creativecommon$skip(advancement)) cir.setReturnValue(false);
	}
}
