package com.example.demo.interfaces;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.jayway.jsonpath.JsonPath;

/**
 * Tests de integración de la API con seguridad real: verifican el acceso
 * autenticado con JWT (401 sin token, 201 con token) y la validación de reglas
 * (200 jugada válida, 422 jugada inválida).
 */
@SpringBootTest
@AutoConfigureMockMvc
class GameApiIntegrationTest {

    @Autowired
    private MockMvc mvc;

    private String login() throws Exception {
        MvcResult res = mvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"jugador\",\"password\":\"jugador123\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.token").exists())
            .andReturn();
        return JsonPath.read(res.getResponse().getContentAsString(), "$.token");
    }

    @Test
    void crearPartidaSinToken_devuelve401() throws Exception {
        mvc.perform(post("/api/v1/games"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void loginConCredencialesInvalidas_devuelve401() throws Exception {
        mvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"jugador\",\"password\":\"incorrecta\"}"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void flujoCompleto_crearJugarValidaEInvalida() throws Exception {
        String token = login();

        String bearer = "Bearer " + token;
        MvcResult creada = mvc.perform(post("/api/v1/games").header("Authorization", bearer))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.disponibles.length()").value(36))
            .andReturn();
        String cuerpo = creada.getResponse().getContentAsString();

        long partidaId = ((Number) JsonPath.read(cuerpo, "$.id")).longValue();
        long primerMonolito = ((Number) JsonPath.read(cuerpo, "$.disponibles[0].id")).longValue();

        // GET del estado
        mvc.perform(get("/api/v1/games/" + partidaId).header("Authorization", bearer))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.estado").value("EN_CURSO"));

        // Jugada válida: primer nivel -> 200
        mvc.perform(post("/api/v1/games/" + partidaId + "/placements")
                .header("Authorization", bearer)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jugada(primerMonolito)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.valida").value(true));

        // Jugada inválida: monolito inexistente -> 422
        mvc.perform(post("/api/v1/games/" + partidaId + "/placements")
                .header("Authorization", bearer)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jugada(999999L)))
            .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void jugadaConDtoInvalido_devuelve400() throws Exception {
        String bearer = "Bearer " + login();
        MvcResult creada = mvc.perform(post("/api/v1/games").header("Authorization", bearer))
            .andExpect(status().isCreated()).andReturn();
        long partidaId = ((Number) JsonPath.read(creada.getResponse().getContentAsString(), "$.id")).longValue();

        // monolitoId nulo -> falla @NotNull -> 400
        mvc.perform(post("/api/v1/games/" + partidaId + "/placements")
                .header("Authorization", bearer)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"caraArriba\":\"SUPERIOR\",\"caraFrente\":\"LATERAL_1\"}"))
            .andExpect(status().isBadRequest());
    }

    private String jugada(long monolitoId) {
        return "{\"monolitoId\":" + monolitoId
            + ",\"caraArriba\":\"SUPERIOR\",\"caraFrente\":\"LATERAL_1\"}";
    }
}
