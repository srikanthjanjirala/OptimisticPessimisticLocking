package com.learning.optimisticPessimisticLocking;

import com.learning.optimisticPessimisticLocking.Entity.Product;
import com.learning.optimisticPessimisticLocking.Repository.ProductRepository;
import com.learning.optimisticPessimisticLocking.Service.ProductService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

import java.math.BigDecimal;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

@SpringBootTest
@AutoConfigureMockMvc
public class OptimisticLockTest {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ProductService productService;

    private Long productId;

    @BeforeEach
    void setup() {
        // Clean slate before each test
        productRepository.deleteAll();
        Product product = new Product();
        product.setName("Laptop");
        product.setStock(100);
        product.setPrice(BigDecimal.valueOf(999));
        productId = productRepository.save(product).getId();
    }

    @Test
    void shouldThrowOptimisticLockException() throws  InterruptedException {
        // Both threads read the SAME product object (same version=0)
//        Product product = productRepository.findById(1L).get();
//
//        ExecutorService executorService = Executors.newFixedThreadPool(2);
//
//        executorService.submit((() -> productService.updateStock(1L, 10)));
//        executorService.submit((() -> productService.updateStock(1L, 10)));
//
//        executorService.shutdown();
//        executorService.awaitTermination(10, TimeUnit.SECONDS);

//
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch readyLatch = new CountDownLatch(2); // both threads signal ready
        CountDownLatch startLatch = new CountDownLatch(1); // main thread fires the gun

        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger conflictCount = new AtomicInteger(0);

        for (int i = 0; i < 2; i++) {
            executor.submit(() -> {
                readyLatch.countDown();  // "I'm ready"
                try {
                    startLatch.await(); // wait for go signal
                    productService.updateStock(productId, 10);
                    successCount.incrementAndGet();
                } catch (ObjectOptimisticLockingFailureException e) {
                    System.out.println("❌ Conflict caught: " + e.getMessage());
                    conflictCount.incrementAndGet();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }

        readyLatch.await();   // wait until both threads are ready
        startLatch.countDown(); // fire both at the same time!

        executor.shutdown();
        executor.awaitTermination(15, TimeUnit.SECONDS); // > 3s sleep in service

        System.out.println("✅ Success: " + successCount.get());
        System.out.println("❌ Conflicts: " + conflictCount.get());

        Assertions.assertTrue(conflictCount.get() > 0, "Expected at least one optimistic lock conflict!"); // need to install the spring boot starter test dependency to use this assertion method
    }
}
