package com.example.Backend.repository;

import com.example.Backend.domain.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findAll();

    @Query("""
        SELECT DISTINCT p FROM Product p
        LEFT JOIN p.factories f
        WHERE
            (:search IS NULL OR p.name ILIKE %:search%)
        AND
            (:categories IS NULL OR p.category IN :categories)
        AND 
            (:factoryId IS NULL OR f.id = :factoryId)
    """)
    Page<Product> search(
            @Param("search") String search,
            @Param("categories") List<String> categories,
            @Param("factoryId") Long factoryId,
            Pageable pageable
    );
    Page<Product> findByForSaleTrue(Pageable pageable);
    Page<Product> findByNameContainingIgnoreCaseAndForSaleTrue(String name, Pageable pageable);


    @Query("""
        SELECT p, 
           (SELECT COALESCE(SUM(fp.quantity), 0) 
            FROM FactoryProduction fp 
            WHERE fp.productId = p.id AND fp.factoryId = :factoryId)
        FROM Product p
        LEFT JOIN p.factories f
        WHERE (:search IS NULL OR p.name ILIKE %:search%)
          AND (:categories IS NULL OR p.category IN :categories)
          AND (:factoryId IS NULL OR f.id = :factoryId)
        GROUP BY p.id
    """)
    Page<Object[]> searchWithTotalProduced(
            @Param("search") String search,
            @Param("categories") List<String> categories,
            @Param("factoryId") Long factoryId,
            Pageable pageable
    );
}
