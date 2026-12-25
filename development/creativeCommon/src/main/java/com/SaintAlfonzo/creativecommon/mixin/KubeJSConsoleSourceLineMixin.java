package com.SaintAlfonzo.creativecommon.mixin;

import dev.latvian.mods.kubejs.util.ConsoleJS;
import dev.latvian.mods.rhino.Context;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * KubeJS looks up the running script line for each log message. Tags load on several threads that share one script
 * context: when another thread's script ended in between, the lookup threw (frame is null, or an array index), the
 * datapacks failed to load and the server did not start. The message now goes out without its line.
 * feature_writeup/fixes_compat.md 2.36.
 */
@Mixin(value = ConsoleJS.class, remap = false)
public abstract class KubeJSConsoleSourceLineMixin {

	@Redirect(method = "string", remap = false, require = 1, at = @At(value = "INVOKE", remap = false,
			target = "Ldev/latvian/mods/rhino/Context;getSourcePositionFromStack(Ldev/latvian/mods/rhino/Context;[I)Ljava/lang/String;"))
	private String creativecommon$lineOrNone(Context context, int[] line) {
		try {
			return Context.getSourcePositionFromStack(context, line);
		} catch (NullPointerException | IndexOutOfBoundsException e) {
			line[0] = 0;
			return null;
		}
	}
}
