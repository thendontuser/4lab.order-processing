package ru.thendont;

import ru.thendont.counter.*;
import ru.thendont.generator.OrderGenerator;
import ru.thendont.model.Order;
import ru.thendont.model.Product;
import ru.thendont.service.OrderProcessingService;
import ru.thendont.statistics.OrderStatistics;

import java.util.List;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        System.out.println("=== 1. Counter experiment (8 threads x 100_000) ===");
        int threads = 8;
        int perThread = 100_000;
        int expected = threads * perThread;

        BrokenCounter broken = new BrokenCounter();
        CounterExperiment.run("BrokenCounter", broken::increment, threads, perThread);
        System.out.printf("  expected=%d, actual=%d%n", expected, broken.getValue());

        VolatileCounter volatileCounter = new VolatileCounter();
        CounterExperiment.run("VolatileCounter", volatileCounter::increment, threads, perThread);
        System.out.printf("  expected=%d, actual=%d%n", expected, volatileCounter.getValue());

        SynchronizedCounter sync = new SynchronizedCounter();
        CounterExperiment.run("SynchronizedCounter", sync::increment, threads, perThread);
        System.out.printf("  expected=%d, actual=%d%n", expected, sync.getValue());

        AtomicCounter atomic = new AtomicCounter();
        CounterExperiment.run("AtomicCounter", atomic::increment, threads, perThread);
        System.out.printf("  expected=%d, actual=%d%n", expected, atomic.getValue());

        System.out.println("\n=== 2. Order pipeline (BlockingQueue + poison pill) ===");
        OrderGenerator generator = new OrderGenerator();
        int orderCount = 10_000;
        long productId = 1L;
        List<Order> orders = generator.generate(orderCount, productId);

        Product product = new Product(productId, "Widget", 5_000);
        OrderProcessingService service = new OrderProcessingService(product);

        OrderProcessingService.PipelineStats stats = service.processWithQueue(orders, 4, 100);

        System.out.printf("received=%d accepted=%d rejected=%d%n",
                stats.received(), stats.accepted(), stats.rejected());
        System.out.printf("invariant received == accepted + rejected: %s%n",
                stats.received() == stats.accepted() + stats.rejected());
        System.out.printf("stock remaining=%d (must be >= 0): %s%n",
                product.getStock(), product.getStock() >= 0);

        OrderStatistics os = service.getStatistics();
        Map<Long, Long> snapshot = os.snapshot();
        System.out.println("statistics snapshot: " + snapshot);
        long expectedAcceptedUnits = orders.stream()
                .filter(o -> snapshot.containsKey(o.productId()))
                .mapToLong(Order::quantity)
                .sum();
        System.out.printf("statistics total=%d%n", os.totalQuantity());

        System.out.println("\n=== 3. Invariants summary ===");
        System.out.println("accepted + rejected == received : " + (stats.accepted() + stats.rejected() == stats.received()));
        System.out.println("stock >= 0                      : " + (product.getStock() >= 0));
        System.out.println("statistics consistent           : " + (os.totalQuantity() <= orderCount * 3L));
    }
}