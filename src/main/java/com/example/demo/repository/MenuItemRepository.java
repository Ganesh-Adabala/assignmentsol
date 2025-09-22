package com.example.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.entity.MenuItem;

@Repository
public interface MenuItemRepository extends JpaRepository<MenuItem, Long> {

    /**
     * Find menu items by name containing the given string (case-insensitive)
     * 
     * @param name the name to search for
     * @return list of menu items matching the search criteria
     */
    List<MenuItem> findByNameContainingIgnoreCase(String name);
}