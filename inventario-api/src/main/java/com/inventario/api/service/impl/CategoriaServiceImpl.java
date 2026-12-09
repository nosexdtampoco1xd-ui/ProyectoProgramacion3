package com.inventario.api.service.impl;

import com.inventario.api.entity.Categoria;
import com.inventario.api.exception.ResourceNotFoundException;
import com.inventario.api.repository.CategoriaRepository;
import com.inventario.api.service.CategoriaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoriaServiceImpl implements CategoriaService {

    private final CategoriaRepository repository;

    @Autowired
    public CategoriaServiceImpl(CategoriaRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Categoria> findAll() {
        return repository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Categoria> findHabilitadas() {
        return repository.findByHabilitadaTrue();
    }

    @Override
    @Transactional(readOnly = true)
    public Categoria findById(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria", "idCategoria", id));
    }

    @Override
    @Transactional
    public Categoria create(Categoria categoria) {
        categoria.setIdCategoria(null);
        if (categoria.getHabilitada() == null) {
            categoria.setHabilitada(true);
        }
        return repository.save(categoria);
    }

    @Override
    @Transactional
    public Categoria update(Integer id, Categoria details) {
        Categoria existente = findById(id);
        existente.setDescripcion(details.getDescripcion());
        if (details.getHabilitada() != null) {
            existente.setHabilitada(details.getHabilitada());
        }
        return repository.save(existente);
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        Categoria categoria = findById(id);
        repository.delete(categoria);
    }

    @Override
    @Transactional
    public Categoria toggleHabilitada(Integer id) {
        Categoria categoria = findById(id);
        categoria.setHabilitada(!Boolean.TRUE.equals(categoria.getHabilitada()));
        return repository.save(categoria);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Categoria> searchByDescripcion(String descripcion) {
        return repository.findByDescripcionContainingIgnoreCase(descripcion);
    }
}
