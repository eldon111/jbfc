package com.emathias.jbfc;

import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodVisitor;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

import static com.sun.xml.internal.ws.org.objectweb.asm.Opcodes.*;

public class Jbfc {
	public static void main(String[] args) {

		String owner = "com/emathias/jbfc/TestClass";

		ClassWriter cw = new ClassWriter(0);
		cw.visit(V1_5, ACC_PUBLIC + ACC_SUPER, owner, null, "java/lang/Object", null);

		cw.visitSource("TestClass.java", null);
		cw.visitField(ACC_PRIVATE, "data", "Ljava/util/List;", "Ljava/util/List<Ljava/lang/Byte;>;", null);
		cw.visitEnd();
		cw.visitField(ACC_PRIVATE, "pos", "I", null, null);
		cw.visitEnd();

		{
			MethodVisitor mv = cw.visitMethod(ACC_PUBLIC, "<init>", "()V", null, null);
			mv.visitCode();
			mv.visitVarInsn(ALOAD, 0);
			mv.visitMethodInsn(INVOKESPECIAL, "java/lang/Object", "<init>", "()V");

			mv.visitVarInsn(ALOAD, 0);
			mv.visitInsn(ICONST_0);
			mv.visitFieldInsn(PUTFIELD, owner, "pos", "I");

			mv.visitVarInsn(ALOAD, 0);
			mv.visitTypeInsn(NEW, "java/util/ArrayList");
			mv.visitInsn(DUP);
			mv.visitMethodInsn(INVOKESPECIAL, "java/util/ArrayList", "<init>", "()V");
			mv.visitFieldInsn(PUTFIELD, owner, "data", "Ljava/util/List;");

			mv.visitInsn(RETURN);
			mv.visitMaxs(3, 1);
			mv.visitEnd();
		}

		{
			MethodVisitor mv = cw.visitMethod(ACC_PUBLIC + ACC_STATIC, "main", "([Ljava/lang/String;)V", null, null);
			mv.visitCode();
			mv.visitTypeInsn(NEW, owner);
			mv.visitInsn(DUP);
			mv.visitMethodInsn(INVOKESPECIAL, owner, "<init>", "()V");
			mv.visitMethodInsn(INVOKEVIRTUAL, owner, "run", "()V");
			mv.visitInsn(RETURN);
			mv.visitMaxs(2, 1);
			mv.visitEnd();
		}

		{
			MethodVisitor mv = cw.visitMethod(ACC_PUBLIC, "run", "()V", null, null);
			mv.visitCode();
			mv.visitFieldInsn(GETSTATIC, "java/lang/System", "out", "Ljava/io/PrintStream;");
			mv.visitVarInsn(ALOAD, 0);
			mv.visitFieldInsn(GETFIELD, owner, "pos", "I");
			mv.visitMethodInsn(INVOKEVIRTUAL, "java/io/PrintStream", "println", "(I)V");
			mv.visitInsn(RETURN);
			mv.visitMaxs(2, 1);
			mv.visitEnd();
		}

		{
			MethodVisitor mv = cw.visitMethod(ACC_PUBLIC, "posRight", "()V", null, null);
			mv.visitCode();
			mv.visitVarInsn(ALOAD, 0);
			mv.visitInsn(DUP);
			mv.visitFieldInsn(GETFIELD, owner, "pos", "I");
			mv.visitInsn(ICONST_1);
			mv.visitInsn(IADD);
			mv.visitFieldInsn(PUTFIELD, owner, "pos", "I");
			mv.visitMaxs(3, 1);
			mv.visitEnd();
		}

		{
			MethodVisitor mv = cw.visitMethod(ACC_PUBLIC, "posLeft", "()V", null, null);
			mv.visitCode();
			mv.visitVarInsn(ALOAD, 0);
			mv.visitInsn(DUP);
			mv.visitFieldInsn(GETFIELD, owner, "pos", "I");
			mv.visitInsn(ICONST_1);
			mv.visitInsn(ISUB);
			mv.visitFieldInsn(PUTFIELD, owner, "pos", "I");
			mv.visitMaxs(3, 1);
			mv.visitEnd();
		}


		cw.visitEnd();
		byte[] bytes = cw.toByteArray();

		FileOutputStream fw;
		try {
			String path = new File(Jbfc.class.getResource("Jbfc.class").getPath()).getParentFile().getAbsolutePath();

			fw = new FileOutputStream(new File(path + "\\TestClass.class"));
			fw.write(bytes);
			fw.close();
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
}
