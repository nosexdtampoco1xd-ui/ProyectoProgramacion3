package com.inventario.api.service.impl;

import com.inventario.api.dto.ProductoRequest;
import com.inventario.api.entity.Categoria;
import com.inventario.api.entity.Producto;
import com.inventario.api.exception.BadRequestException;
import com.inventario.api.exception.ResourceNotFoundException;
import com.inventario.api.repository.ProductoRepository;
import com.inventario.api.service.CategoriaService;
import com.inventario.api.service.ProductoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductoServiceImpl implements ProductoService {

    private final ProductoRepository repository;
    private final CategoriaService categoriaService;

    @Autowired
    public ProductoServiceImpl(ProductoRepository repository, CategoriaService categoriaService) {
        this.repository = repository;
        this.categoriaService = categoriaService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Producto> findAll() {
        return repository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Producto> findHabilitados() {
        return repository.findByHabilitadoTrue();
    }

    @Override
    @Transactional(readOnly = true)
    public Producto findById(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto", "idProducto", id));
    }

    @Override
    @Transactional(readOnly = true)
    public Producto findByCodigoBarras(String codigoBarras) {
        return repository.findByCodigoBarras(codigoBarras)
                .orElseThrow(() -> new ResourceNotFoundException("Producto", "codigoBarras", codigoBarras));
    }

    @Override
    @Transactional
    public Producto create(ProductoRequest request) {
        // Validar código de barras duplicado
        repository.findByCodigoBarras(request.getCodigoBarras()).ifPresent(p -> {
            throw new BadRequestException("Ya existe un producto con el código de barras: " + request.getCodigoBarras());
        });

        Categoria categoria = categoriaService.findById(request.getIdCategoria());

        Producto producto = new Producto();
        producto.setIdProducto(null);
        producto.setNombre(request.getNombre());
        producto.setPrecioCompra(request.getPrecioCompra());
        producto.setCodigoBarras(request.getCodigoBarras());
        producto.setStock(request.getStock());
        producto.setHabilitado(request.getHabilitado() != null ? request.getHabilitado() : true);
        producto.setCategoria(categoria);
        producto.setPrecioVenta(request.getPrecioVenta());

        return repository.save(producto);
    }

    @Override
    @Transactional
    public Producto update(Integer id, ProductoRequest request) {
        Producto existente = findById(id);

        if (!existente.getCodigoBarras().equals(request.getCodigoBarras())) {
            repository.findByCodigoBarras(request.getCodigoBarras()).ifPresent(p -> {
                if (!p.getIdProducto().equals(id)) {
                    throw new BadRequestException("Ya existe otro producto con el código de barras: " + request.getCodigoBarras());
                }
            });
        }

        Categoria categoria = categoriaService.findById(request.getIdCategoria());

        existente.setNombre(request.getNombre());
        existente.setPrecioCompra(request.getPrecioCompra());
        existente.setCodigoBarras(request.getCodigoBarras());
        existente.setStock(request.getStock());
        if (request.getHabilitado() != null) {
            existente.setHabilitado(request.getHabilitado());
        }
        existente.setCategoria(categoria);
        existente.setPrecioVenta(request.getPrecioVenta());

        return repository.save(existente);
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        Producto producto = findById(id);
        repository.delete(producto);
    }

    @Override
    @Transactional
    public Producto toggleHabilitado(Integer id) {
        Producto producto = findById(id);
        producto.setHabilitado(!Boolean.TRUE.equals(producto.getHabilitado()));
        return repository.save(producto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Producto> findByCategoria(Integer idCategoria) {
        categoriaService.findById(idCategoria);
        return repository.findByCategoriaIdCategoria(idCategoria);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Producto> findByBajoStock(Integer stockMinimo) {
        return repository.findByStockLessThanEqual(stockMinimo);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Producto> searchByNombre(String nombre) {
        return repository.findByNombreContainingIgnoreCase(nombre);
    }
}
