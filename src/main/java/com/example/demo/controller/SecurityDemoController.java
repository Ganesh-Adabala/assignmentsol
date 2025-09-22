package com.example.demo.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.entity.MenuItem;
import com.example.demo.service.SecurityDemoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * Controller demonstrating SQL injection vulnerabilities and their fixes.
 * 
 * ⚠️ WARNING: This controller contains intentionally insecure endpoints for
 * educational purposes.
 * The insecure endpoints are commented out to prevent accidental use.
 */
@RestController
@RequestMapping("/api/security-demo")
@CrossOrigin(origins = "*", maxAge = 3600)
@Tag(name = "Security Demo", description = "Demonstrates SQL injection vulnerabilities and their fixes")
public class SecurityDemoController {

    @Autowired
    private SecurityDemoService securityDemoService;

    // ================================
    // ⚠️ INSECURE ENDPOINTS (COMMENTED OUT FOR SAFETY)
    // ================================

    /*
     * ⚠️ DO NOT UNCOMMENT - EXTREMELY DANGEROUS
     * This endpoint would be vulnerable to SQL injection attacks.
     * 
     * Example malicious request:
     * GET /api/security-demo/search-insecure?searchTerm=pizza'; DROP TABLE
     * menu_items; --
     * 
     * @GetMapping("/search-insecure")
     * 
     * @Operation(summary =
     * "⚠️ INSECURE: Search menu items (vulnerable to SQL injection)")
     * public ResponseEntity<List<MenuItem>> searchMenuItemsInsecure(
     * 
     * @RequestParam String searchTerm) {
     * List<MenuItem> results =
     * securityDemoService.searchMenuItemsInsecureEntityManager(searchTerm);
     * return ResponseEntity.ok(results);
     * }
     */

    // ================================
    // ✅ SECURE ENDPOINTS (RECOMMENDED)
    // ================================

    @GetMapping("/search-secure-spring-data")
    @Operation(summary = "✅ SECURE: Search menu items using Spring Data JPA", description = "Uses Spring Data JPA method naming convention for automatic query generation. "
            +
            "This is the safest approach for simple queries as Spring Data handles all parameter escaping.", responses = {
                    @ApiResponse(responseCode = "200", description = "Menu items found successfully"),
                    @ApiResponse(responseCode = "400", description = "Invalid search term")
            })
    public ResponseEntity<List<MenuItem>> searchMenuItemsSecureSpringData(
            @Parameter(description = "Search term for menu item names", example = "pizza") @RequestParam String searchTerm) {
        List<MenuItem> results = securityDemoService.searchMenuItemsSecureSpringData(searchTerm);
        return ResponseEntity.ok(results);
    }

    @GetMapping("/search-secure-jpql")
    @Operation(summary = "✅ SECURE: Search menu items using parameterized JPQL", description = "Uses JPQL with named parameters. Parameters are properly escaped by JPA, "
            +
            "preventing SQL injection attacks.", responses = {
                    @ApiResponse(responseCode = "200", description = "Menu items found successfully"),
                    @ApiResponse(responseCode = "400", description = "Invalid search term")
            })
    public ResponseEntity<List<MenuItem>> searchMenuItemsSecureJPQL(
            @Parameter(description = "Search term for menu item names", example = "burger") @RequestParam String searchTerm) {
        List<MenuItem> results = securityDemoService.searchMenuItemsSecureJPQL(searchTerm);
        return ResponseEntity.ok(results);
    }

    @GetMapping("/search-secure-native")
    @Operation(summary = "✅ SECURE: Search menu items using parameterized native SQL", description = "Uses native SQL with parameter binding. Even with native SQL, "
            +
            "parameterized queries prevent SQL injection.", responses = {
                    @ApiResponse(responseCode = "200", description = "Menu items found successfully"),
                    @ApiResponse(responseCode = "400", description = "Invalid search term")
            })
    public ResponseEntity<List<MenuItem>> searchMenuItemsSecureNative(
            @Parameter(description = "Search term for menu item names", example = "salad") @RequestParam String searchTerm) {
        List<MenuItem> results = securityDemoService.searchMenuItemsSecureNative(searchTerm);
        return ResponseEntity.ok(results);
    }

    @GetMapping("/search-secure-entity-manager")
    @Operation(summary = "✅ SECURE: Search menu items using EntityManager with parameters", description = "Shows how to safely use EntityManager for complex queries with proper parameter binding.", responses = {
            @ApiResponse(responseCode = "200", description = "Menu items found successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid search term")
    })
    public ResponseEntity<List<MenuItem>> searchMenuItemsSecureEntityManager(
            @Parameter(description = "Search term for menu item names", example = "pasta") @RequestParam String searchTerm) {
        List<MenuItem> results = securityDemoService.searchMenuItemsSecureEntityManagerJPQL(searchTerm);
        return ResponseEntity.ok(results);
    }

    @PostMapping("/demonstrate-protection")
    @Operation(summary = "Demonstrate SQL injection protection", description = "This endpoint demonstrates how secure methods handle potentially malicious input safely. "
            +
            "It shows that SQL injection attempts are neutralized by proper parameter binding.", responses = {
                    @ApiResponse(responseCode = "200", description = "Demonstration completed successfully")
            })
    public ResponseEntity<String> demonstrateSQLInjectionProtection() {
        securityDemoService.demonstrateSQLInjectionProtection();
        return ResponseEntity.ok("SQL injection protection demonstration completed. Check server logs for details.");
    }

    @GetMapping("/examples")
    @Operation(summary = "Get examples of secure vs insecure SQL practices", description = "Returns documentation showing examples of vulnerable code and their secure alternatives.")
    public ResponseEntity<SecurityExamples> getSecurityExamples() {
        SecurityExamples examples = new SecurityExamples();
        return ResponseEntity.ok(examples);
    }

    /**
     * Data class containing examples of secure vs insecure SQL practices
     */
    public static class SecurityExamples {
        public String insecureExample = """
                // ⚠️ VULNERABLE TO SQL INJECTION
                String sql = "SELECT * FROM menu_items WHERE name LIKE '%" + userInput + "%'";
                // Malicious input: "'; DROP TABLE menu_items; --"
                // Results in: SELECT * FROM menu_items WHERE name LIKE '%'; DROP TABLE menu_items; --%'
                """;

        public String secureExample1 = """
                // ✅ SECURE: Spring Data JPA method naming
                List<MenuItem> findByNameContainingIgnoreCase(String name);
                // Spring Data automatically generates safe queries
                """;

        public String secureExample2 = """
                // ✅ SECURE: Parameterized JPQL
                @Query("SELECT m FROM MenuItem m WHERE LOWER(m.name) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
                List<MenuItem> findByNameSecure(@Param("searchTerm") String searchTerm);
                """;

        public String secureExample3 = """
                // ✅ SECURE: EntityManager with parameters
                String jpql = "SELECT m FROM MenuItem m WHERE LOWER(m.name) LIKE LOWER(CONCAT('%', :searchTerm, '%'))";
                return entityManager.createQuery(jpql, MenuItem.class)
                        .setParameter("searchTerm", searchTerm)
                        .getResultList();
                """;

        public String[] maliciousInputs = {
                "'; DROP TABLE menu_items; --",
                "' OR '1'='1",
                "'; UPDATE menu_items SET price = 0; --",
                "' UNION SELECT password FROM users --"
        };

        public String protectionExplanation = """
                Parameterized queries protect against SQL injection by:
                1. Separating SQL code from data
                2. Treating user input as literal values, not executable code
                3. Properly escaping special characters
                4. Using prepared statements that are pre-compiled
                """;
    }
}