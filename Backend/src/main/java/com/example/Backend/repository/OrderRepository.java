package com.example.Backend.repository;

import com.example.Backend.domain.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByCustomerId(Long customerId);
    Page<Order> findByCustomerId(Long customerId, Pageable pageable);
    @Query("""
    SELECT DISTINCT o
    FROM Order o
    JOIN o.items i
    JOIN i.product p
    WHERE o.customer.id = :customerId
    AND (
    LOWER(o.deliveryCompany.name) LIKE LOWER(CONCAT('%', :search, '%'))
    OR
    LOWER(p.name) LIKE LOWER(CONCAT('%', :search, '%'))
    )
    """)
        Page<Order> searchOrders(
                Long customerId,
                String search,
                Pageable pageable
        );
}