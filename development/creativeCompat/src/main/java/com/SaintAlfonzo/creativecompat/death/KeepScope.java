// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.death;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Whether the gamerule keepInventory reads as on for the player that is dying or being restored on this thread
 * ({@link EndDeath}). A stack, because one death can cause another inside it: the innermost player decides, and false is
 * pushed too, so that nobody inherits the scope around them. Per thread, because the client thread of a singleplayer
 * game shares these classes. No game types, so it runs in a plain test.
 */
public final class KeepScope {

	private static final ThreadLocal<Deque<Boolean>> SCOPES = ThreadLocal.withInitial(ArrayDeque::new);

	private KeepScope() {}

	public static void push(boolean keeps) {
		SCOPES.get().push(keeps);
	}

	/** Ends the innermost scope; nothing happens without one. */
	public static void pop() {
		SCOPES.get().poll();
	}

	public static boolean keeping() {
		Boolean innermost = SCOPES.get().peek();
		return innermost != null && innermost;
	}

	/** Ends every scope of this thread: an exception can leave one open. */
	public static void clear() {
		SCOPES.get().clear();
	}
}
