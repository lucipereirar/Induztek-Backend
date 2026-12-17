package com.induztek.backend.service;

import com.induztek.backend.exception.RecursoNoEncontradoException;
import com.induztek.backend.model.Equipo;
import com.induztek.backend.model.Medicion;
import com.induztek.backend.model.Prueba;
import com.induztek.backend.repository.EquipoRepository;
import com.induztek.backend.repository.PruebaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PruebaService {

    private final PruebaRepository pruebaRepository;
    private final EquipoRepository equipoRepository;

    public PruebaService(
            PruebaRepository pruebaRepository,
            EquipoRepository equipoRepository) {
        this.pruebaRepository = pruebaRepository;
        this.equipoRepository = equipoRepository;
    }

    public List<Prueba> obtenerTodas() {
        return pruebaRepository.findAll();
    }

    public Prueba obtenerPorId(Long id) {
        return pruebaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe una prueba con id " + id + "."));
    }

    @Transactional
    public Prueba guardar(Prueba prueba) {
        // Se ignora un id que venga en el JSON: lo genera la base.
        prueba.setId(null);
        prueba.setEquipo(buscarEquipo(prueba.getEquipo()));
        limpiarTextos(prueba);

        List<Medicion> mediciones = List.copyOf(prueba.getMediciones());
        prueba.getMediciones().clear();
        agregarMediciones(prueba, mediciones);

        return pruebaRepository.save(prueba);
    }

    @Transactional
    public Prueba actualizar(Long id, Prueba datos) {
        Prueba existente = obtenerPorId(id);

        existente.setEquipo(buscarEquipo(datos.getEquipo()));
        existente.setFechaHora(datos.getFechaHora());
        existente.setUbicacion(datos.getUbicacion());
        existente.setMedicion(datos.getMedicion());
        existente.setTipoEnsayo(datos.getTipoEnsayo());
        existente.setUnidadMedida(datos.getUnidadMedida());
        existente.setCliente(datos.getCliente());
        existente.setTecnicoResponsable(datos.getTecnicoResponsable());
        existente.setObservaciones(datos.getObservaciones());
        limpiarTextos(existente);

        // Igual que en la app: las mediciones anteriores se reemplazan por
        // las nuevas (orphanRemoval borra las que sobran).
        existente.getMediciones().clear();
        agregarMediciones(existente, datos.getMediciones());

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

    private Equipo buscarEquipo(Equipo referencia) {
        if (referencia == null || referencia.getId() == null) {
            throw new RecursoNoEncontradoException("Debe indicar un equipo válido.");
        }
        return equipoRepository.findById(referencia.getId())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe un equipo con id " + referencia.getId() + "."));
    }

    private void agregarMediciones(Prueba prueba, List<Medicion> mediciones) {
        if (mediciones == null) return;
        for (Medicion medicion : mediciones) {
            medicion.setId(null);
            medicion.setPrueba(prueba);
            prueba.getMediciones().add(medicion);
        }
        // "medicion" guarda el valor de la primera, como hacía la versión anterior.
        if (!prueba.getMediciones().isEmpty()) {
            prueba.setMedicion(prueba.getMediciones().get(0).getValor());
        }
    }

    // trim() de los textos; los opcionales nulos quedan como "".
    private void limpiarTextos(Prueba prueba) {
        prueba.setUbicacion(prueba.getUbicacion().trim());
        prueba.setTipoEnsayo(prueba.getTipoEnsayo().trim());
        prueba.setUnidadMedida(prueba.getUnidadMedida().trim());
        prueba.setCliente(textoOVacio(prueba.getCliente()));
        prueba.setTecnicoResponsable(textoOVacio(prueba.getTecnicoResponsable()));
        prueba.setObservaciones(textoOVacio(prueba.getObservaciones()));
    }

    private String textoOVacio(String texto) {
        return texto == null ? "" : texto.trim();
    }
}
