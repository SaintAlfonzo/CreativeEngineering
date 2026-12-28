// SPDX-License-Identifier: GPL-3.0-only
import dev.latvian.mods.rhino.*;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;

// Runs the pack's own startup and server scripts in Rhino without the game and prints, one JSON object per line, the
// recipe and tag calls that reach the KubeJS events (tools/assembly_clash.py). Creative Common's real neoCraftHelper.js and
// tag_helper.js run; everything of the game is an Any, an object that answers every property and call with another Any.
// Args: pack root, prelude, then "--startup" and files, "--server" and files (in load order).
public class AsmRun {
	static List<Any> calls = new ArrayList<>();
	static String script = "";
	static final Pattern PACK = Pattern.compile("^(development|kubejs/data)/[^/]+");

	static class Any extends BaseFunction {
		final String path;
		Object[] args;
		String from;
		List<Any> chain;                     // .id(..), .loops(..) and the like on a recorded recipe
		final Map<String, Object> set = new HashMap<>();

		Any(String path) { this.path = path; }

		@Override public Object get(Context cx, String name, Scriptable start) {
			if (set.containsKey(name)) return set.get(name);
			if (name.equals("prototype") || name.equals("toJSON") || name.equals("valueOf") || name.equals("getTag")) return NOT_FOUND;
			if (name.equals("toString")) return str(path);
			if (name.equals("length")) return 0;
			Any a = new Any(path + "." + name);
			if (args != null || chain != null) a.owner = this;
			return a;
		}
		Any owner;
		static BaseFunction str(String s) {
			return new BaseFunction() {
				@Override public Object call(Context cx, Scriptable sc, Scriptable th, Object[] a) { return s; }
			};
		}
		@Override public boolean has(Context cx, String name, Scriptable start) { return !name.equals("prototype"); }
		@Override public void put(Context cx, String name, Scriptable start, Object v) { set.put(name, v); }
		@Override public Object getDefaultValue(Context cx, Class<?> hint) { return hint == ScriptRuntime.StringClass || hint == null ? path : (Object) 1.0; }
		@Override public Object call(Context cx, Scriptable scope, Scriptable thisObj, Object[] a) {
			String last = path.substring(path.lastIndexOf('.') + 1);
			if (last.equals("isCompartment") || last.equals("hasNext")) return false;
			if (last.equals("itemIds") || last.equals("getObjects") || last.equals("getIds")) return cx.newArray(scope, 0);
			if (last.startsWith("is") || last.startsWith("has")) return true;
			if (owner != null && path.startsWith("e.")) {   // a call on a recorded recipe: kept with it, returns the recipe
				Any c = new Any(last); c.args = a;
				owner.chain.add(c);
				return owner;
			}
			Any r = new Any(path);
			r.args = a; r.from = script; r.chain = new ArrayList<>();
			if (path.startsWith("e.")) calls.add(r);
			return r;
		}
		@Override public Scriptable construct(Context cx, Scriptable scope, Object[] a) { return new Any(path); }
	}

	static void json(StringBuilder b, Object v, int depth, Context cx) {
		if (depth > 12) { b.append("null"); return; }
		if (v == null || v == Undefined.instance || v == Scriptable.NOT_FOUND) b.append("null");
		else if (v instanceof Any) {
			Any a = (Any) v;
			b.append("{\"call\":"); quote(b, a.path);
			if (a.args != null) { b.append(",\"args\":"); list(b, Arrays.asList(a.args), depth, cx); }
			if (a.chain != null && !a.chain.isEmpty()) { b.append(",\"chain\":"); list(b, a.chain, depth, cx); }
			b.append('}');
		} else if (v instanceof Number) {
			double d = ((Number) v).doubleValue();
			b.append(d == Math.rint(d) ? String.valueOf((long) d) : String.valueOf(d));
		} else if (v instanceof Boolean) b.append(v);
		else if (v instanceof NativeArray) list(b, (NativeArray) v, depth, cx);
		else if (v instanceof BaseFunction) b.append("\"<function>\"");
		else if (v instanceof Scriptable && ((Scriptable) v).getClassName().equals("RegExp")) quote(b, String.valueOf(v));
		else if (v instanceof Scriptable) {
			Scriptable s = (Scriptable) v;
			b.append('{'); boolean first = true;
			for (Object k : s.getIds(cx)) {
				Object x = k instanceof Integer ? s.get(cx, (Integer) k, s) : s.get(cx, String.valueOf(k), s);
				if (x instanceof BaseFunction && !(x instanceof Any)) continue;
				if (!first) b.append(',');
				first = false;
				quote(b, String.valueOf(k)); b.append(':'); json(b, x, depth + 1, cx);
			}
			b.append('}');
		} else quote(b, String.valueOf(v));
	}
	static void list(StringBuilder b, List<?> l, int depth, Context cx) {
		b.append('[');
		for (int i = 0; i < l.size(); i++) { if (i > 0) b.append(','); json(b, l.get(i), depth + 1, cx); }
		b.append(']');
	}
	static void quote(StringBuilder b, String s) {
		b.append('"');
		for (char c : s.toCharArray()) {
			if (c == '"' || c == '\\') b.append('\\').append(c);
			else if (c < 32) b.append(String.format("\\u%04x", (int) c));
			else b.append(c);
		}
		b.append('"');
	}
	static void error(String file, String phase, Throwable t) {
		StringBuilder b = new StringBuilder("{\"error\":"); quote(b, file);
		b.append(",\"phase\":"); quote(b, phase); b.append(",\"message\":"); quote(b, String.valueOf(t.getMessage()).split("\n")[0]);
		System.out.println(b.append('}'));
	}

	public static void main(String[] a) throws Exception {
		Path root = Paths.get(a[0]);
		Context cx = Context.enter();
		ScriptableObject scope = cx.initStandardObjects();
		scope.put(cx, "__E", scope, new Any("e"));
		for (String n : ("Java Block Items Blocks Utils Text Component LootJS TagKey ItemStack PotionUtils LootEntry MoreJSEvents ItemEvents "
				+ "PlayerEvents EntityEvents BlockEvents LevelEvents LootJSEvents WorldgenEvents ItemFilter UUID Direction Duration KMath AABB "
				+ "CommonAddedEvents FTBQuestsEvents NetworkEvents ClientEvents JEIEvents LootType Notification Facing Painter NBT NBTIO SoundType ForgeEvents CreateEvents").split(" "))
			scope.put(cx, n, scope, new Any(n));
		cx.evaluateString(scope, Files.readString(Paths.get(a[1])), "prelude.js", 1, null);
		String phase = "";
		Map<String, Scriptable> packs = new HashMap<>();
		for (int k = 2; k < a.length; k++) {
			if (a[k].startsWith("--")) { phase = a[k].substring(2); continue; }
			script = a[k];
			// one scope per script pack (a jar, a data namespace, the pack folder), as in KubeJS: only `global` is shared
			Matcher m = PACK.matcher(a[k]);
			Scriptable own = packs.computeIfAbsent(phase + (m.find() ? m.group() : ""), n -> {
				Scriptable o = cx.newObject(scope);
				o.setPrototype(scope); o.setParentScope(null);
				return o;
			});
			try { cx.evaluateString(own, Files.readString(root.resolve(a[k])), a[k], 1, null); }
			catch (Throwable t) { error(a[k], phase, t); }
			cx.evaluateString(scope, "__loaded('" + a[k] + "')", "loaded", 1, null);
		}
		// tags first, then recipes, each callback on its own so one failure does not hide the rest
		for (String kind : new String[] {"__tags", "__recipes"}) {
			NativeArray l = (NativeArray) scope.get(cx, kind, scope);
			for (int i = 0; i < l.size(); i++) {
				Scriptable row = (Scriptable) l.get(i);
				script = String.valueOf(row.get(cx, "file", row));
				Function fn = (Function) row.get(cx, "fn", row);
				Object type = row.get(cx, "type", row);
				int from = calls.size();
				try { fn.call(cx, scope, scope, new Object[] { scope.get(cx, "__E", scope) }); }
				catch (Throwable t) { error(script, kind.substring(2), t); }
				for (Any c : calls.subList(from, calls.size())) {
					StringBuilder b = new StringBuilder("{\"file\":"); quote(b, script);
					b.append(",\"kind\":"); quote(b, kind.equals("__tags") ? "tags:" + type : "recipes");
					b.append(",\"rec\":"); json(b, c, 0, cx);
					System.out.println(b.append('}'));
				}
			}
		}
	}
}
