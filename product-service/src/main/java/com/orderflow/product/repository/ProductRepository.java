package com.orderflow.product.repository;

import com.orderflow.product.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query(""" 
            UPDATE Product p
            SET p.availableQuantity = p.availableQuantity - :requestedQuantity
            WHERE p.id = :productId
            AND p.availableQuantity >= :requestedQuantity
           """)
    int reserveStock(
            @Param("productId") Long productId,
            @Param("requestedQuantity") Integer requestedQuantity
    );
}