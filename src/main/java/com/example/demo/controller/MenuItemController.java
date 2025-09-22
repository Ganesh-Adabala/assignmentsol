package com.example.demo.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.entity.MenuItem;
import com.example.demo.service.MenuItemService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/menu-items")
@CrossOrigin(origins = "*", maxAge = 3600)
@Tag(name = "Menu Items", description = "API for managing restaurant menu items")
public class MenuItemController {

    @Autowired
    private MenuItemService menuItemService;

    @Operation(summary = "Create a new menu item", description = "Creates a new menu item with the provided details. All required fields must be provided and valid.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Menu item created successfully", content = @Content(mediaType = "application/json", schema = @Schema(implementation = MenuItem.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input data provided", content = @Content)
    })
    @PostMapping
    public ResponseEntity<MenuItem> createMenuItem(
            @Parameter(description = "Menu item details to create", required = true) @Valid @RequestBody MenuItem menuItem) {
        MenuItem savedMenuItem = menuItemService.save(menuItem);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedMenuItem);
    }

    @Operation(summary = "Get all menu items", description = "Retrieves a list of all menu items in the restaurant.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "List of menu items retrieved successfully", content = @Content(mediaType = "application/json", schema = @Schema(implementation = MenuItem.class)))
    })
    @GetMapping
    public ResponseEntity<List<MenuItem>> getAllMenuItems() {
        List<MenuItem> menuItems = menuItemService.getAll();
        return ResponseEntity.ok(menuItems);
    }

    @Operation(summary = "Get menu item by ID", description = "Retrieves a specific menu item by its unique identifier.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Menu item found and retrieved successfully", content = @Content(mediaType = "application/json", schema = @Schema(implementation = MenuItem.class))),
            @ApiResponse(responseCode = "404", description = "Menu item not found with the provided ID", content = @Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<MenuItem> getMenuItemById(
            @Parameter(description = "Unique identifier of the menu item", required = true, example = "1") @PathVariable Long id) {
        Optional<MenuItem> menuItem = menuItemService.getById(id);
        if (menuItem.isPresent()) {
            return ResponseEntity.ok(menuItem.get());
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @Operation(summary = "Update an existing menu item", description = "Updates an existing menu item with the provided details. The menu item must exist.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Menu item updated successfully", content = @Content(mediaType = "application/json", schema = @Schema(implementation = MenuItem.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input data provided", content = @Content),
            @ApiResponse(responseCode = "404", description = "Menu item not found with the provided ID", content = @Content)
    })
    @PutMapping("/{id}")
    public ResponseEntity<MenuItem> updateMenuItem(
            @Parameter(description = "Unique identifier of the menu item to update", required = true, example = "1") @PathVariable Long id,
            @Parameter(description = "Updated menu item details", required = true) @Valid @RequestBody MenuItem menuItem) {
        try {
            MenuItem updatedMenuItem = menuItemService.update(id, menuItem);
            return ResponseEntity.ok(updatedMenuItem);
        } catch (EntityNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @Operation(summary = "Delete a menu item", description = "Deletes an existing menu item by its unique identifier.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Menu item deleted successfully", content = @Content),
            @ApiResponse(responseCode = "404", description = "Menu item not found with the provided ID", content = @Content)
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMenuItem(
            @Parameter(description = "Unique identifier of the menu item to delete", required = true, example = "1") @PathVariable Long id) {
        try {
            menuItemService.delete(id);
            return ResponseEntity.noContent().build();
        } catch (EntityNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }
}