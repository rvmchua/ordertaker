package com.rvmc.ordertaker;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:ordertaker-cors;MODE=PostgreSQL",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.flyway.enabled=false",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "CORS_ALLOWED_ORIGINS=http://localhost:5173, https://example.netlify.app"
})
class CorsAllowedOriginsTests {
    @Autowired private MockMvc mockMvc;

    @Test
    void corsPreflight_shouldAllowConfiguredNetlifyOrigin() throws Exception {
        mockMvc.perform(options("/api/v1/customers/cart")
                        .header("Origin", "https://example.netlify.app")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "https://example.netlify.app"));
    }

    @Test
    void corsPreflight_shouldRejectUnconfiguredOrigin() throws Exception {
        mockMvc.perform(options("/api/v1/customers/cart")
                        .header("Origin", "https://unlisted.netlify.app")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isForbidden());
    }
}
