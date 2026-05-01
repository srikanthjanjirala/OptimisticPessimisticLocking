package com.learning.optimisticPessimisticLocking.Repository;

import com.learning.optimisticPessimisticLocking.Entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
}
