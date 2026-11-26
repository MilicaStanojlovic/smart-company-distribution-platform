package com.example.Backend.repository;

import com.example.Backend.domain.Factory;
import com.example.Backend.dto.factory.FactoryOptionDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface FactoryRepository extends JpaRepository<Factory, Long> {
    List<Factory> findAllById(Iterable<Long> ids);

    @Query("""
        select new com.example.Backend.dto.factory.FactoryOptionDTO(
            f.id,
            f.name,
            l.city
        )
        from Factory f
        join f.location l
        where lower(f.name) like lower(concat('%', :q, '%'))
           or lower(l.city) like lower(concat('%', :q, '%'))
        order by f.name
    """)
    List<FactoryOptionDTO> searchFactoryOptions(
            @Param("q") String q,
            Pageable pageable
    );


    @Query("""
        SELECT f
        FROM Factory f
        LEFT JOIN FETCH f.location l
        WHERE (:search IS NULL OR f.name ILIKE :search)
    """)
    Page<Factory> search(@Param("search") String search, Pageable pageable);

}
