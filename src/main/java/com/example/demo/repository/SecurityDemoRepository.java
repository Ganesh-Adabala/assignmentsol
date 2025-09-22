package com.example.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.demo.entity.MenuItem;

/**
 * This repository demonstrates SQL injection vulnerabilities and their fixes.
 * 
 * ⚠️ WARNING: This code contains intentionally insecure methods for educational
 * purposes.
 * DO NOT use the insecure methods in production code!
 */
@Repository
public interface SecurityDemoRepository extends JpaRepository<MenuItem, Long> {

    // ================================
    // ⚠️ INSECURE METHODS (DO NOT USE)
    // ================================

    /**
     * ⚠️ VULNERABLE TO SQL INJECTION ⚠️
     * This method demonstrates string concatenation in SQL queries.
     * 
     * Example of malicious input: "'; DROP TABLE menu_items; --"
     * This would result in: SELECT * FROM menu_items WHERE name LIKE '%'; DROP
     * TABLE menu_items; --%'
     * 
     * @param searchTerm User input that gets directly concatenated into SQL
     * @return List of menu items (if the query doesn't break the database)
     */
    @Query(value = "SELECT * FROM menu_items WHERE name LIKE '%" + "#{#searchTerm}" + "%'", nativeQuery = true)
    List<MenuItem> findByNameInsecure(@Param("searchTerm") String searchTerm);

    // ================================
    // ✅ SECURE METHODS (RECOMMENDED)
    // ================================

    /**
     * ✅ SECURE: Using parameterized queries with JPQL
     * Parameters are properly escaped and sanitized by JPA
     * 
     * @param searchTerm User input that gets safely parameterized
     * @return List of menu items matching the search criteria
     */
    @Query("SELECT m FROM MenuItem m WHERE LOWER(m.name) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    List<MenuItem> findByNameSecureJPQL(@Param("searchTerm") String searchTerm);

    /**
     * ✅ SECURE: Using parameterized native SQL queries
     * The ?1 placeholder prevents SQL injection
     * 
     * @param searchTerm User input that gets safely parameterized
     * @return List of menu items matching the search criteria
     */
    @Query(value = "SELECT * FROM menu_items WHERE LOWER(name) LIKE LOWER(CONCAT('%', ?1, '%'))", nativeQuery = true)
    List<MenuItem> findByNameSecureNative(String searchTerm);

    /**
     * ✅ SECURE: Using Spring Data JPA method naming convention
     * Spring Data automatically generates safe queries
     * 
     * @param name User input that gets safely handled by Spring Data
     * @return List of menu items containing the name (case-insensitive)
     */
    List<MenuItem> findByNameContainingIgnoreCase(String name);

    /**
     * ✅ SECURE: Using named parameters with native queries
     * Named parameters are properly escaped
     * 
     * @param searchTerm User input that gets safely parameterized
     * @return List of menu items matching the search criteria
     */
    @Query(value = "SELECT * FROM menu_items WHERE LOWER(name) LIKE LOWER(CONCAT('%', :searchTerm, '%'))", nativeQuery = true)
    List<MenuItem> findByNameSecureNamedParam(@Param("searchTerm") String searchTerm);
}