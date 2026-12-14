package ru.thendont.statistics;

import ru.thendont.model.Order;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class OrderStatistics {

    private final ConcurrentHashMap<Long, Long> quantities = new ConcurrentHashMap<>();

    public void add(Order order) {
        quantities.merge(order.productId(), (long) order.quantity(), Long::sum);
    }

    public Map<Long, Long> snapshot() {
        return Map.copyOf(quantities);
    }

    public long totalQuantity() {
        return quantities.values().stream().mapToLong(Long::longValue).sum();
    }
}