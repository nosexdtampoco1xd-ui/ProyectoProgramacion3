package com.inventario.api.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public class DetalleCompraRequest {

    @NotNull(message = "El ID del producto es obligatorio")
    private Integer idProducto;

    @NotNull(message = "El precio de compra unitario es obligatorio")
    @PositiveOrZero(message = "El precio de compra debe ser mayor o igual a cero")
    private Double precioCompra;

    @NotNull(message = "La cantidad comprada es obligatoria")
    @Positive(message = "La cantidad debe ser mayor a cero")
    private Integer cantidad;

    public DetalleCompraRequest() {
    }

    public DetalleCompraRequest(Integer idProducto, Double precioCompra, Integer cantidad) {
        this.idProducto = idProducto;
        this.precioCompra = precioCompra;
        this.cantidad = cantidad;
    }

    public Integer getIdProducto() {
        return idProducto;
    }

    public void setIdProducto(Integer idProducto) {
        this.idProducto = idProducto;
    }

    public Double getPrecioCompra() {
        return precioCompra;
    }

    public void setPrecioCompra(Double precioCompra) {
        this.precioCompra = precioCompra;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }
}
