package com.inventario.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public class ProductoRequest {

    @NotBlank(message = "El nombre del producto no puede estar vacío")
    @Size(max = 45, message = "El nombre no puede exceder 45 caracteres")
    private String nombre;

    @NotNull(message = "El precio de compra es obligatorio")
    @PositiveOrZero(message = "El precio de compra debe ser mayor o igual a cero")
    private Double precioCompra;

    @NotBlank(message = "El código de barras es obligatorio")
    @Size(max = 30, message = "El código de barras no puede exceder 30 caracteres")
    private String codigoBarras;

    @NotNull(message = "El stock es obligatorio")
    @PositiveOrZero(message = "El stock debe ser mayor o igual a cero")
    private Integer stock;

    private Boolean habilitado = true;

    @NotNull(message = "El ID de la categoría es obligatorio")
    private Integer idCategoria;

    @NotNull(message = "El precio de venta es obligatorio")
    @PositiveOrZero(message = "El precio de venta debe ser mayor o igual a cero")
    private Double precioVenta;

    public ProductoRequest() {
    }

    public ProductoRequest(String nombre, Double precioCompra, String codigoBarras, Integer stock,
                           Boolean habilitado, Integer idCategoria, Double precioVenta) {
        this.nombre = nombre;
        this.precioCompra = precioCompra;
        this.codigoBarras = codigoBarras;
        this.stock = stock;
        this.habilitado = habilitado;
        this.idCategoria = idCategoria;
        this.precioVenta = precioVenta;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Double getPrecioCompra() {
        return precioCompra;
    }

    public void setPrecioCompra(Double precioCompra) {
        this.precioCompra = precioCompra;
    }

    public String getCodigoBarras() {
        return codigoBarras;
    }

    public void setCodigoBarras(String codigoBarras) {
        this.codigoBarras = codigoBarras;
    }

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
    }

    public Boolean getHabilitado() {
        return habilitado;
    }

    public void setHabilitado(Boolean habilitado) {
        this.habilitado = habilitado;
    }

    public Integer getIdCategoria() {
        return idCategoria;
    }

    public void setIdCategoria(Integer idCategoria) {
        this.idCategoria = idCategoria;
    }

    public Double getPrecioVenta() {
        return precioVenta;
    }

    public void setPrecioVenta(Double precioVenta) {
        this.precioVenta = precioVenta;
    }
}
