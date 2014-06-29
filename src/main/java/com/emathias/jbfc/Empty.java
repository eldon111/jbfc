package com.emathias.jbfc;

import java.io.UnsupportedEncodingException;
import java.nio.ByteBuffer;
import java.util.Arrays;

/**
 * This class doesn't do anything, I just studied its compiled class to help teach myself java bytecode
 */
public class Empty {
	private byte[] data;
	private ByteBuffer input;
	private int pos;

	public Empty(String s, String d) {
		try {
			input = ByteBuffer.wrap(s.getBytes("UTF-8"));
		} catch (UnsupportedEncodingException e) {
			e.printStackTrace();
		}
		pos = 0;
		data = new byte[30000];
		System.arraycopy(d.getBytes(), 0, data, 0, d.length());
	}

	public static void main(String[] args) {
		if (args.length != 0) {
			new Empty(args[0], args[1]).run();
		}
	}

	public void run() {
		System.out.println(pos);
		System.out.println(6);
		System.out.println(0xfc);
		read();
	}

	public void read() {
		if (input.hasRemaining()) {
			data[pos] = input.get();
		}
	}
}
