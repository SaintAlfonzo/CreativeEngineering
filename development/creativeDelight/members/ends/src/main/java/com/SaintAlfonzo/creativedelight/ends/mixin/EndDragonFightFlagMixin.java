// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.ends.mixin;

import com.SaintAlfonzo.creativedelight.ends.KilledBefore;
import net.minecraft.world.level.dimension.end.EndDragonFight;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/** Opens {@code previouslyKilled} (SRG {@code f_64069_}) for {@link DragonEggEachKillMixin}. */
@Mixin(value = EndDragonFight.class, remap = false)
public abstract class EndDragonFightFlagMixin implements KilledBefore {

	@Shadow(remap = false) private boolean f_64069_;

	@Override
	public boolean creativedelight$killedBefore() {
		return f_64069_;
	}

	@Override
	public void creativedelight$setKilledBefore(boolean killed) {
		f_64069_ = killed;
	}
}
