package ru.thendont.model;

public class Product {

    private final long id;

    private final String name;

    private int stock;

    public Product(long id, String name, int stock) {
        this.id = id;
        this.name = name;
        this.stock = stock;
    }

    /**
     * Проверка наличия и уменьшение остатка выполняются как одна
     * защищённая операция под монитором объекта.
     */
    public synchronized boolean reserve(int quantity) {
        if (quantity <= 0 || stock < quantity)
            return false;
        stock -= quantity;
        return true;
    }

    public synchronized int getStock() {
        return stock;
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}