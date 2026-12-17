package com.induztek.backend.controller;
import com.induztek.backend.model.Prueba;
import com.induztek.backend.service.PruebaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pruebas")
@CrossOrigin(origins = "*")
public class PruebaController {

    private final PruebaService pruebaService;

    public PruebaController(PruebaService pruebaService) {
        this.pruebaService = pruebaService;
    }

    // GET /api/pruebas -> 200 con todas las pruebas (con equipo y mediciones)
    @GetMapping
    public List<Prueba> obtenerTodas() {
        return pruebaService.obtenerTodas();
    }

    // GET /api/pruebas/{id} -> 200, o 404 si no existe
    @GetMapping("/{id}")
    public Prueba obtenerPorId(@PathVariable Long id) {
        return pruebaService.obtenerPorId(id);
    }

    // POST /api/pruebas -> 201, 400 si faltan datos, 404 si el equipo no existe
    @PostMapping
    public ResponseEntity<Prueba> guardar(@Valid @RequestBody Prueba prueba) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pruebaService.guardar(prueba));
    }

    // PUT /api/pruebas/{id} -> 200, 400 o 404
    @PutMapping("/{id}")
    public Prueba actualizar(@PathVariable Long id, @Valid @RequestBody Prueba prueba) {
        return pruebaService.actualizar(id, prueba);
    }

    // DELETE /api/pruebas/{id} -> 204, o 404 si no existe
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        pruebaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
