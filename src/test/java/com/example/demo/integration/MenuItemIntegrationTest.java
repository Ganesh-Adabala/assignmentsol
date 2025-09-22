package com.example.demo.integration;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.entity.MenuItem;
import com.example.demo.repository.MenuItemRepository;
import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
@Transactional
class MenuItemIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private MenuItemRepository menuItemRepository;

    @Test
    void testFullCRUDCycle_WithSQLitePersistence() throws Exception {
        // Step 1: Verify database is initially empty
        assertThat(menuItemRepository.count()).isEqualTo(0);

        // Step 2: CREATE - POST a new menu item
        MenuItem newMenuItem = new MenuItem();
        newMenuItem.setName("Integration Test Pizza");
        newMenuItem.setDescription("A delicious pizza for integration testing");
        newMenuItem.setPrice(new BigDecimal("18.99"));
        newMenuItem.setCategory("Pizza");
        newMenuItem.setDietaryTag("Vegetarian");

        MvcResult createResult = mockMvc.perform(post("/api/menu")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(newMenuItem)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("Integration Test Pizza"))
                .andExpect(jsonPath("$.price").value(18.99))
                .andReturn();

        // Extract the created item ID from response
        String responseJson = createResult.getResponse().getContentAsString();
        MenuItem createdMenuItem = objectMapper.readValue(responseJson, MenuItem.class);
        Long createdId = createdMenuItem.getId();

        // Step 3: Verify item was persisted to SQLite database
        assertThat(menuItemRepository.count()).isEqualTo(1);
        Optional<MenuItem> persistedItem = menuItemRepository.findById(createdId);
        assertThat(persistedItem).isPresent();
        assertThat(persistedItem.get().getName()).isEqualTo("Integration Test Pizza");
        assertThat(persistedItem.get().getPrice()).isEqualTo(new BigDecimal("18.99"));

        // Step 4: READ - GET the created item
        mockMvc.perform(get("/api/menu/{id}", createdId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(createdId))
                .andExpect(jsonPath("$.name").value("Integration Test Pizza"))
                .andExpect(jsonPath("$.description").value("A delicious pizza for integration testing"))
                .andExpect(jsonPath("$.price").value(18.99))
                .andExpect(jsonPath("$.category").value("Pizza"))
                .andExpect(jsonPath("$.dietaryTag").value("Vegetarian"));

        // Step 5: READ ALL - GET all menu items
        mockMvc.perform(get("/api/menu"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(createdId))
                .andExpect(jsonPath("$[0].name").value("Integration Test Pizza"));

        // Step 6: UPDATE - PUT to modify the item
        MenuItem updatedMenuItem = new MenuItem();
        updatedMenuItem.setName("Updated Integration Pizza");
        updatedMenuItem.setDescription("Updated description for testing");
        updatedMenuItem.setPrice(new BigDecimal("22.99"));
        updatedMenuItem.setCategory("Gourmet Pizza");
        updatedMenuItem.setDietaryTag("Vegan");

        mockMvc.perform(put("/api/menu/{id}", createdId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updatedMenuItem)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(createdId))
                .andExpect(jsonPath("$.name").value("Updated Integration Pizza"))
                .andExpect(jsonPath("$.price").value(22.99))
                .andExpect(jsonPath("$.category").value("Gourmet Pizza"))
                .andExpect(jsonPath("$.dietaryTag").value("Vegan"));

        // Step 7: Verify update was persisted to SQLite
        Optional<MenuItem> updatedPersistedItem = menuItemRepository.findById(createdId);
        assertThat(updatedPersistedItem).isPresent();
        assertThat(updatedPersistedItem.get().getName()).isEqualTo("Updated Integration Pizza");
        assertThat(updatedPersistedItem.get().getPrice()).isEqualTo(new BigDecimal("22.99"));
        assertThat(updatedPersistedItem.get().getCategory()).isEqualTo("Gourmet Pizza");

        // Step 8: DELETE - Remove the item
        mockMvc.perform(delete("/api/menu/{id}", createdId))
                .andExpect(status().isNoContent());

        // Step 9: Verify item was deleted from SQLite database
        assertThat(menuItemRepository.count()).isEqualTo(0);
        Optional<MenuItem> deletedItem = menuItemRepository.findById(createdId);
        assertThat(deletedItem).isEmpty();

        // Step 10: Verify GET returns 404 for deleted item
        mockMvc.perform(get("/api/menu/{id}", createdId))
                .andExpect(status().isNotFound());
    }

    @Test
    void testMultipleItemsPersistence() throws Exception {
        // Create multiple items
        MenuItem pizza = createMenuItem("Margherita Pizza", "Classic Italian pizza", "14.99", "Pizza", "Vegetarian");
        MenuItem burger = createMenuItem("Beef Burger", "Juicy beef burger with fries", "12.99", "Burger", "None");
        MenuItem salad = createMenuItem("Caesar Salad", "Fresh romaine with caesar dressing", "9.99", "Salad",
                "Vegetarian");

        Long pizzaId = createMenuItemViaAPI(pizza);
        Long burgerId = createMenuItemViaAPI(burger);
        Long saladId = createMenuItemViaAPI(salad);

        // Verify all items are persisted
        assertThat(menuItemRepository.count()).isEqualTo(3);

        // Verify GET all returns all items
        mockMvc.perform(get("/api/menu"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(3));

        // Verify individual items can be retrieved
        mockMvc.perform(get("/api/menu/{id}", pizzaId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Margherita Pizza"));

        mockMvc.perform(get("/api/menu/{id}", burgerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Beef Burger"));

        mockMvc.perform(get("/api/menu/{id}", saladId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Caesar Salad"));

        // Clean up - delete all items
        mockMvc.perform(delete("/api/menu/{id}", pizzaId)).andExpect(status().isNoContent());
        mockMvc.perform(delete("/api/menu/{id}", burgerId)).andExpect(status().isNoContent());
        mockMvc.perform(delete("/api/menu/{id}", saladId)).andExpect(status().isNoContent());

        // Verify all items deleted
        assertThat(menuItemRepository.count()).isEqualTo(0);
    }

    @Test
    void testErrorHandling_WithDatabasePersistence() throws Exception {
        // Test 404 for non-existent item
        mockMvc.perform(get("/api/menu/999"))
                .andExpect(status().isNotFound());

        // Test 404 for updating non-existent item
        MenuItem updateItem = createMenuItem("Non-existent", "Should not work", "10.00", "Test", "None");
        mockMvc.perform(put("/api/menu/999")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateItem)))
                .andExpect(status().isNotFound());

        // Test 404 for deleting non-existent item
        mockMvc.perform(delete("/api/menu/999"))
                .andExpect(status().isNotFound());

        // Verify database remains empty
        assertThat(menuItemRepository.count()).isEqualTo(0);
    }

    // Helper methods
    private MenuItem createMenuItem(String name, String description, String price, String category, String dietaryTag) {
        MenuItem item = new MenuItem();
        item.setName(name);
        item.setDescription(description);
        item.setPrice(new BigDecimal(price));
        item.setCategory(category);
        item.setDietaryTag(dietaryTag);
        return item;
    }

    private Long createMenuItemViaAPI(MenuItem menuItem) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/menu")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(menuItem)))
                .andExpect(status().isCreated())
                .andReturn();

        String responseJson = result.getResponse().getContentAsString();
        MenuItem created = objectMapper.readValue(responseJson, MenuItem.class);
        return created.getId();
    }
}