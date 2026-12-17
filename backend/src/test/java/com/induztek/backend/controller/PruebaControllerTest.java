package com.induztek.backend.controller;

import com.induztek.backend.model.Equipo;
import com.induztek.backend.model.Medicion;
import com.induztek.backend.model.Prueba;
import com.induztek.backend.repository.EquipoRepository;
import com.induztek.backend.repository.PruebaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Verifica el CRUD de pruebas (con sus mediciones) de punta a punta,
// contra la base H2 en memoria. El JSON es el mismo que envía la app.
@SpringBootTest
@AutoConfigureMockMvc
class PruebaControllerTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private PruebaRepository pruebas;

    @Autowired
    private EquipoRepository equipos;

    private Equipo equipo;
    private Prueba existente;

    @BeforeEach
    void preparar() {
        pruebas.deleteAll();
        equipos.deleteAll();
        equipo = equipos.save(new Equipo("TR-001", "TRANSFORMADOR", null));

        Prueba prueba = new Prueba();
        prueba.setEquipo(equipo);
        prueba.setFechaHora("2026-12-01T10:00:00Z");
        prueba.setUbicacion("Subestación norte");
        prueba.setTipoEnsayo("RESISTENCIA_AISLAMIENTO");
        prueba.setUnidadMedida("MEGAOHM");
        prueba.setMedicion(1200.0);
        Medicion faseA = new Medicion();
        faseA.setNombre("Fase A");
        faseA.setValor(1200.0);
        faseA.setPrueba(prueba);
        prueba.getMediciones().add(faseA);
        existente = pruebas.save(prueba);
    }

    private String json(long equipoId, String mediciones) {
        return "{\"equipo\":{\"id\":" + equipoId + "},"
                + "\"fechaHora\":\"2026-12-02T10:00:00Z\","
                + "\"ubicacion\":\" Planta sur \","
                + "\"medicion\":0.5,"
                + "\"tipoEnsayo\":\"RESISTENCIA_DEVANADOS\","
                + "\"unidadMedida\":\"OHM\","
                + "\"cliente\":\"Induztek\","
                + "\"tecnicoResponsable\":\"Lu\","
                + "\"observaciones\":\"\","
                + "\"mediciones\":" + mediciones + "}";
    }

    @Test
    void listaLasPruebasConSusMediciones() throws Exception {
        mvc.perform(get("/api/pruebas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].equipo.codigo").value("TR-001"))
                .andExpect(jsonPath("$[0].mediciones", hasSize(1)));
    }

    @Test
    void obtienePorIdConSusMediciones() throws Exception {
        mvc.perform(get("/api/pruebas/" + existente.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tipoEnsayo").value("RESISTENCIA_AISLAMIENTO"))
                .andExpect(jsonPath("$.mediciones[0].nombre").value("Fase A"));
    }

    @Test
    void idInexistenteResponde404() throws Exception {
        mvc.perform(get("/api/pruebas/9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("No existe una prueba con id 9999."));
    }

    @Test
    void creaUnaPruebaConTodosSusDatos() throws Exception {
        mvc.perform(post("/api/pruebas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(equipo.getId(),
                                "[{\"nombre\":\"Medición\",\"valor\":0.5,\"maximoAceptable\":1.0}]")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.ubicacion").value("Planta sur"))
                .andExpect(jsonPath("$.unidadMedida").value("OHM"))
                .andExpect(jsonPath("$.tecnicoResponsable").value("Lu"))
                .andExpect(jsonPath("$.mediciones", hasSize(1)));

        assertEquals(2, pruebas.count());
    }

    @Test
    void crearSinMedicionesResponde400() throws Exception {
        mvc.perform(post("/api/pruebas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(equipo.getId(), "[]")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("La prueba debe tener al menos una medición."));
    }

    @Test
    void crearConEquipoInexistenteResponde404() throws Exception {
        mvc.perform(post("/api/pruebas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(9999, "[{\"nombre\":\"Medición\",\"valor\":1}]")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("No existe un equipo con id 9999."));
    }

    @Test
    void editaYReemplazaLasMediciones() throws Exception {
        mvc.perform(put("/api/pruebas/" + existente.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(equipo.getId(),
                                "[{\"nombre\":\"Fase C\",\"valor\":3},{\"nombre\":\"Fase B\",\"valor\":4}]")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tipoEnsayo").value("RESISTENCIA_DEVANADOS"))
                .andExpect(jsonPath("$.medicion").value(3.0))
                .andExpect(jsonPath("$.mediciones", hasSize(2)));
    }

    @Test
    void eliminaYResponde204() throws Exception {
        mvc.perform(delete("/api/pruebas/" + existente.getId()))
                .andExpect(status().isNoContent());

        assertEquals(0, pruebas.count());
    }

    @Test
    void eliminarInexistenteResponde404() throws Exception {
        mvc.perform(delete("/api/pruebas/9999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void alEliminarElEquipoSeBorranSusPruebas() throws Exception {
        mvc.perform(delete("/api/equipos/" + equipo.getId()))
                .andExpect(status().isNoContent());

        assertEquals(0, pruebas.count());
    }
}
