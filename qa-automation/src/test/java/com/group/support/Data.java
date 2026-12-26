package com.group.support;

import java.util.concurrent.atomic.AtomicInteger;

/** Unique test data so scenarios never clash with each other or with earlier runs. */
public final class Data {
    private Data() { }

    private static final AtomicInteger COUNTER = new AtomicInteger();

    /**
     * unique("Cat") -> "Cat483920" (prefix + 6 digits).
     * Limits to remember: category name 3-10 chars, plant name 3-25,
     * username 4-20 (letters, digits, underscore), e-mail at most 100.
     */
    public static String unique(String prefix) {
        long n = (System.nanoTime() / 1000 + COUNTER.incrementAndGet()) % 1_000_000;
        return prefix + String.format("%06d", n);
    }
}
