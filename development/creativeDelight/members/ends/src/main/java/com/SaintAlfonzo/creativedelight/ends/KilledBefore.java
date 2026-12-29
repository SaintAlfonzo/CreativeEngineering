// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.ends;

/** The {@code previouslyKilled} flag of the End's dragon fight, opened by {@code mixin.EndDragonFightFlagMixin}. */
public interface KilledBefore {

	boolean creativedelight$killedBefore();

	void creativedelight$setKilledBefore(boolean killed);
}
