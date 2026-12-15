package com.induztek.backend.service;
import com.induztek.backend.exception.RecursoNoEncontradoException;
import com.induztek.backend.model.Prueba;
import com.induztek.backend.model.Equipo;
import com.induztek.backend.repository.PruebaRepository;
import com.induztek.backend.repository.EquipoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PruebaService { private final PruebaRepository pruebaRepository; private final EquipoRepository equipoRepository;

    public PruebaService(PruebaRepository pruebaRepository, EquipoRepository equipoRepository) {
        this.pruebaRepository = pruebaRepository;
        this.equipoRepository = equipoRepository;
    }

    public List<Prueba> obtenerTodas() { return pruebaRepository.findAll();}

    public Prueba obtenerPorId(Long id) {
        return pruebaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe una prueba con id " + id + "."));
    }

    @Transactional
    public Prueba guardar(Prueba prueba) {

        if (prueba.getEquipo() == null || prueba.getEquipo().getId() == null) {
            throw new RecursoNoEncontradoException(
                    "Debe indicar un equipo válido.");
        }

        Equipo equipo = equipoRepository.findById(
                prueba.getEquipo().getId())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "El equipo indicado no existe."));

        prueba.setId(null);
        prueba.setEquipo(equipo);

        return pruebaRepository.save(prueba);
    }

    @Transactional
    public Prueba actualizar(Long id, Prueba datos) { Prueba existente = obtenerPorId(id);

        existente.setFechaHora(datos.getFechaHora());
        existente.setUbicacion(datos.getUbicacion());
        existente.setMedicion(datos.getMedicion());

        return pruebaRepository.save(existente);
    }

    @Transactional
    public void eliminar(Long id) {
        if (!pruebaRepository.existsById(id)) {
            throw new RecursoNoEncontradoException(
                    "No existe una prueba con id " + id + ".");
        }

        pruebaRepository.deleteById(id);
    }
}
