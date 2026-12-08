package com.example.demo.interfaces;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Verifica el filtro de Rate Limiting (Bucket4j): con un límite bajo, superar el
 * cupo de peticiones devuelve 429 Too Many Requests.
 */
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = "app.rate-limit.peticiones-por-minuto=3")
class RateLimitTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void superarElLimite_devuelve429() throws Exception {
        String body = "{\"username\":\"jugador\",\"password\":\"jugador123\"}";
        // Las primeras 3 peticiones consumen el cupo.
        for (int i = 0; i < 3; i++) {
            mvc.perform(post("/api/v1/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(body))
                .andExpect(status().isOk());
        }
        // La 4ta supera el límite -> 429.
        mvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isTooManyRequests());
    }
}
