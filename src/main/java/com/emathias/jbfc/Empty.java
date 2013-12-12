package com.emathias.jbfc;

import java.io.UnsupportedEncodingException;
import java.nio.ByteBuffer;

public class Empty {
	private byte[] data;
	private ByteBuffer input;
	private int pos;

	public Empty(String s) {
		try {
			input = ByteBuffer.wrap(s.getBytes("UTF-8"));
		} catch (UnsupportedEncodingException e) {
			e.printStackTrace();
		}
		pos = 0;
		data = new byte[30000];
	}

	public static void main(String[] args) {
		if (args.length != 0) {
			new Empty(args[0]).run();
		}
	}

	public void run() {
		System.out.println(pos);
		System.out.println(6);
		System.out.println(0xfc);
		String s = "TEST";
		try {
			s.getBytes("UTF-8");
		} catch (UnsupportedEncodingException e) {
			e.printStackTrace();
		}
	}

	public void read() {
		if (input.hasRemaining()) {
			data[pos] = input.get();
		}
	}
}
