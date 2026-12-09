package com.inventario.api.service;

import com.inventario.api.dto.ProductoRequest;
import com.inventario.api.entity.Producto;

import java.util.List;

public interface ProductoService {

    List<Producto> findAll();

    List<Producto> findHabilitados();

    Producto findById(Integer id);

    Producto findByCodigoBarras(String codigoBarras);

    Producto create(ProductoRequest request);

    Producto update(Integer id, ProductoRequest request);

    void delete(Integer id);

    Producto toggleHabilitado(Integer id);

    List<Producto> findByCategoria(Integer idCategoria);

    List<Producto> findByBajoStock(Integer stockMinimo);

    List<Producto> searchByNombre(String nombre);
}
