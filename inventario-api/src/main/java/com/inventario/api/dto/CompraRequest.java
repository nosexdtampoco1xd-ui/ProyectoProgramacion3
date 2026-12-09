package com.inventario.api.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;

public class CompraRequest {

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate fecha; // Si es null, se asigna LocalDate.now()

    @NotNull(message = "El ID del empleado es obligatorio")
    private Integer idEmpleado;

    @NotEmpty(message = "La compra debe incluir al menos un producto en el detalle")
    @Valid
    private List<DetalleCompraRequest> detalles;

    public CompraRequest() {
    }

    public CompraRequest(LocalDate fecha, Integer idEmpleado, List<DetalleCompraRequest> detalles) {
        this.fecha = fecha;
        this.idEmpleado = idEmpleado;
        this.detalles = detalles;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public Integer getIdEmpleado() {
        return idEmpleado;
    }

    public void setIdEmpleado(Integer idEmpleado) {
        this.idEmpleado = idEmpleado;
    }

    public List<DetalleCompraRequest> getDetalles() {
        return detalles;
    }

    public void setDetalles(List<DetalleCompraRequest> detalles) {
        this.detalles = detalles;
    }
}
