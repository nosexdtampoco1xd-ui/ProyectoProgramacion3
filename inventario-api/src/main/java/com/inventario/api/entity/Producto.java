package com.inventario.api.entity;

import com.inventario.api.converter.BooleanToBlobConverter;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "Producto")
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idProducto")
    private Integer idProducto;

    @NotBlank(message = "El nombre del producto no puede estar vacío")
    @Size(max = 45, message = "El nombre no puede exceder 45 caracteres")
    @Column(name = "nombre", length = 45, nullable = false)
    private String nombre;

    @NotNull(message = "El precio de compra es obligatorio")
    @PositiveOrZero(message = "El precio de compra debe ser mayor o igual a cero")
    @Column(name = "precioCompra", nullable = false)
    private Double precioCompra;

    @NotBlank(message = "El código de barras es obligatorio")
    @Size(max = 30, message = "El código de barras no puede exceder 30 caracteres")
    @Column(name = "codigoBarras", length = 30, nullable = false)
    private String codigoBarras;

    @NotNull(message = "El stock es obligatorio")
    @PositiveOrZero(message = "El stock debe ser mayor o igual a cero")
    @Column(name = "stock", nullable = false)
    private Integer stock;

    @NotNull(message = "El estado habilitado es obligatorio")
    @Convert(converter = BooleanToBlobConverter.class)
    @Column(name = "habilitado", nullable = false)
    private Boolean habilitado = true;

    @NotNull(message = "La categoría es obligatoria")
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "idCategoria", nullable = false)
    private Categoria categoria;

    @NotNull(message = "El precio de venta es obligatorio")
    @PositiveOrZero(message = "El precio de venta debe ser mayor o igual a cero")
    @Column(name = "precioVenta", nullable = false)
    private Double precioVenta;

    public Producto() {
    }

    public Producto(Integer idProducto, String nombre, Double precioCompra, String codigoBarras,
                    Integer stock, Boolean habilitado, Categoria categoria, Double precioVenta) {
        this.idProducto = idProducto;
        this.nombre = nombre;
        this.precioCompra = precioCompra;
        this.codigoBarras = codigoBarras;
        this.stock = stock;
        this.habilitado = habilitado;
        this.categoria = categoria;
        this.precioVenta = precioVenta;
    }

    public Integer getIdProducto() {
        return idProducto;
    }

    public void setIdProducto(Integer idProducto) {
        this.idProducto = idProducto;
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

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    public Double getPrecioVenta() {
        return precioVenta;
    }

    public void setPrecioVenta(Double precioVenta) {
        this.precioVenta = precioVenta;
    }

    @Override
    public String toString() {
        return "Producto{" +
                "idProducto=" + idProducto +
                ", nombre='" + nombre + '\'' +
                ", precioCompra=" + precioCompra +
                ", codigoBarras='" + codigoBarras + '\'' +
                ", stock=" + stock +
                ", habilitado=" + habilitado +
                ", categoria=" + (categoria != null ? categoria.getIdCategoria() : null) +
                ", precioVenta=" + precioVenta +
                '}';
    }
}
