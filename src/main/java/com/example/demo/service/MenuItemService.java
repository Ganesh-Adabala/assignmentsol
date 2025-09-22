package com.example.demo.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.demo.entity.MenuItem;
import com.example.demo.repository.MenuItemRepository;

import jakarta.persistence.EntityNotFoundException;

@Service
public class MenuItemService {

    @Autowired
    private MenuItemRepository menuItemRepository;

    /**
     * Create a new menu item
     * 
     * @param menuItem the menu item to create
     * @return the saved menu item
     */
    public MenuItem create(MenuItem menuItem) {
        return menuItemRepository.save(menuItem);
    }

    /**
     * Get all menu items
     * 
     * @return list of all menu items
     */
    public List<MenuItem> getAll() {
        return menuItemRepository.findAll();
    }

    /**
     * Get menu item by ID
     * 
     * @param id the menu item ID
     * @return optional containing the menu item if found
     */
    public Optional<MenuItem> getById(Long id) {
        return menuItemRepository.findById(id);
    }

    /**
     * Update an existing menu item
     * 
     * @param id       the ID of the menu item to update
     * @param menuItem the updated menu item data
     * @return the updated menu item
     * @throws EntityNotFoundException if menu item with given ID is not found
     */
    public MenuItem update(Long id, MenuItem menuItem) {
        Optional<MenuItem> existingMenuItem = menuItemRepository.findById(id);
        if (existingMenuItem.isEmpty()) {
            throw new EntityNotFoundException("MenuItem with id " + id + " not found");
        }

        MenuItem itemToUpdate = existingMenuItem.get();
        itemToUpdate.setName(menuItem.getName());
        itemToUpdate.setDescription(menuItem.getDescription());
        itemToUpdate.setPrice(menuItem.getPrice());
        itemToUpdate.setCategory(menuItem.getCategory());
        itemToUpdate.setDietaryTag(menuItem.getDietaryTag());

        return menuItemRepository.save(itemToUpdate);
    }

    /**
     * Delete a menu item by ID
     * 
     * @param id the ID of the menu item to delete
     * @throws EntityNotFoundException if menu item with given ID is not found
     */
    public void delete(Long id) {
        if (!menuItemRepository.existsById(id)) {
            throw new EntityNotFoundException("MenuItem with id " + id + " not found");
        }
        menuItemRepository.deleteById(id);
    }

    // Keep the existing save method for backward compatibility
    public MenuItem save(MenuItem menuItem) {
        return menuItemRepository.save(menuItem);
    }
}