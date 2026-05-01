package com.learning.optimisticPessimisticLocking.controller;

import com.learning.optimisticPessimisticLocking.Entity.Product;
import com.learning.optimisticPessimisticLocking.Repository.ProductRepository;
import com.learning.optimisticPessimisticLocking.Service.ProductService;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Repository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/products")
@AllArgsConstructor
public class ProductController {

    private final ProductService productService;
    private final ProductRepository productRepository;

    @PutMapping("/{productId}/stock")
    public ResponseEntity<?> updateStock(@PathVariable Long productId,@RequestParam Integer quantity) {
        try {
            Product updatedProduct = productService.updateStock(productId, quantity);
            return ResponseEntity.ok(updatedProduct);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    @PutMapping("/{id}/reset")
    public ResponseEntity<Product> resetProduct(@PathVariable Long id) {
        Product product = productRepository.findById(id).get();
        product.setStock(100);
        return ResponseEntity.ok(productRepository.save(product));
    }
}
