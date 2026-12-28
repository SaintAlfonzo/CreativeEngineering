// SPDX-License-Identifier: GPL-3.0-only
import java.util.zip.*; import java.io.*; import java.util.*;
import org.objectweb.asm.*;
/** Copies jars into one (argument 0) with classes, fields and constructors made public, as Forge's access transformers would. */
public class Pub {
	static int pub(int a){ return (a & ~(Opcodes.ACC_PRIVATE|Opcodes.ACC_PROTECTED)) | Opcodes.ACC_PUBLIC; }
	public static void main(String[] args) throws Exception {
		var out = new ZipOutputStream(new FileOutputStream(args[0]));
		var seen = new HashSet<String>();
		for (int i = 1; i < args.length; i++) {
			var z = new ZipFile(args[i]);
			for (var e : Collections.list(z.entries())) {
				if (e.isDirectory() || e.getName().startsWith("META-INF/") && (e.getName().endsWith(".SF")||e.getName().endsWith(".RSA")||e.getName().endsWith("MANIFEST.MF")) || !seen.add(e.getName())) continue;
				byte[] b = z.getInputStream(e).readAllBytes();
				if (e.getName().endsWith(".class")) {
					var w = new ClassWriter(0);
					new ClassReader(b).accept(new ClassVisitor(Opcodes.ASM9, w) {
						public void visit(int v,int a,String n,String s,String sup,String[] in){super.visit(v,pub(a),n,s,sup,in);}
						public void visitInnerClass(String n,String o,String in,int a){super.visitInnerClass(n,o,in,pub(a));}
						public FieldVisitor visitField(int a,String n,String d,String s,Object v){return super.visitField(pub(a),n,d,s,v);}
						public MethodVisitor visitMethod(int a,String n,String d,String s,String[] ex){return super.visitMethod(n.equals("<init>")?pub(a):a,n,d,s,ex);}
					},0);
					b = w.toByteArray();
				}
				out.putNextEntry(new ZipEntry(e.getName())); out.write(b); out.closeEntry();
			}
		}
		out.close();
	}
}
