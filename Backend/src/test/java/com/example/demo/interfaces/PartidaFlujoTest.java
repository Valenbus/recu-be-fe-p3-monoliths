package com.example.demo.interfaces;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.example.demo.domain.model.Cara;
import com.example.demo.domain.model.Colocacion;
import com.example.demo.domain.model.Monolito;
import com.example.demo.domain.model.Orientacion;
import com.example.demo.domain.model.Posicion;
import com.example.demo.domain.model.Torre;
import com.example.demo.domain.service.ValidadorMovimiento;
import com.example.demo.infrastructure.persistence.entity.UsuarioEntity;
import com.example.demo.infrastructure.persistence.jpa.UsuarioJpaRepository;
import com.example.demo.interfaces.dto.CaraDto;
import com.example.demo.interfaces.dto.MonolitoDto;
import com.example.demo.interfaces.dto.PartidaDto;
import com.jayway.jsonpath.JsonPath;

import tools.jackson.databind.ObjectMapper;

/**
 * Test de integración del flujo completo: juega la solución generada nivel a nivel
 * hasta GANAR (valida el camino de victoria y la persistencia multi-jugada), y
 * verifica el aislamiento por usuario del historial (ownership 404).
 *
 * El orden ganador se descubre con un DFS que reutiliza el {@link ValidadorMovimiento}
 * de dominio sobre los datos que devuelve la API (orientación identidad, que es la que
 * usó el generador al construir la solución).
 */
@SpringBootTest
@AutoConfigureMockMvc
class PartidaFlujoTest {

    private static final Orientacion IDENTIDAD = new Orientacion(Posicion.SUPERIOR, Posicion.LATERAL_1);

    @Autowired
    private MockMvc mvc;
    @Autowired
    private ObjectMapper om;
    @Autowired
    private UsuarioJpaRepository usuarios;
    @Autowired
    private PasswordEncoder encoder;

    private final ValidadorMovimiento validador = new ValidadorMovimiento();

    @Test
    void jugarLaSolucionGeneradaHastaGanar() throws Exception {
        String bearer = "Bearer " + login("jugador", "jugador123");

        MvcResult creada = mvc.perform(post("/api/v1/games").header("Authorization", bearer))
            .andExpect(status().isCreated())
            .andReturn();
        PartidaDto partida = om.readValue(creada.getResponse().getContentAsString(), PartidaDto.class);
        long partidaId = partida.getId();

        List<Monolito> monolitos = partida.getDisponibles().stream().map(this::aDominio).toList();
        List<Long> orden = resolver(monolitos);
        assertEquals(36, orden.size(), "el solver encuentra una solución de 36 niveles");

        for (int i = 0; i < orden.size(); i++) {
            boolean ultimo = i == orden.size() - 1;
            var resultado = mvc.perform(post("/api/v1/games/" + partidaId + "/placements")
                    .header("Authorization", bearer)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(jugada(orden.get(i))))
                .andExpect(status().isOk());
            if (ultimo) {
                resultado.andExpect(jsonPath("$.ganada").value(true));
            }
        }

        // La partida quedó GANADA y persistida (re-fetch).
        mvc.perform(get("/api/v1/games/" + partidaId).header("Authorization", bearer))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.estado").value("GANADA"))
            .andExpect(jsonPath("$.altura").value(36));

        // Aparece en el historial del usuario.
        mvc.perform(get("/api/v1/games").header("Authorization", bearer))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(org.hamcrest.Matchers.greaterThanOrEqualTo(1)));
    }

    @Test
    void otroUsuarioNoAccedeALaPartidaAjena() throws Exception {
        if (!usuarios.existsByUsername("otro")) {
            usuarios.save(UsuarioEntity.builder()
                .username("otro").password(encoder.encode("otro123")).rol("JUGADOR").build());
        }

        String jugador = "Bearer " + login("jugador", "jugador123");
        MvcResult creada = mvc.perform(post("/api/v1/games").header("Authorization", jugador))
            .andExpect(status().isCreated())
            .andReturn();
        long partidaId = ((Number) JsonPath.read(creada.getResponse().getContentAsString(), "$.id")).longValue();

        String otro = "Bearer " + login("otro", "otro123");
        mvc.perform(get("/api/v1/games/" + partidaId).header("Authorization", otro))
            .andExpect(status().isNotFound());
    }

    // ---------- helpers ----------

    private String login(String usuario, String clave) throws Exception {
        MvcResult r = mvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"" + usuario + "\",\"password\":\"" + clave + "\"}"))
            .andExpect(status().isOk())
            .andReturn();
        return JsonPath.read(r.getResponse().getContentAsString(), "$.token");
    }

    private String jugada(long monolitoId) {
        return "{\"monolitoId\":" + monolitoId + ",\"caraArriba\":\"SUPERIOR\",\"caraFrente\":\"LATERAL_1\"}";
    }

    private Monolito aDominio(MonolitoDto md) {
        Map<Posicion, Cara> caras = new EnumMap<>(Posicion.class);
        for (CaraDto cd : md.getCaras()) {
            caras.put(cd.getPosicion(), new Cara(cd.getFigura(), cd.getColor()));
        }
        return Monolito.builder().id(md.getId()).orden(md.getOrden()).caras(caras).build();
    }

    private List<Long> resolver(List<Monolito> monolitos) {
        List<Long> orden = new ArrayList<>();
        boolean[] usado = new boolean[monolitos.size()];
        if (dfs(monolitos, usado, new Torre(), orden)) {
            return orden;
        }
        throw new AssertionError("no se encontró solución con orientación identidad");
    }

    private boolean dfs(List<Monolito> ms, boolean[] usado, Torre torre, List<Long> orden) {
        if (torre.altura() == ms.size()) {
            return true;
        }
        for (int i = 0; i < ms.size(); i++) {
            if (usado[i]) {
                continue;
            }
            Colocacion c = new Colocacion(ms.get(i), torre.altura(), IDENTIDAD);
            if (validador.esValida(torre, c)) {
                usado[i] = true;
                torre.apilar(c);
                orden.add(ms.get(i).getId());
                if (dfs(ms, usado, torre, orden)) {
                    return true;
                }
                usado[i] = false;
                torre.getColocaciones().remove(torre.getColocaciones().size() - 1);
                orden.remove(orden.size() - 1);
            }
        }
        return false;
    }
}
