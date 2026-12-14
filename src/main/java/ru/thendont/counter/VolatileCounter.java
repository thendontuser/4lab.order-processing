package ru.thendont.counter;

public class VolatileCounter {

    private volatile int value;

    public void increment() {
        value++;
    }

    public int getValue() {
        return value;
    }
}