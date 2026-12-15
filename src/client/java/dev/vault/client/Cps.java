package dev.vault.client;

import java.util.ArrayDeque;

/** Clicks per second over the last second. */
public final class Cps {
	private static final ArrayDeque<Long> LEFT = new ArrayDeque<>();
	private static final ArrayDeque<Long> RIGHT = new ArrayDeque<>();

	private Cps() {
	}

	public static synchronized void left() {
		LEFT.addLast(System.currentTimeMillis());
	}

	public static synchronized void right() {
		RIGHT.addLast(System.currentTimeMillis());
	}

	public static synchronized int leftCount() {
		return count(LEFT);
	}

	public static synchronized int rightCount() {
		return count(RIGHT);
	}

	private static int count(ArrayDeque<Long> q) {
		long cutoff = System.currentTimeMillis() - 1000L;
		while (!q.isEmpty() && q.peekFirst() < cutoff) {
			q.removeFirst();
		}
		return q.size();
	}
}
