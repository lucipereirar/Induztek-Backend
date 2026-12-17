package com.induztek.backend.model;

import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.util.ArrayList;
import java.util.List;

// Una prueba es un ensayo aplicado a un equipo en una fecha, con una o
// varias mediciones. Tiene los mismos datos que la Prueba de la app.
@Entity
@Table(name = "pruebas")
public class Prueba {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // En el JSON llega como { "equipo": { "id": 5 } }.
    // Al borrar el equipo, la base borra también sus pruebas (igual que
    // el CASCADE de Room en la app).
    @NotNull(message = "El equipo de la prueba es obligatorio.")
    @ManyToOne
    @JoinColumn(name = "equipo_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Equipo equipo;

    // Fecha ISO-8601 en UTC, por ejemplo "2026-12-17T14:05:42Z".
    @NotBlank(message = "La fecha de la prueba es obligatoria.")
    private String fechaHora;

    @NotBlank(message = "La ubicación es obligatoria.")
    @Size(max = 255, message = "La ubicación no puede superar 255 caracteres.")
    private String ubicacion;

    // Valor de la primera medición. Se conserva por compatibilidad; el
    // detalle completo está en "mediciones".
    private Double medicion;

    // Nombre de la constante del enum de la app (RESISTENCIA_AISLAMIENTO...).
    @NotBlank(message = "El tipo de ensayo es obligatorio.")
    private String tipoEnsayo;

    // Nombre de la constante del enum de la app (MEGAOHM, OHM...).
    @NotBlank(message = "La unidad de medida es obligatoria.")
    private String unidadMedida;

    @Size(max = 255, message = "El cliente no puede superar 255 caracteres.")
    private String cliente;

    @Size(max = 255, message = "El técnico no puede superar 255 caracteres.")
    private String tecnicoResponsable;

    @Size(max = 1000, message = "Las observaciones no pueden superar 1000 caracteres.")
    @Column(length = 1000)
    private String observaciones;

    @Valid
    @NotEmpty(message = "La prueba debe tener al menos una medición.")
    @OneToMany(mappedBy = "prueba", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Medicion> mediciones = new ArrayList<>();

    public Prueba() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Equipo getEquipo() {
        return equipo;
    }

    public void setEquipo(Equipo equipo) {
        this.equipo = equipo;
    }

    public String getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(String fechaHora) {
        this.fechaHora = fechaHora;
    }

    public String getUbicacion() {
        return ubicacion;
    }

    public void setUbicacion(String ubicacion) {
        this.ubicacion = ubicacion;
    }

    public Double getMedicion() {
        return medicion;
    }

    public void setMedicion(Double medicion) {
        this.medicion = medicion;
    }

    public String getTipoEnsayo() {
        return tipoEnsayo;
    }

    public void setTipoEnsayo(String tipoEnsayo) {
        this.tipoEnsayo = tipoEnsayo;
    }

    public String getUnidadMedida() {
        return unidadMedida;
    }

    public void setUnidadMedida(String unidadMedida) {
        this.unidadMedida = unidadMedida;
    }

    public String getCliente() {
        return cliente;
    }

    public void setCliente(String cliente) {
        this.cliente = cliente;
    }

    public String getTecnicoResponsable() {
        return tecnicoResponsable;
    }

    public void setTecnicoResponsable(String tecnicoResponsable) {
        this.tecnicoResponsable = tecnicoResponsable;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public List<Medicion> getMediciones() {
        return mediciones;
    }

    public void setMediciones(List<Medicion> mediciones) {
        this.mediciones = mediciones;
    }
}
