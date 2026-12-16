package com.induztek.backend.repository;

import com.induztek.backend.model.Prueba;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PruebaRepository extends JpaRepository<Prueba, Long> {

    @Override
    @EntityGraph(attributePaths = {"equipo", "mediciones"})
    List<Prueba> findAll();
}
