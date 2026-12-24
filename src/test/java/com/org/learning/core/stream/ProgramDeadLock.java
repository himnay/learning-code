package com.org.learning.core.stream;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Two threads take the same two locks in opposite order. With {@code lock()} both would wait for each other
 * forever: a deadlock. {@code tryLock} with a time limit lets a thread give up and release what it holds.
 *
 * <p>The better cure is to avoid the situation: if every thread takes lock1 first, there is no deadlock.
 */
public class ProgramDeadLock {
    private static final ReentrantLock lock1 = new ReentrantLock();
    private static final ReentrantLock lock2 = new ReentrantLock();

    public static void main() {
        new Thread(() -> takeBoth("Thread 1", lock1, "lock1", lock2, "lock2")).start();
        new Thread(() -> takeBoth("Thread 2", lock2, "lock2", lock1, "lock1")).start();
    }

    private static void takeBoth(String thread, ReentrantLock first, String firstName,
                                 ReentrantLock second, String secondName) {
        first.lock();
        try {
            System.out.println(thread + ": holding " + firstName);
            Thread.sleep(100); // time for the other thread to take its first lock
            System.out.println(thread + ": waiting for " + secondName);
            if (second.tryLock(2, TimeUnit.SECONDS)) {
                try {
                    System.out.println(thread + ": holding both locks");
                } finally {
                    second.unlock();
                }
            } else {
                System.out.println(thread + ": gave up on " + secondName + ", releasing " + firstName);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            first.unlock(); // always release, or the other thread can never go on
        }
    }
}
