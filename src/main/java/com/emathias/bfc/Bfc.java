package com.emathias.bfc;

import com.sun.xml.internal.ws.org.objectweb.asm.ClassWriter;

import static com.sun.xml.internal.ws.org.objectweb.asm.Opcodes.*;

public class Bfc {
	public static void main(String[] args) {
		ClassWriter cw = new ClassWriter(0);
		cw.visit(V1_5, ACC_PUBLIC, "com/emathias/bfc/TestClass", null, "java/lang/Object", null);
		cw.visitMethod(ACC_PUBLIC + ACC_STATIC, "main", "([Ljava/lang/String;)V", null, null);
	}
}
