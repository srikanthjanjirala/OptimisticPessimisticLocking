package com.learning.optimisticPessimisticLocking.Service;

import com.learning.optimisticPessimisticLocking.Entity.Product;
import com.learning.optimisticPessimisticLocking.Repository.ProductRepository;
import jakarta.persistence.OptimisticLockException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Transactional
    public Product updateStock(Long productId, Integer quantity) {
            Product product = productRepository.findById(productId).orElseThrow(() -> new RuntimeException("Product not found"));

        try { Thread.sleep(3000); } catch (InterruptedException e) {}  // 3 sec window
        product.setStock(product.getStock() - quantity);

            return productRepository.save(product);
    }

    @Transactional
    public Product updateWithRetry(Long productId, int quantity) {
        int maxRetries = 3;
        for (int attempt = 0; attempt < maxRetries; attempt++) {
            try {
                return updateStock(productId, quantity);
            } catch (OptimisticLockException | ObjectOptimisticLockingFailureException e) {
                if (attempt == maxRetries - 1) throw e;
                // Brief pause before retry
                try { Thread.sleep(50); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
            }
        }
        throw new RuntimeException("Failed after retries");
    }
}
