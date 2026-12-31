package com.Luxa.inventory;

import com.Luxa.inventory.model.Product;
import com.Luxa.inventory.repository.ProductRepository;
import com.Luxa.inventory.repository.SaleTransactionRepository;
import com.Luxa.inventory.repository.StockMovementRepository;
import com.Luxa.inventory.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** SEC-01, SEC-02 and SEC-05: who may change data. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class WriteAccessTest {

    @Autowired MockMvc mockMvc;
    @Autowired ProductRepository products;
    @Autowired SaleTransactionRepository sales;
    @Autowired StockMovementRepository movements;
    @Autowired UserRepository users;

    private Long productId;

    @BeforeEach
    void setUp() {
        Product p = new Product();
        p.setName("Test Rice");
        p.setCategory("Grains");
        p.setPrice(new BigDecimal("10.00"));
        p.setQuantity(10);
        productId = products.saveAndFlush(p).getId();
    }

    private List<MockHttpServletRequestBuilder> writes() {
        String stock = "{\"productId\":" + productId + ",\"quantity\":1}";
        String product = "{\"name\":\"Sneaky\",\"category\":\"X\",\"quantity\":1,\"price\":1}";
        return List.of(
                post("/sales").param("productId", productId.toString()).param("quantity", "1"),
                post("/api/v1/sales").contentType(MediaType.APPLICATION_JSON).content(stock),
                post("/api/v1/stock/receive").contentType(MediaType.APPLICATION_JSON).content(stock),
                post("/api/products").contentType(MediaType.APPLICATION_JSON).content(product),
                multipart("/api/scan").file("file", new byte[]{1}),
                multipart("/api/bulk-scan").file("images", new byte[]{1}),
                post("/add-product").param("name", "Sneaky").param("category", "X")
                        .param("quantity", "1").param("price", "1"),
                post("/update-product/" + productId).param("name", "Changed").param("category", "X")
                        .param("quantity", "1").param("price", "1"),
                post("/delete-product/" + productId),
                post("/api/users").content("{}"),
                put("/api/users/1").content("{}"),
                delete("/api/users/1"));
    }

    private void assertNothingChanged(long productCount) {
        assertThat(products.count()).isEqualTo(productCount);
        assertThat(products.findById(productId).orElseThrow().getQuantity()).isEqualTo(10);
        assertThat(products.findById(productId).orElseThrow().getName()).isEqualTo("Test Rice");
        assertThat(sales.count()).isZero();
        assertThat(movements.count()).isZero();
    }

    @Test
    @WithMockUser(roles = "VIEWER")
    void viewerIsRefusedEveryWrite() throws Exception {
        long before = products.count();
        for (MockHttpServletRequestBuilder request : writes()) {
            mockMvc.perform(request.with(csrf())).andExpect(status().isForbidden());
        }
        assertNothingChanged(before);
    }

    @Test
    void visitorIsSentToLoginOnEveryWrite() throws Exception {
        long before = products.count();
        for (MockHttpServletRequestBuilder request : writes()) {
            mockMvc.perform(request.with(csrf()))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrlPattern("**/login"));
        }
        assertNothingChanged(before);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminCanStillSellAndReceive() throws Exception {
        String body = "{\"productId\":" + productId + ",\"quantity\":2}";
        mockMvc.perform(post("/api/v1/sales").with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/v1/stock/receive").with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk());
        assertThat(products.findById(productId).orElseThrow().getQuantity()).isEqualTo(10);
        assertThat(movements.count()).isEqualTo(2);
    }

    @Test
    void registrationIsOffByDefault() throws Exception {
        long before = users.count();
        mockMvc.perform(get("/register")).andExpect(status().isNotFound());
        mockMvc.perform(post("/register").with(csrf())
                .param("username", "stranger").param("password", "secret123"))
                .andExpect(status().isNotFound());
        assertThat(users.count()).isEqualTo(before);
    }
}
