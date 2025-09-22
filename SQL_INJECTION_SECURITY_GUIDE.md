# SQL Injection Security Guide

This document demonstrates SQL injection vulnerabilities and their prevention in Spring Boot applications.

## ⚠️ What is SQL Injection?

SQL injection is a security vulnerability that occurs when user input is directly concatenated into SQL queries without proper sanitization. Attackers can inject malicious SQL code to:

- Access unauthorized data
- Modify or delete data
- Drop tables or entire databases
- Bypass authentication
- Execute administrative operations

## 🚨 Vulnerable Code Examples

### 1. String Concatenation (NEVER DO THIS!)

```java
// ⚠️ EXTREMELY DANGEROUS
public List<MenuItem> searchInsecure(String searchTerm) {
    String sql = "SELECT * FROM menu_items WHERE name LIKE '%" + searchTerm + "%'";
    Query query = entityManager.createNativeQuery(sql, MenuItem.class);
    return query.getResultList();
}
```

**Attack Example:**

- Input: `pizza'; DROP TABLE menu_items; --`
- Resulting SQL: `SELECT * FROM menu_items WHERE name LIKE '%pizza'; DROP TABLE menu_items; --%'`
- Result: Database table deleted!

### 2. Repository with String Concatenation

```java
// ⚠️ VULNERABLE REPOSITORY METHOD
@Query(value = "SELECT * FROM menu_items WHERE name LIKE '%" + "#{#searchTerm}" + "%'", nativeQuery = true)
List<MenuItem> findByNameInsecure(@Param("searchTerm") String searchTerm);
```

## ✅ Secure Solutions

### 1. Spring Data JPA Method Naming (Recommended)

```java
// ✅ SAFEST APPROACH
public interface MenuItemRepository extends JpaRepository<MenuItem, Long> {
    List<MenuItem> findByNameContainingIgnoreCase(String name);
}
```

**Why it's secure:**

- Spring Data automatically generates safe queries
- No SQL injection possible
- Clean, readable code
- Type-safe

### 2. Parameterized JPQL Queries

```java
// ✅ SECURE JPQL
@Query("SELECT m FROM MenuItem m WHERE LOWER(m.name) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
List<MenuItem> findByNameSecure(@Param("searchTerm") String searchTerm);
```

**Why it's secure:**

- Named parameters (`:searchTerm`) are properly escaped
- JPA handles all sanitization
- Separation of SQL structure from data

### 3. Parameterized Native SQL

```java
// ✅ SECURE NATIVE SQL
@Query(value = "SELECT * FROM menu_items WHERE LOWER(name) LIKE LOWER(CONCAT('%', :searchTerm, '%'))", nativeQuery = true)
List<MenuItem> findByNameSecureNative(@Param("searchTerm") String searchTerm);
```

**Why it's secure:**

- Uses named parameters even in native SQL
- Database driver handles parameter escaping
- Maintains SQL flexibility while staying secure

### 4. EntityManager with Parameters

```java
// ✅ SECURE ENTITYMANAGER USAGE
public List<MenuItem> searchSecure(String searchTerm) {
    String jpql = "SELECT m FROM MenuItem m WHERE LOWER(m.name) LIKE LOWER(CONCAT('%', :searchTerm, '%'))";
    return entityManager.createQuery(jpql, MenuItem.class)
            .setParameter("searchTerm", searchTerm)
            .getResultList();
}
```

**Why it's secure:**

- Uses `setParameter()` method for parameter binding
- JPA EntityManager handles escaping
- Works for both JPQL and native SQL

### 5. Positional Parameters

```java
// ✅ SECURE WITH POSITIONAL PARAMETERS
public List<MenuItem> searchSecurePositional(String searchTerm) {
    String jpql = "SELECT m FROM MenuItem m WHERE LOWER(m.name) LIKE LOWER(CONCAT('%', ?1, '%'))";
    return entityManager.createQuery(jpql, MenuItem.class)
            .setParameter(1, searchTerm)
            .getResultList();
}
```

## 🛡️ Best Practices

### 1. Always Use Parameterized Queries

- Never concatenate user input directly into SQL
- Use named parameters (`:param`) or positional parameters (`?1`)
- Let the framework handle escaping

### 2. Prefer Spring Data JPA Methods

- Use method naming conventions when possible
- They're automatically secure and type-safe
- Examples: `findByNameContaining`, `findByPriceLessThan`

### 3. Input Validation

```java
@GetMapping("/search")
public ResponseEntity<List<MenuItem>> search(
        @RequestParam
        @Size(min = 1, max = 100, message = "Search term must be 1-100 characters")
        @Pattern(regexp = "^[a-zA-Z0-9\\s-']+$", message = "Invalid characters in search term")
        String searchTerm) {
    // Process search...
}
```

### 4. Use @Query Annotation Properly

```java
// ✅ CORRECT
@Query("SELECT m FROM MenuItem m WHERE m.category = :category")
List<MenuItem> findByCategory(@Param("category") String category);

// ⚠️ INCORRECT
@Query("SELECT m FROM MenuItem m WHERE m.category = '" + "#{#category}" + "'")
List<MenuItem> findByCategoryWrong(@Param("category") String category);
```

## 🧪 Testing Security

### Test with Malicious Input

```java
@Test
public void testSQLInjectionProtection() {
    String maliciousInput = "'; DROP TABLE menu_items; --";

    // This should return empty list or throw exception, not drop table
    List<MenuItem> result = repository.findByNameContainingIgnoreCase(maliciousInput);

    // Verify database is still intact
    assertThat(repository.count()).isGreaterThan(0);
}
```

### Common Attack Patterns to Test

- `'; DROP TABLE menu_items; --`
- `' OR '1'='1`
- `' UNION SELECT password FROM users --`
- `'; UPDATE menu_items SET price = 0; --`

## 📋 Security Checklist

- [ ] No string concatenation in SQL queries
- [ ] All user input uses parameterized queries
- [ ] Input validation on controller methods
- [ ] Regular security testing with malicious input
- [ ] Code review for SQL injection vulnerabilities
- [ ] Use static analysis tools (SpotBugs, SonarQube)

## 🔍 Code Review Red Flags

Watch out for these patterns:

```java
// 🚨 RED FLAGS
"SELECT * FROM table WHERE column = '" + userInput + "'"
"... WHERE name LIKE '%" + searchTerm + "%'"
createNativeQuery("SELECT * FROM " + tableName)
"UPDATE table SET column = " + userValue
```

## 📚 Additional Resources

- [OWASP SQL Injection Prevention Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/SQL_Injection_Prevention_Cheat_Sheet.html)
- [Spring Data JPA Reference](https://docs.spring.io/spring-data/jpa/docs/current/reference/html/)
- [JPA Query Language (JPQL) Guide](https://docs.oracle.com/javaee/6/tutorial/doc/bnbtg.html)

Remember: **When in doubt, use Spring Data JPA method naming conventions. They're secure by default!**
