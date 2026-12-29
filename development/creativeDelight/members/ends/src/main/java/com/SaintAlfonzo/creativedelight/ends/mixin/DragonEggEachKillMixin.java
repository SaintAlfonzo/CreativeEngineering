// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.ends.mixin;

import com.SaintAlfonzo.creativedelight.ends.KilledBefore;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The dragon egg returns to the exit portal after every Ender Dragon kill, not only the first (cakes-and-pies #1).
 *
 * <p>{@code EnderDragon.tickDeath} (SRG {@code m_6153_}) ends with {@code EndDragonFight.setDragonKilled} (SRG
 * {@code m_64085_}), which puts the egg on the portal when no dragon was killed before. That flag reads as "none yet" for
 * just that call, so vanilla's code, or YUNG's Better End Island's that replaces it, places its own one egg at its own
 * spot. Both write a single block there, so an egg nobody took stays one egg. The flag is back before the next tick:
 * the experience of a second dragon (500, not 12000) is worked out before the call and does not change.
 */
@Mixin(value = EnderDragon.class, remap = false)
public abstract class DragonEggEachKillMixin {

	@Unique
	private static final String KILLED = "Lnet/minecraft/world/level/dimension/end/EndDragonFight;m_64085_(Lnet/minecraft/world/entity/boss/enderdragon/EnderDragon;)V";

	@Unique
	private boolean creativedelight$killedBefore;

	@Inject(method = "m_6153_", at = @At(value = "INVOKE", target = KILLED, remap = false), remap = false, require = 1)
	private void creativedelight$eggAgain(CallbackInfo ci) {
		if (!(((EnderDragon) (Object) this).getDragonFight() instanceof KilledBefore fight)) return;
		creativedelight$killedBefore = fight.creativedelight$killedBefore();
		fight.creativedelight$setKilledBefore(false);
	}

	/** A dragon that is not the fight's own (summoned) leaves the flag untouched in there, so it is put back. */
	@Inject(method = "m_6153_", at = @At(value = "INVOKE", target = KILLED, shift = At.Shift.AFTER, remap = false), remap = false, require = 1)
	private void creativedelight$killed(CallbackInfo ci) {
		if (creativedelight$killedBefore && ((EnderDragon) (Object) this).getDragonFight() instanceof KilledBefore fight)
			fight.creativedelight$setKilledBefore(true);
	}
}
