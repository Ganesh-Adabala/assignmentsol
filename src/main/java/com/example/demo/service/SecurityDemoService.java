package com.example.demo.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.demo.entity.MenuItem;
import com.example.demo.repository.SecurityDemoRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;

/**
 * Service class demonstrating SQL injection vulnerabilities and their fixes.
 * 
 * This class shows how to properly handle user input when building database
 * queries.
 */
@Service
public class SecurityDemoService {

    @Autowired
    private SecurityDemoRepository securityDemoRepository;

    @Autowired
    private EntityManager entityManager;

    // ================================
    // ⚠️ INSECURE METHODS (DO NOT USE)
    // ================================

    /**
     * ⚠️ EXTREMELY DANGEROUS - String concatenation in EntityManager queries
     * This is the most dangerous way to build SQL queries.
     * 
     * Example malicious input: "test'; DROP TABLE menu_items; --"
     * 
     * @param searchTerm User input (potentially malicious)
     * @return List of menu items or database destruction
     */
    public List<MenuItem> searchMenuItemsInsecureEntityManager(String searchTerm) {
        // ⚠️ NEVER DO THIS! Direct string concatenation
        String sql = "SELECT m FROM MenuItem m WHERE m.name LIKE '%" + searchTerm + "%'";
        Query query = entityManager.createQuery(sql, MenuItem.class);
        return query.getResultList();
    }

    /**
     * ⚠️ DANGEROUS - Native SQL with string concatenation
     * 
     * @param searchTerm User input (potentially malicious)
     * @return List of menu items or database destruction
     */
    public List<MenuItem> searchMenuItemsInsecureNative(String searchTerm) {
        // ⚠️ NEVER DO THIS! Direct string concatenation in native SQL
        String sql = "SELECT * FROM menu_items WHERE name LIKE '%" + searchTerm + "%'";
        Query query = entityManager.createNativeQuery(sql, MenuItem.class);
        return query.getResultList();
    }

    // ================================
    // ✅ SECURE METHODS (RECOMMENDED)
    // ================================

    /**
     * ✅ SECURE: Using Spring Data JPA method naming
     * This is the safest and most recommended approach for simple queries.
     */
    public List<MenuItem> searchMenuItemsSecureSpringData(String searchTerm) {
        return securityDemoRepository.findByNameContainingIgnoreCase(searchTerm);
    }

    /**
     * ✅ SECURE: Using parameterized JPQL queries
     * Parameters are properly escaped by JPA.
     */
    public List<MenuItem> searchMenuItemsSecureJPQL(String searchTerm) {
        return securityDemoRepository.findByNameSecureJPQL(searchTerm);
    }

    /**
     * ✅ SECURE: Using parameterized native SQL queries
     * Native SQL with proper parameter binding.
     */
    public List<MenuItem> searchMenuItemsSecureNative(String searchTerm) {
        return securityDemoRepository.findByNameSecureNative(searchTerm);
    }

    /**
     * ✅ SECURE: EntityManager with parameterized queries
     * Shows how to safely use EntityManager for complex queries.
     */
    public List<MenuItem> searchMenuItemsSecureEntityManagerJPQL(String searchTerm) {
        String jpql = "SELECT m FROM MenuItem m WHERE LOWER(m.name) LIKE LOWER(CONCAT('%', :searchTerm, '%'))";
        return entityManager.createQuery(jpql, MenuItem.class)
                .setParameter("searchTerm", searchTerm)
                .getResultList();
    }

    /**
     * ✅ SECURE: EntityManager with native SQL and parameters
     * Shows how to safely use native SQL with EntityManager.
     */
    public List<MenuItem> searchMenuItemsSecureEntityManagerNative(String searchTerm) {
        String sql = "SELECT * FROM menu_items WHERE LOWER(name) LIKE LOWER(CONCAT('%', :searchTerm, '%'))";
        return entityManager.createNativeQuery(sql, MenuItem.class)
                .setParameter("searchTerm", searchTerm)
                .getResultList();
    }

    /**
     * ✅ SECURE: Using positional parameters
     * Alternative syntax for parameterized queries.
     */
    public List<MenuItem> searchMenuItemsSecurePositionalParams(String searchTerm) {
        String jpql = "SELECT m FROM MenuItem m WHERE LOWER(m.name) LIKE LOWER(CONCAT('%', ?1, '%'))";
        return entityManager.createQuery(jpql, MenuItem.class)
                .setParameter(1, searchTerm)
                .getResultList();
    }

    // ================================
    // DEMONSTRATION METHODS
    // ================================

    /**
     * Demonstrates what happens with different types of input.
     * This method shows safe handling of potentially dangerous input.
     */
    public void demonstrateSQLInjectionProtection() {
        // Normal search term
        String normalInput = "Pizza";
        System.out.println("Normal search for: " + normalInput);
        System.out.println("Results: " + searchMenuItemsSecureSpringData(normalInput).size() + " items");

        // Potentially malicious input
        String maliciousInput = "Pizza'; DROP TABLE menu_items; --";
        System.out.println("\nMalicious input: " + maliciousInput);
        System.out
                .println("Secure method results: " + searchMenuItemsSecureSpringData(maliciousInput).size() + " items");
        System.out.println("Database remains intact because input was properly escaped!");

        // SQL injection attempt with quotes
        String injectionAttempt = "' OR '1'='1";
        System.out.println("\nInjection attempt: " + injectionAttempt);
        System.out.println(
                "Secure method results: " + searchMenuItemsSecureSpringData(injectionAttempt).size() + " items");
        System.out.println("Attack failed - only legitimate matches returned!");
    }
}