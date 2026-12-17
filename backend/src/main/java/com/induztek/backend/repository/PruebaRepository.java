package com.induztek.backend.repository;

import com.induztek.backend.model.Prueba;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PruebaRepository extends JpaRepository<Prueba, Long> {

    @Override
    @EntityGraph(attributePaths = {"equipo", "mediciones"})
    List<Prueba> findAll();

    // Con open-in-view=false, las mediciones deben cargarse aquí; si no,
    // convertir la prueba a JSON falla (LazyInitializationException).
    @Override
    @EntityGraph(attributePaths = {"equipo", "mediciones"})
    Optional<Prueba> findById(Long id);
}
