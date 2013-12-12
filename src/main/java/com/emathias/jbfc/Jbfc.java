package com.emathias.jbfc;

import org.apache.commons.lang3.StringUtils;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Label;
import org.objectweb.asm.MethodVisitor;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Scanner;
import java.util.Stack;

import static org.objectweb.asm.Opcodes.*;

public class Jbfc {

	private ClassWriter cw;
	private Stack<Label> labelStack = new Stack<Label>();
	private String className = "BF" + System.currentTimeMillis();
	private final String owner;
	private final char[] input;

	public static void main(String[] args) {
		Jbfc jbfc = new Jbfc(args);
		//				Jbfc jbfc = new Jbfc("-c=Test",
		//						">>>+[[-]>>[-]++>+>+++++++[<++++>>++<-]++>>+>+>+++++[>++>++++++<<-]+>>>,<++[[>[\n" +
		//						"->>]<[>>]<<-]<[<]<+>>[>]>[<+>-[[<+>-]>]<[[[-]<]++<-[<+++++++++>[<->-]>>]>>]]<<\n" +
		//						"]<]<[[<]>[[>]>>[>>]+[<<]<[<]<+>>-]>[>]+[->>]<<<<[[<<]<[<]+<<[+>+<<-[>-->+<<-[>\n" +
		//						"+<[>>+<<-]]]>[<+>-]<]++>>-->[>]>>[>>]]<<[>>+<[[<]<]>[[<<]<[<]+[-<+>>-[<<+>++>-\n" +
		//						"[<->[<<+>>-]]]<[>+<-]>]>[>]>]>[>>]>>]<<[>>+>>+>>]<<[->>>>>>>>]<<[>.>>>>>>>]<<[\n" +
		//						">->>>>>]<<[>,>>>]<<[>+>]<<[+<<]<]");
		jbfc.compile();
	}

	/*
	 * ArrayList<Byte> data;
	 * int pos;
	 */

	public Jbfc(String... args) {
		String input = "";
		for (String arg : args) {
			if (arg.matches("-c=[^\\s]*")) {
				className = arg.split("=")[1].replaceAll("\\.", "/");
			} else {
				File file = new File(arg);
				if (file.exists()) {
					input = readInputFile(file);
				} else {
					input = StringUtils.join(arg.split("[^<>+\\-\\[\\].,]+"));
				}
			}
		}

		System.out.println("Compiling: " + input);
		this.owner = className;
		this.input = input.toCharArray();
	}

	public String readInputFile(File file) {
		String retVal = "";
		try {
			Scanner scanner = new Scanner(file);
			while (scanner.hasNextLine()) {
				retVal += scanner.nextLine();
			}
		} catch (FileNotFoundException e) {
			e.printStackTrace();
		}
		return retVal;
	}

	//	public Jbfc(String input) {
	//		this.owner = "com/emathias/jbfc/" + className;
	//		this.input = input.toCharArray();
	//	}

	private void compile() {
		init();

		MethodVisitor mv = cw.visitMethod(ACC_PUBLIC, "run", "()V", null, null);
		mv.visitCode();

		for (char c : input) {
			switch (c) {
				case '<':
					mv.visitVarInsn(ALOAD, 0);
					mv.visitMethodInsn(INVOKEVIRTUAL, owner, "left", "()V");
					break;
				case '>':
					mv.visitVarInsn(ALOAD, 0);
					mv.visitMethodInsn(INVOKEVIRTUAL, owner, "right", "()V");
					break;
				case '+':
					mv.visitVarInsn(ALOAD, 0);
					mv.visitMethodInsn(INVOKEVIRTUAL, owner, "add", "()V");
					break;
				case '-':
					mv.visitVarInsn(ALOAD, 0);
					mv.visitMethodInsn(INVOKEVIRTUAL, owner, "sub", "()V");
					break;
				case '[':
					Label begin = new Label();
					Label end = new Label();
					labelStack.push(end);
					labelStack.push(begin);
					labelStack.push(begin);
					labelStack.push(end);
					begin(mv);
					break;
				case ']':
					end(mv);
					break;
				case '.':
					mv.visitVarInsn(ALOAD, 0);
					mv.visitMethodInsn(INVOKEVIRTUAL, owner, "print", "()V");
					break;
				case ',':
					mv.visitVarInsn(ALOAD, 0);
					mv.visitMethodInsn(INVOKEVIRTUAL, owner, "read", "()V");
					break;
				default: break;
			}
		}

		mv.visitInsn(RETURN);
		mv.visitMaxs(6, 6);
		mv.visitEnd();

		finish();
	}

	private void init() {
		cw = new ClassWriter(0);
		cw.visit(V1_5, ACC_PUBLIC + ACC_SUPER, owner, null, "java/lang/Object", null);

		// declare data variables
		cw.visitField(ACC_PRIVATE, "data", "[B", null, null);
		cw.visitEnd();
		cw.visitField(ACC_PRIVATE, "input", "Ljava/nio/ByteBuffer;", null, null);
		cw.visitEnd();
		cw.visitField(ACC_PRIVATE, "pos", "I", null, null);
		cw.visitEnd();

		// constuctor, initialize data variables
		{
			MethodVisitor mv = cw.visitMethod(ACC_PUBLIC, "<init>", "(Ljava/lang/String;)V", null, null);
			mv.visitCode();

			Label l0 = new Label();
			Label l1 = new Label();
			Label l2 = new Label();
			mv.visitTryCatchBlock(l0, l1, l2, "java/io/UnsupportedEncodingException");

			mv.visitVarInsn(ALOAD, 0);
			mv.visitMethodInsn(INVOKESPECIAL, "java/lang/Object", "<init>", "()V");

			mv.visitVarInsn(ALOAD, 0);
			mv.visitInsn(ICONST_0);
			mv.visitFieldInsn(PUTFIELD, owner, "pos", "I");

			mv.visitLabel(l0);
			mv.visitVarInsn(ALOAD, 0);
			mv.visitVarInsn(ALOAD, 1);
			mv.visitLdcInsn("UTF-8");
			mv.visitMethodInsn(INVOKEVIRTUAL, "java/lang/String", "getBytes", "(Ljava/lang/String;)[B");
			mv.visitMethodInsn(INVOKESTATIC, "java/nio/ByteBuffer", "wrap", "([B)Ljava/nio/ByteBuffer;");
			mv.visitFieldInsn(PUTFIELD, owner, "input", "Ljava/nio/ByteBuffer;");
			mv.visitLabel(l1);
			Label l3 = new Label();
			mv.visitJumpInsn(GOTO, l3);
			mv.visitLabel(l2);
			mv.visitMethodInsn(INVOKEVIRTUAL, "java/io/UnsupportedEncodingException", "printStackTrace", "()V");
			mv.visitLabel(l3);

			mv.visitVarInsn(ALOAD, 0);
			mv.visitIntInsn(SIPUSH, 30000);
			mv.visitIntInsn(NEWARRAY, T_BYTE);
			mv.visitFieldInsn(PUTFIELD, owner, "data", "[B");

			mv.visitInsn(RETURN);
			mv.visitMaxs(3, 3);
			mv.visitEnd();
		}

		{
			MethodVisitor mv = cw.visitMethod(ACC_PUBLIC + ACC_STATIC, "main", "([Ljava/lang/String;)V", null, null);
			mv.visitCode();
			mv.visitTypeInsn(NEW, owner);
			mv.visitInsn(DUP);
			mv.visitVarInsn(ALOAD, 0);
			mv.visitInsn(ARRAYLENGTH);
			Label l0 = new Label();
			Label l1 = new Label();
			mv.visitJumpInsn(IFEQ, l0);
			mv.visitVarInsn(ALOAD, 0);
			mv.visitInsn(ICONST_0);
			mv.visitInsn(AALOAD);
			mv.visitJumpInsn(GOTO, l1);
			mv.visitLabel(l0);
			mv.visitLdcInsn("");
			mv.visitLabel(l1);
			mv.visitMethodInsn(INVOKESPECIAL, owner, "<init>", "(Ljava/lang/String;)V");
			mv.visitMethodInsn(INVOKEVIRTUAL, owner, "run", "()V");
			mv.visitInsn(RETURN);
			mv.visitMaxs(5, 2);
			mv.visitEnd();
		}

		// add action methods
		{
			MethodVisitor mv = cw.visitMethod(ACC_PUBLIC, "right", "()V", null, null);
			mv.visitCode();
			mv.visitVarInsn(ALOAD, 0);
			mv.visitInsn(ICONST_1);
			mv.visitMethodInsn(INVOKEVIRTUAL, owner, "right", "(I)V");
			mv.visitInsn(RETURN);
			mv.visitMaxs(3, 1);
			mv.visitEnd();
		}

		{
			MethodVisitor mv = cw.visitMethod(ACC_PUBLIC, "right", "(I)V", null, null);
			mv.visitCode();
			mv.visitVarInsn(ALOAD, 0);
			mv.visitInsn(DUP);
			mv.visitFieldInsn(GETFIELD, owner, "pos", "I");
			mv.visitVarInsn(ILOAD, 1);
			mv.visitInsn(IADD);
			mv.visitFieldInsn(PUTFIELD, owner, "pos", "I");
			mv.visitInsn(RETURN);
			mv.visitMaxs(3, 2);
			mv.visitEnd();
		}

		{
			MethodVisitor mv = cw.visitMethod(ACC_PUBLIC, "left", "()V", null, null);
			mv.visitCode();
			mv.visitVarInsn(ALOAD, 0);
			mv.visitInsn(ICONST_1);
			mv.visitMethodInsn(INVOKEVIRTUAL, owner, "left", "(I)V");
			mv.visitInsn(RETURN);
			mv.visitMaxs(3, 1);
			mv.visitEnd();
		}

		{
			MethodVisitor mv = cw.visitMethod(ACC_PUBLIC, "left", "(I)V", null, null);
			mv.visitCode();
			mv.visitVarInsn(ALOAD, 0);
			mv.visitInsn(DUP);
			mv.visitFieldInsn(GETFIELD, owner, "pos", "I");
			mv.visitVarInsn(ILOAD, 1);
			mv.visitInsn(ISUB);
			mv.visitFieldInsn(PUTFIELD, owner, "pos", "I");
			mv.visitInsn(RETURN);
			mv.visitMaxs(3, 2);
			mv.visitEnd();
		}

		{
			MethodVisitor mv = cw.visitMethod(ACC_PUBLIC, "add", "()V", null, null);
			mv.visitCode();
			mv.visitVarInsn(ALOAD, 0);
			mv.visitFieldInsn(GETFIELD, owner, "data", "[B");
			mv.visitVarInsn(ALOAD, 0);
			mv.visitFieldInsn(GETFIELD, owner, "pos", "I");
			mv.visitInsn(DUP2);
			mv.visitInsn(BALOAD);
			mv.visitInsn(ICONST_1);
			mv.visitInsn(IADD);
			mv.visitInsn(I2B);
			mv.visitInsn(BASTORE);
			mv.visitInsn(RETURN);
			mv.visitMaxs(4, 1);
			mv.visitEnd();
		}

		{
			MethodVisitor mv = cw.visitMethod(ACC_PUBLIC, "sub", "()V", null, null);
			mv.visitCode();
			mv.visitVarInsn(ALOAD, 0);
			mv.visitFieldInsn(GETFIELD, owner, "data", "[B");
			mv.visitVarInsn(ALOAD, 0);
			mv.visitFieldInsn(GETFIELD, owner, "pos", "I");
			mv.visitInsn(DUP2);
			mv.visitInsn(BALOAD);
			mv.visitInsn(ICONST_1);
			mv.visitInsn(ISUB);
			mv.visitInsn(I2B);
			mv.visitInsn(BASTORE);
			mv.visitInsn(RETURN);
			mv.visitMaxs(4, 1);
			mv.visitEnd();
		}

		{
			MethodVisitor mv = cw.visitMethod(ACC_PUBLIC, "print", "()V", null, null);
			mv.visitCode();
			mv.visitFieldInsn(GETSTATIC, "java/lang/System", "out", "Ljava/io/PrintStream;");
			mv.visitVarInsn(ALOAD, 0);
			mv.visitFieldInsn(GETFIELD, owner, "data", "[B");
			mv.visitVarInsn(ALOAD, 0);
			mv.visitFieldInsn(GETFIELD, owner, "pos", "I");
			mv.visitInsn(BALOAD);
			mv.visitInsn(I2C);
			mv.visitMethodInsn(INVOKEVIRTUAL, "java/io/PrintStream", "print", "(C)V");
			mv.visitInsn(RETURN);
			mv.visitMaxs(3, 1);
			mv.visitEnd();
		}

		{
			MethodVisitor mv = cw.visitMethod(ACC_PUBLIC, "read", "()V", null, null);
			mv.visitCode();
			mv.visitVarInsn(ALOAD, 0);
			mv.visitFieldInsn(GETFIELD, owner, "input", "Ljava/nio/ByteBuffer;");
			mv.visitMethodInsn(INVOKEVIRTUAL, "java/nio/ByteBuffer", "hasRemaining", "()Z");
			Label l0 = new Label();
			mv.visitJumpInsn(IFEQ, l0);
			mv.visitVarInsn(ALOAD, 0);
			mv.visitFieldInsn(GETFIELD, owner, "data", "[B");
			mv.visitVarInsn(ALOAD, 0);
			mv.visitFieldInsn(GETFIELD, owner, "pos", "I");
			mv.visitVarInsn(ALOAD, 0);
			mv.visitFieldInsn(GETFIELD, owner, "input", "Ljava/nio/ByteBuffer;");
			mv.visitMethodInsn(INVOKEVIRTUAL, "java/nio/ByteBuffer", "get", "()B");
			mv.visitInsn(BASTORE);
			mv.visitLabel(l0);
			mv.visitInsn(RETURN);
			mv.visitMaxs(3, 1);
			mv.visitEnd();
		}
	}

	private void begin(MethodVisitor mv) {
		mv.visitVarInsn(ALOAD, 0);
		mv.visitFieldInsn(GETFIELD, owner, "data", "[B");
		mv.visitVarInsn(ALOAD, 0);
		mv.visitFieldInsn(GETFIELD, owner, "pos", "I");
		mv.visitInsn(BALOAD);
		mv.visitInsn(ICONST_0);
		mv.visitJumpInsn(IF_ICMPEQ, labelStack.pop());
		mv.visitLabel(labelStack.pop());
	}

	private void end(MethodVisitor mv) {
		mv.visitVarInsn(ALOAD, 0);
		mv.visitFieldInsn(GETFIELD, owner, "data", "[B");
		mv.visitVarInsn(ALOAD, 0);
		mv.visitFieldInsn(GETFIELD, owner, "pos", "I");
		mv.visitInsn(BALOAD);
		mv.visitInsn(ICONST_0);
		mv.visitJumpInsn(IF_ICMPNE, labelStack.pop());
		mv.visitLabel(labelStack.pop());
	}

	private void finish() {
		cw.visitEnd();
		writeClassFile(cw.toByteArray());
	}

	//	>	increment the data pointer (to point to the next cell to the right).
	//	<	decrement the data pointer (to point to the next cell to the left).
	//	+	increment (increase by one) the byte at the data pointer.
	//	-	decrement (decrease by one) the byte at the data pointer.
	//	.	output the byte at the data pointer.
	//	,	accept one byte of input, storing its value in the byte at the data pointer.
	//	[	if the byte at the data pointer is zero, then instead of moving the instruction pointer forward to the next command, jump it forward to the command after the matching ] command.
	//	]	if the byte at the data pointer is nonzero, then instead of moving the instruction pointer forward to the next command, jump it back to the command after the matching [ command.

	private void writeClassFile(byte[] bytes) {
		FileOutputStream fw;
		try {
			//			String path = new File(Jbfc.class.getResource("Jbfc.class").getPath()).getParentFile().getAbsolutePath();
			//			String path = ClassLoader.getSystemClassLoader().getResource(".").getPath();
			String path = new File(Jbfc.class.getProtectionDomain().getCodeSource().getLocation().getPath())
					.getParentFile().getAbsolutePath();
			System.out.println("Writing class file: " + path + "/" + className + ".class");

			File file = new File(path + "/" + className + ".class");
			if (file.getParentFile().mkdirs()) {
				fw = new FileOutputStream(file);
				fw.write(bytes);
				fw.close();
			}
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
}
