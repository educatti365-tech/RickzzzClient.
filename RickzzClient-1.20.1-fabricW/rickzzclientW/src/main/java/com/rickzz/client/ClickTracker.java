package com.rickzz.client;

import java.util.ArrayDeque;
import java.util.Deque;

/** Guarda os cliques dos últimos 1000 ms para calcular o CPS. */
public final class ClickTracker {
    private static final Deque<Long> LEFT = new ArrayDeque<>();
    private static final Deque<Long> RIGHT = new ArrayDeque<>();

    private ClickTracker() {}

    public static void left() { LEFT.addLast(System.currentTimeMillis()); }
    public static void right() { RIGHT.addLast(System.currentTimeMillis()); }

    public static int leftCps() { return count(LEFT); }
    public static int rightCps() { return count(RIGHT); }

    private static int count(Deque<Long> q) {
        long now = System.currentTimeMillis();
        while (!q.isEmpty() && now - q.peekFirst() > 1000L) q.pollFirst();
        return q.size();
    }
}
