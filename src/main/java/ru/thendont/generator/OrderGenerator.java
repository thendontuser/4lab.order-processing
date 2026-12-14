package ru.thendont.generator;

import ru.thendont.model.Order;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class OrderGenerator {

    private final Random random = new Random(42L);

    public List<Order> generate(int count, long productId) {
        List<Order> result = new ArrayList<>(count);
        for (int i = 1; i <= count; i++)
            result.add(new Order(i, productId, random.nextInt(1, 4), random.nextDouble(100, 2000)));
        return result;
    }
}