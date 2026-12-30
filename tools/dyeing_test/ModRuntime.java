// SPDX-License-Identifier: GPL-3.0-only
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.commons.ClassRemapper;
import org.objectweb.asm.commons.Remapper;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.FrameNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.TypeInsnNode;
import org.objectweb.asm.tree.VarInsnNode;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Runs a test on the Forge patched game classes with the pack's real mod jars, without a game: a class loader that
 * renames the jars' SRG members to the names of the mapped Forge jar and puts the listed mixins into their targets.
 * Handles what those mixins use: {@code @Inject} at HEAD, RETURN and TAIL, {@code @Redirect} of a method call,
 * {@code @Accessor} setters, added interfaces, fields and methods. An injection that finds no place stops the run.
 *
 * <p>Arguments: the srg to official tsrg file, the class path, the comma separated mixin classes, the test's main class.
 */
public final class ModRuntime extends URLClassLoader {

	private static final Pattern SRG = Pattern.compile("[mf]_\\d+_");

	private final Map<String, String> names = new HashMap<>();
	private final Map<String, List<ClassNode>> mixins = new HashMap<>();
	private int hooks;

	private final Remapper remapper = new Remapper() {
		@Override
		public String mapMethodName(String owner, String name, String descriptor) {
			return names.getOrDefault(name, name);
		}

		@Override
		public String mapInvokeDynamicMethodName(String name, String descriptor) {
			return names.getOrDefault(name, name);
		}

		@Override
		public String mapFieldName(String owner, String name, String descriptor) {
			return names.getOrDefault(name, name);
		}
	};

	private ModRuntime(Path tsrg, URL[] path, String[] mixinClasses) throws IOException {
		super(path, ClassLoader.getPlatformClassLoader());
		for (String line : Files.readAllLines(tsrg)) {
			if (!line.startsWith("\t") || line.startsWith("\t\t")) continue;
			String[] part = line.trim().split(" ");
			if (SRG.matcher(part[0]).matches()) names.put(part[0], part[part.length - 1]);
		}
		for (String name : mixinClasses) {
			if (name.isEmpty()) continue;
			ClassNode node = read(name.replace('.', '/'));
			for (AnnotationNode a : all(node.visibleAnnotations, node.invisibleAnnotations)) {
				if (!a.desc.endsWith("/Mixin;")) continue;
				for (String key : new String[]{"value", "targets"}) {
					if (!(value(a, key) instanceof List<?> targets)) continue;
					for (Object t : targets) {
						String target = t instanceof Type type ? type.getInternalName() : t.toString().replace('.', '/');
						mixins.computeIfAbsent(target, k -> new ArrayList<>()).add(node);
					}
				}
			}
		}
	}

	private ClassNode read(String internal) throws IOException {
		try (InputStream in = getResourceAsStream(internal + ".class")) {
			if (in == null) throw new IOException("no class " + internal);
			ClassNode node = new ClassNode();
			new ClassReader(in).accept(new ClassRemapper(node, remapper), 0);
			return node;
		}
	}

	@Override
	protected Class<?> findClass(String name) throws ClassNotFoundException {
		String internal = name.replace('.', '/');
		try (InputStream in = getResourceAsStream(internal + ".class")) {
			if (in == null) throw new ClassNotFoundException(name);
			byte[] code = in.readAllBytes();
			List<ClassNode> into = mixins.get(internal);
			if (into != null) {
				ClassNode target = read(internal);
				for (ClassNode mixin : into) weave(target, mixin);
				// as Mixin does: the old frames may leave out what a method no longer needs at its end, a hook there needs it
				ClassWriter out = new ClassWriter(ClassWriter.COMPUTE_FRAMES) {
					@Override
					protected String getCommonSuperClass(String a, String b) {
						return common(a, b);
					}
				};
				target.accept(out);
				code = out.toByteArray();
			} else {
				ClassWriter out = new ClassWriter(0);
				new ClassReader(code).accept(new ClassRemapper(new Named(out, internal), remapper), 0);
				code = out.toByteArray();
			}
			int dot = name.lastIndexOf('.');
			if (dot > 0 && getDefinedPackage(name.substring(0, dot)) == null) definePackage(name.substring(0, dot), null, null, null, null, null, null, null);
			return defineClass(name, code, 0, code.length);
		} catch (IOException e) {
			throw new ClassNotFoundException(name, e);
		}
	}

	/** The nearest class both extend, read from the class files: loading them here would be too early. */
	private String common(String a, String b) {
		List<String> above = new ArrayList<>();
		for (String c = a; c != null; c = parent(c)) above.add(c);
		for (String c = b; c != null; c = parent(c)) if (above.contains(c)) return c;
		return "java/lang/Object";
	}

	private String parent(String internal) {
		try (InputStream in = getResourceAsStream(internal + ".class")) {
			if (in == null) return null;
			ClassReader r = new ClassReader(in);
			return (r.getAccess() & Opcodes.ACC_INTERFACE) != 0 ? "java/lang/Object" : r.getSuperName();
		} catch (IOException e) {
			return null;
		}
	}

	/** Names in strings, for reflection: renamed here, so Forge's own look-up of them has nothing left to do. */
	private final class Named extends ClassVisitor {
		private final boolean helper, supplementaries, packets;
		private final java.util.Set<String> seen = new java.util.HashSet<>();

		Named(ClassVisitor out, String internal) {
			super(Opcodes.ASM9, out);
			helper = internal.equals("net/minecraftforge/fml/util/ObfuscationReflectionHelper");
			supplementaries = internal.equals("net/mehvahdjukaar/supplementaries/forge/SuppPlatformStuffImpl");
			packets = internal.equals("io/github/lightman314/lightmanscurrency/network/packet/ServerToClientPacket");
		}

		/** Forge writes the name of its type into every capability token. */
		@Override
		public void visit(int version, int access, String name, String signature, String superName, String[] interfaces) {
			super.visit(version, access, name, signature, superName, interfaces);
			if (!"net/minecraftforge/common/capabilities/CapabilityToken".equals(superName) || signature == null) return;
			String type = signature.replaceFirst("^[^<]*<L", "").replaceFirst("[<;].*$", "");
			MethodVisitor m = super.visitMethod(Opcodes.ACC_PUBLIC, "getType", "()Ljava/lang/String;", null, null);
			m.visitCode();
			m.visitLdcInsn(type);
			m.visitInsn(Opcodes.ARETURN);
			m.visitMaxs(1, 1);
			m.visitEnd();
		}

		@Override
		public MethodVisitor visitMethod(int access, String name, String desc, String signature, String[] exceptions) {
			// a jar with both m_1_ and a leftover "useOn": in the game two methods, here the same name
			if (!seen.add(name + desc)) return null;
			if (name.equals("getType") && desc.equals("()Ljava/lang/String;")) access &= ~Opcodes.ACC_FINAL;
			MethodVisitor out = super.visitMethod(access, name, desc, signature, exceptions);
			if (helper && name.equals("remapName")) {
				out.visitCode();
				out.visitVarInsn(Opcodes.ALOAD, 1);
				out.visitInsn(Opcodes.ARETURN);
				out.visitMaxs(1, 2);
				out.visitEnd();
				return null;
			}
			if (packets && name.equals("sendToTargets")) {
				// nobody is connected
				out.visitCode();
				out.visitInsn(Opcodes.RETURN);
				out.visitMaxs(0, 2);
				out.visitEnd();
				return null;
			}
			if (supplementaries && name.equals("getUnoxidised")) {
				// asks the block through a made up player, which needs a server; its caller does not use the answer
				out.visitCode();
				out.visitInsn(Opcodes.ACONST_NULL);
				out.visitInsn(Opcodes.ARETURN);
				out.visitMaxs(1, 3);
				out.visitEnd();
				return null;
			}
			return new MethodVisitor(Opcodes.ASM9, out) {
				@Override
				public void visitLdcInsn(Object value) {
					super.visitLdcInsn(value instanceof String s ? names.getOrDefault(s, s) : value);
				}
			};
		}
	}

	// ── a small part of Mixin ──

	private void weave(ClassNode target, ClassNode mixin) {
		Remapper own = new Remapper() {
			@Override
			public String map(String internalName) {
				return internalName.equals(mixin.name) ? target.name : internalName;
			}
		};
		ClassNode moved = new ClassNode();
		mixin.accept(new ClassRemapper(moved, own));
		for (String i : moved.interfaces) if (!target.interfaces.contains(i)) target.interfaces.add(i);
		for (FieldNode f : moved.fields) {
			if (annotation(f.visibleAnnotations, f.invisibleAnnotations, "Shadow") == null) target.fields.add(f);
		}
		boolean iface = (mixin.access & Opcodes.ACC_INTERFACE) != 0;
		if (iface) target.interfaces.add(mixin.name);
		for (MethodNode m : moved.methods) {
			if (m.name.equals("<init>")) continue;
			if (m.name.equals("<clinit>")) {
				MethodNode old = target.methods.stream().filter(x -> x.name.equals("<clinit>")).findFirst().orElse(null);
				if (old == null) {
					target.methods.add(m);
				} else {
					m.name = "hook$clinit" + hooks++;
					target.methods.add(m);
					old.instructions.insert(new MethodInsnNode(Opcodes.INVOKESTATIC, target.name, m.name, "()V", (target.access & Opcodes.ACC_INTERFACE) != 0));
				}
				continue;
			}
			AnnotationNode accessor = annotation(m.visibleAnnotations, m.invisibleAnnotations, "Accessor");
			if (accessor != null) {
				accessor(target, m, names.getOrDefault(String.valueOf(value(accessor, "value")), String.valueOf(value(accessor, "value"))));
				continue;
			}
			if (annotation(m.visibleAnnotations, m.invisibleAnnotations, "Shadow") != null || iface) continue;
			target.methods.add(m);
			AnnotationNode inject = annotation(m.visibleAnnotations, m.invisibleAnnotations, "Inject");
			AnnotationNode redirect = annotation(m.visibleAnnotations, m.invisibleAnnotations, "Redirect");
			if (inject == null && redirect == null) continue;
			AnnotationNode by = inject != null ? inject : redirect;
			int done = 0;
			for (Object where : (List<?>) value(by, "method")) {
				String wanted = where.toString().replace("*", "");
				String name = wanted.contains("(") ? wanted.substring(0, wanted.indexOf('(')) : wanted;
				String desc = wanted.contains("(") ? wanted.substring(wanted.indexOf('(')) : null;
				String mapped = names.getOrDefault(name, name);
				for (MethodNode t : List.copyOf(target.methods)) {
					if (t == m || !t.name.equals(mapped) || desc != null && !t.desc.equals(desc)) continue;
					done += inject != null ? inject(target, t, m, inject) : redirect(target, t, m, (AnnotationNode) value(redirect, "at"));
				}
			}
			if (done == 0) throw new IllegalStateException(mixin.name + "." + m.name + " finds no place in " + target.name);
			System.out.println("mixin " + mixin.name.substring(mixin.name.lastIndexOf('/') + 1) + "." + m.name + " -> "
					+ target.name.substring(target.name.lastIndexOf('/') + 1) + " x" + done);
		}
	}

	private static void accessor(ClassNode target, MethodNode m, String field) {
		FieldNode f = target.fields.stream().filter(x -> x.name.equals(field)).findFirst().orElseThrow();
		Type[] args = Type.getArgumentTypes(m.desc);
		m.access &= ~Opcodes.ACC_ABSTRACT;
		m.instructions.clear();
		m.instructions.add(new VarInsnNode(Opcodes.ALOAD, 0));
		if (args.length == 0) {
			m.instructions.add(new org.objectweb.asm.tree.FieldInsnNode(Opcodes.GETFIELD, target.name, f.name, f.desc));
			m.instructions.add(new InsnNode(Type.getType(f.desc).getOpcode(Opcodes.IRETURN)));
		} else {
			f.access &= ~Opcodes.ACC_FINAL;
			m.instructions.add(new VarInsnNode(args[0].getOpcode(Opcodes.ILOAD), 1));
			m.instructions.add(new org.objectweb.asm.tree.FieldInsnNode(Opcodes.PUTFIELD, target.name, f.name, f.desc));
			m.instructions.add(new InsnNode(Opcodes.RETURN));
		}
		target.methods.add(m);
	}

	private static final String INFO = "org/spongepowered/asm/mixin/injection/callback/CallbackInfo";

	private int inject(ClassNode target, MethodNode t, MethodNode handler, AnnotationNode inject) {
		int done = 0;
		for (Object a : (List<?>) value(inject, "at")) {
			String at = value((AnnotationNode) a, "value").toString();
			boolean head = at.equals("HEAD");
			if (!head && !at.equals("RETURN") && !at.equals("TAIL")) throw new IllegalStateException("not handled: at " + at);
			List<AbstractInsnNode> places = new ArrayList<>();
			if (head) {
				places.add(null);
			} else {
				for (AbstractInsnNode i : t.instructions) {
					if (i.getOpcode() >= Opcodes.IRETURN && i.getOpcode() <= Opcodes.RETURN) {
						if (at.equals("TAIL")) places.clear();
						places.add(i);
					}
				}
			}
			for (AbstractInsnNode place : places) {
				InsnList code = call(target, t, handler, head);
				if (head) t.instructions.insert(code);
				else t.instructions.insertBefore(place, code);
				done++;
			}
		}
		return done;
	}

	/** The call of a handler through a bridge method, so the target needs no new locals; the bridge answers "cancelled". */
	private InsnList call(ClassNode target, MethodNode t, MethodNode handler, boolean head) {
		Type back = Type.getReturnType(t.desc);
		boolean value = back != Type.VOID_TYPE;
		boolean fixed = (t.access & Opcodes.ACC_STATIC) != 0;
		String info = value ? INFO + "Returnable" : INFO;
		Type[] args = Type.getArgumentTypes(t.desc);
		Type[] wanted = Type.getArgumentTypes(handler.desc);
		int passed = 0;
		while (passed < wanted.length && !wanted[passed].getInternalName().startsWith(INFO)) passed++;

		// the bridge: (args[, value]) -> the callback info
		List<Type> takes = new ArrayList<>(List.of(args));
		if (value && !head) takes.add(back);
		MethodNode bridge = new MethodNode((fixed ? Opcodes.ACC_STATIC : 0) | Opcodes.ACC_PRIVATE | Opcodes.ACC_SYNTHETIC, "hook$" + hooks++,
				Type.getMethodDescriptor(Type.getObjectType(info), takes.toArray(new Type[0])), null, null);
		int first = fixed ? 0 : 1, free = first;
		for (Type x : takes) free += x.getSize();
		InsnList b = bridge.instructions;
		b.add(new TypeInsnNode(Opcodes.NEW, info));
		b.add(new InsnNode(Opcodes.DUP));
		b.add(new LdcInsnNode(t.name));
		b.add(new InsnNode(Opcodes.ICONST_1));
		if (value && !head) {
			b.add(new VarInsnNode(back.getOpcode(Opcodes.ILOAD), free - back.getSize()));
			String d = back.getSort() >= Type.ARRAY ? "Ljava/lang/Object;" : back.getDescriptor();
			b.add(new MethodInsnNode(Opcodes.INVOKESPECIAL, info, "<init>", "(Ljava/lang/String;Z" + d + ")V"));
		} else {
			b.add(new MethodInsnNode(Opcodes.INVOKESPECIAL, info, "<init>", "(Ljava/lang/String;Z)V"));
		}
		b.add(new VarInsnNode(Opcodes.ASTORE, free));
		if (!fixed) b.add(new VarInsnNode(Opcodes.ALOAD, 0));
		int slot = first;
		for (int i = 0; i < passed; i++) {
			b.add(new VarInsnNode(args[i].getOpcode(Opcodes.ILOAD), slot));
			slot += args[i].getSize();
		}
		b.add(new VarInsnNode(Opcodes.ALOAD, free));
		boolean fixedHandler = (handler.access & Opcodes.ACC_STATIC) != 0;
		b.add(new MethodInsnNode(fixedHandler ? Opcodes.INVOKESTATIC : Opcodes.INVOKESPECIAL, target.name, handler.name, handler.desc, false));
		b.add(new VarInsnNode(Opcodes.ALOAD, free));
		b.add(new InsnNode(Opcodes.ARETURN));
		target.methods.add(bridge);

		InsnList out = new InsnList();
		int kept = t.maxLocals;
		if (value && !head) {
			t.maxLocals += back.getSize();
			out.add(new VarInsnNode(back.getOpcode(Opcodes.ISTORE), kept));
		}
		if (!fixed) out.add(new VarInsnNode(Opcodes.ALOAD, 0));
		slot = first;
		for (Type x : args) {
			out.add(new VarInsnNode(x.getOpcode(Opcodes.ILOAD), slot));
			slot += x.getSize();
		}
		if (value && !head) out.add(new VarInsnNode(back.getOpcode(Opcodes.ILOAD), kept));
		out.add(new MethodInsnNode(fixed ? Opcodes.INVOKESTATIC : Opcodes.INVOKESPECIAL, target.name, bridge.name, bridge.desc, false));
		if (!head) {
			// the info holds the value, the handler's own when it set one
			if (value) answer(out, info, back);
			else out.add(new InsnNode(Opcodes.POP));
			return out;
		}
		LabelNode on = new LabelNode();
		if (!value) {
			out.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL, info, "isCancelled", "()Z", false));
			out.add(new JumpInsnNode(Opcodes.IFEQ, on));
			out.add(new InsnNode(Opcodes.RETURN));
			out.add(on);
			out.add(new FrameNode(Opcodes.F_SAME, 0, null, 0, null));
		} else {
			out.add(new InsnNode(Opcodes.DUP));
			out.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL, info, "isCancelled", "()Z", false));
			out.add(new JumpInsnNode(Opcodes.IFEQ, on));
			answer(out, info, back);
			out.add(new InsnNode(back.getOpcode(Opcodes.IRETURN)));
			out.add(on);
			out.add(new FrameNode(Opcodes.F_SAME1, 0, null, 1, new Object[]{info}));
			out.add(new InsnNode(Opcodes.POP));
		}
		return out;
	}

	private static void answer(InsnList out, String info, Type back) {
		if (back.getSort() >= Type.ARRAY) {
			out.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL, info, "getReturnValue", "()Ljava/lang/Object;", false));
			out.add(new TypeInsnNode(Opcodes.CHECKCAST, back.getInternalName()));
		} else {
			out.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL, info, "getReturnValue" + back.getDescriptor(), "()" + back.getDescriptor(), false));
		}
	}

	private int redirect(ClassNode target, MethodNode t, MethodNode handler, AnnotationNode at) {
		if (!"INVOKE".equals(value(at, "value"))) throw new IllegalStateException("not handled: redirect at " + value(at, "value"));
		String wanted = value(at, "target").toString();
		// a target without an owner, for a mixin on several classes that call their own method: the class woven into
		boolean anyOwner = wanted.indexOf(';') > wanted.indexOf('(');
		String owner = anyOwner ? target.name : wanted.substring(1, wanted.indexOf(';'));
		String name = wanted.substring(anyOwner ? 0 : wanted.indexOf(';') + 1, wanted.indexOf('('));
		String desc = wanted.substring(wanted.indexOf('('));
		name = names.getOrDefault(name, name);
		int only = value(at, "ordinal") instanceof Integer n ? n : -1, seen = 0;
		int done = 0;
		for (AbstractInsnNode i : t.instructions.toArray()) {
			if (!(i instanceof MethodInsnNode call) || !call.owner.equals(owner) || !call.name.equals(name) || !call.desc.equals(desc)) continue;
			if (only >= 0 && seen++ != only) continue;
			if ((handler.access & Opcodes.ACC_STATIC) == 0) {
				// "this" comes last on the stack, so a static bridge puts it first
				Type[] args = Type.getArgumentTypes(handler.desc);
				List<Type> takes = new ArrayList<>(List.of(args));
				takes.add(Type.getObjectType(target.name));
				Type back = Type.getReturnType(handler.desc);
				MethodNode bridge = new MethodNode(Opcodes.ACC_STATIC | Opcodes.ACC_PRIVATE | Opcodes.ACC_SYNTHETIC, "hook$" + hooks++,
						Type.getMethodDescriptor(back, takes.toArray(new Type[0])), null, null);
				int slot = 0;
				for (Type x : args) slot += x.getSize();
				bridge.instructions.add(new VarInsnNode(Opcodes.ALOAD, slot));
				slot = 0;
				for (Type x : args) {
					bridge.instructions.add(new VarInsnNode(x.getOpcode(Opcodes.ILOAD), slot));
					slot += x.getSize();
				}
				bridge.instructions.add(new MethodInsnNode(Opcodes.INVOKESPECIAL, target.name, handler.name, handler.desc, false));
				bridge.instructions.add(new InsnNode(back.getOpcode(Opcodes.IRETURN)));
				target.methods.add(bridge);
				t.instructions.insertBefore(call, new VarInsnNode(Opcodes.ALOAD, 0));
				t.instructions.set(call, new MethodInsnNode(Opcodes.INVOKESTATIC, target.name, bridge.name, bridge.desc, false));
			} else {
				t.instructions.set(call, new MethodInsnNode(Opcodes.INVOKESTATIC, target.name, handler.name, handler.desc, false));
			}
			done++;
		}
		return done;
	}

	private static List<AnnotationNode> all(List<AnnotationNode> a, List<AnnotationNode> b) {
		List<AnnotationNode> out = new ArrayList<>();
		if (a != null) out.addAll(a);
		if (b != null) out.addAll(b);
		return out;
	}

	private static AnnotationNode annotation(List<AnnotationNode> a, List<AnnotationNode> b, String name) {
		return all(a, b).stream().filter(x -> x.desc.endsWith("/" + name + ";")).findFirst().orElse(null);
	}

	private static Object value(AnnotationNode a, String key) {
		if (a.values != null) {
			for (int i = 0; i < a.values.size(); i += 2) if (a.values.get(i).equals(key)) return a.values.get(i + 1);
		}
		return null;
	}

	public static void main(String[] args) throws Throwable {
		List<URL> path = new ArrayList<>();
		for (String p : args[1].split(File.pathSeparator)) path.add(new File(p).toURI().toURL());
		ModRuntime loader = new ModRuntime(Path.of(args[0]), path.toArray(new URL[0]), args[2].split(","));
		Thread.currentThread().setContextClassLoader(loader);
		try {
			loader.loadClass(args[3]).getMethod("main", String[].class).invoke(null, (Object) java.util.Arrays.copyOfRange(args, 4, args.length));
		} catch (java.lang.reflect.InvocationTargetException e) {
			throw e.getCause();
		}
	}
}
