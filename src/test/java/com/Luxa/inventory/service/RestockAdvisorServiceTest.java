package com.Luxa.inventory.service;

import com.Luxa.inventory.model.Product;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RestockAdvisorServiceTest {

    private final RestockAdvisorService service = new RestockAdvisorService();

    private Product paneer() {
        Product p = new Product();
        p.setName("Paneer 200g");
        p.setQuantity(3);
        p.setPrice(new BigDecimal("89.00"));
        return p;
    }

    @Test
    void returnsTheFieldsThePageReads() throws Exception {
        String raw = """
                {"summary":"Low","recommendations":[
                  {"product_name":"Paneer 200g","recommended_order_qty":10,"reason":"Below threshold"},
                  {"product_name":"Invented","recommended_order_qty":5,"reason":"x"}],
                 "insights":["One"]}""";

        Map<String, Object> result = service.parseAdvice(raw, List.of(paneer()));

        assertEquals("warning", result.get("urgency_level"));
        assertEquals(new BigDecimal("890.00"), result.get("total_restock_cost"));
        assertEquals(1, ((List<?>) result.get("recommendations")).size());
        assertEquals(List.of("One"), result.get("insights"));
    }

    @Test
    void rejectsTheOldResponseShape() {
        assertThrows(IllegalStateException.class,
                () -> service.parseAdvice("{\"restock_recommendations\":[]}", List.of(paneer())));
    }
}
