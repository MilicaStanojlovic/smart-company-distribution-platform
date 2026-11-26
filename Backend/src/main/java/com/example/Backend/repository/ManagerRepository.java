package com.example.Backend.repository;

import com.example.Backend.domain.Manager;
import com.example.Backend.dto.manager.ManagerListItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


public interface ManagerRepository extends JpaRepository<Manager, Long> {
    @Query("""
        SELECT new com.example.Backend.dto.manager.ManagerListItem(
            m.id,
            p.firstName,
            p.lastName,
            ua.email,
            ua.status,
            p.profileImage
        )
        FROM Manager m
        JOIN Person p ON p.id = m.id
        JOIN UserAccount ua ON ua.id = p.userAccount.id
        WHERE ua.role = 'MANAGER'
          AND (
              LOWER(p.firstName) LIKE LOWER(CONCAT('%', :query, '%'))
              OR LOWER(p.lastName) LIKE LOWER(CONCAT('%', :query, '%'))
              OR LOWER(ua.email) LIKE LOWER(CONCAT('%', :query, '%'))
          )
    """)
    Page<ManagerListItem> searchManagers(
            @Param("query") String query,
            Pageable pageable
    );
}
