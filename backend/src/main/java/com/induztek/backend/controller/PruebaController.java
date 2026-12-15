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

    @GetMapping
    public List<Prueba> obtenerTodas() {
        return pruebaService.obtenerTodas();
    }

    @GetMapping("/{id}")
    public Prueba obtenerPorId(@PathVariable Long id) {
        return pruebaService.obtenerPorId(id);
    }

    @PostMapping
    public ResponseEntity<Prueba> guardar(@Valid @RequestBody Prueba prueba) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pruebaService.guardar(prueba));
    }

    @PutMapping("/{id}")
    public Prueba actualizar(@PathVariable Long id, @Valid @RequestBody Prueba prueba) {
        return pruebaService.actualizar(id, prueba);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        pruebaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
