package com.inventario.api.entity;

import com.inventario.api.converter.BooleanToBlobConverter;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "Categoria")
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idCategoria")
    private Integer idCategoria;

    @NotBlank(message = "La descripción de la categoría no puede estar vacía")
    @Size(max = 45, message = "La descripción no puede exceder 45 caracteres")
    @Column(name = "descripcion", length = 45, nullable = false)
    private String descripcion;

    @NotNull(message = "El estado habilitada es obligatorio")
    @Convert(converter = BooleanToBlobConverter.class)
    @Column(name = "habilitada", nullable = false)
    private Boolean habilitada = true;

    public Categoria() {
    }

    public Categoria(Integer idCategoria, String descripcion, Boolean habilitada) {
        this.idCategoria = idCategoria;
        this.descripcion = descripcion;
        this.habilitada = habilitada;
    }

    public Integer getIdCategoria() {
        return idCategoria;
    }

    public void setIdCategoria(Integer idCategoria) {
        this.idCategoria = idCategoria;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Boolean getHabilitada() {
        return habilitada;
    }

    public void setHabilitada(Boolean habilitada) {
        this.habilitada = habilitada;
    }

    @Override
    public String toString() {
        return "Categoria{" +
                "idCategoria=" + idCategoria +
                ", descripcion='" + descripcion + '\'' +
                ", habilitada=" + habilitada +
                '}';
    }
}
