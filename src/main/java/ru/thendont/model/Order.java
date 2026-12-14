package ru.thendont.model;

public record Order(long id, long productId, int quantity, double unitPrice) {

    public double totalPrice() {
        return quantity * unitPrice;
    }
}