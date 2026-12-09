package com.inventario.api.service;

import com.inventario.api.entity.Categoria;

import java.util.List;

public interface CategoriaService {

    List<Categoria> findAll();

    List<Categoria> findHabilitadas();

    Categoria findById(Integer id);

    Categoria create(Categoria categoria);

    Categoria update(Integer id, Categoria categoria);

    void delete(Integer id);

    Categoria toggleHabilitada(Integer id);

    List<Categoria> searchByDescripcion(String descripcion);
}
