package com.example.demo.controller;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.demo.entity.MenuItem;
import com.example.demo.service.MenuItemService;
import com.fasterxml.jackson.databind.ObjectMapper;

@WebMvcTest(MenuItemController.class)
class MenuItemControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private MenuItemService menuItemService;

    @Test
    void testCreateMenuItem_ShouldReturnSavedMenuItem() throws Exception {
        // Given
        MenuItem inputMenuItem = new MenuItem();
        inputMenuItem.setName("Margherita Pizza");
        inputMenuItem.setDescription("Classic pizza with tomato sauce, mozzarella, and fresh basil");
        inputMenuItem.setPrice(new BigDecimal("12.99"));
        inputMenuItem.setCategory("Pizza");
        inputMenuItem.setDietaryTag("Vegetarian");

        MenuItem savedMenuItem = new MenuItem();
        savedMenuItem.setId(1L);
        savedMenuItem.setName("Margherita Pizza");
        savedMenuItem.setDescription("Classic pizza with tomato sauce, mozzarella, and fresh basil");
        savedMenuItem.setPrice(new BigDecimal("12.99"));
        savedMenuItem.setCategory("Pizza");
        savedMenuItem.setDietaryTag("Vegetarian");

        // Mock the service save method
        when(menuItemService.save(any(MenuItem.class))).thenReturn(savedMenuItem);

        // When & Then
        mockMvc.perform(post("/api/menu")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(inputMenuItem)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Margherita Pizza"))
                .andExpect(jsonPath("$.price").value(12.99))
                .andExpect(
                        jsonPath("$.description").value("Classic pizza with tomato sauce, mozzarella, and fresh basil"))
                .andExpect(jsonPath("$.category").value("Pizza"))
                .andExpect(jsonPath("$.dietaryTag").value("Vegetarian"));
    }

    @Test
    void testCreateMenuItem_WithInvalidData_ShouldReturnBadRequest() throws Exception {
        // Given - MenuItem with missing required fields
        MenuItem invalidMenuItem = new MenuItem();
        invalidMenuItem.setDescription("Pizza without name and price");

        // When & Then
        mockMvc.perform(post("/api/menu")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidMenuItem)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testCreateMenuItem_WithNullName_ShouldReturnBadRequest() throws Exception {
        // Given
        MenuItem menuItemWithNullName = new MenuItem();
        menuItemWithNullName.setName(null);
        menuItemWithNullName.setPrice(new BigDecimal("10.99"));
        menuItemWithNullName.setCategory("Appetizer");

        // When & Then
        mockMvc.perform(post("/api/menu")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(menuItemWithNullName)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testCreateMenuItem_WithNegativePrice_ShouldReturnBadRequest() throws Exception {
        // Given
        MenuItem menuItemWithNegativePrice = new MenuItem();
        menuItemWithNegativePrice.setName("Invalid Item");
        menuItemWithNegativePrice.setPrice(new BigDecimal("-5.00"));
        menuItemWithNegativePrice.setCategory("Test");

        // When & Then
        mockMvc.perform(post("/api/menu")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(menuItemWithNegativePrice)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testGetAllMenuItems_ShouldReturnList() throws Exception {
        // Given
        MenuItem menuItem1 = new MenuItem();
        menuItem1.setId(1L);
        menuItem1.setName("Pizza Margherita");
        menuItem1.setPrice(new BigDecimal("12.99"));
        menuItem1.setCategory("Pizza");

        MenuItem menuItem2 = new MenuItem();
        menuItem2.setId(2L);
        menuItem2.setName("Burger");
        menuItem2.setPrice(new BigDecimal("8.99"));
        menuItem2.setCategory("Main Course");

        List<MenuItem> menuItems = Arrays.asList(menuItem1, menuItem2);

        // Mock the service getAll method
        when(menuItemService.getAll()).thenReturn(menuItems);

        // When & Then
        mockMvc.perform(get("/api/menu"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].name").value("Pizza Margherita"))
                .andExpect(jsonPath("$[0].price").value(12.99))
                .andExpect(jsonPath("$[1].id").value(2L))
                .andExpect(jsonPath("$[1].name").value("Burger"))
                .andExpect(jsonPath("$[1].price").value(8.99));
    }

    @Test
    void testGetMenuItemById_WhenExists_ShouldReturnMenuItem() throws Exception {
        // Given
        Long menuItemId = 1L;
        MenuItem menuItem = new MenuItem();
        menuItem.setId(menuItemId);
        menuItem.setName("Caesar Salad");
        menuItem.setDescription("Fresh romaine lettuce with caesar dressing");
        menuItem.setPrice(new BigDecimal("9.99"));
        menuItem.setCategory("Salad");
        menuItem.setDietaryTag("Vegetarian");

        // Mock the service getById method
        when(menuItemService.getById(eq(menuItemId))).thenReturn(Optional.of(menuItem));

        // When & Then
        mockMvc.perform(get("/api/menu/{id}", menuItemId))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Caesar Salad"))
                .andExpect(jsonPath("$.description").value("Fresh romaine lettuce with caesar dressing"))
                .andExpect(jsonPath("$.price").value(9.99))
                .andExpect(jsonPath("$.category").value("Salad"))
                .andExpect(jsonPath("$.dietaryTag").value("Vegetarian"));
    }

    @Test
    void testGetMenuItemById_WhenNotFound_ShouldReturn404() throws Exception {
        // Given
        Long nonExistentId = 999L;

        // Mock the service getById method to return empty Optional
        when(menuItemService.getById(eq(nonExistentId))).thenReturn(Optional.empty());

        // When & Then
        mockMvc.perform(get("/api/menu/{id}", nonExistentId))
                .andExpect(status().isNotFound());
    }

    @Test
    void testUpdateMenuItem_ShouldReturnUpdatedMenuItem() throws Exception {
        // Given
        Long menuItemId = 1L;
        MenuItem inputMenuItem = new MenuItem();
        inputMenuItem.setName("Updated Pizza");
        inputMenuItem.setDescription("Updated description with new ingredients");
        inputMenuItem.setPrice(new BigDecimal("15.99"));
        inputMenuItem.setCategory("Pizza");
        inputMenuItem.setDietaryTag("Vegetarian");

        MenuItem updatedMenuItem = new MenuItem();
        updatedMenuItem.setId(menuItemId);
        updatedMenuItem.setName("Updated Pizza");
        updatedMenuItem.setDescription("Updated description with new ingredients");
        updatedMenuItem.setPrice(new BigDecimal("15.99"));
        updatedMenuItem.setCategory("Pizza");
        updatedMenuItem.setDietaryTag("Vegetarian");

        // Mock the service update method
        when(menuItemService.update(eq(menuItemId), any(MenuItem.class))).thenReturn(updatedMenuItem);

        // When & Then
        mockMvc.perform(put("/api/menu/{id}", menuItemId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(inputMenuItem)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Updated Pizza"))
                .andExpect(jsonPath("$.description").value("Updated description with new ingredients"))
                .andExpect(jsonPath("$.price").value(15.99))
                .andExpect(jsonPath("$.category").value("Pizza"))
                .andExpect(jsonPath("$.dietaryTag").value("Vegetarian"));
    }

    @Test
    void testDeleteMenuItem_ShouldReturnNoContent() throws Exception {
        // Given
        Long menuItemId = 1L;

        // Mock the service delete method (void method, so we use doNothing or just let
        // it run)
        // Since delete method throws EntityNotFoundException for non-existent items,
        // we don't need to mock anything for successful deletion

        // When & Then
        mockMvc.perform(delete("/api/menu/{id}", menuItemId))
                .andExpect(status().isNoContent());
    }
}