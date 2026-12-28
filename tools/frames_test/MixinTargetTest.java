// SPDX-License-Identifier: GPL-3.0-only
import com.SaintAlfonzo.creativeframes.FramesSwitches;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

/**
 * Every mixin of a mod jar against the jars the pack loads, as Mixin 0.8.5 will see them: other mods' mixins of a lower priority are
 * already merged. Arguments: mod jar (or its class and resource folders, joined with a colon), mixin config name, [-v], then the SRG game jar
 * and the mod jars.
 */
public class MixinTargetTest {
	static int ok, failed;
	static boolean verbose;
	static final Map<String, byte[]> BYTES = new HashMap<>();
	static final Map<String, ClassNode> NODES = new HashMap<>();
	/** Target class -> the mixins other mods put on it. */
	static final Map<String, List<Other>> OTHERS = new HashMap<>();
	static final String M = "Lorg/spongepowered/asm/mixin/", I = M + "injection/";

	record Other(String config, String mixin, int priority, ClassNode node, JsonObject refmap) {}
	record Jar(String name, Map<String, byte[]> files) {}
	record Merged(MethodNode method, int priority, String by, boolean own) {}

	static void check(String what, boolean good, String why) {
		if (good) ok++;
		else {
			failed++;
			System.out.println("FAIL " + what + ": " + why);
		}
	}

	static void read(byte[] bytes, String name, List<Jar> out) throws IOException {
		Map<String, byte[]> files = new HashMap<>();
		try (ZipInputStream in = new ZipInputStream(new ByteArrayInputStream(bytes))) {
			for (ZipEntry e; (e = in.getNextEntry()) != null; ) {
				String n = e.getName();
				if (n.endsWith(".jar")) read(in.readAllBytes(), n.substring(n.lastIndexOf('/') + 1), out);
				else if (n.endsWith(".class")) BYTES.putIfAbsent(n.substring(0, n.length() - 6), in.readAllBytes());
				else if (n.endsWith(".json") && n.indexOf('/') < 0 || n.equals("META-INF/MANIFEST.MF")) files.put(n, in.readAllBytes());
			}
		}
		out.add(new Jar(name, files));
	}

	static void folders(String[] roots, String config, List<Jar> out) throws IOException {
		Map<String, byte[]> files = new HashMap<>();
		for (String root : roots) try (Stream<Path> all = Files.walk(Path.of(root))) {
			for (Path f : (Iterable<Path>) all.filter(Files::isRegularFile)::iterator) {
				String n = Path.of(root).relativize(f).toString();
				if (n.endsWith(".class")) BYTES.put(n.substring(0, n.length() - 6), Files.readAllBytes(f));
				else if (n.equals(config)) files.put(n, Files.readAllBytes(f));
			}
		}
		out.add(new Jar("own", files));
	}

	static ClassNode node(String name) {
		return NODES.computeIfAbsent(name, n -> {
			byte[] b = BYTES.get(n);
			if (b == null) return null;
			ClassNode c = new ClassNode();
			new ClassReader(b).accept(c, ClassReader.SKIP_FRAMES);
			return c;
		});
	}

	static List<AnnotationNode> notes(List<AnnotationNode> a, List<AnnotationNode> b) {
		List<AnnotationNode> all = new ArrayList<>();
		if (a != null) all.addAll(a);
		if (b != null) all.addAll(b);
		return all;
	}

	static AnnotationNode note(List<AnnotationNode> notes, String desc) {
		return notes.stream().filter(n -> n.desc.equals(desc)).findFirst().orElse(null);
	}

	@SuppressWarnings("unchecked")
	static <T> T value(AnnotationNode n, String key, T fallback) {
		if (n == null || n.values == null) return fallback;
		for (int i = 0; i < n.values.size(); i += 2) if (n.values.get(i).equals(key)) return (T) n.values.get(i + 1);
		return fallback;
	}

	static List<?> list(Object o) {
		return o == null ? List.of() : o instanceof List<?> l ? l : List.of(o);
	}

	static List<String> targets(ClassNode mixin) {
		AnnotationNode n = note(notes(mixin.visibleAnnotations, mixin.invisibleAnnotations), M + "Mixin;");
		List<String> t = new ArrayList<>();
		for (Object o : list(value(n, "value", null))) t.add(((Type) o).getInternalName());
		for (Object o : list(value(n, "targets", null))) t.add(((String) o).replace('.', '/'));
		return t;
	}

	static int priority(ClassNode mixin, int fallback) {
		return value(note(notes(mixin.visibleAnnotations, mixin.invisibleAnnotations), M + "Mixin;"), "priority", fallback);
	}

	static List<AnnotationNode> notes(MethodNode m) {
		return notes(m.visibleAnnotations, m.invisibleAnnotations);
	}

	static boolean injector(AnnotationNode n) {
		return n.desc.startsWith(I) && !n.desc.contains("/At;") || n.desc.startsWith("Lcom/llamalad7/mixinextras/injector/");
	}

	static boolean isStatic(int access) {
		return (access & Opcodes.ACC_STATIC) != 0;
	}

	/** Superclasses first, then interfaces. */
	static List<String> parents(String c) {
		List<String> out = new ArrayList<>();
		for (String n = c; n != null; ) {
			ClassNode k = node(n);
			n = k == null ? null : k.superName;
			if (n != null) out.add(n);
		}
		return out;
	}

	/** The target's methods as they are when a mixin of this priority injects. */
	static List<Merged> methods(ClassNode target, ClassNode own, int priority) {
		List<Merged> out = new ArrayList<>();
		for (MethodNode m : target.methods) out.add(new Merged(m, Integer.MIN_VALUE, "", false));
		List<Other> all = new ArrayList<>(OTHERS.getOrDefault(target.name, List.of()));
		for (Other o : all) if (o.priority() < priority) merge(out, o.node(), o.priority(), o.config() + ":" + o.mixin(), false);
		merge(out, own, priority, "own", true);
		return out;
	}

	static void merge(List<Merged> out, ClassNode mixin, int priority, String by, boolean own) {
		for (MethodNode m : mixin.methods) {
			if (m.name.startsWith("<") || notes(m).stream().anyMatch(n -> injector(n) || n.desc.equals(M + "Shadow;"))) continue;
			if ((m.access & Opcodes.ACC_SYNTHETIC) != 0) continue;
			out.removeIf(e -> e.method().name.equals(m.name) && e.method().desc.equals(m.desc));
			out.add(new Merged(m, priority, by, own));
		}
	}

	static List<Merged> select(List<Merged> all, String selector) {
		int p = selector.indexOf('(');
		String name = p < 0 ? selector : selector.substring(0, p), desc = p < 0 ? null : selector.substring(p);
		if (name.startsWith("L") && name.contains(";")) name = name.substring(name.indexOf(';') + 1);
		boolean many = name.endsWith("*");
		String n = many ? name.substring(0, name.length() - 1) : name;
		List<Merged> hit = all.stream().filter(m -> m.method().name.equals(n) && (desc == null || m.method().desc.equals(desc))).toList();
		return many || hit.size() < 2 ? hit : hit.subList(0, 1);
	}

	static String mapped(JsonObject refmap, String mixin, String text) {
		if (refmap == null || !refmap.has("mappings")) return text;
		JsonObject c = refmap.getAsJsonObject("mappings").getAsJsonObject(mixin);
		return c != null && c.has(text) ? c.get(text).getAsString() : text;
	}

	static void others(Jar jar, String skip) {
		for (var e : jar.files().entrySet()) {
			if (e.getKey().equals(skip) || !e.getKey().endsWith(".json")) continue;
			JsonObject j;
			try {
				JsonElement el = JsonParser.parseString(new String(e.getValue(), StandardCharsets.UTF_8));
				if (!el.isJsonObject() || !(j = el.getAsJsonObject()).has("package") || !j.has("mixins") && !j.has("client") && !j.has("server")) continue;
			} catch (RuntimeException bad) {
				continue;
			}
			byte[] ref = j.has("refmap") ? jar.files().get(j.get("refmap").getAsString()) : null;
			JsonObject refmap = ref == null ? null : JsonParser.parseString(new String(ref, StandardCharsets.UTF_8)).getAsJsonObject();
			int base = j.has("mixinPriority") ? j.get("mixinPriority").getAsInt() : 1000;
			for (String side : List.of("mixins", "client", "server")) if (j.has(side)) for (JsonElement m : j.getAsJsonArray(side)) {
				ClassNode n = node((j.get("package").getAsString() + "." + m.getAsString()).replace('.', '/'));
				if (n == null) continue;
				for (String t : targets(n)) OTHERS.computeIfAbsent(mapped(refmap, n.name, t), k -> new ArrayList<>()).add(new Other(e.getKey(), m.getAsString(), priority(n, base), n, refmap));
			}
		}
	}

	static boolean client(String owner) {
		return owner.startsWith("net/minecraft/client/") || owner.startsWith("com/mojang/blaze3d/");
	}

	public static void main(String[] args) throws IOException {
		List<String> a = new ArrayList<>(Arrays.asList(args));
		verbose = a.remove("-v");
		String config = a.get(1);
		List<Jar> jars = new ArrayList<>(), mine = new ArrayList<>();
		if (a.get(0).endsWith(".jar")) read(Files.readAllBytes(Path.of(a.get(0))), "own", mine);
		else folders(a.get(0).split(":"), config, mine);
		Set<String> ownClasses = new TreeSet<>(BYTES.keySet());
		for (String f : a.subList(2, a.size())) if (!Path.of(f).getFileName().toString().startsWith("creativeFrames-")) read(Files.readAllBytes(Path.of(f)), Path.of(f).getFileName().toString(), jars);
		for (Jar j : jars) others(j, config);

		JsonObject json = JsonParser.parseString(new String(mine.get(mine.size() - 1).files().get(config), StandardCharsets.UTF_8)).getAsJsonObject();
		String pack = json.get("package").getAsString().replace('.', '/') + "/";
		Map<String, Boolean> listed = new LinkedHashMap<>();
		for (String side : List.of("mixins", "client")) for (JsonElement m : json.has(side) ? json.getAsJsonArray(side) : new JsonArray())
			check(m.getAsString(), listed.put(pack + m.getAsString().replace('.', '/'), side.equals("client")) == null, "listed twice");
		for (String c : ownClasses) if (c.startsWith(pack)) check(c.substring(pack.length()), listed.containsKey(c),
				note(notes(node(c).visibleAnnotations, node(c).invisibleAnnotations), M + "Mixin;") == null ? "a plain class in the mixin package cannot be loaded" : "compiled but not in " + config);
		for (var e : listed.entrySet()) {
			String shortName = e.getKey().substring(pack.length());
			ClassNode mixin = node(e.getKey());
			check(shortName, mixin != null, "no such class in the jar");
			check(shortName, FramesSwitches.MIXINS.containsKey(shortName.substring(shortName.lastIndexOf('/') + 1)), "no row in FramesSwitches: it never applies");
			if (mixin != null) mixin(shortName, mixin, e.getValue());
		}
		Set<String> names = new HashSet<>();
		listed.keySet().forEach(n -> names.add(n.substring(n.lastIndexOf('/') + 1)));
		for (String s : FramesSwitches.MIXINS.keySet()) check("FramesSwitches " + s, names.contains(s), "a switch for a mixin that is not listed");
		for (String c : ownClasses) if (!c.contains("/client/")) {
			String text = new String(BYTES.get(c), StandardCharsets.ISO_8859_1);
			for (String side : List.of("net/minecraft/client/", "com/mojang/blaze3d/", "creativeframes/client/")) if (text.contains(side)) System.out.println("note " + c + " names " + side + " classes");
		}
		if (config.equals("creativeframes.mixins.json")) covered(pack);
		System.out.println(failed == 0 ? "ALL " + ok + " OK" : failed + " FAILED");
	}

	/** Every copycat block class takes the eight rules from our mixins: no subclass keeps a version of its own. */
	static void covered(String pack) {
		String copycat = "com/simibubi/create/content/decoration/copycat/";
		Map<String, ClassNode> rules = new HashMap<>();
		for (String m : List.of("CopycatRulesMixin", "MultiCopycatRulesMixin", "CreateCopycatRulesMixin")) for (String t : targets(node(pack + m))) rules.put(t, node(pack + m));
		int classes = 0;
		for (String c : new TreeSet<>(BYTES.keySet())) {
			if (!c.startsWith("com/copycatsplus/") && !c.startsWith(copycat) && !c.startsWith("com/railwayteam/")) continue;
			List<String> line = new ArrayList<>(List.of(c));
			line.addAll(parents(c));
			if (!line.contains("net/minecraft/world/level/block/Block") || (node(c).access & Opcodes.ACC_ABSTRACT) != 0) continue;
			if (line.stream().noneMatch(k -> k.equals(copycat + "CopycatBlock") || node(k) != null && node(k).interfaces.stream().anyMatch(i -> i.endsWith("CopycatBlock")))) continue;
			classes++;
			if (c.endsWith("/CopycatStoneButtonBlock")) continue;   // Copycats+ has no rules there either; it converts to the framed one (CF27)
			for (String rule : List.of("getLightEmission", "getExplosionResistance", "canHarvestBlock", "canEntityDestroy", "isFlammable", "getFlammability", "getFireSpreadSpeed", "canSustainPlant")) {
				String by = line.stream().filter(k -> rules.containsKey(k) || node(k) != null && node(k).methods.stream().anyMatch(m -> m.name.equals(rule) && m.desc.contains("BlockPos"))).findFirst().orElse(null);
				check(c.substring(c.lastIndexOf('/') + 1) + " " + rule, rules.containsKey(by), "comes from " + by + ", not from the rules mixins");
			}
		}
		check("copycat block classes", classes > 40, "only " + classes + " found");
	}

	static void mixin(String name, ClassNode mixin, boolean clientSide) {
		int priority = priority(mixin, 1000);
		if (!clientSide) {
			Set<String> refs = new TreeSet<>();
			for (MethodNode m : mixin.methods) {
				for (Type t : Type.getArgumentTypes(m.desc)) if (t.getSort() == Type.OBJECT && client(t.getInternalName())) refs.add(t.getInternalName());
				for (AbstractInsnNode i : m.instructions) if (i instanceof MethodInsnNode k && client(k.owner)) refs.add(k.owner);
			}
			check(name, refs.isEmpty(), "in the common list but uses client classes " + refs);
		}
		List<String> targets = targets(mixin);
		check(name, !targets.isEmpty(), "no targets");
		for (String t : targets) {
			ClassNode target = node(t);
			String on = name + " -> " + t.substring(t.lastIndexOf('/') + 1);
			check(on, target != null, "class not in the jars");
			if (target == null) continue;
			if (!clientSide && client(t)) check(on, false, "client class in the common list");
			check(on, mixin.superName.equals("java/lang/Object") || mixin.superName.equals(target.superName) || parents(t).contains(mixin.superName), "extends " + mixin.superName + ", which is no parent of the target");
			for (FieldNode f : mixin.fields) {
				if (note(notes(f.visibleAnnotations, f.invisibleAnnotations), M + "Shadow;") == null) continue;
				FieldNode real = target.fields.stream().filter(r -> r.name.equals(f.name) && r.desc.equals(f.desc)).findFirst().orElse(null);
				check(on + " field " + f.name, real != null, "not declared there with type " + f.desc);
				if (real != null) check(on + " field " + f.name, isStatic(real.access) == isStatic(f.access), "static differs");
			}
			List<Merged> methods = methods(target, mixin, priority);
			for (MethodNode m : mixin.methods) if (!m.name.startsWith("<")) method(on, mixin, target, m, methods, priority);
		}
	}

	static void method(String on, ClassNode mixin, ClassNode target, MethodNode m, List<Merged> methods, int priority) {
		List<AnnotationNode> notes = notes(m);
		String what = on + " " + m.name;
		boolean declared = target.methods.stream().anyMatch(r -> r.name.equals(m.name) && r.desc.equals(m.desc));
		if (note(notes, M + "Shadow;") != null) {
			MethodNode real = methods.stream().filter(r -> !r.own()).map(Merged::method).filter(r -> r.name.equals(m.name) && r.desc.equals(m.desc)).findFirst().orElse(null);
			check(what, real != null, "shadowed method is not in the target: " + m.desc);
			if (real != null) check(what, isStatic(real.access) == isStatic(m.access), "shadow and target differ in static");
			return;
		}
		AnnotationNode inj = notes.stream().filter(MixinTargetTest::injector).findFirst().orElse(null);
		if (inj == null) {
			if ((m.access & Opcodes.ACC_SYNTHETIC) != 0 || m.name.startsWith("lambda$")) return;
			if (isStatic(m.access)) check(what, (m.access & Opcodes.ACC_PRIVATE) != 0, "a static method of a mixin must be private");
			boolean overwrite = note(notes, M + "Overwrite;") != null;
			check(what, declared == overwrite, declared ? "silently replaces the target's own method" : "nothing to overwrite");
			for (Other o : OTHERS.getOrDefault(target.name, List.of())) for (MethodNode r : o.node().methods)
				if (r.name.equals(m.name) && r.desc.equals(m.desc) && notes(r).stream().noneMatch(n -> injector(n) || n.desc.equals(M + "Shadow;")))
					check(what, false, "also added by " + o.config() + ":" + o.mixin() + " (priority " + o.priority() + ", own " + priority + "): only one survives");
			for (var sub : BYTES.keySet()) if (sub.startsWith("com/copycatsplus/") || sub.startsWith("com/simibubi/create/content/decoration/copycat")) {
				ClassNode k = node(sub);
				if (parents(sub).contains(target.name) && k.methods.stream().anyMatch(r -> r.name.equals(m.name) && r.desc.equals(m.desc)))
					System.out.println("note " + what + ": " + sub + " has its own");
			}
			return;
		}
		String kind = inj.desc.substring(inj.desc.lastIndexOf('/') + 1, inj.desc.length() - 1);
		Set<String> picked = new HashSet<>();
		int total = 0;
		for (Object s : list(value(inj, "method", null))) {
			List<Merged> hit = select(methods.stream().filter(x -> !x.own()).toList(), (String) s);
			boolean later = hit.isEmpty() && OTHERS.getOrDefault(target.name, List.of()).stream().anyMatch(o -> o.priority() >= priority && o.node().methods.stream().anyMatch(r -> ((String) s).startsWith(r.name)
					&& notes(r).stream().noneMatch(MixinTargetTest::injector)));
			boolean parent = hit.isEmpty() && parents(target.name).stream().map(MixinTargetTest::node).anyMatch(k -> k != null && k.methods.stream().anyMatch(r -> ((String) s).startsWith(r.name)));
			check(what, !hit.isEmpty(), kind + " finds no method " + s + (later ? " (a mixin with the same or a higher priority adds it later)" : parent ? " (only a parent class has it)" : ""));
			for (Merged h : hit) {
				picked.add(h.method().name + h.method().desc);
				total += handler(what, kind, inj, m, target, h);
			}
			if (verbose) for (Merged h : hit) if (!h.by().isEmpty()) System.out.println("info " + what + ": method comes from " + h.by() + " priority " + h.priority() + ", own " + priority);
		}
		int need = value(inj, "require", -1);
		if (!picked.isEmpty()) check(what, total >= (need < 0 ? 1 : need), kind + " has " + total + " injection points");
		for (Other o : OTHERS.getOrDefault(target.name, List.of())) for (MethodNode r : o.node().methods) for (AnnotationNode n : notes(r)) {
			boolean over = n.desc.equals(M + "Overwrite;");
			if (!over && !injector(n)) continue;
			List<String> theirs = over ? List.of(r.name + r.desc) : list(value(n, "method", null)).stream().map(s -> mapped(o.refmap(), o.node().name, (String) s)).toList();
			for (String s : theirs) {
				int p = s.indexOf('(');
				String own = s.substring(s.startsWith("L") && s.contains(";") && s.indexOf(';') < (p < 0 ? s.length() : p) ? s.indexOf(';') + 1 : 0);
				if (picked.stream().noneMatch(x -> own.contains("(") ? x.equals(own) : x.startsWith(own + "("))) continue;
				String text = what + " " + picked + ": also " + n.desc.substring(n.desc.lastIndexOf('/') + 1, n.desc.length() - 1) + " by " + o.config() + ":" + o.mixin() + " (priority " + o.priority() + ", own " + priority + ")";
				boolean clash = over && o.priority() > priority || kind.equals("Redirect") && n.desc.equals(inj.desc)
						&& atTargets(n, o).stream().anyMatch(atTargets(inj, null)::contains);
				if (clash) check(what, false, text);
				else if (verbose) System.out.println("info " + text);
			}
		}
	}

	static List<String> atTargets(AnnotationNode inj, Other o) {
		List<String> out = new ArrayList<>();
		for (Object at : list(value(inj, "at", null))) {
			String t = value((AnnotationNode) at, "target", "");
			out.add(o == null ? t : mapped(o.refmap(), o.node().name, t));
		}
		return out;
	}

	/** Checks the handler against one picked method; gives the number of injection points. */
	static int handler(String what, String kind, AnnotationNode inj, MethodNode m, ClassNode target, Merged h) {
		MethodNode t = h.method();
		Type[] args = Type.getArgumentTypes(m.desc), of = Type.getArgumentTypes(t.desc);
		Type back = Type.getReturnType(m.desc), ofBack = Type.getReturnType(t.desc);
		boolean same = isStatic(m.access) == isStatic(t.access);
		check(what, kind.equals("Inject") ? same : same || !isStatic(t.access), "static of handler and " + t.name + " differ");
		int points = 0;
		for (Object o : list(value(inj, "at", null))) {
			AnnotationNode at = (AnnotationNode) o;
			String where = value(at, "value", ""), goal = value(at, "target", "");
			if (where.equals("INVOKE")) {
				int hits = 0;
				for (AbstractInsnNode i : t.instructions) if (i instanceof MethodInsnNode k && goal.equals("L" + k.owner + ";" + k.name + k.desc)) {
					hits++;
					if (kind.equals("ModifyArg")) {
						Type[] given = Type.getArgumentTypes(k.desc);
						int arg = value(inj, "index", -1);
						check(what, arg >= 0 && arg < given.length && args.length == 1 && args[0].equals(given[arg]) && back.equals(given[arg]), "handler " + m.desc + " does not fit argument " + arg + " of " + goal);
					}
					if (!kind.equals("Redirect")) continue;
					List<Type> want = new ArrayList<>();
					if (k.getOpcode() != Opcodes.INVOKESTATIC) want.add(Type.getObjectType(k.owner));
					want.addAll(List.of(Type.getArgumentTypes(k.desc)));
					check(what, args.length >= want.size() && List.of(args).subList(0, want.size()).equals(want) && back.equals(Type.getReturnType(k.desc)), "handler " + m.desc + " does not fit the call " + goal);
					List<Type> extra = List.of(args).subList(Math.min(args.length, want.size()), args.length);
					check(what, extra.size() <= of.length && List.of(of).subList(0, extra.size()).equals(extra), "extra handler arguments " + extra);
				}
				if (hits == 0) {
					Map<String, Integer> near = new TreeMap<>();
					String n = goal.substring(goal.indexOf(';') + 1, Math.max(goal.indexOf(';') + 1, goal.indexOf('(')));
					for (AbstractInsnNode i : t.instructions) if (i instanceof MethodInsnNode k && k.name.equals(n)) near.merge(k.owner + "." + k.name + k.desc, 1, Integer::sum);
					check(what, false, "call " + goal + " does not occur in " + t.name + ", there is " + near);
				}
				if (verbose) System.out.println("info " + what + ": " + hits + " x " + goal.substring(goal.lastIndexOf('/') + 1) + " in " + t.name);
				points += hits;
			} else if (Set.of("HEAD", "TAIL", "RETURN").contains(where)) {
				check(what, !t.name.equals("<init>") || !where.equals("HEAD"), "HEAD in a constructor");
				check(what, (t.access & Opcodes.ACC_ABSTRACT) == 0, t.name + " is abstract");
				points++;
			} else check(what, false, "injection point " + where + " is not known to this test");
		}
		if (kind.equals("Inject")) {
			boolean empty = args.length == 1;
			String ci = "Lorg/spongepowered/asm/mixin/injection/callback/CallbackInfo" + (ofBack.equals(Type.VOID_TYPE) ? ";" : "Returnable;");
			int at = empty ? 0 : of.length;
			check(what, args.length > at && args[at].getDescriptor().equals(ci), "wants " + ci + " after " + at + " arguments, has " + m.desc);
			check(what, empty || args.length > of.length && Arrays.equals(Arrays.copyOf(args, of.length), of), "arguments " + m.desc + " against " + t.desc);
			check(what, back.equals(Type.VOID_TYPE), "handler must be void");
		} else if (kind.equals("ModifyVariable")) {
			boolean only = value(inj, "argsOnly", false);
			long fit = Arrays.stream(of).filter(back::equals).count();
			check(what, args.length > 0 && args[0].equals(back), "handler must take and give the same type");
			check(what, !only || fit == 1 || value(inj, "ordinal", -1) >= 0 && fit > 0 || value(inj, "index", -1) >= 0, fit + " arguments of type " + back);
		} else check(what, kind.equals("Redirect") || kind.equals("ModifyArg"), "injector " + kind + " is not known to this test");
		return points;
	}
}
