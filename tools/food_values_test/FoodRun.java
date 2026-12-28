// SPDX-License-Identifier: GPL-3.0-only
import dev.latvian.mods.rhino.*;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;

// Runs the pack's startup scripts in Rhino without the game (stubs: AsmRun.java and prelude.js of tools/assembly_test,
// then foods.js here, a small world of foods read from a foods.json) and fires every ItemEvents.modification handler in load
// order. Prints the foods afterwards as {"id": {n, s, meat, always, fast, fx}}, then the messages of the scripts, one a line.
// Args: pack root, prelude, foods.js, foods.json, mob_effects.json, times to fire the handlers, startup scripts in load order.
public class FoodRun {
	public static void main(String[] a) throws Exception {
		Path root = Paths.get(a[0]);
		Context cx = Context.enter();
		ScriptableObject scope = cx.initStandardObjects();
		scope.put(cx, "__E", scope, new AsmRun.Any("event"));
		for (String n : ("Java Block Items Blocks Utils Text Component LootJS TagKey ItemStack PotionUtils LootEntry MoreJSEvents "
				+ "PlayerEvents EntityEvents BlockEvents LevelEvents LootJSEvents WorldgenEvents ItemFilter UUID Direction Duration KMath AABB "
				+ "CommonAddedEvents FTBQuestsEvents NetworkEvents ClientEvents JEIEvents LootType Notification Facing Painter NBT NBTIO SoundType ForgeEvents CreateEvents").split(" "))
			scope.put(cx, n, scope, new AsmRun.Any(n));
		scope.put(cx, "__text", scope, new BaseFunction() {
			@Override public Object call(Context c, Scriptable s, Scriptable t, Object[] args) {
				try { return Files.readString(root.resolve(String.valueOf(args[0]))); } catch (java.io.IOException e) { return null; }
			}
		});
		scope.put(cx, "__foodsJson", scope, Files.readString(Paths.get(a[3])));
		scope.put(cx, "__effectsJson", scope, Files.readString(Paths.get(a[4])));
		cx.evaluateString(scope, Files.readString(Paths.get(a[1])), "prelude.js", 1, null);
		cx.evaluateString(scope, Files.readString(Paths.get(a[2])), "foods.js", 1, null);
		Map<String, Scriptable> packs = new HashMap<>();
		for (int k = 6; k < a.length; k++) {
			Matcher m = AsmRun.PACK.matcher(a[k]);
			Scriptable own = packs.computeIfAbsent(m.find() ? m.group() : "", n -> {
				Scriptable o = cx.newObject(scope);
				o.setPrototype(scope); o.setParentScope(null);
				return o;
			});
			cx.evaluateString(scope, "__file = '" + a[k] + "'", "file", 1, null);
			try { cx.evaluateString(own, Files.readString(root.resolve(a[k])), a[k], 1, null); }
			catch (Throwable t) { said(cx, scope, "ERROR " + a[k] + " (load): " + t.getMessage()); }
			cx.evaluateString(scope, "__loaded(__file); global.genText = __text", "loaded", 1, null);
		}
		for (int n = Integer.parseInt(a[5]); n > 0; n--) {
			NativeArray l = (NativeArray) scope.get(cx, "__modify", scope);
			for (int i = 0; i < l.size(); i++) {
				Scriptable row = (Scriptable) l.get(i);
				try { ((Function) row.get(cx, "fn", row)).call(cx, scope, scope, new Object[] { scope.get(cx, "__event", scope) }); }
				catch (Throwable t) { said(cx, scope, "ERROR " + row.get(cx, "file", row) + ": " + t.getMessage()); }
			}
		}
		System.out.println(cx.evaluateString(scope, "__result()", "result", 1, null));
		System.out.println(cx.evaluateString(scope, "__said.join('\\n')", "said", 1, null));
	}

	static void said(Context cx, Scriptable scope, String text) {
		((Function) scope.get(cx, "__say", scope)).call(cx, scope, scope, new Object[] { text.split("\n")[0] });
	}
}
