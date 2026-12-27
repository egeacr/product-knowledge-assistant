package dev.pka.product;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * T3.3: the repository is a singleton shared by all request threads. Ready-made test: make it green.
 * Concurrency bugs are probabilistic, so the tests repeat and use many threads.
 */
class InMemoryProductRepositoryConcurrencyTest {

    private static final int WRITERS = 50;
    private static final int PRODUCTS_PER_WRITER = 1_000;
    private static final int READS_PER_READER = 1_000;

    private static List<Product> batch(int writer) {
        List<Product> products = new ArrayList<>();
        for (int i = 0; i < PRODUCTS_PER_WRITER; i++) {
            String id = "W" + writer + "-" + i;
            products.add(new Product(id, "Product " + id, Category.HOME, new BigDecimal("10.00"), 1, 4.0, "-"));
        }
        return products;
    }

    @RepeatedTest(3)
    @DisplayName("parallel saveAll calls lose no products")
    void parallelWritesLoseNothing() {
        InMemoryProductRepository repository = new InMemoryProductRepository();

        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int w = 0; w < WRITERS; w++) {
                int writer = w;
                executor.submit(() -> repository.saveAll(batch(writer)));
            }
        } // close() waits for all tasks

        assertThat(repository.count()).isEqualTo(WRITERS * PRODUCTS_PER_WRITER);
    }

    @RepeatedTest(3)
    @DisplayName("findAll while another thread writes never throws")
    void readWhileWritingNeverThrows() {
        InMemoryProductRepository repository = new InMemoryProductRepository();
        Queue<Throwable> errors = new ConcurrentLinkedQueue<>();
        AtomicBoolean writing = new AtomicBoolean(true);

        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            executor.submit(() -> {
                for (int w = 0; w < WRITERS; w++) {
                    repository.saveAll(batch(w));
                }
                writing.set(false);
            });
            for (int r = 0; r < 8; r++) {
                executor.submit(() -> {
                    // bounded loop: a fair test must not starve the writer forever
                    for (int i = 0; i < READS_PER_READER && writing.get(); i++) {
                        try {
                            repository.findAll();
                        } catch (Throwable t) {
                            errors.add(t);
                            return;
                        }
                    }
                });
            }
        }

        assertThat(errors).isEmpty();
    }

    @Test
    @DisplayName("findAll keeps insertion order (the contract did not change)")
    void keepsInsertionOrder() {
        InMemoryProductRepository repository = new InMemoryProductRepository();
        List<Product> products = batch(7);

        repository.saveAll(products);

        assertThat(repository.findAll()).containsExactlyElementsOf(products);
    }
}
