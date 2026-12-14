package ru.thendont.service;

import ru.thendont.generator.OrderConsumer;
import ru.thendont.generator.OrderProcessor;
import ru.thendont.model.Order;
import ru.thendont.model.ProcessingResult;
import ru.thendont.model.Product;
import ru.thendont.statistics.OrderStatistics;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

public class OrderProcessingService {

    private final Product product;

    private final OrderStatistics statistics = new OrderStatistics();

    public OrderProcessingService(Product product) {
        this.product = product;
    }

    public List<ProcessingResult> processWithFuture(List<Order> orders, int threads) {
        try (ExecutorService executor = Executors.newFixedThreadPool(threads)) {
            List<Future<ProcessingResult>> futures = new ArrayList<>(orders.size());

            for (Order order : orders)
                futures.add(executor.submit(new OrderProcessor(order, product)));

            List<ProcessingResult> results = new ArrayList<>(orders.size());
            for (Future<ProcessingResult> future : futures)
                try {
                    results.add(future.get());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    executor.shutdownNow();
                    throw new RuntimeException("Interrupted while waiting for result", e);
                } catch (ExecutionException e) {
                    throw new RuntimeException("Task failed", e.getCause());
                }

            executor.shutdown();
            try {
                if (!executor.awaitTermination(1, TimeUnit.MINUTES))
                    executor.shutdownNow();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                executor.shutdownNow();
            }
            return results;
        } catch (Exception ex) {
            System.out.println(ex.getMessage());
            return null;
        }
    }

    public PipelineStats processWithQueue(List<Order> orders, int consumers, int queueCapacity) {
        BlockingQueue<Order> queue = new ArrayBlockingQueue<>(queueCapacity);
        List<OrderConsumer> consumerList = new ArrayList<>(consumers);
        List<Thread> threads = new ArrayList<>(consumers);

        for (int i = 0; i < consumers; i++) {
            OrderConsumer c = new OrderConsumer(queue, product, statistics);
            consumerList.add(c);
            Thread t = new Thread(c, "consumer - " + i);
            threads.add(t);
            t.start();
        }

        Thread producer = new Thread(() -> {
            try {
                for (Order order : orders)
                    queue.put(order);

                for (int i = 0; i < consumers; i++)
                    queue.put(new Order(OrderConsumer.POISON_ID, 0, 0, 0.0));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "producer");
        producer.start();

        try {
            producer.join();
            for (Thread t : threads)
                t.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            threads.forEach(Thread::interrupt);
            producer.interrupt();
        }

        AtomicLong received = new AtomicLong();
        AtomicLong accepted = new AtomicLong();
        AtomicLong rejected = new AtomicLong();
        for (OrderConsumer c : consumerList) {
            received.addAndGet(c.received());
            accepted.addAndGet(c.accepted());
            rejected.addAndGet(c.rejected());
        }
        return new PipelineStats(received.get(), accepted.get(), rejected.get());
    }

    public OrderStatistics getStatistics() {
        return statistics;
    }

    public record PipelineStats(long received, long accepted, long rejected) { }
}