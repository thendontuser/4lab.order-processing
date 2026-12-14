package ru.thendont.counter;

public class SynchronizedCounter {

    private int value;

    public synchronized void increment() {
        value++;
    }

    public synchronized int getValue() {
        return value;
    }
}