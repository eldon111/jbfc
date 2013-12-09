package com.emathias.jbfc;

import java.util.ArrayList;
import java.util.List;

public class Empty {
	private List<Byte> data;
	private int pos = 0;

	public Empty() {
		data = new ArrayList<Byte>();
	}

	public static void main(String[] args) {
		new Empty().run();
	}

	public void run() {
		System.out.println(pos);
		System.out.println(6);
	}

	public void posRight() {
		pos++;
	}
}
