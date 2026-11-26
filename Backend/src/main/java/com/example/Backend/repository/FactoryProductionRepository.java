package com.example.Backend.repository;

import com.example.Backend.domain.FactoryProduction;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface FactoryProductionRepository extends JpaRepository<FactoryProduction, Long> {
    @Query("SELECT SUM(fp.quantity) FROM FactoryProduction fp WHERE fp.factoryId = :fId AND fp.productId = :pId")
    Integer getTotalProducedByFactoryAndProduct(@Param("fId") Long factoryId, @Param("pId") Long productId);
    Optional<FactoryProduction> findFirstByFactoryIdAndProductIdOrderByProductionTimeDesc(Long factoryId, Long productId);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT fp FROM FactoryProduction fp WHERE fp.factoryId = :fId AND fp.productId = :pId ORDER BY fp.productionTime DESC LIMIT 1")
    Optional<FactoryProduction> findLatestForUpdate(@Param("fId") Long factoryId, @Param("pId") Long productId);
    Optional<FactoryProduction> findByFactoryIdAndProductId(Long factoryId, Long productId);
}
