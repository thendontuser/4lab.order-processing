package ru.thendont.generator;

import ru.thendont.model.Order;
import ru.thendont.model.ProcessingResult;
import ru.thendont.model.Product;

import java.util.concurrent.Callable;

public class OrderProcessor implements Callable<ProcessingResult> {

    private final Order order;

    private final Product product;

    public OrderProcessor(Order order, Product product) {
        this.order = order;
        this.product = product;
    }

    @Override
    public ProcessingResult call() {
        boolean accepted = product.reserve(order.quantity());
        double amount = accepted ? order.totalPrice() : 0.0;
        return new ProcessingResult(order.id(), accepted, amount);
    }
}