package com.induztek.backend.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "mediciones")
public class Medicion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "prueba_id", nullable = false)
    private Prueba prueba;

    @NotBlank
    private String nombre;

    @NotNull
    private Double valor;

    private Double minimoAceptable;
    private Double maximoAceptable;

    public Medicion() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Prueba getPrueba() { return prueba; }
    public void setPrueba(Prueba prueba) { this.prueba = prueba; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public Double getValor() { return valor; }
    public void setValor(Double valor) { this.valor = valor; }

    public Double getMinimoAceptable() { return minimoAceptable; }
    public void setMinimoAceptable(Double minimoAceptable) { this.minimoAceptable = minimoAceptable; }

    public Double getMaximoAceptable() { return maximoAceptable; }
    public void setMaximoAceptable(Double maximoAceptable) { this.maximoAceptable = maximoAceptable; }
}