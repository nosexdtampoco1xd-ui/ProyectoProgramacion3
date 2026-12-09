package com.inventario.api.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;

public class VentaRequest {

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime fecha; // Si es null, se asigna LocalDateTime.now()

    @NotNull(message = "El ID del empleado es obligatorio")
    private Integer idEmpleado;

    @NotEmpty(message = "La venta debe incluir al menos un producto en el detalle")
    @Valid
    private List<DetalleVentaRequest> detalles;

    public VentaRequest() {
    }

    public VentaRequest(LocalDateTime fecha, Integer idEmpleado, List<DetalleVentaRequest> detalles) {
        this.fecha = fecha;
        this.idEmpleado = idEmpleado;
        this.detalles = detalles;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }

    public Integer getIdEmpleado() {
        return idEmpleado;
    }

    public void setIdEmpleado(Integer idEmpleado) {
        this.idEmpleado = idEmpleado;
    }

    public List<DetalleVentaRequest> getDetalles() {
        return detalles;
    }

    public void setDetalles(List<DetalleVentaRequest> detalles) {
        this.detalles = detalles;
    }
}
