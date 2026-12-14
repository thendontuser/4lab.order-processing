package ru.thendont.generator;

import ru.thendont.model.Order;
import ru.thendont.model.ProcessingResult;
import ru.thendont.model.Product;
import ru.thendont.statistics.OrderStatistics;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.atomic.AtomicLong;

public class OrderConsumer implements Runnable {

    /**
     * Маркер остановки. Сравнение по идентификатору - специальный id.
     */
    public static final long POISON_ID = -1L;

    private final BlockingQueue<Order> queue;
    private final Product product;
    private final OrderStatistics statistics;

    private final AtomicLong received = new AtomicLong();
    private final AtomicLong accepted = new AtomicLong();
    private final AtomicLong rejected = new AtomicLong();

    public OrderConsumer(BlockingQueue<Order> queue,
                         Product product,
                         OrderStatistics statistics) {
        this.queue = queue;
        this.product = product;
        this.statistics = statistics;
    }

    @Override
    public void run() {
        try {
            while (!Thread.currentThread().isInterrupted()) {
                Order order = queue.take();

                if (order.id() == POISON_ID)
                    break;

                received.incrementAndGet();

                ProcessingResult result = new OrderProcessor(order, this.product).call();

                if (result.accepted()) {
                    accepted.incrementAndGet();
                    statistics.add(order);
                } else
                    rejected.incrementAndGet();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // восстановить флаг
        }
    }

    public long received() {
        return received.get();
    }

    public long accepted() {
        return accepted.get();
    }

    public long rejected() {
        return rejected.get();
    }
}