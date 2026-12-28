// SPDX-License-Identifier: GPL-3.0-only
import dev.latvian.mods.rhino.Context;
import dev.latvian.mods.rhino.Scriptable;
import java.nio.file.Files;
import java.nio.file.Path;

/** Runs the given scripts one after the other in one scope of the pack's Rhino and prints the value of the last one. */
public final class RunScripts {

	public static void main(String[] files) throws Exception {
		Context cx = Context.enter();
		Scriptable scope = cx.initStandardObjects();
		Object out = null;
		for (String file : files) out = cx.evaluateString(scope, Files.readString(Path.of(file)), file, 1, null);
		System.out.println(out);
	}
}
